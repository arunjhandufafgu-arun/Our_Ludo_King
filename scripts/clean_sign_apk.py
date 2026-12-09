#!/usr/bin/env python3
"""Clean META-INF entries, 4-byte zipalign, sign with v1+v2+v3, and strictly verify installability."""

import os
import re
import subprocess
import sys
import tempfile
import zipfile


def should_skip_entry(name: str) -> bool:
    return name.startswith("META-INF/")


def verify_keystore_certificate(keystore: str, storepass: str) -> None:
    proc = subprocess.run(
        ["keytool", "-list", "-v", "-keystore", keystore, "-storepass", storepass],
        capture_output=True,
        text=True,
        check=True,
    )
    out = proc.stdout
    if "CN=Android Debug" in out:
        raise RuntimeError("Refusing to sign with CN=Android Debug certificate!")
    m = re.search(r"Valid from:.*?(\d{4})\s+until:.*?(\d{4})", out)
    if not m:
        raise RuntimeError(f"Could not parse certificate validity dates from keytool output:\n{out}")
    start_year, end_year = int(m.group(1)), int(m.group(2))
    print(f"Keystore certificate validity verified: {start_year}..{end_year}")
    if start_year > 2024:
        raise RuntimeError(
            f"Keystore certificate starts in the future ({start_year})! Real Android devices will reject it with 'App not installed'."
        )
    if end_year < 2050:
        raise RuntimeError(f"Keystore certificate expires too soon ({end_year})!")


def main() -> int:
    if len(sys.argv) != 5:
        print(
            "Usage: clean_sign_apk.py <input_apk> <output_apk> <keystore> <build_tools_dir>",
            file=sys.stderr,
        )
        return 2

    input_apk, output_apk, keystore, build_tools = sys.argv[1:5]
    zipalign = os.path.join(build_tools, "zipalign")
    apksigner = os.path.join(build_tools, "apksigner")
    aapt2 = os.path.join(build_tools, "aapt2")

    if not os.path.isfile(input_apk):
        print(f"Input APK not found: {input_apk}", file=sys.stderr)
        return 1
    if not os.path.isfile(keystore):
        print(f"Keystore not found: {keystore}", file=sys.stderr)
        return 1

    key_alias = os.environ.get("APK_KEY_ALIAS", "ludokingrelease")
    key_pass = os.environ.get("APK_KEY_PASS", "ludoking2025")
    verify_keystore_certificate(keystore, key_pass)
    os.makedirs(os.path.dirname(os.path.abspath(output_apk)), exist_ok=True)

    with tempfile.TemporaryDirectory(prefix="apk_clean_sign_") as tmpdir:
        stripped_apk = os.path.join(tmpdir, "stripped.apk")
        aligned_apk = os.path.join(tmpdir, "aligned.apk")

        skipped = []
        with zipfile.ZipFile(input_apk, "r") as zin, zipfile.ZipFile(
            stripped_apk, "w"
        ) as zout:
            for item in zin.infolist():
                if should_skip_entry(item.filename):
                    skipped.append(item.filename)
                    continue
                data = zin.read(item.filename)
                if item.filename == "resources.arsc" or item.compress_type == zipfile.ZIP_STORED:
                    compress_type = zipfile.ZIP_STORED
                else:
                    compress_type = zipfile.ZIP_DEFLATED
                zi = zipfile.ZipInfo(item.filename, date_time=item.date_time)
                zi.compress_type = compress_type
                zi.external_attr = item.external_attr
                zout.writestr(zi, data, compress_type=compress_type)

        print(f"Stripped {len(skipped)} META-INF entries: {skipped}")

        subprocess.run([zipalign, "-f", "-p", "4", stripped_apk, aligned_apk], check=True)

        subprocess.run(
            [
                apksigner,
                "sign",
                "--ks",
                keystore,
                "--ks-pass",
                f"pass:{key_pass}",
                "--ks-key-alias",
                key_alias,
                "--key-pass",
                f"pass:{key_pass}",
                "--v1-signing-enabled",
                "true",
                "--v2-signing-enabled",
                "true",
                "--v3-signing-enabled",
                "true",
                "--v4-signing-enabled",
                "false",
                "--out",
                output_apk,
                aligned_apk,
            ],
            check=True,
        )

    # 1. Verify ZIP CRC, uncompressed resources.arsc, and DEX bytecode compatibility (<= 035 for API 21+)
    with zipfile.ZipFile(output_apk, "r") as zchk:
        bad = zchk.testzip()
        if bad is not None:
            print(f"ZIP integrity failure on entry: {bad}", file=sys.stderr)
            return 1
        arsc_info = zchk.getinfo("resources.arsc")
        if arsc_info.compress_type != zipfile.ZIP_STORED:
            print("resources.arsc is not uncompressed (ZIP_STORED)!", file=sys.stderr)
            return 1
        for info in zchk.infolist():
            if info.filename.endswith(".dex"):
                hdr = zchk.read(info.filename)[:8]
                if not hdr.startswith(b"dex\n"):
                    print(f"Invalid DEX header in {info.filename}: {hdr!r}", file=sys.stderr)
                    return 1
                dex_ver = int(hdr[4:7].decode("ascii"))
                print(f"Verified {info.filename}: DEX version {dex_ver:03d} ({info.file_size} bytes)")
                if dex_ver > 35:
                    print(f"DEX version {dex_ver:03d} may fail on older Android versions!", file=sys.stderr)
                    return 1

    # 2. Verify 4-byte alignment
    subprocess.run([zipalign, "-c", "4", output_apk], check=True)

    # 3. Verify v1+v2+v3 signatures and ZERO warnings
    verify = subprocess.run(
        [apksigner, "verify", "--verbose", "--print-certs", "--min-sdk-version", "21", output_apk],
        capture_output=True,
        text=True,
        check=True,
    )
    print(verify.stdout.strip())
    if verify.stderr.strip():
        print(verify.stderr.strip(), file=sys.stderr)
    combined = verify.stdout + "\n" + verify.stderr
    if "WARNING:" in combined:
        print("apksigner emitted warnings!", file=sys.stderr)
        return 1

    # 4. Verify AndroidManifest has no debuggable or testOnly flags
    if os.path.isfile(aapt2):
        badging = subprocess.run(
            [aapt2, "dump", "badging", output_apk],
            capture_output=True,
            text=True,
            check=True,
        ).stdout
        if "application-debuggable" in badging:
            print("APK is unexpectedly marked debuggable!", file=sys.stderr)
            return 1
        manifest_tree = subprocess.run(
            [aapt2, "dump", "xmltree", output_apk, "--file", "AndroidManifest.xml"],
            capture_output=True,
            text=True,
            check=True,
        ).stdout
        if "testOnly" in manifest_tree:
            print("APK is unexpectedly marked testOnly!", file=sys.stderr)
            return 1

    size_mb = os.path.getsize(output_apk) / (1024 * 1024)
    print(f"Clean signed APK ready: {output_apk} ({size_mb:.2f} MB)")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
