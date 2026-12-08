package com.vinaykpro.ludoking;

import static android.view.View.GONE;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.res.ResourcesCompat;
import androidx.core.view.ViewCompat;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.AnimationDrawable;
import android.graphics.drawable.Drawable;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.AnticipateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.LinearInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.gif.GifDrawable;
import com.bumptech.glide.request.target.DrawableImageViewTarget;
import com.bumptech.glide.request.transition.Transition;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class MainActivity extends AppCompatActivity {
    DisplayMetrics displayMetrics;
    double dpHeight;
    double dpWidth;
    double pxWidth;
    double pxHeight;
    ImageView ludoBoard,red1activecircle,red2activecircle,red3activecircle,red4activecircle;
    YardBlinkOverlayView redHomeBlink;
    View step1,step2,step3,step4,step5,step6;
    ConstraintLayout completeBackground,redpiece1,redpiece2,redpiece3,redpiece4,greenpiece1,greenpiece2,greenpiece3,greenpiece4,bluepiece1,bluepiece2,bluepiece3,bluepiece4,yellowpiece1,yellowpiece2,yellowpiece3,yellowpiece4;

    float onePercentWidth,onePercentHeight;

    TextView playername1,playername2,playername3,playername4;
    TeamBadgeView teamBadge1,teamBadge2,teamBadge3,teamBadge4;
    DicePadMetrics dicePadMetrics;

    EditText editText;

    int gametype = 1;

    int nop;

    double[] dx = {53.32,53.32,53.32,53.32,53.32,60.04,66.7,73.36,80.02,86.68,93.34,93.34,93.34,86.68,80.02,73.36,66.7 ,60.04,53.32,53.32,53.32,53.32,53.32,53.32,46.66,40   ,40   ,40   ,40   ,40   ,40
                  ,33.34,26.68,20.02,13.36,6.7  ,0.04 ,0.04 ,0.04,6.7  ,13.36,20.02,26.68,33.34, 40  , 40  , 40  , 40  , 40  , 40  ,46.66,53.32,46.66,46.66,46.66,46.66,46.66,46.66,86.68,80.02,73.36,66.7 ,60.04,53.38,46.66,46.66,46.66,46.66,46.66,46.66,6.66 ,13.32,19.98,26.64,33.3 ,39.96};
    double[] dy = { 6.66,13.32,19.98,26.64,33.3 , 40  , 40 , 40  ,  40 ,  40 ,  40 ,46.66,53.32,53.32,53.32,53.32,53.32,53.32,60.04,66.7 ,73.36,80.02,86.68,93.34,93.34,93.34,86.68,80.02,73.36,66.7 ,60.04
                  ,53.32,53.32,53.32,53.32,53.32,53.32,46.66, 40 , 40  , 40  , 40  , 40  , 40  ,33.34,26.68,20.02,13.36,6.7  ,0.04 ,0.04 ,0.04 ,6.66 ,13.32,19.98,26.64,33.3 ,39.96,46.66,46.66,46.66,46.66,46.66,46.66,86.68,80.02,73.36,66.7 ,60.04,53.38,46.66,46.66,46.66,46.66,46.66,46.66};

    float[] x = new float[dy.length];
    float[] y = new float[dy.length];

    float pushXForPieces;
    float pushYForPieces;

    ImageView mainDiceImageView,hintArrow;

    int reddicevalue,greendicevalue,bluedicevalue,yellowdicevalue;

    float pos1[][],pos2[][],pos3[][],pos4[][];

    float pieceWidth,pieceHeight;
    float tokenContainerHeightPx, tokenCircleCenterYPx;

    Drawable redCircle,greenCircle,blueCircle,yellowCircle;

    List<Player> players;

    static String currentPlayerColor = "";
    static  int currentPlayerPosition = 3;

    static int currentPlayerDice = 6;

    int currentPlayerIndex = 0;

    String currentPlayerName;

    int currentPlayerSelectedIndex = 0;

    List<Piece> rp,gp,bp,yp;

    int[] wBlocks52,wBlocks58,wBlocks64,wBlocks70;

    static boolean isDiceMovableExtraChance = false;
    Dice d;

    MediaPlayer gameStartSound,diceRollSound,stepSound,safeSound,deathSound,pantaSound,congratulationSound;
    int sizeOfBox;

    float blockSize;

    Piece autoMove;

    HashSet<Integer> safeSpots;

    boolean normalPiece = true;

    private AnimatorSet[] animatorSets;

    ImageView crownIndex1,crownIndex2,crownIndex3,crownIndex4;

    int currentWinnerPosition = 1;

    // ingame menu button and items
    ConstraintLayout ingamemenuitemslayout;
    ImageView ingamemenubtn,menuremoveplayersbtn,menuexitbtn;

    // ingameexitgamelayout
    ConstraintLayout quitgamelayout;
    ImageView ingameyesbtn,ingamenobtn,ingamesoundbtn,ingamemusicbtn;

    // ingame rmp layout
    ConstraintLayout ingamermplayout,rmp1bg,rmp2bg,rmp3bg,rmp4bg;
    ImageView rmpp1piece,rmpp2piece,rmpp3piece,rmpp4piece,rmpp1removeicon,rmpp2removeicon,rmpp3removeicon,rmpp4removeicon,rmpbackbtn,rmpmenubtn;
    TextView rmpp1name, rmpp2name,rmpp3name,rmpp4name;

    // ingmae rmp sublayout confirmrmplayout
    ConstraintLayout confirmrmplayout;
    ImageView selectedrmppiece,confirmrmpyesbtn,confirmrmpnobtn;

    int selectedconfirmrmpplayerindex = -1;

    int rmpindexforp1=1,rmpindexforp2=2,rmpindexforp3=3,rmpindexforp4=4;

    // players exit boxes
    ImageView p1exitbox,p2exitbox,p3exitbox,p4exitbox;
    String player1color,player2color,player3color,player4color;
    String player1name,player2name,player3name,player4name;

    int currentWinnerPlayerIndex = -1;

    // Congratulations screen
    ConstraintLayout congratulationslayout;
    ImageView congratsmenubtn,congratssoundbtn,congratssharebtn,congratsreplaybtn;

    ConstraintLayout winnerlistp1layout,winnerlistp2layout,winnerlistp3layout,winnerlistp4layout;
    ImageView wlistcrown1,wlistcrown2,wlistcrown3,wlistcrown4,wlistpiece1,wlistpiece2,wlistpiece3,wlistpiece4,wlistwinorlose1,wlistwinorlose2,wlistwinorlose3,wlistwinorlose4;
    TextView wlistname1,wlistname2,wlistname3,wlistname4;

    boolean isbluegreenreadytowin=false,isredyellowreadytowin=false;

    Handler globalHandler;

    SharedPreferences sharedPreferences;

    boolean isSoundOn=true,isMusicOn=false;

    int botwins=0,botloses=0;

    ImageView gameStartImageView;

    class Piece
    {
        // managed by constructor
        String colour;
        ConstraintLayout piece;
        ImageView readyToPick;
        int startPosition;

        int numberOfSteps = 0;

        int endPosition;
        float defX;
        float defY;

        int diceValue;

        // managed at runtime
        boolean isAlive = false;
        boolean isClickable = true;
        boolean isBotPiece;
        boolean isReadyToEnterWinnerZone = false;
        int currBlock = -1;

        boolean hasCompletedItsPurpose = false;

        int currWinnerBlock = 0;

        int[] winnerBlocks;

        ImageView pieceIcon,pieceStandIcon;
        boolean isThisPlayerWon = false;


        private final ObjectAnimator rotateAnimator;
        private final float readyRingYardScale;
        private final float readyRingTrackScale;

        Piece(String color,ConstraintLayout piece,ImageView readyToPick,ImageView pieceIcon,ImageView pieceStandIcon,int startPosition,float defX,float defY,boolean isBotPiece)
        {
            this.colour = color;
            this.piece = piece;
            this.readyToPick = readyToPick;
            this.pieceIcon = pieceIcon;
            this.pieceStandIcon = pieceStandIcon;
            this.startPosition = startPosition;
            this.defX = defX;
            this.defY = defY;
            this.isBotPiece = isBotPiece;
            this.piece.setTranslationX(defX);
            this.piece.setTranslationY(defY);
            ViewCompat.setElevation(this.piece, 1f);
            this.readyToPick.setVisibility(View.INVISIBLE);
            this.piece.setVisibility(View.VISIBLE);
            this.endPosition = startPosition!=0?startPosition-2:50;
            if (!isBotPiece || gametype == 2) {
                this.piece.setOnClickListener(view -> {
                    if (isActiveTurnBot(isBotPiece)) {
                        return;
                    }
                    String controlColor = getActivePieceControlColor(currentPlayerColor);
                    if (isAlive && isClickable && controlColor.equals(colour) && currentPlayerDice >= 1 && currentPlayerDice <= 6) {
                        diceValue = currentPlayerDice;
                        currentPlayerDice = -1;
                        for (Piece p : getPiecesByColor(colour)) {
                            p.inactiveState();
                        }
                        checkAdjustments(currBlock);
                        move(diceValue);
                    } else if (!isAlive && isClickable && controlColor.equals(colour) && currentPlayerDice == 6) {
                        currentPlayerDice = -1;
                        for (Piece p : getPiecesByColor(colour)) {
                            p.inactiveState();
                        }
                        makeAlive(true);
                    }
                });
            }
            this.piece.setClickable(false);
            this.isClickable = false;
            this.pieceIcon.setVisibility(View.VISIBLE);
            this.pieceIcon.setAlpha(1.0f);
            this.readyToPick.setImageResource(R.drawable.outercircle);
            if(!normalPiece) {
                pieceIcon.setScaleX(0.8f);pieceIcon.setScaleY(0.8f);
                pieceIcon.setImageDrawable(getStylishIconDrawableByColor(this.colour));
                pieceStandIcon.setVisibility(GONE);
                ConstraintLayout.LayoutParams params = (ConstraintLayout.LayoutParams) readyToPick.getLayoutParams();
                params.topMargin = 0;
                params.topToBottom = ConstraintLayout.LayoutParams.UNSET;
                params.topToTop = pieceIcon.getId();
                params.bottomToBottom = pieceIcon.getId();
                params.startToStart = pieceIcon.getId();
                params.endToEnd = pieceIcon.getId();
                this.readyToPick.setLayoutParams(params);
                readyRingYardScale = 1.18f;
                readyRingTrackScale = 1.08f;
                readyToPick.setScaleX(readyRingYardScale);
                readyToPick.setScaleY(readyRingYardScale);
            } else {
                pieceStandIcon.setImageResource(R.drawable.innercircle);
                pieceStandIcon.setVisibility(View.VISIBLE);
                pieceStandIcon.setAlpha(1.0f);
                readyRingYardScale = 1.0f;
                readyRingTrackScale = 1.0f;
                readyToPick.setScaleX(readyRingYardScale);
                readyToPick.setScaleY(readyRingYardScale);
            }

            rotateAnimator = ObjectAnimator.ofFloat(readyToPick, "rotation", 0f, 360f);
            rotateAnimator.setDuration(1400);
            rotateAnimator.setRepeatCount(ObjectAnimator.INFINITE);
            rotateAnimator.setRepeatMode(ObjectAnimator.RESTART);
            rotateAnimator.setInterpolator(new LinearInterpolator());
        }

        void onClickForBot() {
            String controlColor = getActivePieceControlColor(currentPlayerColor);
            if (isAlive && isClickable && controlColor.equals(colour)) {
                diceValue = currentPlayerDice;
                currentPlayerDice = -1;
                for (Piece p : getPiecesByColor(colour)) {
                    p.inactiveState();
                }
                checkAdjustments(currBlock);
                move(diceValue);
            } else if (!isAlive && controlColor.equals(colour) && currentPlayerDice == 6) {
                currentPlayerDice = -1;
                for (Piece p : getPiecesByColor(colour)) {
                    p.inactiveState();
                }
                makeAlive(true);
            }
        }

        void makeAlive() {
            makeAlive(true);
        }

        void makeAlive(boolean grantExtraTurn)
        {
            isAlive = true;
            currBlock = startPosition;
            if (d != null && d.lockedWinnerColor != null && isFavoredColor(this.colour, d.lockedWinnerColor, gametype)) {
                d.favoredNeedsReopenAfterCut = false;
            }

            final float startX = piece.getTranslationX();
            final float startY = piece.getTranslationY();
            final float targetX = x[startPosition] + pushXForPieces;
            final float targetY = y[startPosition] - pushYForPieces;

            piece.animate().cancel();
            piece.setScaleX(1.0f);
            piece.setScaleY(1.0f);
            ViewCompat.setElevation(piece, 140f);
            piece.bringToFront();
            if (normalPiece && pieceStandIcon != null) {
                pieceStandIcon.setVisibility(View.VISIBLE);
                pieceStandIcon.setAlpha(1.0f);
            }

            if (grantExtraTurn && stepSound != null && isSoundOn) {
                try {
                    if (stepSound.isPlaying()) {
                        stepSound.pause();
                    }
                    stepSound.seekTo(120);
                    stepSound.start();
                } catch (Throwable ignored) {
                }
            }

            // Exact reference video unlock: direct 175ms straight-line zip from yard to start square (no arc loop, no balloon scale, no glow blob)
            ValueAnimator unlockAnimator = ValueAnimator.ofFloat(0f, 1f);
            unlockAnimator.setDuration(175);
            unlockAnimator.setInterpolator(new android.view.animation.DecelerateInterpolator(1.15f));
            unlockAnimator.addUpdateListener(animation -> {
                float t = (float) animation.getAnimatedValue();
                float microLift = (float) Math.sin(Math.PI * t);
                piece.setTranslationX(startX + (targetX - startX) * t);
                piece.setTranslationY(startY + (targetY - startY) * t);
                float scale = 1.0f + (0.05f * microLift);
                piece.setScaleX(scale);
                piece.setScaleY(scale);
            });
            unlockAnimator.addListener(new AnimatorListenerAdapter() {
                private boolean finished = false;

                private void finishUnlockPlacement() {
                    if (finished) {
                        return;
                    }
                    finished = true;
                    piece.setTranslationX(targetX);
                    piece.setTranslationY(targetY);
                    piece.setScaleX(1.0f);
                    piece.setScaleY(1.0f);
                    if (normalPiece && pieceStandIcon != null) {
                        pieceStandIcon.setVisibility(View.VISIBLE);
                        pieceStandIcon.setAlpha(1.0f);
                    }
                    restoreNormalElevation();
                    checkAdjustments(currBlock);
                }

                @Override
                public void onAnimationCancel(Animator animation) {
                    finishUnlockPlacement();
                }

                @Override
                public void onAnimationEnd(Animator animation) {
                    finishUnlockPlacement();
                    if (grantExtraTurn) {
                        isDiceMovableExtraChance = true;
                        if (d != null) {
                            d.isRolling = false;
                            d.isDiceClickable = !isActiveTurnBot(isBotPiece);
                        }
                        if (!isActiveTurnBot(isBotPiece)) {
                            hintArrow.setVisibility(View.VISIBLE);
                        }
                    }
                }
            });
            unlockAnimator.start();

            if (grantExtraTurn) {
                globalHandler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        if (isActiveTurnBot(isBotPiece)) {
                            d.roll();
                        }
                    }
                }, 380);
            }
        }

        void die()
        {
            die(true);
        }

        void die(boolean playSound)
        {
            final int startRetreatBlock = currBlock;
            isAlive = false;
            isClickable = false;
            isReadyToEnterWinnerZone = false;
            currBlock = -1;
            currWinnerBlock = 0;
            numberOfSteps = 0;
            if (startRetreatBlock >= 0) {
                checkAdjustments(startRetreatBlock);
            }
            if (d != null && d.lockedWinnerColor != null && !d.lockedWinnerColor.isEmpty()) {
                if (isFavoredColor(this.colour, d.lockedWinnerColor, gametype)) {
                    d.favoredTimesCut++;
                    d.favoredNeedsReopenAfterCut = true;
                    d.turnsSinceFavoredCut = 0;
                    d.opponentTurnsSinceCutFavored = 0;
                } else {
                    d.opponentTimesCut++;
                }
            }
            if(isSoundOn && playSound) {
                final MediaPlayer mp = MediaPlayer.create(MainActivity.this, R.raw.death);
                if (mp != null) {
                    deathSound = mp;
                    mp.start();
                    mp.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                        @Override
                        public void onCompletion(MediaPlayer mediaPlayer) {
                            try { mediaPlayer.release(); } catch (Throwable ignored) {}
                        }
                    });
                }
            }
            final int[] retreatBlock = { startRetreatBlock };
            Runnable r = new Runnable() {
                @Override
                public void run() {
                    if (isAlive) {
                        globalHandler.removeCallbacks(this);
                        return;
                    }
                    if(retreatBlock[0] >= 0 && retreatBlock[0] != startPosition)
                    {
                        if(retreatBlock[0]==0) retreatBlock[0]=51; else --retreatBlock[0];
                        piece.setTranslationX(x[retreatBlock[0]]+pushXForPieces);
                        piece.setTranslationY(y[retreatBlock[0]]-pushYForPieces);
                        globalHandler.postDelayed(this,20);
                    } else {
                        if(piece.getScaleX()<1.0f) {
                            piece.setScaleX(1.0f);
                            piece.setScaleY(1.0f);
                        }
                        piece.animate().translationX(defX).translationY(defY).setDuration(400).start();
                        globalHandler.removeCallbacks(this);
                    }
                }
            };
            globalHandler.post(r);
        }

        void restoreNormalElevation()
        {
            if (!isAlive || currBlock < 0) {
                ViewCompat.setElevation(piece, 1f);
            } else if (currBlock >= 24 && currBlock <= 51) {
                ViewCompat.setElevation(piece, 51 - currBlock);
            } else if (currBlock >= 64 && currBlock <= 69) {
                ViewCompat.setElevation(piece, 70 - currBlock);
            } else {
                ViewCompat.setElevation(piece, currBlock);
            }
        }

        void activeState()
        {
            isClickable = true;
            piece.setClickable(true);
            ViewCompat.setElevation(piece, 120f);
            piece.bringToFront();
            float ringScale = isAlive ? readyRingTrackScale : readyRingYardScale;
            readyToPick.setVisibility(View.VISIBLE);
            readyToPick.setAlpha(1.0f);
            readyToPick.setScaleX(ringScale);
            readyToPick.setScaleY(ringScale);
            if (rotateAnimator.isRunning()) {
                rotateAnimator.cancel();
            }
            rotateAnimator.start();
            if(piece.getScaleX()<1.0f) {
                piece.setScaleX(0.95f);
                piece.setScaleY(0.95f);
            } else {
                piece.setScaleX(1.0f);
                piece.setScaleY(1.0f);
            }
        }

        void inactiveState()
        {
            isClickable = false;
            piece.setClickable(false);
            rotateAnimator.cancel();
            readyToPick.setVisibility(View.INVISIBLE);
            float ringScale = isAlive ? readyRingTrackScale : readyRingYardScale;
            readyToPick.setScaleX(ringScale);
            readyToPick.setScaleY(ringScale);
            restoreNormalElevation();
            if(currBlock!=-1) {
                checkAdjustments(currBlock);
            }
        }

        void move(int n) {
            isClickable = false;
            if(stepSound!=null && isSoundOn) {
                try {
                    if (!stepSound.isPlaying()) {
                        stepSound.seekTo(120);
                        stepSound.start();
                    } else if (stepSound.isPlaying()) {
                        stepSound.pause();
                        stepSound.seekTo(120);
                        stepSound.start();
                    }
                } catch (Throwable ignored) {
                }
            }

            if (currBlock == -1) {
                currBlock = startPosition;
            }

            int departureBlock = currBlock;

            if(currBlock>=51)
                currBlock = 0;
            else
                currBlock++;

            if(isReadyToEnterWinnerZone)
            {
                currBlock = winnerBlocks[currWinnerBlock];
                currWinnerBlock++;
            }

            if (n == diceValue) {
                checkDepartureExposureCapture(departureBlock, this.colour);
            }
            if (departureBlock >= 0) {
                checkAdjustments(departureBlock);
            }

            if(currBlock==endPosition) { winnerBlocks = getWinnerBlocks(endPosition); isReadyToEnterWinnerZone = true; }

            final float hopStartX = piece.getTranslationX();
            final float hopStartY = piece.getTranslationY();
            final float hopTargetX = x[currBlock] + pushXForPieces;
            final float hopTargetY = y[currBlock] - pushYForPieces;
            final float hopArcPx = blockSize * 0.28f;

            piece.animate().cancel();
            ViewCompat.setElevation(piece, 130f);
            piece.bringToFront();

            // Exact reference video snappy 124ms parabolic hop with dramatic 1.38x mid-air scale pop
            ValueAnimator stepHopAnimator = ValueAnimator.ofFloat(0f, 1f);
            stepHopAnimator.setDuration(124);
            stepHopAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
            stepHopAnimator.addUpdateListener(animation -> {
                float t = (float) animation.getAnimatedValue();
                float lift = (float) Math.sin(Math.PI * t);
                piece.setTranslationX(hopStartX + (hopTargetX - hopStartX) * t);
                piece.setTranslationY(hopStartY + (hopTargetY - hopStartY) * t - (hopArcPx * lift));
                float scale = 1.0f + (0.38f * lift);
                piece.setScaleX(scale);
                piece.setScaleY(scale);
            });
            stepHopAnimator.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    piece.setTranslationX(hopTargetX);
                    piece.setTranslationY(hopTargetY);
                    piece.setScaleX(1.0f);
                    piece.setScaleY(1.0f);
                }
            });
            stepHopAnimator.start();

            globalHandler.postDelayed(() -> {
                if (departureBlock >= 0 && departureBlock < x.length) {
                    showStep(n, this.colour, x[departureBlock], y[departureBlock]);
                }
                if(n>1) {
                    numberOfSteps++;
                    move(n - 1);
                } else {
                    isThisPlayerWon = false;
                    if(currBlock>=24 && currBlock<=51) {
                        ViewCompat.setElevation(piece, 51-currBlock);
                    } else if(currBlock>=64 && currBlock<=69) {
                        ViewCompat.setElevation(piece, 70-currBlock);
                    } else {
                        ViewCompat.setElevation(piece, currBlock);
                    }
                    if (stepSound != null) {
                        try {
                            if (stepSound.isPlaying()) {
                                stepSound.pause();
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                    numberOfSteps++;

                    boolean isDeadChanceAvailable = false;

                    if(safeSpots.contains(currBlock) && isSoundOn)
                    {
                        try {
                            final MediaPlayer sp = MediaPlayer.create(MainActivity.this, R.raw.safe);
                            if (sp != null) {
                                safeSound = sp;
                                sp.start();
                                sp.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                                    @Override
                                    public void onCompletion(MediaPlayer mediaPlayer) {
                                        try { mediaPlayer.release(); } catch (Throwable ignored) {}
                                    }
                                });
                            }
                        } catch (Throwable ignored) {
                        }
                    } else if(currWinnerBlock>0) {
                        int temp = 0;
                        if(currWinnerBlock>5)
                        {
                            hasCompletedItsPurpose = true;
                            if(isSoundOn) {
                                try {
                                    final MediaPlayer pp = MediaPlayer.create(MainActivity.this, R.raw.panta);
                                    if (pp != null) {
                                        pantaSound = pp;
                                        pp.start();
                                        pp.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                                            @Override
                                            public void onCompletion(MediaPlayer mediaPlayer) {
                                                try { mediaPlayer.release(); } catch (Throwable ignored) {}
                                            }
                                        });
                                    }
                                } catch (Throwable ignored) {
                                }
                            }

                            List<Piece> pieces = getPiecesByColor(this.colour);
                            for(Piece p: pieces) { if(p.hasCompletedItsPurpose) { temp++; } }

                            int pantaValue = 4;
                            if(gametype==3) { pantaValue = 1; }

                            if(temp>=pantaValue) { //4
                                if (gametype == 2) {
                                    String teammateColor = getTeammateColor(this.colour);
                                    boolean teamComplete = isColorAllPiecesCompleted(teammateColor);
                                    if (this.colour.equals("red") || this.colour.equals("yellow")) {
                                        if (isredyellowreadytowin || teamComplete) {
                                            isThisPlayerWon = true;
                                            isDeadChanceAvailable = isDiceMovableExtraChance = false;
                                            redHomeBlink.clearAnimation();
                                            redHomeBlink.setVisibility(GONE);
                                            mainDiceImageView.setVisibility(GONE);
                                            hintArrow.setVisibility(GONE);
                                            globalHandler.postDelayed(new Runnable() {
                                                @Override
                                                public void run() {
                                                    checkPantaAdjustments(colour, currBlock);
                                                }
                                            }, 50);
                                            setRedYellowTeamAsWinners();
                                            return;
                                        } else {
                                            isredyellowreadytowin = true;
                                        }
                                    } else {
                                        if (isbluegreenreadytowin || teamComplete) {
                                            isThisPlayerWon = true;
                                            isDeadChanceAvailable = isDiceMovableExtraChance = false;
                                            redHomeBlink.clearAnimation();
                                            redHomeBlink.setVisibility(GONE);
                                            mainDiceImageView.setVisibility(GONE);
                                            hintArrow.setVisibility(GONE);
                                            globalHandler.postDelayed(new Runnable() {
                                                @Override
                                                public void run() {
                                                    checkPantaAdjustments(colour, currBlock);
                                                }
                                            }, 50);
                                            stopEverything();
                                            setBlueGreenTeamAsWinners();
                                            showGameOverScreen();
                                            mainDiceImageView.setVisibility(GONE);
                                            hintArrow.setVisibility(GONE);
                                            return;
                                        } else {
                                            isbluegreenreadytowin = true;
                                        }
                                    }
                                    // Real Ludo King Team Up rule: when one teammate completes all 4 tokens,
                                    // keep them in the turn order with their dice visible (showing partner's token icon)
                                    // so they continue rolling to move their partner's remaining tokens.
                                    isThisPlayerWon = false;
                                    updateDicePadIconForPosition(currentPlayerPosition, teammateColor);
                                    globalHandler.postDelayed(new Runnable() {
                                        @Override
                                        public void run() {
                                            checkPantaAdjustments(colour, currBlock);
                                        }
                                    }, 50);
                                    isDiceMovableExtraChance = true;
                                    d.isDiceClickable = true;
                                    if (!isActiveTurnBot(isBotPiece)) {
                                        hintArrow.setVisibility(View.VISIBLE);
                                    } else {
                                        globalHandler.postDelayed(new Runnable() {
                                            @Override
                                            public void run() {
                                                d.roll();
                                            }
                                        }, 250);
                                    }
                                    return;
                                }

                                isThisPlayerWon = true;
                                isDeadChanceAvailable = isDiceMovableExtraChance = false;
                                if(players.size()==2) {
                                    int x;
                                    if(currentPlayerIndex==0) { x=players.size()-1; } else { x=currentPlayerIndex-1; }
                                    if(gametype!=3) {
                                        globalHandler.postDelayed(new Runnable() {
                                            @Override
                                            public void run() {
                                                checkPantaAdjustments(colour, currBlock);
                                            }
                                        }, 50);
                                    }
                                    redHomeBlink.clearAnimation();
                                    redHomeBlink.setVisibility(GONE);
                                    mainDiceImageView.setVisibility(GONE);
                                    players.remove(x);
                                    setCurrentPlayerAsWinnerAtCurrentPosition(currentPlayerSelectedIndex, colour, currentPlayerName);
                                    String name = players.get(0).name,colour = players.get(0).color;
                                    int loserplayerselectedindex = players.get(0).index;

                                    if(gametype==4) {
                                        SharedPreferences.Editor editor = sharedPreferences.edit();
                                        if(loserplayerselectedindex!=0) {
                                            botwins += 1;
                                            editor.putInt("botwins",botwins);
                                        } else {
                                            botloses += 1;
                                            editor.putInt("botloses",botloses);
                                        }
                                        ((TextView)findViewById(R.id.userwins)).setText((botwins+""));
                                        ((TextView)findViewById(R.id.userloses)).setText((botloses+""));

                                        editor.apply();
                                    }

                                    hideThisPlayerDiceBg(loserplayerselectedindex);
                                    if(nop==2) {
                                        wlistcrown2.setVisibility(View.INVISIBLE);
                                        wlistname2.setText(name);
                                        wlistpiece2.setImageDrawable(getPieceDrawableByColor(colour));
                                        winnerlistp3layout.setVisibility(GONE);
                                        winnerlistp4layout.setVisibility(GONE);
                                    } else if(nop==3) {
                                        //makeThisPlayerLoserBasedOnSelectedIndexNOP3(colour,loserplayerselectedindex);
                                        wlistcrown3.setVisibility(View.INVISIBLE);
                                        wlistname3.setText(getLoserNameBasedOnSelectedIndex(loserplayerselectedindex));
                                        wlistpiece3.setImageDrawable(getPieceDrawableByColor(colour));
                                        winnerlistp4layout.setVisibility(GONE);
                                    } else {
                                        wlistcrown4.setVisibility(View.INVISIBLE);
                                        wlistname4.setText(getLoserNameBasedOnSelectedIndex(loserplayerselectedindex));
                                        wlistpiece4.setImageDrawable(getPieceDrawableByColor(colour));
                                    }
                                    showGameOverScreen();
                                    return;
                                } else {
                                    int x;
                                    if (currentPlayerIndex == 0) {
                                        x = players.size() - 1;
                                    } else {
                                        x = currentPlayerIndex - 1;
                                    }
                                    currentWinnerPlayerIndex = currentPlayerIndex;
                                    //checkAdjustments(currBlock);
                                    setCurrentPlayerAsWinnerAtCurrentPosition(currentPlayerSelectedIndex, colour, currentPlayerName);

                                    currentPlayerIndex = x;
                                    menuremoveplayersbtn.setVisibility(GONE);
                                    players.remove(currentPlayerIndex);
                                    if (currentPlayerIndex == players.size()) {
                                        currentPlayerIndex=0;
                                    }
                                    //Toast.makeText(MainActivity.this, currentPlayerIndex + "", Toast.LENGTH_SHORT).show();
                                    switchPlayers();
                                    if(gametype!=3) {
                                        globalHandler.postDelayed(new Runnable() {
                                            @Override
                                            public void run() {
                                                checkPantaAdjustments(colour,currBlock);
                                            }
                                        }, 50);
                                    }
                                    d.isDiceClickable = true;
                                    return;
                                }
                            }
                        }
                    } else {
                        isDeadChanceAvailable = checkDeath(this,currBlock);
                    }

                    globalHandler.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            if(!isThisPlayerWon) { checkAdjustments(currBlock); }
                        }
                    },10);

                    if((diceValue == 6 || currWinnerBlock>5 || isDeadChanceAvailable) && !isThisPlayerWon) {
                        isDiceMovableExtraChance = true;
                        if (d != null) {
                            d.isRolling = false;
                            d.isDiceClickable = !isActiveTurnBot(isBotPiece);
                        }
                        if(!isActiveTurnBot(isBotPiece)) { hintArrow.setVisibility(View.VISIBLE); } else {
                            globalHandler.postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    d.roll();
                                }
                            },250);
                        }
                    } else {
                        switchPlayers();
                    }
                }
            }, 128);
        }



        public boolean check(int diceValue) {
            if (canPieceLegallyAdvance(this, diceValue)) {
                activeState();
                return true;
            }
            inactiveState();
            return false;
        }
    }

    private String getPlayerNameByColor(String color, String fallback) {
        if (color != null && players != null) {
            for (Player pl : players) {
                if (color.equalsIgnoreCase(pl.getColor()) && pl.name != null && !pl.name.trim().isEmpty()) {
                    return pl.name;
                }
            }
        }
        return fallback != null ? fallback : "";
    }

    private void setBlueGreenTeamAsWinners() {
        findViewById(R.id.constraintLayout8).setVisibility(GONE);
        findViewById(R.id.imageView114).setVisibility(GONE);
        findViewById(R.id.teamslayout).setVisibility(View.VISIBLE);

        ((ImageView)findViewById(R.id.imageView132)).setImageDrawable(ResourcesCompat.getDrawable(getResources(),R.drawable.team1header,null));

        ((ImageView)findViewById(R.id.imageView137)).setImageDrawable(ResourcesCompat.getDrawable(getResources(),R.drawable.team2header,null));

        ((ImageView)findViewById(R.id.imageView133)).setImageDrawable(getPieceDrawableByColor("blue"));
        ((ImageView)findViewById(R.id.imageView135)).setImageDrawable(getPieceDrawableByColor("green"));
        ((ImageView)findViewById(R.id.imageView138)).setImageDrawable(getPieceDrawableByColor("red"));
        ((ImageView)findViewById(R.id.imageView140)).setImageDrawable(getPieceDrawableByColor("yellow"));

        ((TextView)findViewById(R.id.team1name1)).setText(getPlayerNameByColor("blue", player3name));
        ((TextView)findViewById(R.id.team1name2)).setText(getPlayerNameByColor("green", player2name));
        ((TextView)findViewById(R.id.team2name1)).setText(getPlayerNameByColor("red", player1name));
        ((TextView)findViewById(R.id.team2name2)).setText(getPlayerNameByColor("yellow", player4name));
    }

    private void setRedYellowTeamAsWinners() {
        stopEverything();
        findViewById(R.id.constraintLayout8).setVisibility(GONE);
        findViewById(R.id.imageView114).setVisibility(GONE);
        findViewById(R.id.teamslayout).setVisibility(View.VISIBLE);
        showGameOverScreen();
        mainDiceImageView.setVisibility(GONE);
        hintArrow.setVisibility(GONE);

        ((ImageView)findViewById(R.id.imageView132)).setImageDrawable(ResourcesCompat.getDrawable(getResources(),R.drawable.team2header,null));

        ((ImageView)findViewById(R.id.imageView137)).setImageDrawable(ResourcesCompat.getDrawable(getResources(),R.drawable.team1header,null));

        ((ImageView)findViewById(R.id.imageView133)).setImageDrawable(getPieceDrawableByColor("red"));
        ((ImageView)findViewById(R.id.imageView135)).setImageDrawable(getPieceDrawableByColor("yellow"));
        ((ImageView)findViewById(R.id.imageView138)).setImageDrawable(getPieceDrawableByColor("blue"));
        ((ImageView)findViewById(R.id.imageView140)).setImageDrawable(getPieceDrawableByColor("green"));

        ((TextView)findViewById(R.id.team1name1)).setText(getPlayerNameByColor("red", player1name));
        ((TextView)findViewById(R.id.team1name2)).setText(getPlayerNameByColor("yellow", player4name));
        ((TextView)findViewById(R.id.team2name1)).setText(getPlayerNameByColor("blue", player3name));
        ((TextView)findViewById(R.id.team2name2)).setText(getPlayerNameByColor("green", player2name));
    }

    private String getLoserNameBasedOnSelectedIndex(int loserplayerselectedindex) {
        switch (loserplayerselectedindex+1) {
            case 1: return player3name;
            case 2: return player1name;
            case 3: return player2name;
            case 4: return player4name;
        }
        return player3name;
    }

    private void showGameOverScreen() {
        congratulationslayout.setVisibility(View.VISIBLE);

        if(isSoundOn) {
            congratulationSound = MediaPlayer.create(this, R.raw.congratulations);
            if (congratulationSound != null) {
                congratulationSound.setLooping(true);
                congratulationSound.start();
            }
        }

        ImageView imageView = findViewById(R.id.fireworksview);
        Glide.with(this)
                .asGif()
                .load(R.drawable.fireworksimg)
                .into(new DrawableImageViewTarget(imageView) {
                    @Override
                    public void onResourceReady(@NonNull Drawable resource, @Nullable Transition<? super Drawable> transition) {
                        if (resource instanceof GifDrawable) {
                            GifDrawable gifDrawable = (GifDrawable) resource;
                            gifDrawable.setLoopCount(GifDrawable.LOOP_FOREVER);
                            gifDrawable.start();
                        }
                    }
                }.getView());
    }

    private void makeThisPlayerLoserBasedOnSelectedIndexNOP3(String colour, int loserplayerselectedindex) {
        switch ((loserplayerselectedindex+1)) {
            case 1:
                if(nop==3) {
                    wlistcrown3.setVisibility(View.INVISIBLE);
                    wlistpiece3.setImageDrawable(getPieceDrawableByColor(colour));
                    wlistname3.setText(player3name);
                    wlistwinorlose1.setImageDrawable(ResourcesCompat.getDrawable(getResources(), R.drawable.loser1, null));
                }
                hideThisPlayerDiceBg(1);
                break;
            case 2:
                if(nop==3) {
                    wlistcrown3.setVisibility(View.INVISIBLE);
                    wlistpiece3.setImageDrawable(getPieceDrawableByColor(colour));
                    wlistname3.setText(player1name);
                    wlistwinorlose1.setImageDrawable(ResourcesCompat.getDrawable(getResources(), R.drawable.loser1, null));
                }
                hideThisPlayerDiceBg(2);
                break;
            case 3:
                if(nop==3) {
                    wlistcrown3.setVisibility(View.INVISIBLE);
                    wlistpiece3.setImageDrawable(getPieceDrawableByColor(colour));
                    wlistname3.setText(player2name);
                    wlistwinorlose1.setImageDrawable(ResourcesCompat.getDrawable(getResources(), R.drawable.loser1, null));
                }
                hideThisPlayerDiceBg(3);
                break;
            case 4:
                if(nop==3) {
                    wlistcrown3.setVisibility(View.INVISIBLE);
                    wlistpiece3.setImageDrawable(getPieceDrawableByColor(colour));
                    wlistname3.setText(player4name);
                    wlistwinorlose1.setImageDrawable(ResourcesCompat.getDrawable(getResources(), R.drawable.loser1, null));
                }
                hideThisPlayerDiceBg(4);
                break;
        }
    }

    private void setCurrentPlayerAsWinnerAtCurrentPosition(int currentPlayerSelectedIndex,String colour,String playername) {
        switch ((currentPlayerSelectedIndex+1)) {
            case 1:
                crownIndex1.setVisibility(View.VISIBLE);
                findViewById(R.id.winnerindexnumber1).setVisibility(View.VISIBLE);
                ((ImageView)findViewById(R.id.winnerindexnumber1)).setImageDrawable(getWinnerNumberDrawableByNumber(currentWinnerPosition));
                if(nop!=2) {
                    addCurrentPlayerToCongratsList(colour, player3name, currentWinnerPosition);
                }
                else {
                    addCurrentPlayerToCongratsList(colour, playername, currentWinnerPosition);
                }

                hideThisPlayerDiceBg(1);
                break;
            case 2:
                crownIndex2.setVisibility(View.VISIBLE);
                findViewById(R.id.winnerindexnumber2).setVisibility(View.VISIBLE);
                ((ImageView)findViewById(R.id.winnerindexnumber2)).setImageDrawable(getWinnerNumberDrawableByNumber(currentWinnerPosition));
                if(nop!=2) {
                    addCurrentPlayerToCongratsList(colour, player1name, currentWinnerPosition);
                }
                else {
                    addCurrentPlayerToCongratsList(colour, playername, currentWinnerPosition);
                }
                hideThisPlayerDiceBg(2);
                break;
            case 3:
                crownIndex3.setVisibility(View.VISIBLE);
                findViewById(R.id.winnerindexnumber3).setVisibility(View.VISIBLE);
                ((ImageView)findViewById(R.id.winnerindexnumber3)).setImageDrawable(getWinnerNumberDrawableByNumber(currentWinnerPosition));
                if(nop!=2) {
                    addCurrentPlayerToCongratsList(colour, player2name, currentWinnerPosition);
                }
                else {
                    addCurrentPlayerToCongratsList(colour, playername, currentWinnerPosition);
                }
                hideThisPlayerDiceBg(3);
                break;
            case 4:
                crownIndex4.setVisibility(View.VISIBLE);
                findViewById(R.id.winnerindexnumber4).setVisibility(View.VISIBLE);
                ((ImageView)findViewById(R.id.winnerindexnumber4)).setImageDrawable(getWinnerNumberDrawableByNumber(currentWinnerPosition));
                addCurrentPlayerToCongratsList(colour,playername,currentWinnerPosition);
                hideThisPlayerDiceBg(4);
                break;
        }
        currentWinnerPosition++;
    }

    private void addCurrentPlayerToCongratsList(String color,String name,int currentWinnerPosition) {
        switch (currentWinnerPosition) {
            case 1:
                wlistcrown1.setVisibility(View.VISIBLE);
                wlistcrown2.setVisibility(View.INVISIBLE);
                wlistpiece1.setImageDrawable(getPieceDrawableByColor(color));
                wlistname1.setText(name);
                wlistwinorlose1.setImageDrawable(ResourcesCompat.getDrawable(getResources(),R.drawable.winner1,null));
                break;
            case 2:
                wlistcrown2.setVisibility(View.VISIBLE);
                wlistcrown3.setVisibility(View.INVISIBLE);
                wlistpiece2.setImageDrawable(getPieceDrawableByColor(color));
                wlistname2.setText(name);
                wlistwinorlose2.setImageDrawable(ResourcesCompat.getDrawable(getResources(),R.drawable.winner1,null));
                break;
            case 3:
                wlistcrown3.setVisibility(View.VISIBLE);
                wlistcrown4.setVisibility(View.INVISIBLE);
                wlistpiece3.setImageDrawable(getPieceDrawableByColor(color));
                wlistname3.setText(name);
                wlistwinorlose3.setImageDrawable(ResourcesCompat.getDrawable(getResources(),R.drawable.winner1,null));
                break;
            case 4:
                wlistcrown4.setVisibility(View.VISIBLE);
                wlistcrown4.setVisibility(View.INVISIBLE);
                wlistpiece1.setImageDrawable(getPieceDrawableByColor(color));
                wlistname1.setText(name);
                wlistwinorlose4.setImageDrawable(ResourcesCompat.getDrawable(getResources(),R.drawable.loser1,null));
                break;
        }
    }

    Drawable getWinnerNumberDrawableByNumber(int x) {
        switch (x) {
            case 1:
                return ResourcesCompat.getDrawable(getResources(),R.drawable.winner1number,null);
            case 2:
                return ResourcesCompat.getDrawable(getResources(),R.drawable.winner2number,null);
            case 3:
                return ResourcesCompat.getDrawable(getResources(),R.drawable.winner3number,null);
            case 4:
                return ResourcesCompat.getDrawable(getResources(),R.drawable.winner4number,null);
        }
        return null;
    }

    Drawable getWinnerCrownDrawableByNumber(int x) {
        switch (x) {
            case 1:
                return ResourcesCompat.getDrawable(getResources(),R.drawable.listwinner1crown,null);
            case 2:
                return ResourcesCompat.getDrawable(getResources(),R.drawable.listwinner2crown,null);
            case 3:
                return ResourcesCompat.getDrawable(getResources(),R.drawable.listwinner3crown,null);
            case 4:
                return null;
        }
        return null;
    }

    private Drawable getStylishIconDrawableByColor(String colour) {
        switch(colour){
            case "red":
                return ResourcesCompat.getDrawable(getResources(),R.drawable.redpiecestylish,null);
            case "blue":
                return ResourcesCompat.getDrawable(getResources(),R.drawable.bluepiecestylish,null);
            case "green":
                return ResourcesCompat.getDrawable(getResources(),R.drawable.greenpiecestylish,null);
            case "yellow":
                return ResourcesCompat.getDrawable(getResources(),R.drawable.yellowpiecestylish,null);
        }
        return null;
    }

    public static final class TokenStackSlot {
        public final float scale;
        public final float offsetXPx;
        public final float offsetYPx;

        public TokenStackSlot(float scale, float offsetXPx, float offsetYPx) {
            this.scale = scale;
            this.offsetXPx = offsetXPx;
            this.offsetYPx = offsetYPx;
        }
    }

    public static TokenStackSlot computeTokenStackLayout(
            int count,
            int index,
            boolean horizontal,
            float blockSizePx,
            float basePivotOffsetYPx
    ) {
        if (count <= 1) {
            return new TokenStackSlot(1.0f, 0f, 0f);
        }
        float scale;
        if (count == 2) {
            scale = 0.78f;
        } else if (count == 3) {
            scale = 0.68f;
        } else if (count == 4) {
            scale = 0.60f;
        } else {
            scale = Math.max(0.46f, 0.60f - 0.04f * (count - 4));
        }

        float centerIndex = (count - 1) * 0.5f;
        float maxSpan = blockSizePx * 0.54f;
        float step = Math.min(blockSizePx * 0.28f, maxSpan / Math.max(1, count - 1));
        float fanOffset = (index - centerIndex) * step;
        float pivotShiftY = basePivotOffsetYPx * (1.0f - scale);

        if (horizontal) {
            return new TokenStackSlot(scale, fanOffset, pivotShiftY);
        } else {
            return new TokenStackSlot(scale, fanOffset * 0.85f, pivotShiftY + fanOffset * 0.35f);
        }
    }

    private float getBasePivotOffsetYPx() {
        if (tokenContainerHeightPx > 0f) {
            return tokenCircleCenterYPx - (tokenContainerHeightPx * 0.5f);
        }
        return (normalPiece ? 5.5f : -6.0f) * displayMetrics.density;
    }

    private void applyStackedTokenLayout(List<Piece> pairs, int targetBox, boolean horizontal) {
        int n = pairs.size();
        if (n == 0 || targetBox < 0 || targetBox >= x.length) {
            return;
        }
        float xt = x[targetBox] + pushXForPieces;
        float yt = y[targetBox] - pushYForPieces;
        if (n == 1) {
            Piece p = pairs.get(0);
            p.piece.setScaleX(1.0f);
            p.piece.setScaleY(1.0f);
            p.piece.setTranslationX(xt);
            p.piece.setTranslationY(yt);
            return;
        }
        float baseElevation = ViewCompat.getElevation(pairs.get(0).piece);
        float pivotOffsetY = getBasePivotOffsetYPx();
        for (int i = 0; i < n; i++) {
            Piece p = pairs.get(i);
            TokenStackSlot slot = computeTokenStackLayout(n, i, horizontal, blockSize, pivotOffsetY);
            ConstraintLayout piece = p.piece;
            ViewCompat.setElevation(piece, baseElevation + (i * 0.25f));
            piece.setScaleX(slot.scale);
            piece.setScaleY(slot.scale);
            piece.setTranslationX(xt + slot.offsetXPx);
            piece.setTranslationY(yt + slot.offsetYPx);
        }
    }

    void checkPantaAdjustments(String color, int targetBox) {
        if (targetBox < 0 || targetBox >= x.length) {
            return;
        }
        boolean horizontal = (targetBox >= 0 && targetBox <= 4) || (targetBox >= 18 && targetBox <= 30) || (targetBox >= 44 && targetBox <= 51) || (targetBox >= 52 && targetBox <= 57) || (targetBox >= 64 && targetBox <= 69);
        boolean isWon = false;
        List<Piece> pairs = getPiecesByColor(color);
        for (Piece p : pairs) {
            if (p.hasCompletedItsPurpose) {
                isWon = true;
            } else {
                isWon = false;
                break;
            }
        }
        if (isWon && !pairs.isEmpty()) {
            applyStackedTokenLayout(pairs, targetBox, horizontal);
        }
    }

    private void checkAdjustments(int targetBox) {
        if (targetBox < 0 || targetBox >= x.length) {
            return;
        }
        int xi = currentPlayerIndex;
        if (currentWinnerPlayerIndex != -1) {
            xi = currentWinnerPlayerIndex;
            currentWinnerPlayerIndex = -1;
        }
        List<Piece> pairs = new ArrayList<>();
        boolean horizontal = (targetBox >= 0 && targetBox <= 4) || (targetBox >= 18 && targetBox <= 30) || (targetBox >= 44 && targetBox <= 51) || (targetBox >= 52 && targetBox <= 57) || (targetBox >= 64 && targetBox <= 69);
        for (int i = 0; i < players.size(); i++) {
            if (xi > players.size() - 1) {
                continue;
            }
            String colour = players.get(xi).getColor();
            List<Piece> pieces = getPiecesByColor(colour);
            if (horizontal) {
                for (int j = 3; j >= 0; j--) {
                    Piece p = pieces.get(j);
                    if (p.currBlock == targetBox && p.isAlive) {
                        pairs.add(p);
                    }
                }
            } else {
                for (Piece p : pieces) {
                    if (p.currBlock == targetBox && p.isAlive) {
                        pairs.add(p);
                    }
                }
            }

            if (xi >= players.size() - 1) {
                xi = 0;
            } else {
                xi++;
            }
        }
        applyStackedTokenLayout(pairs, targetBox, horizontal);
    }

    public static boolean shouldCaptureToken(
            int gameType,
            String killerColor,
            String targetColor,
            int targetBlock,
            boolean targetAlive,
            boolean targetCompleted,
            int killerBlock,
            Set<Integer> safeBlocks
    ) {
        if (killerColor == null || targetColor == null) {
            return false;
        }
        if (!targetAlive || targetCompleted) {
            return false;
        }
        if (killerBlock < 0 || killerBlock > 51 || targetBlock != killerBlock) {
            return false;
        }
        if (safeBlocks != null && safeBlocks.contains(killerBlock)) {
            return false;
        }
        if (killerColor.equalsIgnoreCase(targetColor)) {
            return false;
        }
        if (gameType == 2 && isSameTeamColor(killerColor, targetColor)) {
            return false;
        }
        return true;
    }

    public static String getTeammateColor(String color) {
        if (color == null) {
            return "";
        }
        switch (color.toLowerCase()) {
            case "blue":
                return "green";
            case "green":
                return "blue";
            case "red":
                return "yellow";
            case "yellow":
                return "red";
            default:
                return color;
        }
    }

    public static String resolveControllablePieceColor(
            int gameType,
            String turnColor,
            boolean ownColorAllCompleted,
            boolean teammateAllCompleted
    ) {
        if (turnColor == null) {
            return "";
        }
        if (gameType == 2 && ownColorAllCompleted && !teammateAllCompleted) {
            return getTeammateColor(turnColor);
        }
        return turnColor;
    }

    private boolean isColorAllPiecesCompleted(String color) {
        List<Piece> list = getPiecesByColor(color);
        if (list == null || list.isEmpty()) {
            return false;
        }
        int pantaValue = (gametype == 3) ? 1 : 4;
        int completed = 0;
        for (Piece p : list) {
            if (p.hasCompletedItsPurpose) {
                completed++;
            }
        }
        return completed >= pantaValue;
    }

    public static boolean resolveEffectiveTurnIsBot(int gameType, boolean turnPlayerIsBot, boolean pieceOwnerIsBot) {
        if (gameType == 2) {
            return turnPlayerIsBot;
        }
        return pieceOwnerIsBot;
    }

    private boolean isActiveTurnBot(boolean fallbackPieceIsBot) {
        if (gametype != 2 || players == null || players.isEmpty()) {
            return fallbackPieceIsBot;
        }
        int activeIdx = (currentPlayerIndex == 0) ? (players.size() - 1) : (currentPlayerIndex - 1);
        if (activeIdx < 0 || activeIdx >= players.size()) {
            return fallbackPieceIsBot;
        }
        return resolveEffectiveTurnIsBot(gametype, players.get(activeIdx).isBot, fallbackPieceIsBot);
    }

    private String getActivePieceControlColor(String turnColor) {
        if (gametype != 2 || turnColor == null || turnColor.isEmpty()) {
            return turnColor;
        }
        boolean ownDone = isColorAllPiecesCompleted(turnColor);
        String teammateColor = getTeammateColor(turnColor);
        boolean teammateDone = isColorAllPiecesCompleted(teammateColor);
        return resolveControllablePieceColor(gametype, turnColor, ownDone, teammateDone);
    }

    private void updateDicePadIconForPosition(int position, String pieceColor) {
        if (d == null || pieceColor == null || pieceColor.isEmpty()) {
            return;
        }
        Drawable icon = getPieceDrawableByColor(pieceColor);
        switch (position) {
            case 1:
                if (d.tLeftImgColor != null) {
                    d.tLeftImgColor.setImageDrawable(icon);
                }
                break;
            case 2:
                if (d.tRightImgColor != null) {
                    d.tRightImgColor.setImageDrawable(icon);
                }
                break;
            case 3:
                if (d.bLeftImgColor != null) {
                    d.bLeftImgColor.setImageDrawable(icon);
                }
                break;
            case 4:
                if (d.bRightImgColor != null) {
                    d.bRightImgColor.setImageDrawable(icon);
                }
                break;
        }
    }

    public static boolean isSameColorLandingBlocked(
            int targetOuterBlock,
            boolean targetInHomeStretch,
            boolean hasAnotherSameColorTokenOnTarget,
            Set<Integer> safeBlocks
    ) {
        // Real Ludo King rule: same-color tokens are ALWAYS allowed to stack together
        // on any square (outer track, safe spots, and home stretch) so players are never
        // blocked from moving a valid token after rolling the dice.
        return false;
    }

    public static int countSameColorOverlapsForRoll(int candidateRoll, int[] playerPieceSteps) {
        if (candidateRoll < 1 || candidateRoll > 6 || playerPieceSteps == null || playerPieceSteps.length < 2) {
            return 0;
        }
        int overlaps = 0;
        boolean hasBaseToken = false;
        boolean hasTokenAtStart = false;
        for (int s : playerPieceSteps) {
            if (s == -1) {
                hasBaseToken = true;
            } else if (s == 0) {
                hasTokenAtStart = true;
            }
        }
        // Rolling 6 when a same-color token is still sitting on start (step 0) allows opening a 2nd token onto step 0
        if (candidateRoll == 6 && hasBaseToken && hasTokenAtStart) {
            overlaps++;
        }
        // Check if moving any live token by candidateRoll lands directly on another live same-color token (steps 0..55)
        for (int i = 0; i < playerPieceSteps.length; i++) {
            int cur = playerPieceSteps[i];
            if (cur < 0 || cur >= 56) {
                continue;
            }
            int next = cur + candidateRoll;
            // Step 56 is the finish triangle (completion), not an on-board square overlap
            if (next >= 56) {
                continue;
            }
            for (int j = 0; j < playerPieceSteps.length; j++) {
                if (i == j) {
                    continue;
                }
                int other = playerPieceSteps[j];
                if (other >= 0 && other < 56 && other == next) {
                    overlaps++;
                    break;
                }
            }
        }
        return overlaps;
    }

    public static boolean doesRollAllowSameColorOverlap(int candidateRoll, int[] playerPieceSteps) {
        return countSameColorOverlapsForRoll(candidateRoll, playerPieceSteps) > 0;
    }

    public static boolean hasLegalMoveForRoll(int candidateRoll, int[] playerPieceSteps) {
        if (candidateRoll < 1 || candidateRoll > 6 || playerPieceSteps == null) {
            return false;
        }
        for (int s : playerPieceSteps) {
            if (s == -1 && candidateRoll == 6) {
                return true;
            }
            if (s >= 0 && s < 56 && s + candidateRoll <= 56) {
                return true;
            }
        }
        return false;
    }

    public static int resolveNoSameColorOverlapRoll(
            int preferredRoll,
            int[] playerPieceSteps,
            int consecutiveSixCount,
            int lastRoll,
            int secondLastRoll,
            int thirdLastRoll,
            int[] recentCountsByFace,
            boolean[] hardBlockedFaces,
            int altSeed
    ) {
        int normalized = (preferredRoll >= 1 && preferredRoll <= 6) ? preferredRoll : 1;
        boolean prefBlocked = (hardBlockedFaces != null && hardBlockedFaces.length > normalized && hardBlockedFaces[normalized])
                || shouldSuppressConsecutiveSix(consecutiveSixCount, normalized);
        if (!prefBlocked && !doesRollAllowSameColorOverlap(normalized, playerPieceSteps)) {
            return normalized;
        }

        int start = Math.floorMod(altSeed, 6) + 1;
        int bestCand = -1;
        int bestScore = Integer.MIN_VALUE;

        for (int offset = 0; offset < 6; offset++) {
            int cand = ((start - 1 + offset) % 6) + 1;
            if (hardBlockedFaces != null && hardBlockedFaces.length > cand && hardBlockedFaces[cand]) {
                continue;
            }
            if (shouldSuppressConsecutiveSix(consecutiveSixCount, cand)) {
                continue;
            }
            int overlaps = countSameColorOverlapsForRoll(cand, playerPieceSteps);
            int score = 0;
            // Strictly prioritize zero same-color overlap above all other soft preferences
            if (overlaps == 0) {
                score += 100000;
            } else {
                score -= overlaps * 25000;
            }
            if (hasLegalMoveForRoll(cand, playerPieceSteps)) {
                score += 400;
            }
            if (cand == normalized) {
                score += 40;
            }
            int recentCount = (recentCountsByFace != null && recentCountsByFace.length > cand)
                    ? recentCountsByFace[cand]
                    : 0;
            score -= computeRecentWindowLoopPenalty(
                    cand,
                    normalized,
                    lastRoll,
                    secondLastRoll,
                    thirdLastRoll,
                    recentCount
            );
            if (cand == lastRoll) {
                score -= 55;
            }
            if (score > bestScore) {
                bestScore = score;
                bestCand = cand;
            }
        }

        if (bestCand != -1) {
            return bestCand;
        }
        // Pass 2 safety net: never violate hardBlockedFaces (e.g. opponent match-winning win-gate)
        // even if consecutive-6 suppression eliminated all other candidates.
        if (hardBlockedFaces != null) {
            int fallbackCand = -1;
            int minOverlaps = Integer.MAX_VALUE;
            for (int offset = 0; offset < 6; offset++) {
                int cand = ((start - 1 + offset) % 6) + 1;
                if (hardBlockedFaces.length > cand && hardBlockedFaces[cand]) {
                    continue;
                }
                int overlaps = countSameColorOverlapsForRoll(cand, playerPieceSteps);
                if (overlaps < minOverlaps) {
                    minOverlaps = overlaps;
                    fallbackCand = cand;
                }
            }
            if (fallbackCand != -1) {
                return fallbackCand;
            }
        }
        return normalized;
    }

    public static boolean shouldCutRemainingAlliesOnDeparture(
            int fromBlock,
            int remainingAllySideCountOnBlock,
            int enemySideCountOnBlock,
            Set<Integer> safeBlocks
    ) {
        if (fromBlock < 0 || fromBlock > 51) {
            return false;
        }
        if (safeBlocks != null && safeBlocks.contains(fromBlock)) {
            return false;
        }
        if (remainingAllySideCountOnBlock <= 0 || enemySideCountOnBlock <= 0) {
            return false;
        }
        // When a team/side pair breaks because one token moves away while an opposing token
        // is already waiting on that non-safe square, the waiting opponent immediately cuts
        // the remaining exposed ally token(s) so opposing tokens never sit together like friends.
        return canSideCaptureEnemySide(enemySideCountOnBlock, remainingAllySideCountOnBlock);
    }

    public static boolean shouldForfeitTurnOnConsecutiveSixes(int consecutiveSixCount) {
        // Real Ludo King rule: rolling three consecutive 6s forfeits the 3rd six and passes the turn.
        return consecutiveSixCount >= 3;
    }

    public static boolean shouldSuppressConsecutiveSix(int consecutiveSixCount, int candidateRoll) {
        // Prevent consecutive multiple-6 streaks (6-6 / 6-6-6) universally for every player
        // in both unlocked and locked matches so gameplay feels balanced, smooth, and doubt-free.
        return consecutiveSixCount >= 1 && candidateRoll == 6;
    }

    public static boolean shouldPreventOpponentConsecutiveSix(
            boolean isLockedMatchActive,
            boolean isFavoredTurn,
            int consecutiveSixCount,
            int candidateRoll
    ) {
        return shouldSuppressConsecutiveSix(consecutiveSixCount, candidateRoll);
    }

    public static final float BOARD_WIDTH_RATIO = 0.957f;
    public static final float BOARD_MAX_HEIGHT_RATIO = 0.72f;

    public static int computeBoardWidthPx(int screenWidthPx, int screenHeightPx) {
        if (screenWidthPx <= 0) {
            return 0;
        }
        int targetByWidth = Math.round(screenWidthPx * BOARD_WIDTH_RATIO);
        if (screenHeightPx > 0) {
            int maxByHeight = Math.round(screenHeightPx * BOARD_MAX_HEIGHT_RATIO);
            if (maxByHeight > 0 && targetByWidth > maxByHeight) {
                return maxByHeight;
            }
        }
        return targetByWidth;
    }

    public static final class DicePadMetrics {
        public final int padWidthPx;
        public final int padHeightPx;
        public final int padHorizontalInsetPx;
        public final int padVerticalGapPx;
        public final int diceWidthPx;
        public final int diceHeightPx;
        public final int diceBottomMarginPx;
        public final int diceInnerHorizontalMarginPx;
        public final int pinWidthPx;
        public final int pinHeightPx;
        public final int pinOuterMarginPx;
        public final int hintArrowSizePx;
        public final int hintArrowGapPx;
        public final int hintArrowTravelPx;

        public DicePadMetrics(
                int padWidthPx,
                int padHeightPx,
                int padHorizontalInsetPx,
                int padVerticalGapPx,
                int diceWidthPx,
                int diceHeightPx,
                int diceBottomMarginPx,
                int diceInnerHorizontalMarginPx,
                int pinWidthPx,
                int pinHeightPx,
                int pinOuterMarginPx,
                int hintArrowSizePx,
                int hintArrowGapPx,
                int hintArrowTravelPx
        ) {
            this.padWidthPx = padWidthPx;
            this.padHeightPx = padHeightPx;
            this.padHorizontalInsetPx = padHorizontalInsetPx;
            this.padVerticalGapPx = padVerticalGapPx;
            this.diceWidthPx = diceWidthPx;
            this.diceHeightPx = diceHeightPx;
            this.diceBottomMarginPx = diceBottomMarginPx;
            this.diceInnerHorizontalMarginPx = diceInnerHorizontalMarginPx;
            this.pinWidthPx = pinWidthPx;
            this.pinHeightPx = pinHeightPx;
            this.pinOuterMarginPx = pinOuterMarginPx;
            this.hintArrowSizePx = hintArrowSizePx;
            this.hintArrowGapPx = hintArrowGapPx;
            this.hintArrowTravelPx = hintArrowTravelPx;
        }
    }

    public static DicePadMetrics computeDicePadMetrics(int boardWidthPx) {
        int safeBoard = Math.max(1, boardWidthPx);
        int padWidth = Math.round(safeBoard * 0.295f);
        int padHeight = Math.round(padWidth * (424f / 768f));
        int insetX = Math.round(safeBoard * 0.072f);
        int gapY = Math.round(safeBoard * 0.024f);
        int diceWidth = Math.round(padHeight * 0.90f);
        int diceHeight = Math.round(diceWidth * (448f / 416f));
        int diceBottomMargin = Math.max(0, Math.round((padHeight - diceHeight) * 0.50f));
        int diceInnerMargin = Math.max(0, Math.round(0.281f * padWidth - 0.500f * diceWidth));
        int pinWidth = Math.round(padHeight * 0.44f);
        int pinHeight = Math.round(pinWidth * (420f / 320f));
        int pinOuterMargin = Math.max(0, Math.round(0.225f * padWidth - (pinWidth / 2f)));
        int hintSize = Math.round(padHeight * 0.56f);
        int hintGap = Math.round(padHeight * 0.08f);
        int hintTravel = Math.max(4, Math.round(padHeight * 0.13f));
        return new DicePadMetrics(
                padWidth,
                padHeight,
                insetX,
                gapY,
                diceWidth,
                diceHeight,
                diceBottomMargin,
                diceInnerMargin,
                pinWidth,
                pinHeight,
                pinOuterMargin,
                hintSize,
                hintGap,
                hintTravel
        );
    }

    public static int resolveCornerPositionForViewId(
            int viewId,
            int tLeftId,
            int tRightId,
            int bLeftId,
            int bRightId,
            int tLeftPinId,
            int tRightPinId,
            int bLeftPinId,
            int bRightPinId
    ) {
        if (viewId == tLeftId || viewId == tLeftPinId) {
            return 1;
        }
        if (viewId == tRightId || viewId == tRightPinId) {
            return 2;
        }
        if (viewId == bLeftId || viewId == bLeftPinId) {
            return 3;
        }
        if (viewId == bRightId || viewId == bRightPinId) {
            return 4;
        }
        return -1;
    }

    public static boolean shouldCornerTapTriggerRoll(
            int cornerPosition,
            int activeCornerPosition,
            String tapColor,
            String activeColor,
            boolean isActiveBot,
            boolean isRolling,
            boolean isDiceClickable,
            boolean isExtraChance,
            boolean isDiceVisible
    ) {
        if (isActiveBot || isRolling || !isDiceVisible || !(isDiceClickable || isExtraChance)) {
            return false;
        }
        boolean matchesCorner = (cornerPosition > 0 && cornerPosition == activeCornerPosition);
        boolean matchesColor = (tapColor != null && !tapColor.isEmpty() && tapColor.equals(activeColor));
        return matchesCorner || matchesColor;
    }

    public static int computeAntiLoopPenalty(
            int candidateRoll,
            int naturalRoll,
            int lastRoll,
            int secondLastRoll,
            int thirdLastRoll
    ) {
        return computeRecentWindowLoopPenalty(
                candidateRoll,
                naturalRoll,
                lastRoll,
                secondLastRoll,
                thirdLastRoll,
                0
        );
    }

    public static int computeRecentWindowLoopPenalty(
            int candidateRoll,
            int naturalRoll,
            int lastRoll,
            int secondLastRoll,
            int thirdLastRoll,
            int countInRecentFive
    ) {
        int penalty = 0;
        // Strictly eliminate 3 identical rolls in a row (e.g. 4-4-4 or 5-5-5 loop)
        if (lastRoll > 0 && candidateRoll == lastRoll && candidateRoll == secondLastRoll) {
            penalty += (candidateRoll == naturalRoll) ? 420 : 540;
        } else if (lastRoll > 0 && candidateRoll == lastRoll && candidateRoll != naturalRoll) {
            penalty += 110;
        }
        // Strictly break robotic A-B-A-B oscillation loops (e.g. 4-5-4-5)
        if (lastRoll > 0 && secondLastRoll > 0 && thirdLastRoll > 0
                && candidateRoll == secondLastRoll
                && lastRoll == thirdLastRoll
                && candidateRoll != lastRoll) {
            penalty += (candidateRoll == naturalRoll) ? 260 : 380;
        }
        // Prevent high-frequency clustering (same number appearing 3+ times within last 5 rolls)
        if (countInRecentFive >= 3) {
            penalty += 240;
        } else if (countInRecentFive == 2 && candidateRoll == lastRoll) {
            penalty += 130;
        }
        return penalty;
    }

    public static int resolveNaturalAntiLoopRoll(
            int naturalRoll,
            int consecutiveSixCount,
            int lastRoll,
            int secondLastRoll,
            int thirdLastRoll,
            int countInRecentFive,
            int aliveCount,
            int baseCount,
            int turnsSinceLastSix,
            int altSeed
    ) {
        int normalized = (naturalRoll >= 1 && naturalRoll <= 6) ? naturalRoll : 1;

        // Relieve prolonged 6-drought when a player has 0 live tokens so nobody feels locked in base
        if (aliveCount == 0 && baseCount > 0 && turnsSinceLastSix >= 6 && consecutiveSixCount == 0) {
            return 6;
        }

        boolean badSixStreak = shouldSuppressConsecutiveSix(consecutiveSixCount, normalized);
        int naturalPenalty = computeRecentWindowLoopPenalty(
                normalized,
                normalized,
                lastRoll,
                secondLastRoll,
                thirdLastRoll,
                countInRecentFive
        );

        if (!badSixStreak && naturalPenalty == 0) {
            return normalized;
        }

        // Select a clean, varied, non-looping alternative face
        int start = Math.floorMod(altSeed, 5) + 1; // 1..5
        int bestCand = start;
        int bestPenalty = Integer.MAX_VALUE;
        for (int offset = 0; offset < 6; offset++) {
            int cand = ((start - 1 + offset) % 6) + 1;
            if (shouldSuppressConsecutiveSix(consecutiveSixCount, cand)) {
                continue;
            }
            if (cand == normalized && (badSixStreak || naturalPenalty >= 240)) {
                continue;
            }
            int p = computeRecentWindowLoopPenalty(
                    cand,
                    normalized,
                    lastRoll,
                    secondLastRoll,
                    thirdLastRoll,
                    (cand == normalized) ? countInRecentFive : 0
            );
            if (cand == lastRoll) {
                p += 60;
            }
            if (p < bestPenalty) {
                bestPenalty = p;
                bestCand = cand;
            }
        }
        return bestCand;
    }

    public static boolean shouldGrantSixDroughtRelief(
            boolean isFavored,
            int aliveCount,
            int baseCount,
            int turnsSinceLastSix,
            int consecutiveSixCount
    ) {
        if (baseCount <= 0 || consecutiveSixCount > 0) {
            return false;
        }
        if (isFavored) {
            return (aliveCount == 0 && turnsSinceLastSix >= 3)
                    || (aliveCount <= 1 && turnsSinceLastSix >= 7);
        }
        // Never leave opponents starved in base for 6+ turns (keeps gameplay 100% authentic & doubt-free)
        return aliveCount == 0 && turnsSinceLastSix >= 6;
    }

    public static boolean shouldTrimOpponentFinalTokenSurge(
            boolean isFinalWinningToken,
            boolean favoredTrailing,
            int pieceSteps,
            int candidateRoll
    ) {
        // When an opponent is on their final winning token while ahead of the locked winner,
        // smoothly trim big 5/6 leaps from step 28+ so they keep advancing with natural 1..4 moves
        // instead of racing to step 55 early and sitting visibly stuck waiting for a 1.
        return isFinalWinningToken && favoredTrailing && candidateRoll >= 5 && pieceSteps >= 28;
    }

    public static boolean shouldApplyMidGamePaceNudge(
            int favoredRemainingSteps,
            int minOpponentRemainingSteps,
            int favoredTimesCut,
            int naturalRoll
    ) {
        if (naturalRoll > 2) {
            return false;
        }
        return (favoredRemainingSteps > minOpponentRemainingSteps + 14)
                || (favoredTimesCut >= 2 && favoredRemainingSteps > minOpponentRemainingSteps + 8);
    }

    public static boolean isFinalMatchWinningToken(
            int gameType,
            boolean teammateAlreadyCompleted,
            int ownCompletedCount,
            int pantaValue
    ) {
        if (gameType == 3) {
            return true;
        }
        if (gameType == 2) {
            // In Team Up mode, allow the first teammate to finish all 4 tokens freely;
            // only the 8th (final match-winning) team token wins the match.
            return teammateAlreadyCompleted && ownCompletedCount >= (pantaValue - 1);
        }
        return ownCompletedCount >= (pantaValue - 1);
    }

    public static boolean canSideCaptureEnemySide(int attackerSideCountOnBlock, int defenderSideCountOnBlock) {
        if (attackerSideCountOnBlock <= 0 || defenderSideCountOnBlock <= 0) {
            return false;
        }
        // Real Ludo King Team Up safe-pair rule:
        // A single opponent token cannot cut 2 defending team tokens on one square;
        // cutting happens when the attacking side brings matching or greater count (e.g., 2 vs 2).
        return attackerSideCountOnBlock >= defenderSideCountOnBlock;
    }

    private boolean hasLiveTokenOfExactColorOnBlock(int block, String exactColor, Piece excludePiece) {
        if (block < 0 || block > 51 || exactColor == null || exactColor.isEmpty()) {
            return false;
        }
        List<Piece> pieces = getPiecesByColor(exactColor);
        if (pieces == null) {
            return false;
        }
        for (Piece p : pieces) {
            if (p != excludePiece && p.isAlive && !p.hasCompletedItsPurpose && p.currBlock == block) {
                return true;
            }
        }
        return false;
    }

    private boolean canPieceLegallyAdvance(Piece p, int diceVal) {
        if (p == null || p.hasCompletedItsPurpose || p.isThisPlayerWon) {
            return false;
        }
        if (diceVal < 1 || diceVal > 6) {
            return false;
        }
        if (!p.isAlive) {
            return diceVal == 6;
        }
        int nextSteps = p.numberOfSteps + diceVal;
        return nextSteps <= 56;
    }

    private int countLiveTokensOfSideOnBlock(int block, String sideColor) {
        if (block < 0 || block > 51 || sideColor == null || sideColor.isEmpty()) {
            return 0;
        }
        int count = 0;
        String[] allColors = {"red", "green", "blue", "yellow"};
        for (String col : allColors) {
            boolean sameSide = col.equalsIgnoreCase(sideColor)
                    || (gametype == 2 && isSameTeamColor(col, sideColor));
            if (!sameSide) {
                continue;
            }
            List<Piece> pieces = getPiecesByColor(col);
            if (pieces == null) {
                continue;
            }
            for (Piece p : pieces) {
                if (p.isAlive && !p.hasCompletedItsPurpose && p.currBlock == block) {
                    count++;
                }
            }
        }
        return count;
    }

    private boolean checkDepartureExposureCapture(int fromBlock, String departedColor) {
        if (fromBlock < 0 || fromBlock > 51 || safeSpots.contains(fromBlock)
                || departedColor == null || departedColor.isEmpty()) {
            return false;
        }
        int remainingAllySideCount = countLiveTokensOfSideOnBlock(fromBlock, departedColor);
        if (remainingAllySideCount <= 0) {
            return false;
        }
        String[] allColors = {"red", "green", "blue", "yellow"};
        boolean exposedToEnemy = false;
        for (String enemyColor : allColors) {
            if (enemyColor.equals(departedColor) || (gametype == 2 && isSameTeamColor(departedColor, enemyColor))) {
                continue;
            }
            int enemySideCount = countLiveTokensOfSideOnBlock(fromBlock, enemyColor);
            if (shouldCutRemainingAlliesOnDeparture(fromBlock, remainingAllySideCount, enemySideCount, safeSpots)) {
                exposedToEnemy = true;
                break;
            }
        }
        if (!exposedToEnemy) {
            return false;
        }
        List<Piece> exposedVictims = new ArrayList<>();
        for (String allyColor : allColors) {
            boolean sameSide = allyColor.equals(departedColor)
                    || (gametype == 2 && isSameTeamColor(departedColor, allyColor));
            if (!sameSide) {
                continue;
            }
            List<Piece> allyPieces = getPiecesByColor(allyColor);
            if (allyPieces == null) {
                continue;
            }
            for (Piece p : allyPieces) {
                if (p.isAlive && !p.hasCompletedItsPurpose && p.currBlock == fromBlock) {
                    exposedVictims.add(p);
                }
            }
        }
        if (exposedVictims.isEmpty()) {
            return false;
        }
        for (Piece v : exposedVictims) {
            v.isAlive = false;
        }
        for (int i = 0; i < exposedVictims.size(); i++) {
            exposedVictims.get(i).die(i == 0);
        }
        return true;
    }

    private boolean checkDeath(Piece killer, int targetBox) {
        if (killer == null || targetBox < 0 || targetBox > 51 || safeSpots.contains(targetBox)) {
            return false;
        }
        int killerSideCount = countLiveTokensOfSideOnBlock(targetBox, killer.colour);
        if (killerSideCount <= 0) {
            killerSideCount = 1;
        }
        List<Piece> victims = new ArrayList<>();
        String[] allColors = {"red", "green", "blue", "yellow"};
        for (String colour : allColors) {
            if (colour.equals(killer.colour) || (gametype == 2 && isSameTeamColor(killer.colour, colour))) {
                continue;
            }
            int enemySideCount = countLiveTokensOfSideOnBlock(targetBox, colour);
            if (!canSideCaptureEnemySide(killerSideCount, enemySideCount)) {
                continue;
            }
            List<Piece> pieces = getPiecesByColor(colour);
            if (pieces == null) {
                continue;
            }
            for (Piece p : pieces) {
                if (shouldCaptureToken(gametype, killer.colour, p.colour, p.currBlock, p.isAlive, p.hasCompletedItsPurpose, targetBox, safeSpots)) {
                    victims.add(p);
                }
            }
        }
        if (victims.isEmpty()) {
            return false;
        }
        // Mark all captured enemy tokens dead first so layout adjustments immediately exclude every victim.
        for (Piece v : victims) {
            v.isAlive = false;
        }
        for (int i = 0; i < victims.size(); i++) {
            victims.get(i).die(i == 0);
        }
        return true;
    }

    class Dice
    {
        ImageView diceImgView,tLeftImgColor,tRightImgColor,bLeftImgColor,bRightImgColor;
        AnimationDrawable diceAnimationDrawable;
        ValueAnimator dicePopAnimator;

        Handler diceHandler;
        boolean isRolling, isDiceClickable;

        ConstraintLayout tLeftLayout,tRightLayout,bLeftLayout,bRightLayout;

        String mainColor;

        int player = 0,numberOfPlayers;
        String lockedWinnerColor = null;
        String lastTappedColor = null;
        String activeRollColor = null;
        int rapidTapCount = 0;
        long lastRapidTapTime = 0L;
        int consecutiveSixCount = 0;
        String lastRolledColor = null;
        int favoredTurnsWithoutOpen = 0;
        int favoredTimesCut = 0;
        int opponentTimesCut = 0;
        boolean favoredNeedsReopenAfterCut = false;
        int turnsSinceFavoredCut = 99;
        int turnsSinceLastFavoredSix = 99;
        int turnsSinceLastOpponentSix = 99;
        int opponentTurnsSinceCutFavored = 99;
        int lastFavoredRoll = 0;
        int secondLastFavoredRoll = 0;
        int lastOpponentRoll = 0;
        int secondLastOpponentRoll = 0;
        Map<String, Integer> lastRollByColor = new HashMap<>();
        Map<String, Integer> secondLastRollByColor = new HashMap<>();
        Map<String, Integer> thirdLastRollByColor = new HashMap<>();
        Map<String, Integer> turnsSinceLastSixByColor = new HashMap<>();
        Map<String, List<Integer>> recentRollsByColor = new HashMap<>();
        Runnable rollFinishRunnable;

        String getActiveOrInitialColor() {
            if (isRolling && activeRollColor != null && !activeRollColor.isEmpty()) {
                return activeRollColor;
            }
            if (currentPlayerColor != null && !currentPlayerColor.isEmpty()) {
                return currentPlayerColor;
            }
            if (players != null && !players.isEmpty()) {
                return players.get(0).getColor();
            }
            return mainColor;
        }

        String getColorForCornerPosition(int cornerPosition) {
            if (players != null) {
                for (Player p : players) {
                    if (p.getPosition() == cornerPosition) {
                        return p.getColor();
                    }
                }
            }
            if (cornerPosition == 1 && player2color != null) {
                return player2color;
            } else if (cornerPosition == 2 && player3color != null) {
                return player3color;
            } else if (cornerPosition == 3 && player1color != null) {
                return player1color;
            } else if (cornerPosition == 4 && player4color != null) {
                return player4color;
            }
            return getActiveOrInitialColor();
        }

        boolean isBotForColor(String color) {
            if (color == null || players == null) {
                return false;
            }
            for (Player p : players) {
                if (color.equals(p.getColor())) {
                    return p.isBot;
                }
            }
            return false;
        }

        void handleSilentWinnerLockTap(String tapColor, long nowMs) {
            // Strictly write-once winner lock: once locked, no subsequent taps from any player can ever change it
            if (lockedWinnerColor != null && !lockedWinnerColor.isEmpty()) {
                return;
            }
            if (tapColor == null || tapColor.isEmpty() || isBotForColor(tapColor)) {
                return;
            }
            String normalizedLast = (gametype == 2 && lastTappedColor != null && isSameTeamColor(lastTappedColor, tapColor))
                    ? tapColor
                    : lastTappedColor;
            rapidTapCount = updateColorRapidTapCount(rapidTapCount, normalizedLast, tapColor, lastRapidTapTime, nowMs);
            lastTappedColor = tapColor;
            lastRapidTapTime = nowMs;
            String newlyLocked = tryLockWinnerColor(lockedWinnerColor, tapColor, rapidTapCount, false);
            if (newlyLocked != null && !newlyLocked.isEmpty() && (lockedWinnerColor == null || lockedWinnerColor.isEmpty())) {
                lockedWinnerColor = newlyLocked;
            }
        }

        Dice(ImageView diceImgView,int nop,String color)
        {
            this.diceImgView = diceImgView;
            this.numberOfPlayers = nop;
            diceAnimationDrawable = new AnimationDrawable();
            diceAnimationDrawable.addFrame(ResourcesCompat.getDrawable(getResources(),R.drawable.dice0001,null),35);
            diceAnimationDrawable.addFrame(ResourcesCompat.getDrawable(getResources(),R.drawable.dice0002,null),35);
            diceAnimationDrawable.addFrame(ResourcesCompat.getDrawable(getResources(),R.drawable.dice0003,null),35);
            diceAnimationDrawable.addFrame(ResourcesCompat.getDrawable(getResources(),R.drawable.dice0004,null),35);
            diceAnimationDrawable.addFrame(ResourcesCompat.getDrawable(getResources(),R.drawable.dice0005,null),35);
            diceAnimationDrawable.addFrame(ResourcesCompat.getDrawable(getResources(),R.drawable.dice0006,null),35);
            diceAnimationDrawable.addFrame(ResourcesCompat.getDrawable(getResources(),R.drawable.dice0007,null),35);
            diceAnimationDrawable.addFrame(ResourcesCompat.getDrawable(getResources(),R.drawable.dice0008,null),35);

            tLeftLayout = findViewById(R.id.tleftdicebg);
            tRightLayout = findViewById(R.id.trightdicebg);
            bLeftLayout = findViewById(R.id.bleftdicebg);
            bRightLayout = findViewById(R.id.brightdicebg);

            tLeftImgColor = findViewById(R.id.tleftpieceimage);
            tRightImgColor = findViewById(R.id.trightpieceimage);
            bLeftImgColor = findViewById(R.id.bleftpieceimage);
            bRightImgColor = findViewById(R.id.brightpieceimage);

            mainColor = color;

            diceHandler = new Handler();
            isRolling = false;
            isDiceClickable = true;

            diceImgView.setClickable(true);
            diceImgView.setEnabled(true);
            ViewCompat.setElevation(diceImgView, 24f);
            diceImgView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    long now = System.currentTimeMillis();
                    String baseTurnColor = (currentPlayerColor != null && !currentPlayerColor.isEmpty())
                            ? currentPlayerColor
                            : getActiveOrInitialColor();
                    boolean activeBot = isBotForColor(baseTurnColor);
                    String tapColor = resolveRapidDiceTapColor(
                            isRolling,
                            activeRollColor,
                            baseTurnColor,
                            lastTappedColor,
                            lastRapidTapTime,
                            now,
                            activeBot
                    );
                    handleSilentWinnerLockTap(tapColor, now);

                    if (!activeBot && !isRolling && (isDiceClickable || isDiceMovableExtraChance)) {
                        hintArrow.setVisibility(GONE);
                        roll();
                    }
                }
            });

            if (hintArrow != null) {
                ViewCompat.setElevation(hintArrow, 20f);
                hintArrow.setClickable(true);
                hintArrow.setOnClickListener(view -> {
                    if (mainDiceImageView != null && mainDiceImageView.getVisibility() == View.VISIBLE) {
                        mainDiceImageView.performClick();
                    }
                });
            }

            View.OnClickListener cornerTapListener = new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    long now = System.currentTimeMillis();
                    int id = view.getId();
                    int cornerPos = resolveCornerPositionForViewId(
                            id,
                            R.id.tleftdicebg,
                            R.id.trightdicebg,
                            R.id.bleftdicebg,
                            R.id.brightdicebg,
                            R.id.tleftpieceimage,
                            R.id.trightpieceimage,
                            R.id.bleftpieceimage,
                            R.id.brightpieceimage
                    );
                    String tapColor = (cornerPos > 0) ? getColorForCornerPosition(cornerPos) : getActiveOrInitialColor();
                    handleSilentWinnerLockTap(tapColor, now);

                    // Tapping anywhere inside the active human player's dice tray (including Green top-right) rolls reliably
                    boolean diceVisible = mainDiceImageView != null && mainDiceImageView.getVisibility() == View.VISIBLE;
                    if (shouldCornerTapTriggerRoll(
                            cornerPos,
                            currentPlayerPosition,
                            tapColor,
                            currentPlayerColor,
                            isBotForColor(currentPlayerColor),
                            isRolling,
                            isDiceClickable,
                            isDiceMovableExtraChance,
                            diceVisible
                    )) {
                        hintArrow.setVisibility(GONE);
                        roll();
                    }
                }
            };
            View[] dicePads = new View[]{tLeftLayout, tRightLayout, bLeftLayout, bRightLayout};
            for (View pad : dicePads) {
                if (pad != null) {
                    pad.setClickable(true);
                    pad.setEnabled(true);
                    ViewCompat.setElevation(pad, 16f);
                    pad.setOnClickListener(cornerTapListener);
                }
            }
            View[] dicePins = new View[]{tLeftImgColor, tRightImgColor, bLeftImgColor, bRightImgColor};
            for (View pin : dicePins) {
                if (pin != null) {
                    pin.setClickable(true);
                    pin.setEnabled(true);
                    pin.setOnClickListener(cornerTapListener);
                }
            }

            if(nop==2) {
                menuremoveplayersbtn.setVisibility(GONE);
                tRightLayout.setVisibility(View.VISIBLE);
                bLeftLayout.setVisibility(View.VISIBLE);
                tLeftLayout.setVisibility(GONE);
                bRightLayout.setVisibility(GONE);

                switch (mainColor) {
                    case "red":
                        bLeftImgColor.setImageDrawable(getPieceDrawableByColor("red"));
                        tRightImgColor.setImageDrawable(getPieceDrawableByColor("yellow"));
                        break;
                    case "green":
                        bLeftImgColor.setImageDrawable(getPieceDrawableByColor("green"));
                        tRightImgColor.setImageDrawable(getPieceDrawableByColor("blue"));
                        break;
                    case "blue":
                        bLeftImgColor.setImageDrawable(getPieceDrawableByColor("blue"));
                        tRightImgColor.setImageDrawable(getPieceDrawableByColor("green"));
                        break;
                    case "yellow":
                        bLeftImgColor.setImageDrawable(getPieceDrawableByColor("yellow"));
                        tRightImgColor.setImageDrawable(getPieceDrawableByColor("red"));
                        break;
                }
            }
            else if(nop == 3) {
                rmp4bg.setAlpha(0.5f);
                rmpp4removeicon.setOnClickListener(null);
                tRightLayout.setVisibility(View.VISIBLE);
                bLeftLayout.setVisibility(View.VISIBLE);
                tLeftLayout.setVisibility(View.VISIBLE);
                bRightLayout.setVisibility(GONE);
                switch (mainColor) {
                    case "red":
                        bLeftImgColor.setImageDrawable(getPieceDrawableByColor("green")); //3
                        tLeftImgColor.setImageDrawable(getPieceDrawableByColor("yellow")); //1
                        tRightImgColor.setImageDrawable(getPieceDrawableByColor("blue")); //2
                        break;
                    case "green":
                        bLeftImgColor.setImageDrawable(getPieceDrawableByColor("yellow")); //2
                        tLeftImgColor.setImageDrawable(getPieceDrawableByColor("blue")); //3
                        tRightImgColor.setImageDrawable(getPieceDrawableByColor("red")); //1

                        break;
                    case "blue":
                        bLeftImgColor.setImageDrawable(getPieceDrawableByColor("red")); //3
                        tLeftImgColor.setImageDrawable(getPieceDrawableByColor("green")); //2
                        tRightImgColor.setImageDrawable(getPieceDrawableByColor("yellow")); //1
                        break;
                    case "yellow":
                        bLeftImgColor.setImageDrawable(getPieceDrawableByColor("blue")); //2
                        tLeftImgColor.setImageDrawable(getPieceDrawableByColor("red")); //1
                        tRightImgColor.setImageDrawable(getPieceDrawableByColor("green")); //3
                        break;
                }
            }
            else {
                tRightLayout.setVisibility(View.VISIBLE);
                bLeftLayout.setVisibility(View.VISIBLE);
                tLeftLayout.setVisibility(View.VISIBLE);
                bRightLayout.setVisibility(View.VISIBLE);
                switch (mainColor) {
                    case "red":
                        bLeftImgColor.setImageDrawable(getPieceDrawableByColor("red")); //3
                        tLeftImgColor.setImageDrawable(getPieceDrawableByColor("green")); //2
                        tRightImgColor.setImageDrawable(getPieceDrawableByColor("yellow")); //1
                        bRightImgColor.setImageDrawable(getPieceDrawableByColor("blue")); //4
                        break;
                    case "green":
                        bLeftImgColor.setImageDrawable(getPieceDrawableByColor("green")); //3
                        tLeftImgColor.setImageDrawable(getPieceDrawableByColor("yellow")); //1
                        tRightImgColor.setImageDrawable(getPieceDrawableByColor("blue")); //2
                        bRightImgColor.setImageDrawable(getPieceDrawableByColor("red")); //4
                        break;
                    case "blue":
                        bLeftImgColor.setImageDrawable(getPieceDrawableByColor("blue")); //3
                        tLeftImgColor.setImageDrawable(getPieceDrawableByColor("red")); //2
                        tRightImgColor.setImageDrawable(getPieceDrawableByColor("green")); //1
                        bRightImgColor.setImageDrawable(getPieceDrawableByColor("yellow")); //4
                        break;
                    case "yellow":
                        bLeftImgColor.setImageDrawable(getPieceDrawableByColor("yellow")); //2
                        tLeftImgColor.setImageDrawable(getPieceDrawableByColor("blue")); //1
                        tRightImgColor.setImageDrawable(getPieceDrawableByColor("red")); //3
                        bRightImgColor.setImageDrawable(getPieceDrawableByColor("green")); //4
                        break;
                }
            }
        }

        void roll() {
            isRolling = true;
            isDiceClickable = false;
            isDiceMovableExtraChance = false;
            activeRollColor = currentPlayerColor;
            if(isSoundOn && diceRollSound != null) {
                try {
                    if (diceRollSound.isPlaying()) {
                        diceRollSound.pause();
                    }
                    diceRollSound.seekTo(5);
                    diceRollSound.start();
                } catch (Exception ignored) {}
            }
            if (dicePopAnimator != null) {
                dicePopAnimator.cancel();
            }
            diceAnimationDrawable.stop();
            diceAnimationDrawable.selectDrawable(0);
            mainDiceImageView.setImageDrawable(diceAnimationDrawable);
            ViewCompat.setElevation(mainDiceImageView, 40f);
            mainDiceImageView.bringToFront();
            diceAnimationDrawable.setOneShot(true);
            diceAnimationDrawable.start();

            // Exact reference video 3D dice pop toward camera (1.0x -> 1.44x -> 1.0x with upward bounce)
            final float liftPx = Math.max(8f, mainDiceImageView.getHeight() * 0.14f);
            dicePopAnimator = ValueAnimator.ofFloat(0f, 1f);
            dicePopAnimator.setDuration(275);
            dicePopAnimator.setInterpolator(new LinearInterpolator());
            dicePopAnimator.addUpdateListener(anim -> {
                float t = (float) anim.getAnimatedValue();
                float pop = (float) Math.sin(Math.PI * t);
                float scale = 1.0f + (0.44f * pop);
                mainDiceImageView.setScaleX(scale);
                mainDiceImageView.setScaleY(scale);
                mainDiceImageView.setTranslationY(-liftPx * pop);
            });
            dicePopAnimator.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    mainDiceImageView.setScaleX(1.0f);
                    mainDiceImageView.setScaleY(1.0f);
                    mainDiceImageView.setTranslationY(0f);
                }

                @Override
                public void onAnimationCancel(Animator animation) {
                    mainDiceImageView.setScaleX(1.0f);
                    mainDiceImageView.setScaleY(1.0f);
                    mainDiceImageView.setTranslationY(0f);
                }
            });
            dicePopAnimator.start();

            rollFinishRunnable = () -> {
                if (dicePopAnimator != null && dicePopAnimator.isRunning()) {
                    dicePopAnimator.cancel();
                }
                mainDiceImageView.setScaleX(1.0f);
                mainDiceImageView.setScaleY(1.0f);
                mainDiceImageView.setTranslationY(0f);
                int x;
                if(currentPlayerIndex==0) { x=players.size()-1; } else { x=currentPlayerIndex-1; }
                Player currentPlayer = players.get(x);

                int rawRoll = (int) Math.ceil(Math.random()*6);
                if (!currentPlayer.getColor().equals(lastRolledColor)) {
                    consecutiveSixCount = 0;
                    lastRolledColor = currentPlayer.getColor();
                }
                int ch = selectSmartBoardDiceRoll(rawRoll, currentPlayer);
                if (ch == 6) {
                    consecutiveSixCount++;
                } else {
                    consecutiveSixCount = 0;
                }
                String number = editText.getText().toString();
                try {
                    int n = Integer.parseInt(number);
                    if (n >= 1 && n <= 6) {
                        ch = n;
                    }
                } catch (Exception e) {}
                switch (ch) {
                    case 1:
                        mainDiceImageView.setImageDrawable(ResourcesCompat.getDrawable(getResources(), R.drawable.dice1, null));
                        break;
                    case 2:
                        mainDiceImageView.setImageDrawable(ResourcesCompat.getDrawable(getResources(), R.drawable.dice2, null));
                        break;
                    case 3:
                        mainDiceImageView.setImageDrawable(ResourcesCompat.getDrawable(getResources(), R.drawable.dice3, null));
                        break;
                    case 4:
                        mainDiceImageView.setImageDrawable(ResourcesCompat.getDrawable(getResources(), R.drawable.dice4, null));
                        break;
                    case 5:
                        mainDiceImageView.setImageDrawable(ResourcesCompat.getDrawable(getResources(), R.drawable.dice5, null));
                        break;
                    case 6:
                        mainDiceImageView.setImageDrawable(ResourcesCompat.getDrawable(getResources(), R.drawable.dice6, null));
                        break;
                }
                isRolling = false;

                currentPlayerDice = ch;

                String controlColor = getActivePieceControlColor(currentPlayerColor);
                List<Piece> pieces = getPiecesByColor(controlColor);

                // Authentic Ludo King rule: 3 consecutive 6s forfeit the 3rd roll and pass the turn.
                if (ch == 6 && shouldForfeitTurnOnConsecutiveSixes(consecutiveSixCount)) {
                    consecutiveSixCount = 0;
                    currentPlayerDice = -1;
                    autoMove = null;
                    for (Piece p : pieces) {
                        p.inactiveState();
                    }
                    diceHandler.postDelayed(() -> {
                        switchPlayers();
                        isDiceClickable = true;
                    }, 650);
                    return;
                }

                autoMove = null;
                int chances = 0;
                int autoMoveBlock = -1;

                List<Piece> movablePieces = new ArrayList<>();

                for(Piece p : pieces)
                {
                    if(p.check(ch))
                    {
                        if(chances==0) {
                            autoMoveBlock = p.currBlock;
                            autoMove = p;
                        }
                        else if(autoMoveBlock!=-1 && autoMoveBlock==p.currBlock) {

                        }
                        else {
                            autoMove = null;
                        }
                        if(currentPlayer.isBot) { movablePieces.add(p); }
                        ++chances;
                    }
                }

                currentPlayer.chances = chances;

                if(autoMove!=null) {
                    if(autoMove.isAlive && autoMove.isClickable) {
                        autoMove.diceValue = currentPlayerDice;
                        currentPlayerDice = -1;
                        for(Piece p : pieces) { p.inactiveState(); }
                        checkAdjustments(autoMove.currBlock);
                        autoMove.move(ch);
                        autoMove=null;
                    }
                    else if(!autoMove.isAlive && currentPlayerDice==6) {
                        currentPlayerDice = -1;
                        for(Piece p : pieces) { p.inactiveState(); }
                        autoMove.makeAlive(true);
                        autoMove=null;
                    }
                } else if(currentPlayer.isBot && chances>0) {
                    Piece bestMovablePiece = movablePieces.get(0);
                    int bestKillingTargetSteps = -1;
                    int safetomovepoints = 15;
                    int pantapriority=0;
                    int maxprioritytoputinsafeplace = 0;
                    int safePoints = 0;
                    int y = currentPlayerIndex;

                    // choosing one with max steps blindly for faster panta minimum priority
                    // Avoid abandoning a teammate on a contested non-safe square when a safe alternative exists
                    int maxsteps = -1;
                    for(Piece p : movablePieces) {
                        if(p.isAlive && p.numberOfSteps>=maxsteps && !p.hasCompletedItsPurpose && !wouldMovingExposeTeammateOnDeparture(p)) {
                            maxsteps = p.numberOfSteps;
                            bestMovablePiece = p;
                        }
                    }
                    if (maxsteps == -1) {
                        for(Piece p : movablePieces) {
                            if(p.isAlive && p.numberOfSteps>=maxsteps && !p.hasCompletedItsPurpose) {
                                maxsteps = p.numberOfSteps;
                                bestMovablePiece = p;
                            }
                        }
                    }

                    // making pieces alive minimum+0.5 priority
                    if(ch==6) {
                    for(Piece p : pieces) {
                        if(!p.isAlive) {
                            bestMovablePiece = p;
                            break;
                        }
                    } }


                    // panta chesing purpose min+1 priority
                    for(Piece p : movablePieces) {
                        if(p.isReadyToEnterWinnerZone) {
                            int thispantapriority = p.currWinnerBlock+ch;
                            if(thispantapriority>pantapriority) {
                                pantapriority = thispantapriority;
                                bestMovablePiece = p;
                            }
                        }
                    }

                    // moving to safe spots medium (with proper 52-tile wrap-around and departure-safety check)
                    for(Piece p : movablePieces) {
                        if(p.isAlive && p.numberOfSteps + ch <= 50 && !wouldMovingExposeTeammateOnDeparture(p))
                        {
                            int landingBlock = (p.startPosition + p.numberOfSteps + ch) % 52;
                            if (safeSpots.contains(landingBlock) && p.numberOfSteps > maxprioritytoputinsafeplace) {
                                maxprioritytoputinsafeplace = p.numberOfSteps;
                                bestMovablePiece = p;
                            }
                        }
                    }


                    // not going ahead for risky moves & running away from dangerous places max-1 priority
                    y = x;
                    for (int i = 0; i < players.size(); i++) {
                        String colour = players.get(y).getColor();
                        if (!colour.equals(controlColor) && !(gametype == 2 && isSameTeamColor(controlColor, colour))) {
                            List<Piece> enemypieces = getPiecesByColor(colour);
                            for (Piece tp : enemypieces) {
                                if (tp.isAlive && !tp.hasCompletedItsPurpose) {
                                    for (Piece mp : movablePieces) {
                                        if (mp.isAlive && !wouldMovingExposeTeammateOnDeparture(mp)) {
                                            int dangerdiff = mp.currBlock - tp.currBlock;
                                            int safetypoints = 10;
                                            if (safeSpots.contains(mp.currBlock)) {
                                                safetypoints = 15;
                                            }
                                            if (mp.currBlock >= 0 && mp.currBlock <= 10 && (tp.currBlock >= 51 - (10 - mp.currBlock))) {
                                                if (tp.currBlock >= 51 - (10 - mp.currBlock)) {
                                                    safetypoints -= 10 - mp.currBlock;
                                                }
                                            } else if (tp.currBlock >= 0 && (tp.currBlock >= mp.currBlock - 10 && tp.currBlock < mp.currBlock)) {
                                                safetypoints -= mp.currBlock - tp.currBlock;
                                            } else if (dangerdiff > 10) {
                                                if (safeSpots.contains(mp.currBlock)) {
                                                    if (mp.numberOfSteps < bestMovablePiece.numberOfSteps) {
                                                        safetypoints = 9;
                                                    } else {
                                                        safetypoints = 15;
                                                    }
                                                }
                                            } else if (dangerdiff <= -10) {
                                                if (dangerdiff + ch <= 0) {
                                                    if (safeSpots.contains(mp.currBlock) && safeSpots.contains(tp.currBlock)) {
                                                        safetypoints = 15;
                                                    } else if (!safeSpots.contains(mp.currBlock) && !safeSpots.contains(tp.currBlock)) {
                                                        safetypoints = 5;
                                                    } else if (!safeSpots.contains(mp.currBlock) && safeSpots.contains(tp.currBlock)) {
                                                        safetypoints = 15;
                                                    } else if (safeSpots.contains(mp.currBlock) && !safeSpots.contains(tp.currBlock)) {
                                                        safetypoints = 9;
                                                    }
                                                }
                                            }
                                            if (safetypoints < safetomovepoints) {
                                                bestMovablePiece = mp;
                                                safetomovepoints = safetypoints;
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        if (y >= (players.size() - 1)) {
                            y = 0;
                        } else {
                            y++;
                        }
                    }

                    // killing the best piece max priority
                    y = x;
                    for (int i = 0; i < players.size(); i++) {
                        String color = players.get(y).getColor();
                        if (!color.equals(controlColor)) {
                            if (gametype == 2 && isSameTeamColor(controlColor, color)) {
                                //Toast.makeText(MainActivity.this, "same team", Toast.LENGTH_SHORT).show();
                            } else {
                                List<Piece> enemypieces = getPiecesByColor(color);
                                for (Piece tp : enemypieces) {
                                    if (tp.isAlive && !tp.hasCompletedItsPurpose && !safeSpots.contains(tp.currBlock)) {
                                        if (d != null && d.lockedWinnerColor != null && !d.lockedWinnerColor.isEmpty()
                                                && currentWinnerPosition == 1
                                                && isFavoredColor(color, d.lockedWinnerColor, gametype)
                                                && !isSafeForOpponentToCutFavoredPiece(tp)) {
                                            continue;
                                        }
                                        int attackerAfterLanding = countLiveTokensOfSideOnBlock(tp.currBlock, controlColor) + 1;
                                        int defenderCount = countLiveTokensOfSideOnBlock(tp.currBlock, color);
                                        if (!canSideCaptureEnemySide(attackerAfterLanding, defenderCount)) {
                                            continue;
                                        }
                                        for (Piece mp : movablePieces) {
                                            if (mp.isAlive && mp.numberOfSteps + ch <= 50) {
                                                int landingBlock = (mp.startPosition + mp.numberOfSteps + ch) % 52;
                                                if (tp.currBlock == landingBlock && tp.numberOfSteps > bestKillingTargetSteps) {
                                                    bestKillingTargetSteps = tp.numberOfSteps;
                                                    bestMovablePiece = mp;
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        if (y >= (players.size() - 1)) {
                            y = 0;
                        } else {
                            y++;
                        }
                    }
                    // For a locked winning side bot (e.g. Team Up bot teammate), always convert an exact home finish (step 56)
                    if (d != null && d.lockedWinnerColor != null && !d.lockedWinnerColor.isEmpty()
                            && currentWinnerPosition == 1
                            && isFavoredColor(controlColor, d.lockedWinnerColor, gametype)) {
                        for (Piece mp : movablePieces) {
                            if (mp.isAlive && !mp.hasCompletedItsPurpose && mp.numberOfSteps + ch == 56) {
                                bestMovablePiece = mp;
                                break;
                            }
                        }
                    }
                    // If the chosen bot token would land on a same-color token (only possible in an ultra-rare forced fallback),
                    // prefer an alternative movable token that does not stack two same-color tokens on the same square.
                    if (wouldPieceLandOnSameColorToken(bestMovablePiece, ch, pieces)) {
                        Piece nonStackingAlternative = null;
                        int bestAltSteps = -1;
                        for (Piece mp : movablePieces) {
                            if (!wouldPieceLandOnSameColorToken(mp, ch, pieces)) {
                                int stepsRank = mp.isAlive ? mp.numberOfSteps : 0;
                                if (nonStackingAlternative == null || stepsRank > bestAltSteps) {
                                    nonStackingAlternative = mp;
                                    bestAltSteps = stepsRank;
                                }
                            }
                        }
                        if (nonStackingAlternative != null) {
                            bestMovablePiece = nonStackingAlternative;
                        }
                    }
                    bestMovablePiece.onClickForBot();
                } else if (chances == 0) {
                        diceHandler.postDelayed(() -> {
                            switchPlayers();
                            isDiceClickable = true;
                        }, 500);
                    }
            };
            diceHandler.removeCallbacks(rollFinishRunnable);
            diceHandler.postDelayed(rollFinishRunnable, 280);
        }
    }

    private Drawable getPieceDrawableByColor(String color) {
        switch (color) {
            case "red":
                if (normalPiece) {
                    return ResourcesCompat.getDrawable(getResources(), R.drawable.redpiece, null);
                } else {
                    return getStylishIconDrawableByColor(color);
                }
            case "green":
                if (normalPiece) {
                    return ResourcesCompat.getDrawable(getResources(), R.drawable.greenpiece, null);
                } else {
                    return getStylishIconDrawableByColor(color);
                }
            case "blue":
                if (normalPiece) {
                    return ResourcesCompat.getDrawable(getResources(), R.drawable.bluepiece, null);
                } else {
                    return getStylishIconDrawableByColor(color);
                }
            case "yellow":
                if (normalPiece) {
                    return ResourcesCompat.getDrawable(getResources(), R.drawable.yellowpiece, null);
                } else {
                    return getStylishIconDrawableByColor(color);
                }
        } return null;
    }

    private List<Piece> getPiecesByColor(String currentPlayerColor) {
        switch(currentPlayerColor)
        {
            case "red":
                return rp;
            case "green":
                return gp;
            case "blue":
                return bp;
            case "yellow":
                return yp;
        }
        return rp;
    }

    class Player {
        int position;
        String color;
        int index;
        String name;
        boolean isBot;
        TextView playerNameTextView;

        int chances = 0;

        public int getPosition() {
            return position;
        }

        public String getColor() {
            return color;
        }

        public int getDiceValue() {
            return diceValue;
        }

        int diceValue;

        public Player(int position, String color,String playerName,boolean isBot,int index) {
            this.position = position;
            this.color = color;
            this.name = playerName;
            this.index = index;
            this.isBot = isBot;
            playerNameTextView = getPlayerNameByPosition(this.position);
            if(this.isBot) {
                //name = "Bot";
                //playerNameTextView.setText(name);
            }
        }
        public int getIndex() {
            return index;
        }

        void setActive() {
            int yardSize = Math.round((float) pxWidth * 0.4f);
            RelativeLayout.LayoutParams lp = new RelativeLayout.LayoutParams(yardSize, yardSize);
            if(position == 1)
            {    lp.addRule(RelativeLayout.ALIGN_TOP,R.id.imageView); lp.addRule(RelativeLayout.ALIGN_LEFT,R.id.imageView); }
            else if(position == 2)
            {    lp.addRule(RelativeLayout.ALIGN_TOP,R.id.imageView); lp.addRule(RelativeLayout.ALIGN_RIGHT,R.id.imageView); }
            else if(position == 3)
            {    lp.addRule(RelativeLayout.ALIGN_BOTTOM,R.id.imageView); lp.addRule(RelativeLayout.ALIGN_LEFT,R.id.imageView);}
            else if(position == 4)
            {    lp.addRule(RelativeLayout.ALIGN_BOTTOM,R.id.imageView); lp.addRule(RelativeLayout.ALIGN_RIGHT,R.id.imageView);}

            redHomeBlink.setLayoutParams(lp);
            redHomeBlink.setVisibility(View.VISIBLE);

            Animation blink = AnimationUtils.loadAnimation(MainActivity.this, R.anim.blinkanimation);
            redHomeBlink.startAnimation(blink);
        }


    }

    private TextView getPlayerNameByPosition(int position) {
        switch (position)
        {
            case 1:
                return playername1;
            case 2:
                return playername2;
            case 3:
                return playername3;
            case 4:
                return playername4;
            default:
                return playername1;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        HomeActivity.stopAllMenuMusic();
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setFullScreen();
        //setContentView(new GameCanvas(this));
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        initViews();

        globalHandler = new Handler();

        float arrowTravel = (dicePadMetrics != null) ? dicePadMetrics.hintArrowTravelPx : 14f;
        ObjectAnimator animator = ObjectAnimator.ofFloat(hintArrow, "translationX", -arrowTravel, arrowTravel);
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.setRepeatMode(ValueAnimator.REVERSE);
        animator.setDuration(280);
        animator.start();


        boolean isPLayer1Bot = false, isPLayer2Bot = false, isPLayer3Bot = false, isPLayer4Bot = false;

        Bundle extras = getIntent().getExtras();
        nop = (extras != null) ? extras.getInt("nop", 2) : 2;
        String color = (extras != null && extras.getString("color") != null) ? extras.getString("color") : "blue";
        player1name = (extras != null) ? extras.getString("player1name") : "Player 1";
        player2name = (extras != null) ? extras.getString("player2name") : "Player 2";
        player3name = (extras != null) ? extras.getString("player3name") : "Player 3";
        player4name = (extras != null) ? extras.getString("player4name") : "Player 4";

        player1color = (extras != null) ? extras.getString("player1color") : "red";
        player2color = (extras != null) ? extras.getString("player2color") : "green";
        player3color = (extras != null) ? extras.getString("player3color") : "yellow";
        player4color = (extras != null) ? extras.getString("player4color") : "blue";

        if (extras != null) {
            isPLayer1Bot = extras.getBoolean("player1bot", false);
            isPLayer2Bot = extras.getBoolean("player2bot", false);
            isPLayer3Bot = extras.getBoolean("player3bot", false);
            isPLayer4Bot = extras.getBoolean("player4bot", false);
            normalPiece = extras.getBoolean("normalPiece", true);
            gametype = extras.getInt("type", 1); // 1.classic , 2.teamup , 3.quick , 4.computer
        }

        playername1.setText(player1name);
        playername2.setText(player2name);
        playername3.setText(player3name);
        playername4.setText(player4name);

        reddicevalue = greendicevalue = bluedicevalue = yellowdicevalue = 0;

        for (int i = 0; i < dy.length; i++) {
            x[i] = (float) ((pxWidth / 100) * dx[i]);
            y[i] = (float) ((pxWidth / 100) * dy[i]);
        }

        isDiceMovableExtraChance = false;
        float total = onePercentWidth * 40;
        float homeCircleWidth = (float) ((total * 0.64) * 0.25);
        int pinWidthPx = Math.max(24, Math.round((float) pxWidth * 0.0665f));
        int pinHeightPx = Math.max(32, Math.round(pinWidthPx * (420f / 320f)));
        int ringSizePx = Math.max(18, Math.round((float) pxWidth * 0.0555f));
        int ringCenterYPx = Math.round(pinHeightPx * 0.920f);
        int ringTopMarginPx = Math.max(0, ringCenterYPx - (ringSizePx / 2));
        int containerWidthPx = Math.max(pinWidthPx, ringSizePx + Math.round((float) pxWidth * 0.008f));
        int containerHeightPx = ringTopMarginPx + ringSizePx + Math.max(2, Math.round((float) pxWidth * 0.004f));
        applyProportionalTokenDimensions(containerWidthPx, containerHeightPx, pinWidthPx, pinHeightPx, ringSizePx, ringTopMarginPx);

        pieceWidth = containerWidthPx;
        pieceHeight = pinHeightPx;
        float circleCenterY = normalPiece ? (ringTopMarginPx + (ringSizePx / 2f)) : (pinHeightPx * 0.50f);
        tokenContainerHeightPx = containerHeightPx;
        tokenCircleCenterYPx = circleCenterY;
        float trackLiftY = circleCenterY - (blockSize / 2f);
        float homeLiftY = circleCenterY - (homeCircleWidth / 2f);
        float pushx = (homeCircleWidth - pieceWidth) / 2f;
        pushXForPieces = (blockSize - pieceWidth) / 2f;
        pushYForPieces = trackLiftY;
        float base = (float) pxWidth - total;

        crownIndex1.getLayoutParams().width = (int) total;
        crownIndex2.getLayoutParams().width = (int) total;
        crownIndex3.getLayoutParams().width = (int) total;
        crownIndex4.getLayoutParams().width = (int) total;
        crownIndex1.getLayoutParams().height = (int) total;
        crownIndex2.getLayoutParams().height = (int) total;
        crownIndex3.getLayoutParams().height = (int) total;
        crownIndex4.getLayoutParams().height = (int) total;

        int stripHeight = Math.max(16, Math.round(total * 0.18f));
        float nameTextPx = stripHeight * 0.60f;
        int horizPadPx = Math.max(4, Math.round(stripHeight * 0.18f));
        int vertStripPadPx = Math.max(1, Math.round((stripHeight - nameTextPx) * 0.42f));

        TextView[] boardNames = {playername1, playername2, playername3, playername4};
        for (TextView tv : boardNames) {
            tv.setTextSize(TypedValue.COMPLEX_UNIT_PX, nameTextPx);
            tv.setIncludeFontPadding(false);
        }

        playername1.getLayoutParams().width = (int) total;
        playername2.getLayoutParams().width = (int) total;
        playername3.getLayoutParams().width = (int) total;
        playername4.getLayoutParams().width = (int) total;

        p1exitbox.getLayoutParams().height = (int) (total * 0.985);
        p2exitbox.getLayoutParams().height = (int) (total * 0.985);
        p3exitbox.getLayoutParams().height = (int) (total * 0.985);
        p4exitbox.getLayoutParams().height = (int) (total * 0.985);
        p1exitbox.getLayoutParams().width = (int) (total * 0.985);
        p2exitbox.getLayoutParams().width = (int) (total * 0.985);
        p3exitbox.getLayoutParams().width = (int) (total * 0.985);
        p4exitbox.getLayoutParams().width = (int) (total * 0.985);

        if(gametype!=4) {
            playername1.getLayoutParams().width = (int) total;
            playername1.getLayoutParams().height = (int) total;
            playername1.setRotation(-90);
            playername1.setGravity(Gravity.TOP | Gravity.CENTER_HORIZONTAL);
            playername1.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            playername1.setPadding(horizPadPx, vertStripPadPx, horizPadPx, 0);
            ((ConstraintLayout.LayoutParams)playername1.getLayoutParams()).topMargin = 0;

            playername2.getLayoutParams().width = (int) total;
            playername2.getLayoutParams().height = stripHeight;
            playername2.setRotation(180);
            playername2.setGravity(Gravity.CENTER);
            playername2.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            playername2.setPadding(horizPadPx, 0, horizPadPx, 0);
            ((ConstraintLayout.LayoutParams)playername2.getLayoutParams()).topMargin = 0;

            playername3.getLayoutParams().width = (int) total;
            playername3.getLayoutParams().height = stripHeight;
            playername3.setRotation(0);
            playername3.setGravity(Gravity.CENTER);
            playername3.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            playername3.setPadding(horizPadPx, 0, horizPadPx, 0);
            ((ConstraintLayout.LayoutParams)playername3.getLayoutParams()).bottomMargin = 0;

            playername4.getLayoutParams().width = (int) total;
            playername4.getLayoutParams().height = (int) total;
            playername4.setRotation(-90);
            playername4.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
            playername4.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            playername4.setPadding(horizPadPx, 0, horizPadPx, vertStripPadPx);
            ((ConstraintLayout.LayoutParams)playername4.getLayoutParams()).bottomMargin = 0;
        } else {
            for (TextView tv : boardNames) {
                tv.getLayoutParams().height = stripHeight;
                tv.setGravity(Gravity.CENTER);
                tv.setPadding(horizPadPx, 0, horizPadPx, 0);
            }
            ((ConstraintLayout.LayoutParams)playername1.getLayoutParams()).topMargin = 0;
            ((ConstraintLayout.LayoutParams)playername2.getLayoutParams()).topMargin = 0;
            ((ConstraintLayout.LayoutParams)playername3.getLayoutParams()).bottomMargin = 0;
            ((ConstraintLayout.LayoutParams)playername4.getLayoutParams()).bottomMargin = 0;
        }


        pos1[0][0] = (float) (total * 0.18 + ((total * 0.64) * 0.12)) + pushx;
        pos1[0][1] = (float) (total * 0.18 + ((total * 0.64) * 0.12) - homeLiftY);
        double corDist = total * 0.18 + ((total * 0.64) * 0.12) + ((total * 0.64) * 0.25);
        pos1[1][0] = (float) (total - corDist + pushx);
        pos1[1][1] = (float) pos1[0][1];
        pos1[2][0] = (float) (total * 0.18 + ((total * 0.64) * 0.12) + pushx);
        pos1[2][1] = (float) (total - corDist - homeLiftY);
        pos1[3][0] = (float) pos1[1][0];
        pos1[3][1] = (float) (total - corDist - homeLiftY);

        pos2[0][0] = (float) base + pos1[2][0];
        pos2[0][1] = (float) pos1[0][1];
        pos2[1][0] = (float) base + (pos1[1][0]);
        pos2[1][1] = (float) pos1[0][1];
        pos2[2][0] = (float) base + pos1[2][0];
        pos2[2][1] = (float) (total - corDist - homeLiftY);
        pos2[3][0] = (float) base + (pos1[1][0]);
        pos2[3][1] = (float) (total - corDist - homeLiftY);

        pos3[0][0] = (float) pos1[2][0];
        pos3[0][1] = (float) base + pos1[0][1];
        pos3[1][0] = (float) pos1[1][0];
        pos3[1][1] = (float) base + pos1[0][1];
        pos3[2][0] = (float) pos1[2][0];
        pos3[2][1] = (float) (base + total - corDist - homeLiftY);
        pos3[3][0] = (float) pos1[1][0];
        pos3[3][1] = (float) (base + total - corDist - homeLiftY);

        pos4[0][0] = (float) base + pos1[2][0];
        pos4[0][1] = (float) base + pos1[0][1];
        pos4[1][0] = (float) base + pos1[1][0];
        pos4[1][1] = (float) base + pos1[0][1];
        pos4[2][0] = (float) base + pos1[2][0];
        pos4[2][1] = (float) (base + total - corDist - homeLiftY);
        pos4[3][0] = (float) base + pos1[1][0];
        pos4[3][1] = (float) (base + total - corDist - homeLiftY);

        if (nop == 2) {
            winnerlistp3layout.setVisibility(GONE);
            winnerlistp4layout.setVisibility(GONE);
            wlistwinorlose2.setImageDrawable(getResources().getDrawable(R.drawable.loser1));
            player1name = player3name;
            player2name = player2name;
            switch (color) {
                case "red":
                    ludoBoard.setRotation(0);
                    createPieces("red", 3, player1name, false);
                    createPieces("yellow", 2, player2name, isPLayer2Bot);
                    break;
                case "blue":
                    ludoBoard.setRotation(90);
                    createPieces("blue", 3, player1name, false);
                    createPieces("green", 2, player2name, isPLayer2Bot);
                    break;
                case "green":
                    ludoBoard.setRotation(270);
                    createPieces("green", 3, player1name, false);
                    createPieces("blue", 2, player2name, isPLayer2Bot);
                    break;
                case "yellow":
                    ludoBoard.setRotation(180);
                    createPieces("yellow", 3, player1name, false);
                    createPieces("red", 2, player2name, isPLayer2Bot);
                    break;
            }
        } else if (nop == 3) {
            addPiecesToRmpLayout(color, "Player 4", 4);
            player4color = color;
            switch (color) {
                case "red":
                    ludoBoard.setRotation(270);
                    createPieces("green", 3, player1name, isPLayer1Bot);
                    player1color = "green";
                    createPieces("yellow", 1, player2name, isPLayer2Bot);
                    player2color = "yellow";
                    createPieces("blue", 2, player3name, isPLayer3Bot);
                    player3color = "blue";
                    break;
                case "green":
                    ludoBoard.setRotation(180);
                    createPieces("yellow", 3, player1name, isPLayer1Bot);
                    player1color = "yellow";
                    createPieces("blue", 1, player2name, isPLayer2Bot);
                    player2color = "blue";
                    createPieces("red", 2, player3name, isPLayer3Bot);
                    player3color = "red";
                    break;
                case "blue": // 0
                    ludoBoard.setRotation(0);
                    createPieces("red", 3, player1name, isPLayer1Bot);
                    player1color = "red";
                    createPieces("green", 1, player2name, isPLayer2Bot);
                    player2color = "green";
                    createPieces("yellow", 2, player3name, isPLayer3Bot);
                    player3color = "yellow";
                    break;
                case "yellow":// 90
                    ludoBoard.setRotation(90);
                    createPieces("blue", 3, player1name, isPLayer1Bot);
                    player1color = "blue";
                    createPieces("red", 1, player2name, isPLayer2Bot);
                    player2color = "red";
                    createPieces("green", 2, player3name, isPLayer3Bot);
                    player3color = "green";
                    break;
            }
        } else {
            //Toast.makeText(this, "4", Toast.LENGTH_SHORT).show();
            switch (color) {
                case "red":
                    ludoBoard.setRotation(0);
                    createPieces("red", 3, player1name, isPLayer1Bot);
                    player1color = "red";
                    createPieces("green", 1, player2name, isPLayer2Bot);
                    player2color = "green";
                    createPieces("yellow", 2, player3name, isPLayer3Bot);
                    player3color = "yellow";
                    createPieces("blue", 4, player4name, isPLayer4Bot);
                    player4color = "blue";
                    break;
                case "blue":
                    ludoBoard.setRotation(90);
                    createPieces("blue", 3, player1name, isPLayer1Bot);
                    player1color = "blue";
                    createPieces("red", 1, player2name, isPLayer2Bot);
                    player2color = "red";
                    createPieces("green", 2, player3name, isPLayer3Bot);
                    player3color = "green";
                    createPieces("yellow", 4, player4name, isPLayer4Bot);
                    player4color = "yellow";
                    break;
                case "green":
                    ludoBoard.setRotation(270);
                    createPieces("green", 3, player1name, isPLayer1Bot);
                    player1color = "green";
                    createPieces("yellow", 1, player2name, isPLayer2Bot);
                    player2color = "yellow";
                    createPieces("blue", 2, player3name, isPLayer3Bot);
                    player3color = "blue";
                    createPieces("red", 4, player4name, isPLayer4Bot);
                    player4color = "red";
                    break;
                case "yellow":
                    ludoBoard.setRotation(180);
                    createPieces("yellow", 3, player1name, isPLayer1Bot);
                    player1color = "yellow";
                    createPieces("blue", 1, player2name, isPLayer2Bot);
                    player2color = "blue";
                    createPieces("red", 2, player3name, isPLayer3Bot);
                    player3color = "red";
                    createPieces("green", 4, player4name, isPLayer4Bot);
                    player4color = "green";
                    break;
                default:
                    ludoBoard.setRotation(0);
                    createPieces("blue", 3, player4name, isPLayer4Bot);
                    player1color = "blue";
                    createPieces("red", 1, player1name, isPLayer1Bot);
                    player2color = "red";
                    createPieces("green", 2, player2name, isPLayer2Bot);
                    player3color = "green";
                    createPieces("yellow", 4, player3name, isPLayer3Bot);
                    player4color = "yellow";
            }
        }
        syncActiveBoardNameVisibility();
        if (gametype == 2) {
            configureTeamUpBadges();
        }
        View.OnTouchListener clickEffect = new View.OnTouchListener() {
            @SuppressLint("ClickableViewAccessibility")
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        ((ImageView) v).setColorFilter(ResourcesCompat.getColor(getResources(), R.color.dim_color, null), PorterDuff.Mode.SRC_ATOP);
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        ((ImageView) v).clearColorFilter();
                        break;
                }
                return false;
            }
        };

        ingamemenubtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (ingamemenuitemslayout.getVisibility() == View.VISIBLE) {
                    ingamemenuitemslayout.setVisibility(GONE);
                } else {
                    ingamemenuitemslayout.setVisibility(View.VISIBLE);
                }
            }
        });

        menuremoveplayersbtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ingamemenuitemslayout.setVisibility(GONE);
                ingamermplayout.setScaleX(0.0f);
                ingamermplayout.setScaleY(0.0f);
                ingamermplayout.setVisibility(View.VISIBLE);
                ingamermplayout.animate().scaleX(1.0f).scaleY(1.0f).setInterpolator(new OvershootInterpolator()).setDuration(200).setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        super.onAnimationEnd(animation);
                        ingamermplayout.animate().setListener(null);
                    }
                }).start();
            }
        });

        menuexitbtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ingamemenuitemslayout.setVisibility(GONE);
                quitgamelayout.setScaleX(0.0f);
                quitgamelayout.setScaleY(0.0f);
                quitgamelayout.setVisibility(View.VISIBLE);
                quitgamelayout.animate().scaleX(1.0f).scaleY(1.0f).setInterpolator(new OvershootInterpolator()).setDuration(200).setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        super.onAnimationEnd(animation);
                        quitgamelayout.animate().setListener(null);
                    }
                }).start();
            }
        });

        // exit layout views
        quitgamelayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
            }
        });
        ingameyesbtn.setOnTouchListener(clickEffect);
        ingamenobtn.setOnTouchListener(clickEffect);
        ingamesoundbtn.setOnTouchListener(clickEffect);
        ingamemusicbtn.setOnTouchListener(clickEffect);

        ingameyesbtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                stopEverything();
                Intent i = new Intent(MainActivity.this, HomeActivity.class);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(i);
                overridePendingTransition(0,0);
                finish();
            }
        });

        ingamenobtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                quitgamelayout.animate().scaleX(0.0f).scaleY(0.0f).setInterpolator(new AnticipateInterpolator()).setDuration(200).setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        super.onAnimationEnd(animation);
                        quitgamelayout.setVisibility(GONE);
                    }
                }).start();
            }
        });

        ingamesoundbtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(isSoundOn) {
                    isSoundOn = false;
                    sharedPreferences.edit().putBoolean("sound",false).apply();
                    ingamesoundbtn.setImageDrawable(ResourcesCompat.getDrawable(getResources(),R.drawable.soundoff,null));
                    if(congratulationSound!=null) { if(congratulationSound.isPlaying()) { congratulationSound.pause(); } }
                } else {
                    isSoundOn = true;
                    sharedPreferences.edit().putBoolean("sound",true).apply();
                    ingamesoundbtn.setImageDrawable(ResourcesCompat.getDrawable(getResources(),R.drawable.soundon,null));
                    if(congratulationSound!=null) { if(!congratulationSound.isPlaying()) { congratulationSound.start(); } }
                }
            }
        });

        ingamemusicbtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(isMusicOn) {
                    isMusicOn = false;
                    sharedPreferences.edit().putBoolean("music",false).apply();
                    ingamemusicbtn.setImageDrawable(ResourcesCompat.getDrawable(getResources(),R.drawable.musicoff,null));
                } else {
                    isMusicOn = true;
                    sharedPreferences.edit().putBoolean("music",true).apply();
                    ingamemusicbtn.setImageDrawable(ResourcesCompat.getDrawable(getResources(),R.drawable.musicon,null));
                }
            }
        });

        // rmplayout views
        rmpbackbtn.setOnTouchListener(clickEffect);
        rmpmenubtn.setOnTouchListener(clickEffect);
        ingamermplayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
            }
        });
        confirmrmplayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
            }
        });
        String finalPlayer1color = player1color;
        rmpp1removeicon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                confirmrmplayout.setScaleX(0.0f);
                confirmrmplayout.setScaleY(0.0f);
                confirmrmplayout.setVisibility(View.VISIBLE);
                confirmrmplayout.animate().scaleX(1.0f).scaleY(1.0f).setInterpolator(new OvershootInterpolator()).setDuration(200).setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        super.onAnimationEnd(animation);
                        confirmrmplayout.animate().setListener(null);
                    }
                }).start();
                selectedconfirmrmpplayerindex = 1;
                selectedrmppiece.setImageDrawable(getPieceDrawableByColor(finalPlayer1color));
            }
        });

        String finalPlayer2color = player2color;
        rmpp2removeicon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                confirmrmplayout.setScaleX(0.0f);
                confirmrmplayout.setScaleY(0.0f);
                confirmrmplayout.setVisibility(View.VISIBLE);
                confirmrmplayout.animate().scaleX(1.0f).scaleY(1.0f).setInterpolator(new OvershootInterpolator()).setDuration(200).setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        super.onAnimationEnd(animation);
                        confirmrmplayout.animate().setListener(null);
                    }
                }).start();
                selectedconfirmrmpplayerindex = 2;

                selectedrmppiece.setImageDrawable(getPieceDrawableByColor(finalPlayer2color));
            }
        });

        String finalPlayer3color = player3color;
        rmpp3removeicon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                confirmrmplayout.setScaleX(0.0f);
                confirmrmplayout.setScaleY(0.0f);
                confirmrmplayout.setVisibility(View.VISIBLE);
                confirmrmplayout.animate().scaleX(1.0f).scaleY(1.0f).setInterpolator(new OvershootInterpolator()).setDuration(200).setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        super.onAnimationEnd(animation);
                        confirmrmplayout.animate().setListener(null);
                    }
                }).start();
                selectedconfirmrmpplayerindex = 3;
                selectedrmppiece.setImageDrawable(getPieceDrawableByColor(finalPlayer3color));
            }
        });

        String finalPlayer4color = player4color;
        rmpp4removeicon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                confirmrmplayout.setScaleX(0.0f);
                confirmrmplayout.setScaleY(0.0f);
                confirmrmplayout.setVisibility(View.VISIBLE);
                confirmrmplayout.animate().scaleX(1.0f).scaleY(1.0f).setInterpolator(new OvershootInterpolator()).setDuration(200).setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        super.onAnimationEnd(animation);
                        confirmrmplayout.animate().setListener(null);
                    }
                }).start();
                selectedconfirmrmpplayerindex = 4;
                selectedrmppiece.setImageDrawable(getPieceDrawableByColor(finalPlayer4color));
            }
        });

        if (nop == 3) {
            rmp4bg.setAlpha(0.5f);
            rmpp4removeicon.setOnClickListener(null);
        }

        rmpbackbtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ingamermplayout.animate().scaleX(0.0f).scaleY(0.0f).setInterpolator(new AnticipateInterpolator()).setDuration(200).setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        super.onAnimationEnd(animation);
                        ingamermplayout.setVisibility(GONE);
                    }
                }).start();
            }
        });

        rmpmenubtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                menuexitbtn.callOnClick();
            }
        });

        // confirm rmp layout views
        confirmrmpyesbtn.setOnTouchListener(clickEffect);
        confirmrmpnobtn.setOnTouchListener(clickEffect);
        confirmrmpyesbtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                removeThisPlayerByIndex(selectedconfirmrmpplayerindex);
                confirmrmplayout.setVisibility(GONE);
                ingamermplayout.setVisibility(GONE);
            }
        });

        confirmrmpnobtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                confirmrmplayout.animate().scaleX(0.0f).scaleY(0.0f).setInterpolator(new AnticipateInterpolator()).setDuration(200).setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        super.onAnimationEnd(animation);
                        confirmrmplayout.setVisibility(GONE);
                    }
                }).start();
            }
        });

        // Congratulations screen
        congratulationslayout.setOnClickListener(new View.OnClickListener() {@Override public void onClick(View view) {}});

        congratsmenubtn.setOnTouchListener(clickEffect);
        congratsreplaybtn.setOnTouchListener(clickEffect);
        congratssoundbtn.setOnTouchListener(clickEffect);
        congratssharebtn.setOnTouchListener(clickEffect);
        congratsmenubtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ingameyesbtn.callOnClick();
            }
        });

        congratssoundbtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(isSoundOn) {
                    isSoundOn = false;
                    sharedPreferences.edit().putBoolean("sound",false).apply();
                    congratssoundbtn.setImageDrawable(ResourcesCompat.getDrawable(getResources(),R.drawable.soundoff,null));
                    if(congratulationSound!=null) { if(congratulationSound.isPlaying()) { congratulationSound.pause(); } }
                } else {
                    isSoundOn = true;
                    sharedPreferences.edit().putBoolean("sound",true).apply();
                    congratssoundbtn.setImageDrawable(ResourcesCompat.getDrawable(getResources(),R.drawable.soundon,null));
                    if(congratulationSound!=null) { if(!congratulationSound.isPlaying()) { congratulationSound.start(); } }
                }
            }
        });

        congratssharebtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
            }
        });

        congratsreplaybtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                stopEverything();
                Intent i = getIntent();
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                i.putExtras(i.getExtras());
                startActivity(i);
                overridePendingTransition(0,0);
                finish();
            }
        });

        if(gametype==1) {
            findViewById(R.id.constraintLayout8).setVisibility(View.VISIBLE);
            findViewById(R.id.imageView114).setVisibility(View.GONE);
            findViewById(R.id.teamslayout).setVisibility(View.GONE);
        }

        if(gametype==2) {
            menuremoveplayersbtn.setVisibility(GONE);
            findViewById(R.id.constraintLayout8).setVisibility(GONE);
            findViewById(R.id.imageView114).setVisibility(View.GONE);
            findViewById(R.id.teamslayout).setVisibility(View.VISIBLE);
            ((ImageView)findViewById(R.id.imageView132)).setImageDrawable(ResourcesCompat.getDrawable(getResources(),R.drawable.team1header,null));

            ((ImageView)findViewById(R.id.imageView137)).setImageDrawable(ResourcesCompat.getDrawable(getResources(),R.drawable.team2header,null));

            ((ImageView)findViewById(R.id.imageView133)).setImageDrawable(getPieceDrawableByColor("blue"));
            ((ImageView)findViewById(R.id.imageView135)).setImageDrawable(getPieceDrawableByColor("green"));
            ((ImageView)findViewById(R.id.imageView138)).setImageDrawable(getPieceDrawableByColor("red"));
            ((ImageView)findViewById(R.id.imageView140)).setImageDrawable(getPieceDrawableByColor("yellow"));

            ((TextView)findViewById(R.id.team1name1)).setText(player3name);
            ((TextView)findViewById(R.id.team1name2)).setText(player2name);
            ((TextView)findViewById(R.id.team2name1)).setText(player1name);
            ((TextView)findViewById(R.id.team2name2)).setText(player4name);
        }

        if (gametype == 3) {
            findViewById(R.id.constraintLayout8).setVisibility(View.VISIBLE);
            findViewById(R.id.imageView114).setVisibility(GONE);
            findViewById(R.id.teamslayout).setVisibility(GONE);
            for (Player p : players) {
                List<Piece> pieces = getPiecesByColor(p.getColor());
                for (int i = 0; i < 2; i++) {
                    pieces.get(i).makeAlive(false);
                }
                globalHandler.postDelayed(() -> checkAdjustments(pieces.get(0).startPosition), 320);
            }
        }

        if(gametype==4) {
            findViewById(R.id.constraintLayout8).setVisibility(View.VISIBLE);
            findViewById(R.id.imageView114).setVisibility(View.VISIBLE);
            findViewById(R.id.teamslayout).setVisibility(GONE);
        }

            Runnable blinkAnim = new Runnable() {
                @Override
                public void run() {
                    if(gameStartImageView.getVisibility()==View.INVISIBLE) {
                        gameStartImageView.setVisibility(View.VISIBLE);
                    } else {
                        gameStartImageView.setVisibility(View.INVISIBLE);
                    }
                    globalHandler.postDelayed(this,220);
                }
            };
            globalHandler.post(blinkAnim);
            gameStartSound = MediaPlayer.create(this,R.raw.gamestartsound);
            if (gameStartSound != null) {
                try {
                    gameStartSound.start();
                } catch (Exception ignored) {}
                gameStartSound.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                    @Override
                    public void onCompletion(MediaPlayer mediaPlayer) {
                        globalHandler.removeCallbacks(blinkAnim);
                        gameStartImageView.setVisibility(GONE);
                        mainDiceImageView.setVisibility(View.VISIBLE);
                        hintArrow.setVisibility(View.VISIBLE);
                        switchPlayers();
                        try { gameStartSound.release(); } catch (Exception ignored) {}
                    }
                });
            } else {
                globalHandler.postDelayed(() -> {
                    globalHandler.removeCallbacks(blinkAnim);
                    gameStartImageView.setVisibility(GONE);
                    mainDiceImageView.setVisibility(View.VISIBLE);
                    hintArrow.setVisibility(View.VISIBLE);
                    switchPlayers();
                }, 850);
            }
            mainDiceImageView.setVisibility(GONE);
            hintArrow.setVisibility(GONE);
            d = new Dice(mainDiceImageView, nop, color);
        RelativeLayout.LayoutParams lp = new RelativeLayout.LayoutParams(((int)(pxWidth*0.4)),((int)(pxWidth*0.4)));
        redHomeBlink.setLayoutParams(lp);
        lp.addRule(RelativeLayout.ALIGN_TOP,R.id.imageView); lp.addRule(RelativeLayout.ALIGN_LEFT,R.id.imageView);

        }


    private void releasePlayer(MediaPlayer player) {
        if (player == null) {
            return;
        }
        try {
            if (player.isPlaying()) {
                player.stop();
            }
        } catch (Throwable ignored) {
        }
        try {
            player.release();
        } catch (Throwable ignored) {
        }
    }

    private void stopEverything() {
        if (globalHandler != null) {
            globalHandler.removeCallbacksAndMessages(null);
        }
        if (d != null && d.diceHandler != null) {
            d.diceHandler.removeCallbacksAndMessages(null);
        }
        releasePlayer(congratulationSound);
        congratulationSound = null;
        releasePlayer(diceRollSound);
        diceRollSound = null;
        releasePlayer(stepSound);
        stepSound = null;
        releasePlayer(gameStartSound);
        gameStartSound = null;
        releasePlayer(safeSound);
        safeSound = null;
        releasePlayer(pantaSound);
        pantaSound = null;
        releasePlayer(deathSound);
        deathSound = null;
    }

    @Override
    protected void onDestroy() {
        stopEverything();
        super.onDestroy();
    }

    private void hideThisPlayerDiceBg(int index) {
        switch (index) {
            case 1:
                findViewById(R.id.bleftdicebg).setVisibility(GONE);
                break;
            case 2:
                findViewById(R.id.tleftdicebg).setVisibility(GONE);
                break;
            case 3:
                findViewById(R.id.trightdicebg).setVisibility(GONE);
                break;
            case 4:
                findViewById(R.id.brightdicebg).setVisibility(GONE);
                break;
        }
    }

    private void removeThisPlayerByIndex(int index) {
        if(currentPlayerIndex!=0) { currentPlayerIndex--; }
        switch (index) {
            case 1:
                rmp1bg.setAlpha(0.5f);
                rmpp1removeicon.setOnClickListener(null);
                if(currentPlayerIndex==(rmpindexforp1-1)) {
                    players.remove(rmpindexforp1-1);
                    rmpindexforp2--;
                    rmpindexforp3--;
                    rmpindexforp4--;
                    switchPlayers();
                } else {
                    currentPlayerIndex++;
                    players.remove(rmpindexforp1-1);
                    rmpindexforp2--;
                    rmpindexforp3--;
                    rmpindexforp4--;
                }
                hideThisPlayerDiceBg(1);
                for(Piece p : getPiecesByColor(player1color)) {
                    p.piece.setVisibility(GONE);
                }
                p1exitbox.setImageDrawable(getExitBoxByColor(player1color));
                p1exitbox.setVisibility(View.VISIBLE);
                if (teamBadge3 != null) { teamBadge3.setVisibility(GONE); }
                break;
            case 2:
                rmp2bg.setAlpha(0.5f);
                rmpp2removeicon.setOnClickListener(null);
                if(currentPlayerIndex==(rmpindexforp2-1)) {
                    players.remove(rmpindexforp2-1);
                    rmpindexforp3--;
                    rmpindexforp4--;
                    switchPlayers();
                } else {
                    currentPlayerIndex++;
                    players.remove(rmpindexforp2-1);
                    rmpindexforp3--;
                    rmpindexforp4--;
                }
                hideThisPlayerDiceBg(2);
                for(Piece p : getPiecesByColor(player2color)) {
                    p.piece.setVisibility(GONE);
                }
                p2exitbox.setImageDrawable(getExitBoxByColor(player2color));
                p2exitbox.setVisibility(View.VISIBLE);
                if (teamBadge1 != null) { teamBadge1.setVisibility(GONE); }
                break;
            case 3:
                rmp3bg.setAlpha(0.5f);
                rmpp3removeicon.setOnClickListener(null);
                if(currentPlayerIndex==(rmpindexforp3-1)) {
                    players.remove(rmpindexforp3-1);
                    rmpindexforp4--;
                    switchPlayers();
                } else {
                    currentPlayerIndex++;
                    players.remove(rmpindexforp3-1);
                    rmpindexforp4--;
                }
                hideThisPlayerDiceBg(3);
                for(Piece p : getPiecesByColor(player3color)) {
                    p.piece.setVisibility(GONE);
                }
                p3exitbox.setImageDrawable(getExitBoxByColor(player3color));
                p3exitbox.setVisibility(View.VISIBLE);
                if (teamBadge2 != null) { teamBadge2.setVisibility(GONE); }
                break;
            case 4:
                rmp4bg.setAlpha(0.5f);
                rmpp4removeicon.setOnClickListener(null);
                if(currentPlayerIndex==(rmpindexforp4-1)) {
                    players.remove(rmpindexforp4-1);
                    switchPlayers();
                } else {
                    currentPlayerIndex++;
                    players.remove(rmpindexforp4-1);
                }
                hideThisPlayerDiceBg(4);
                for(Piece p : getPiecesByColor(player4color)) {
                    p.piece.setVisibility(GONE);
                }
                p4exitbox.setImageDrawable(getExitBoxByColor(player4color));
                p4exitbox.setVisibility(View.VISIBLE);
                if (teamBadge4 != null) { teamBadge4.setVisibility(GONE); }
                break;
        }

        if(players.size()==2) {
            menuremoveplayersbtn.setVisibility(GONE);
        }

    }

    private Drawable getExitBoxByColor(String color) {
        switch (color)
        {
            case "red":
                return ResourcesCompat.getDrawable(getResources(),R.drawable.redexitbox,null);
            case "blue":
                return ResourcesCompat.getDrawable(getResources(),R.drawable.blueexitbox,null);
            case "green":
                return ResourcesCompat.getDrawable(getResources(),R.drawable.greenexitbox,null);
            case "yellow":
                return ResourcesCompat.getDrawable(getResources(),R.drawable.yellowexitbox,null);
        }
        return ResourcesCompat.getDrawable(getResources(),R.drawable.redexitbox,null);
    }

    void addPiecesToRmpLayout(String color,String name,int index) {
        switch (index) {
            case 1:
                rmpp1piece.setImageDrawable(getPieceDrawableByColor(color));
                rmpp1name.setText(name);
                break;
            case 2:
                rmpp2piece.setImageDrawable(getPieceDrawableByColor(color));
                rmpp2name.setText(name);
                break;
            case 3:
                rmpp3piece.setImageDrawable(getPieceDrawableByColor(color));
                rmpp3name.setText(name);
                break;
            case 4:
                rmpp4piece.setImageDrawable(getPieceDrawableByColor(color));
                rmpp4name.setText(name);
                break;
        }
    }


    void switchPlayers()
    {
        if (players == null || players.isEmpty()) {
            return;
        }
        if (currentPlayerIndex >= players.size()) {
            currentPlayerIndex = 0;
        }
        Player currentPlayer = players.get(currentPlayerIndex);
        currentPlayerPosition = currentPlayer.getPosition();
        currentPlayerColor = currentPlayer.getColor();
        currentPlayerSelectedIndex = currentPlayer.getIndex();
        currentPlayerName = currentPlayer.name;
        if (d != null) {
            if (d.diceHandler != null && d.rollFinishRunnable != null) {
                d.diceHandler.removeCallbacks(d.rollFinishRunnable);
            }
            d.isRolling = false;
            isDiceMovableExtraChance = false;
            d.isDiceClickable = !currentPlayer.isBot;
        }
        currentPlayer.setActive();
        moveDice(currentPlayerPosition);
        if(currentPlayer.isBot) {
            hintArrow.setVisibility(GONE);
            globalHandler.postDelayed(() -> d.roll(), 250);
        } else {
            hintArrow.setVisibility(View.VISIBLE);
        }

        if(currentPlayerIndex>=(players.size()-1)) { currentPlayerIndex = 0; } else { currentPlayerIndex++; }
    }

    void moveDice(int position)
    {
        switch(position)
        {
            case 1:
                moveToTopLeft();
                break;
            case 2:
                moveToTopRight();
                break;
            case 3:
                moveToBottomLeft();
                break;
            case 4:
                moveToBottomRight();
                break;
        }
    }

    private void createPieces(String color, int position,String playername,boolean isBot) {
        if(nop==2) {
            if(players.size()==0)
            { players.add(new Player(position, color, playername, isBot, 0)); }
            else
            { players.add(new Player(position, color, playername, isBot, 2)); }
        }else {
            players.add(new Player(position, color, playername, isBot, players.size()));
            addPiecesToRmpLayout(color,getPlayerNameByPosition(position).getText().toString(),players.size());
        }
        float pos[][];
        int sPos[] = {39,0,26,13};
        switch (position) {case 1: pos = pos1; break; case 2: pos = pos2; break; case 3: pos = pos3; break; case 4: pos = pos4; break; default: pos = new float[4][2]; }
        switch (color) {
            case "red":
                rp.add(new Piece("red", redpiece1, findViewById(R.id.red1activecircle), findViewById(R.id.imageView6), findViewById(R.id.imageView7),  sPos[position - 1], pos[0][0], pos[0][1],isBot));
                rp.add(new Piece("red", redpiece2, findViewById(R.id.red2activecircle), findViewById(R.id.imageView62), findViewById(R.id.imageView72),  sPos[position - 1], pos[1][0], pos[1][1],isBot));
                rp.add(new Piece("red", redpiece3, findViewById(R.id.red3activecircle), findViewById(R.id.imageView63), findViewById(R.id.imageView73),  sPos[position - 1], pos[2][0], pos[2][1],isBot));
                rp.add(new Piece("red", redpiece4, findViewById(R.id.red4activecircle), findViewById(R.id.imageView64), findViewById(R.id.imageView74),  sPos[position - 1], pos[3][0], pos[3][1],isBot));
                break;
            case "green":
                gp.add(new Piece("green", greenpiece1, findViewById(R.id.green1activecircle), findViewById(R.id.imageView51), findViewById(R.id.imageView81),  sPos[position - 1], pos[0][0], pos[0][1],isBot));
                gp.add(new Piece("green", greenpiece2, findViewById(R.id.green2activecircle), findViewById(R.id.imageView52), findViewById(R.id.imageView82),  sPos[position - 1], pos[1][0], pos[1][1],isBot));
                gp.add(new Piece("green", greenpiece3, findViewById(R.id.green3activecircle), findViewById(R.id.imageView53), findViewById(R.id.imageView83),  sPos[position - 1], pos[2][0], pos[2][1],isBot));
                gp.add(new Piece("green", greenpiece4, findViewById(R.id.green4activecircle), findViewById(R.id.imageView54), findViewById(R.id.imageView84),  sPos[position - 1], pos[3][0], pos[3][1],isBot));
                break;
            case "blue":
                bp.add(new Piece("blue", bluepiece1, findViewById(R.id.blue1activecircle), findViewById(R.id.imageView41), findViewById(R.id.imageView91),  sPos[position - 1], pos[0][0], pos[0][1],isBot));
                bp.add(new Piece("blue", bluepiece2, findViewById(R.id.blue2activecircle), findViewById(R.id.imageView42), findViewById(R.id.imageView92),  sPos[position - 1], pos[1][0], pos[1][1],isBot));
                bp.add(new Piece("blue", bluepiece3, findViewById(R.id.blue3activecircle), findViewById(R.id.imageView43), findViewById(R.id.imageView93),  sPos[position - 1], pos[2][0], pos[2][1],isBot));
                bp.add(new Piece("blue", bluepiece4, findViewById(R.id.blue4activecircle), findViewById(R.id.imageView44), findViewById(R.id.imageView94),  sPos[position - 1], pos[3][0], pos[3][1],isBot));
                break;
            case "yellow":
                yp.add(new Piece("yellow", yellowpiece1, findViewById(R.id.yellow1activecircle), findViewById(R.id.imageView31), findViewById(R.id.imageView101),  sPos[position - 1], pos[0][0], pos[0][1],isBot));
                yp.add(new Piece("yellow", yellowpiece2, findViewById(R.id.yellow2activecircle), findViewById(R.id.imageView32), findViewById(R.id.imageView102),  sPos[position - 1], pos[1][0], pos[1][1],isBot));
                yp.add(new Piece("yellow", yellowpiece3, findViewById(R.id.yellow3activecircle), findViewById(R.id.imageView33), findViewById(R.id.imageView103),  sPos[position - 1], pos[2][0], pos[2][1],isBot));
                yp.add(new Piece("yellow", yellowpiece4, findViewById(R.id.yellow4activecircle), findViewById(R.id.imageView34), findViewById(R.id.imageView104),  sPos[position - 1], pos[3][0], pos[3][1],isBot));
                break;
        }
    }

    View getStepBubble(int n)
    {
        switch (n)
        {
            case 1:
                return step1;
            case 2:
                return step2;
            case 3:
                return step3;
            case 4:
                return step4;
            case 5:
                return step5;
            case 6:
                return step6;
        }
        return step1;
    }

    void initViews()
    {
        sharedPreferences = getSharedPreferences("LudoModUser",MODE_PRIVATE);

        botwins= sharedPreferences.getInt("botwins",0);
        botloses=sharedPreferences.getInt("botloses",0);
        ((TextView)findViewById(R.id.userwins)).setText((botwins+""));
        ((TextView)findViewById(R.id.userloses)).setText((botloses+""));

        isSoundOn = sharedPreferences.getBoolean("sound",true);
        isMusicOn = sharedPreferences.getBoolean("music",false);

        completeBackground = findViewById(R.id.activitybg);
        displayMetrics = getResources().getDisplayMetrics();
        dpHeight = displayMetrics.heightPixels/displayMetrics.density;
        dpWidth = displayMetrics.widthPixels/displayMetrics.density;
        pxHeight = displayMetrics.heightPixels-getStatusBarHeight();
        pxWidth = computeBoardWidthPx(displayMetrics.widthPixels, (int) pxHeight);
        ludoBoard = findViewById(R.id.imageView);
        red1activecircle = findViewById(R.id.red1activecircle);
        red2activecircle = findViewById(R.id.red2activecircle);
        red3activecircle = findViewById(R.id.red3activecircle);
        red4activecircle = findViewById(R.id.red4activecircle);
        redHomeBlink = findViewById(R.id.imageView3);
        redpiece1 = findViewById(R.id.redpiece1);
        redpiece2 = findViewById(R.id.redpiece2);
        redpiece3 = findViewById(R.id.redpiece3);
        redpiece4 = findViewById(R.id.redpiece4);

        greenpiece1 = findViewById(R.id.greenpiece1);
        greenpiece2 = findViewById(R.id.greenpiece2);
        greenpiece3 = findViewById(R.id.greenpiece3);
        greenpiece4 = findViewById(R.id.greenpiece4);

        bluepiece1 = findViewById(R.id.bluepiece1);
        bluepiece2 = findViewById(R.id.bluepiece2);
        bluepiece3 = findViewById(R.id.bluepiece3);
        bluepiece4 = findViewById(R.id.bluepiece4);

        yellowpiece1 = findViewById(R.id.yellowpiece1);
        yellowpiece2 = findViewById(R.id.yellowpiece2);
        yellowpiece3 = findViewById(R.id.yellowpiece3);
        yellowpiece4 = findViewById(R.id.yellowpiece4);

        // player names 1 to 4
        playername1 = findViewById(R.id.pname1);
        playername2 = findViewById(R.id.pname2);
        playername3 = findViewById(R.id.pname3);
        playername4 = findViewById(R.id.pname4);

        teamBadge1 = findViewById(R.id.teamBadge1);
        teamBadge2 = findViewById(R.id.teamBadge2);
        teamBadge3 = findViewById(R.id.teamBadge3);
        teamBadge4 = findViewById(R.id.teamBadge4);

        mainDiceImageView = findViewById(R.id.maindiceimageview);
        hintArrow = findViewById(R.id.hintarrowleft);

        crownIndex1 = findViewById(R.id.winnercrownindex1);
        crownIndex2 = findViewById(R.id.winnercrownindex2);
        crownIndex3 = findViewById(R.id.winnercrownindex3);
        crownIndex4 = findViewById(R.id.winnercrownindex4);

        // ingame menu items
        ingamemenubtn = findViewById(R.id.ingamemenubtn);
        ingamemenuitemslayout = findViewById(R.id.ingamemenuitemslayout);
        menuremoveplayersbtn = findViewById(R.id.rmpitemmenu);
        menuexitbtn = findViewById(R.id.exititemmenu);

        // ingame exitlayout views
        quitgamelayout = findViewById(R.id.ingamequitlayout);
        ingameyesbtn = findViewById(R.id.ingamequitlayoutyesbtn);
        ingamenobtn = findViewById(R.id.ingamequitlayoutnobtn);
        ingamesoundbtn = findViewById(R.id.ingamequitlayoutsoundbtn);
        ingamemusicbtn = findViewById(R.id.ingamequitlayoutmusicbtn);

        //in game rmplayout
        ingamermplayout = findViewById(R.id.ingamermplayout);
        rmp1bg = findViewById(R.id.rmp1);
        rmp2bg = findViewById(R.id.rmp2);
        rmp3bg = findViewById(R.id.rmp3);
        rmp4bg = findViewById(R.id.rmp4);
        rmpp1piece = findViewById(R.id.rmp1piece);
        rmpp2piece = findViewById(R.id.rmp2piece);
        rmpp3piece = findViewById(R.id.rmp3piece);
        rmpp4piece = findViewById(R.id.rmp4piece);
        rmpp1removeicon = findViewById(R.id.rmp1btn);
        rmpp2removeicon = findViewById(R.id.rmp2btn);
        rmpp3removeicon = findViewById(R.id.rmp3btn);
        rmpp4removeicon = findViewById(R.id.rmp4btn);
        rmpbackbtn = findViewById(R.id.rmpbackbtn);
        rmpmenubtn = findViewById(R.id.rmpmenubtn);
        rmpp1name = findViewById(R.id.rmp1name);
        rmpp2name = findViewById(R.id.rmp2name);
        rmpp3name = findViewById(R.id.rmp3name);
        rmpp4name = findViewById(R.id.rmp4name);


        //in gmae rmp sublayout confirmrmplayout
        confirmrmplayout = findViewById(R.id.confirmrmplayout);
        selectedrmppiece = findViewById(R.id.confirmremovepieceview);
        confirmrmpyesbtn = findViewById(R.id.confirmrmpyesbtn);
        confirmrmpnobtn = findViewById(R.id.confirmrmpnobtn);

        // players exit boxes
        p1exitbox = findViewById(R.id.p1exitbox);
        p2exitbox = findViewById(R.id.p2exitbox);
        p3exitbox = findViewById(R.id.p3exitbox);
        p4exitbox = findViewById(R.id.p4exitbox);

        // congratulaions layout

        congratulationslayout = findViewById(R.id.congratulationsscreen);

        congratsmenubtn = findViewById(R.id.congratsscreenmenubtn);
        congratssoundbtn = findViewById(R.id.congratsscreensoundbtn);
        congratssharebtn = findViewById(R.id.congratssharebtn);
        congratsreplaybtn = findViewById(R.id.congratsscreenreplaybtn);

        winnerlistp1layout = findViewById(R.id.winnerpositionlayout1);
        winnerlistp2layout = findViewById(R.id.winnerpositionlayout2);
        winnerlistp3layout = findViewById(R.id.winnerpositionlayout3);
        winnerlistp4layout = findViewById(R.id.winnerpositionlayout4);

        wlistcrown1 = findViewById(R.id.winnerliscrown1);
        wlistcrown2 = findViewById(R.id.winnerliscrown2);
        wlistcrown3 = findViewById(R.id.winnerliscrown3);
        wlistcrown4 = findViewById(R.id.winnerliscrown4);
        wlistpiece1 = findViewById(R.id.winnerlistp1);
        wlistpiece2 = findViewById(R.id.winnerlistp2);
        wlistpiece3 = findViewById(R.id.winnerlistp3);
        wlistpiece4 = findViewById(R.id.winnerlistp4);
        wlistwinorlose1 = findViewById(R.id.winorlose1);
        wlistwinorlose2 = findViewById(R.id.winorlose2);
        wlistwinorlose3 = findViewById(R.id.winorlose3);
        wlistwinorlose4 = findViewById(R.id.winorlose4);

        wlistname1 = findViewById(R.id.winnerlistpname1);
        wlistname2 = findViewById(R.id.winnerlistpname2);
        wlistname3 = findViewById(R.id.winnerlistpname3);
        wlistname4 = findViewById(R.id.winnerlistpname4);

        gameStartImageView = findViewById(R.id.gamestartimageview);

        pos1 = new float[4][2];
        pos2 = new float[4][2];
        pos3 = new float[4][2];
        pos4 = new float[4][2];

        onePercentWidth = (float) pxWidth/100;
        onePercentHeight = (float) pxHeight/100;

        players = new ArrayList<>();

        rp = new ArrayList<>();
        gp = new ArrayList<>();
        bp = new ArrayList<>();
        yp = new ArrayList<>();

        safeSpots = new HashSet<>();

        safeSpots.add(0);safeSpots.add(8);safeSpots.add(13);safeSpots.add(21);safeSpots.add(26);safeSpots.add(34);safeSpots.add(39);safeSpots.add(47);

        step1 = findViewById(R.id.step1);
        step2 = findViewById(R.id.step2);
        step3 = findViewById(R.id.step3);
        step4 = findViewById(R.id.step4);
        step5 = findViewById(R.id.step5);
        step6 = findViewById(R.id.step6);

        blockSize = (float) (pxWidth * 0.0667);
        int boxSize = Math.max(16, Math.round(blockSize * 0.74f));
        sizeOfBox = Math.round((boxSize - blockSize) * 0.5f);

        RelativeLayout.LayoutParams stepsParams = new RelativeLayout.LayoutParams(boxSize, boxSize);
        step1.setLayoutParams(stepsParams);
        step2.setLayoutParams(stepsParams);
        step3.setLayoutParams(stepsParams);
        step4.setLayoutParams(stepsParams);
        step5.setLayoutParams(stepsParams);
        step6.setLayoutParams(stepsParams);


        redCircle = AppCompatResources.getDrawable(this,R.drawable.red_circle_shaded);
        greenCircle = AppCompatResources.getDrawable(this,R.drawable.green_circle_shaded);
        blueCircle = AppCompatResources.getDrawable(this,R.drawable.blue_circle_shaded);
        yellowCircle = AppCompatResources.getDrawable(this,R.drawable.yellow_circle_shaded);

        wBlocks52 = new int[] {52, 53, 54, 55, 56, 57};
        wBlocks58 = new int[] {58, 59, 60, 61, 62, 63};
        wBlocks64 = new int[] {64, 65, 66, 67, 68, 69};
        wBlocks70 = new int[] {70, 71, 72, 73, 74, 75};

        diceRollSound = MediaPlayer.create(this, R.raw.diceroll);
        stepSound = MediaPlayer.create(this, R.raw.step);

        if(isSoundOn) {
            ingamesoundbtn.setImageDrawable(ResourcesCompat.getDrawable(getResources(),R.drawable.soundon,null));
            congratssoundbtn.setImageDrawable(ResourcesCompat.getDrawable(getResources(),R.drawable.soundon,null));
        } else { ingamesoundbtn.setImageDrawable(ResourcesCompat.getDrawable(getResources(),R.drawable.soundoff,null));
            congratssoundbtn.setImageDrawable(ResourcesCompat.getDrawable(getResources(),R.drawable.soundoff,null));}

        if(isMusicOn) {
            ingamemusicbtn.setImageDrawable(ResourcesCompat.getDrawable(getResources(),R.drawable.musicon,null));
        } else { ingamemusicbtn.setImageDrawable(ResourcesCompat.getDrawable(getResources(),R.drawable.musicoff,null)); }


        editText = findViewById(R.id.editTextNumber);

        View boardContainer = findViewById(R.id.relativeLayout);
        if (boardContainer != null && boardContainer.getLayoutParams() != null) {
            boardContainer.getLayoutParams().width = (int) pxWidth;
            boardContainer.getLayoutParams().height = (int) pxWidth;
            boardContainer.requestLayout();
        }
        View boardOuterBorder = findViewById(R.id.boardOuterBorder);
        if (boardOuterBorder != null && boardOuterBorder.getLayoutParams() != null) {
            int borderPadPx = Math.max(3, Math.round(displayMetrics.density * 2.0f));
            boardOuterBorder.getLayoutParams().width = (int) pxWidth + (borderPadPx * 2);
            boardOuterBorder.getLayoutParams().height = (int) pxWidth + (borderPadPx * 2);
            boardOuterBorder.requestLayout();
        }
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(((int)(pxWidth)),((int)(pxWidth)));
        ludoBoard.setLayoutParams(layoutParams);

        dicePadMetrics = computeDicePadMetrics((int) pxWidth);
        applyDicePadLayoutMetrics(dicePadMetrics);

        if (ingamemenubtn != null && ingamemenubtn.getLayoutParams() instanceof ConstraintLayout.LayoutParams) {
            ConstraintLayout.LayoutParams menuLps = (ConstraintLayout.LayoutParams) ingamemenubtn.getLayoutParams();
            int btnSize = Math.max(40, Math.round(displayMetrics.widthPixels * 0.080f));
            menuLps.width = btnSize;
            menuLps.height = btnSize;
            menuLps.setMarginStart(Math.max(12, Math.round(displayMetrics.widthPixels * 0.025f)));
            menuLps.bottomMargin = Math.max(16, Math.round(displayMetrics.heightPixels * 0.028f));
            ingamemenubtn.setScaleType(ImageView.ScaleType.FIT_CENTER);
            ingamemenubtn.setLayoutParams(menuLps);
        }
    }

    private void applyProportionalTokenDimensions(
            int containerW,
            int containerH,
            int pinW,
            int pinH,
            int ringSize,
            int ringTopMargin
    ) {
        int[][] tokenViewIds = new int[][]{
                {R.id.redpiece1, R.id.imageView7, R.id.red1activecircle, R.id.imageView6},
                {R.id.redpiece2, R.id.imageView72, R.id.red2activecircle, R.id.imageView62},
                {R.id.redpiece3, R.id.imageView73, R.id.red3activecircle, R.id.imageView63},
                {R.id.redpiece4, R.id.imageView74, R.id.red4activecircle, R.id.imageView64},
                {R.id.greenpiece1, R.id.imageView81, R.id.green1activecircle, R.id.imageView51},
                {R.id.greenpiece2, R.id.imageView82, R.id.green2activecircle, R.id.imageView52},
                {R.id.greenpiece3, R.id.imageView83, R.id.green3activecircle, R.id.imageView53},
                {R.id.greenpiece4, R.id.imageView84, R.id.green4activecircle, R.id.imageView54},
                {R.id.bluepiece1, R.id.imageView91, R.id.blue1activecircle, R.id.imageView41},
                {R.id.bluepiece2, R.id.imageView92, R.id.blue2activecircle, R.id.imageView42},
                {R.id.bluepiece3, R.id.imageView93, R.id.blue3activecircle, R.id.imageView43},
                {R.id.bluepiece4, R.id.imageView94, R.id.blue4activecircle, R.id.imageView44},
                {R.id.yellowpiece1, R.id.imageView101, R.id.yellow1activecircle, R.id.imageView31},
                {R.id.yellowpiece2, R.id.imageView102, R.id.yellow2activecircle, R.id.imageView32},
                {R.id.yellowpiece3, R.id.imageView103, R.id.yellow3activecircle, R.id.imageView33},
                {R.id.yellowpiece4, R.id.imageView104, R.id.yellow4activecircle, R.id.imageView34}
        };
        for (int[] ids : tokenViewIds) {
            View container = findViewById(ids[0]);
            if (container != null && container.getLayoutParams() != null) {
                container.getLayoutParams().width = containerW;
                container.getLayoutParams().height = containerH;
                container.requestLayout();
            }
            View standRing = findViewById(ids[1]);
            if (standRing != null && standRing.getLayoutParams() instanceof ConstraintLayout.LayoutParams) {
                ConstraintLayout.LayoutParams lp = (ConstraintLayout.LayoutParams) standRing.getLayoutParams();
                lp.width = ringSize;
                lp.height = ringSize;
                lp.topMargin = ringTopMargin;
                standRing.setLayoutParams(lp);
            }
            View activeRing = findViewById(ids[2]);
            if (activeRing != null && activeRing.getLayoutParams() instanceof ConstraintLayout.LayoutParams) {
                ConstraintLayout.LayoutParams lp = (ConstraintLayout.LayoutParams) activeRing.getLayoutParams();
                lp.width = ringSize;
                lp.height = ringSize;
                lp.topMargin = ringTopMargin;
                activeRing.setLayoutParams(lp);
            }
            View pinIcon = findViewById(ids[3]);
            if (pinIcon != null && pinIcon.getLayoutParams() instanceof ConstraintLayout.LayoutParams) {
                ConstraintLayout.LayoutParams lp = (ConstraintLayout.LayoutParams) pinIcon.getLayoutParams();
                lp.width = pinW;
                lp.height = pinH;
                pinIcon.setLayoutParams(lp);
            }
        }
    }

    private void applyDicePadLayoutMetrics(DicePadMetrics m) {
        if (m == null) {
            return;
        }
        applySingleDicePadLayout(R.id.tleftdicebg, R.id.tleftpieceimage, true, true, m);
        applySingleDicePadLayout(R.id.trightdicebg, R.id.trightpieceimage, false, true, m);
        applySingleDicePadLayout(R.id.bleftdicebg, R.id.bleftpieceimage, true, false, m);
        applySingleDicePadLayout(R.id.brightdicebg, R.id.brightpieceimage, false, false, m);

        if (mainDiceImageView != null && mainDiceImageView.getLayoutParams() instanceof ConstraintLayout.LayoutParams) {
            ConstraintLayout.LayoutParams diceLps = (ConstraintLayout.LayoutParams) mainDiceImageView.getLayoutParams();
            diceLps.width = m.diceWidthPx;
            diceLps.height = m.diceHeightPx;
            diceLps.bottomMargin = m.diceBottomMarginPx;
            diceLps.setMarginEnd(m.diceInnerHorizontalMarginPx);
            diceLps.setMarginStart(0);
            mainDiceImageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
            mainDiceImageView.setLayoutParams(diceLps);
        }
        if (hintArrow != null && hintArrow.getLayoutParams() instanceof ConstraintLayout.LayoutParams) {
            ConstraintLayout.LayoutParams arrowLps = (ConstraintLayout.LayoutParams) hintArrow.getLayoutParams();
            arrowLps.width = m.hintArrowSizePx;
            arrowLps.height = m.hintArrowSizePx;
            arrowLps.setMarginStart(m.hintArrowGapPx);
            arrowLps.setMarginEnd(0);
            hintArrow.setScaleType(ImageView.ScaleType.FIT_CENTER);
            hintArrow.setLayoutParams(arrowLps);
        }
    }

    private void applySingleDicePadLayout(int padId, int pinId, boolean isLeft, boolean isTop, DicePadMetrics m) {
        View pad = findViewById(padId);
        if (pad != null && pad.getLayoutParams() instanceof ConstraintLayout.LayoutParams) {
            ConstraintLayout.LayoutParams padLps = (ConstraintLayout.LayoutParams) pad.getLayoutParams();
            padLps.width = m.padWidthPx;
            padLps.height = m.padHeightPx;
            if (isLeft) {
                padLps.setMarginStart(m.padHorizontalInsetPx);
            } else {
                padLps.setMarginEnd(m.padHorizontalInsetPx);
            }
            if (isTop) {
                padLps.bottomMargin = m.padVerticalGapPx;
            } else {
                padLps.topMargin = m.padVerticalGapPx;
            }
            pad.setLayoutParams(padLps);
        }
        ImageView pin = findViewById(pinId);
        if (pin != null && pin.getLayoutParams() instanceof ConstraintLayout.LayoutParams) {
            ConstraintLayout.LayoutParams pinLps = (ConstraintLayout.LayoutParams) pin.getLayoutParams();
            pinLps.width = m.pinWidthPx;
            pinLps.height = m.pinHeightPx;
            if (isLeft) {
                pinLps.setMarginStart(m.pinOuterMarginPx);
                pinLps.setMarginEnd(0);
            } else {
                pinLps.setMarginEnd(m.pinOuterMarginPx);
                pinLps.setMarginStart(0);
            }
            pin.setScaleType(ImageView.ScaleType.FIT_CENTER);
            pin.setLayoutParams(pinLps);
        }
    }

    private void syncActiveBoardNameVisibility() {
        playername1.setVisibility(View.INVISIBLE);
        playername2.setVisibility(View.INVISIBLE);
        playername3.setVisibility(View.INVISIBLE);
        playername4.setVisibility(View.INVISIBLE);
        if (players == null) {
            return;
        }
        for (Player pl : players) {
            TextView tv = getPlayerNameByPosition(pl.getPosition());
            if (tv != null) {
                tv.setVisibility(View.VISIBLE);
            }
        }
    }

    private void configureTeamUpBadges() {
        int badgeSize = Math.max(22, Math.round((float) pxWidth * 0.068f));
        int innerNear = Math.round((float) pxWidth * 0.354f - (badgeSize / 2f));
        int innerFar = Math.round((float) pxWidth * 0.646f - (badgeSize / 2f));

        for (Player pl : players) {
            TeamBadgeView badge = getTeamBadgeByPosition(pl.getPosition());
            if (badge == null) {
                continue;
            }
            String col = pl.getColor() != null ? pl.getColor().toLowerCase() : "";
            boolean isTeamA = "blue".equals(col) || "green".equals(col);
            String teamLetter = isTeamA ? "A" : "B";
            int partnerFillColor;
            int partnerOutlineColor = Color.parseColor("#141414");
            switch (col) {
                case "blue":
                    partnerFillColor = LudoBoardView.COLOR_GREEN;
                    break;
                case "green":
                    partnerFillColor = LudoBoardView.COLOR_BLUE;
                    break;
                case "red":
                    partnerFillColor = LudoBoardView.COLOR_YELLOW;
                    break;
                case "yellow":
                default:
                    partnerFillColor = LudoBoardView.COLOR_RED;
                    break;
            }

            RelativeLayout.LayoutParams lp = new RelativeLayout.LayoutParams(badgeSize, badgeSize);
            int leftMargin;
            int topMargin;
            float rotation;
            switch (pl.getPosition()) {
                case 1:
                    leftMargin = innerNear;
                    topMargin = innerNear;
                    rotation = 135f;
                    break;
                case 2:
                    leftMargin = innerFar;
                    topMargin = innerNear;
                    rotation = -135f;
                    break;
                case 3:
                    leftMargin = innerNear;
                    topMargin = innerFar;
                    rotation = 45f;
                    break;
                case 4:
                default:
                    leftMargin = innerFar;
                    topMargin = innerFar;
                    rotation = -45f;
                    break;
            }
            lp.leftMargin = leftMargin;
            lp.topMargin = topMargin;
            badge.setLayoutParams(lp);
            badge.configure(teamLetter, partnerFillColor, partnerOutlineColor, rotation);
            badge.setVisibility(View.VISIBLE);
        }
    }

    private TeamBadgeView getTeamBadgeByPosition(int position) {
        switch (position) {
            case 1:
                return teamBadge1;
            case 2:
                return teamBadge2;
            case 3:
                return teamBadge3;
            case 4:
                return teamBadge4;
            default:
                return null;
        }
    }

    void initializeAnimatorSets() {
        animatorSets = new AnimatorSet[6];

        for (int i = 0; i < animatorSets.length; i++) {
            View v = getStepBubble(i+1);
            animatorSets[i] = createAnimatorSet(v);
            animatorSets[i].addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    super.onAnimationEnd(animation);
                    v.setVisibility(View.INVISIBLE);
                }
            });
        }
    }

    void showStep(int viewIndex,String color, float x, float y) {
        if (animatorSets == null || animatorSets.length != 6) {
            initializeAnimatorSets();
        }

        View view = null;
        view = getStepBubble(viewIndex);

        if (view != null) {
            view.animate().cancel();
            view.setAlpha(1.0f);
            view.setBackground(getColorDrawable(color));
            view.setTranslationX(x-sizeOfBox);
            view.setTranslationY(y-sizeOfBox);

            AnimatorSet animatorSet = animatorSets[viewIndex - 1];
            if (animatorSet != null && animatorSet.isRunning()) {
                animatorSet.cancel();
            }
            view.setVisibility(View.VISIBLE);
            animatorSet.start();
        }
    }

    private AnimatorSet createAnimatorSet(View view) {
        AnimatorSet animatorSet = new AnimatorSet();

        float initialScale = 0.18f;
        float finalScale = 0.90f;

        PropertyValuesHolder scaleX = PropertyValuesHolder.ofFloat(View.SCALE_X, initialScale, finalScale);
        PropertyValuesHolder scaleY = PropertyValuesHolder.ofFloat(View.SCALE_Y, initialScale, finalScale);
        ObjectAnimator scaleAnimator = ObjectAnimator.ofPropertyValuesHolder(view, scaleX, scaleY);
        scaleAnimator.setDuration(220);

        ObjectAnimator alphaAnimator = ObjectAnimator.ofFloat(view, View.ALPHA, 0.95f, 0.0f);
        alphaAnimator.setDuration(270);

        animatorSet.playTogether(scaleAnimator, alphaAnimator);

        return animatorSet;
    }

    Drawable getColorDrawable(String color)
    {
        switch (color)
        {
            case "red":
                return redCircle;
            case "green":
                return greenCircle;
            case "blue":
                return blueCircle;
            case "yellow":
                return yellowCircle;
        }
        return redCircle;
    }

    void setFullScreen() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                WindowInsetsController insetsController = getWindow().getInsetsController();
                if (insetsController != null) {
                    insetsController.hide(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars());
                    insetsController.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                }
            } else {
                getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
                View dview = getWindow().getDecorView();
                int uiOptions = View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
                dview.setSystemUiVisibility(uiOptions);
            }
        } catch (Throwable ignored) {
        }
    }

    float getNavHeight()
    {
        Resources resources = getResources();
        int resourceId = resources.getIdentifier("navigation_bar_height", "dimen", "android");
        if (resourceId > 0) {
            return resources.getDimensionPixelSize(resourceId);
        }
        return 0;
    }

    public float getStatusBarHeight() {
        int result = 0;
        int resourceId = getResources().getIdentifier("status_bar_height", "dimen", "android");
        if (resourceId > 0) {
            result = getResources().getDimensionPixelSize(resourceId);
        }
        return result;
    }

    @Override
    protected void onResume() {
        super.onResume();
        setFullScreen();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            setFullScreen();
        }
    }

    private void anchorMainDiceToPad(int padId, boolean alignInnerEnd)
    {
        DicePadMetrics m = (dicePadMetrics != null) ? dicePadMetrics : computeDicePadMetrics((int) pxWidth);
        ConstraintLayout.LayoutParams lps = (ConstraintLayout.LayoutParams) mainDiceImageView.getLayoutParams();
        lps.leftToLeft = ConstraintLayout.LayoutParams.UNSET;
        lps.rightToRight = ConstraintLayout.LayoutParams.UNSET;
        lps.topToTop = ConstraintLayout.LayoutParams.UNSET;
        lps.topToBottom = ConstraintLayout.LayoutParams.UNSET;
        lps.bottomToTop = ConstraintLayout.LayoutParams.UNSET;
        lps.bottomToBottom = padId;
        lps.topMargin = 0;
        lps.bottomMargin = m.diceBottomMarginPx;
        if (alignInnerEnd) {
            lps.startToStart = ConstraintLayout.LayoutParams.UNSET;
            lps.endToEnd = padId;
            lps.leftMargin = 0;
            lps.rightMargin = m.diceInnerHorizontalMarginPx;
            lps.setMarginStart(0);
            lps.setMarginEnd(m.diceInnerHorizontalMarginPx);
        } else {
            lps.startToStart = padId;
            lps.endToEnd = ConstraintLayout.LayoutParams.UNSET;
            lps.leftMargin = m.diceInnerHorizontalMarginPx;
            lps.rightMargin = 0;
            lps.setMarginStart(m.diceInnerHorizontalMarginPx);
            lps.setMarginEnd(0);
        }
        mainDiceImageView.setLayoutParams(lps);
        ViewCompat.setElevation(mainDiceImageView, 24f);
        mainDiceImageView.bringToFront();
        mainDiceImageView.requestLayout();

        ConstraintLayout.LayoutParams arrowLps = (ConstraintLayout.LayoutParams) hintArrow.getLayoutParams();
        arrowLps.leftToRight = ConstraintLayout.LayoutParams.UNSET;
        arrowLps.rightToLeft = ConstraintLayout.LayoutParams.UNSET;
        arrowLps.topToTop = padId;
        arrowLps.bottomToBottom = padId;
        if (alignInnerEnd) {
            arrowLps.endToStart = ConstraintLayout.LayoutParams.UNSET;
            arrowLps.startToEnd = padId;
            arrowLps.leftMargin = m.hintArrowGapPx;
            arrowLps.rightMargin = 0;
            arrowLps.setMarginStart(m.hintArrowGapPx);
            arrowLps.setMarginEnd(0);
            hintArrow.setRotation(0);
        } else {
            arrowLps.startToEnd = ConstraintLayout.LayoutParams.UNSET;
            arrowLps.endToStart = padId;
            arrowLps.leftMargin = 0;
            arrowLps.rightMargin = m.hintArrowGapPx;
            arrowLps.setMarginStart(0);
            arrowLps.setMarginEnd(m.hintArrowGapPx);
            hintArrow.setRotation(180);
        }
        hintArrow.setLayoutParams(arrowLps);
        ViewCompat.setElevation(hintArrow, 20f);
        hintArrow.requestLayout();
    }

    void moveToTopLeft()
    {
        anchorMainDiceToPad(R.id.tleftdicebg, true);
    }

    void moveToTopRight()
    {
        anchorMainDiceToPad(R.id.trightdicebg, false);
    }

    void moveToBottomRight()
    {
        anchorMainDiceToPad(R.id.brightdicebg, false);
    }

    void moveToBottomLeft()
    {
        anchorMainDiceToPad(R.id.bleftdicebg, true);
    }

    int[] getWinnerBlocks(int n)
    {
        switch (n)
        {
            case 0:
                return wBlocks52;
            case 11:
                return wBlocks58;
            case 24:
                return wBlocks64;
            case 37:
                return wBlocks70;
            default:
                return wBlocks52;
        }
    }

    public static final long RAPID_TAP_INTERVAL_MS = 600L;
    public static final int RAPID_TAP_THRESHOLD = 5;

    public static int updateRapidTapCount(int currentTapCount, long lastTapTimeMs, long currentTapTimeMs) {
        if (lastTapTimeMs > 0L && (currentTapTimeMs - lastTapTimeMs) >= 0L && (currentTapTimeMs - lastTapTimeMs) <= RAPID_TAP_INTERVAL_MS) {
            return currentTapCount + 1;
        }
        return 1;
    }

    public static int updateColorRapidTapCount(int currentTapCount, String lastTappedColor, String currentTappedColor, long lastTapTimeMs, long currentTapTimeMs) {
        if (currentTappedColor == null || currentTappedColor.isEmpty()) {
            return 0;
        }
        if (currentTappedColor.equals(lastTappedColor)) {
            return updateRapidTapCount(currentTapCount, lastTapTimeMs, currentTapTimeMs);
        }
        return 1;
    }

    public static String resolveRapidDiceTapColor(
            boolean isRolling,
            String activeRollColor,
            String currentTurnColor,
            String lastTappedColor,
            long lastTapTimeMs,
            long nowMs,
            boolean isCurrentTurnBot
    ) {
        if (isRolling && activeRollColor != null && !activeRollColor.isEmpty()) {
            return activeRollColor;
        }
        boolean withinRapidBurst = lastTapTimeMs > 0L
                && (nowMs - lastTapTimeMs) >= 0L
                && (nowMs - lastTapTimeMs) <= RAPID_TAP_INTERVAL_MS;
        if (withinRapidBurst
                && isCurrentTurnBot
                && lastTappedColor != null
                && !lastTappedColor.isEmpty()
                && lastTappedColor.equals(activeRollColor)) {
            return lastTappedColor;
        }
        return currentTurnColor;
    }

    public static boolean shouldForceSix(int rapidTapCount) {
        // Direct forced-6 on rapid taps is disabled; 5 instant taps silently lock the winner color permanently once per match
        return false;
    }

    public static int resolveDiceValue(int randomRoll, boolean isBot, boolean forceSixOnRoll, int rapidTapCount) {
        return (randomRoll >= 1 && randomRoll <= 6) ? randomRoll : 1;
    }

    public static String tryLockWinnerColor(String currentLockedColor, String tappedColor, int rapidTapCount, boolean isBot) {
        if (currentLockedColor != null && !currentLockedColor.isEmpty()) {
            return currentLockedColor;
        }
        if (!isBot && tappedColor != null && !tappedColor.isEmpty() && rapidTapCount >= RAPID_TAP_THRESHOLD) {
            return tappedColor;
        }
        return null;
    }

    public static boolean isSameTeamColor(String colorA, String colorB) {
        if (colorA == null || colorB == null) {
            return false;
        }
        if (colorA.equals(colorB)) {
            return true;
        }
        boolean aRedYellow = colorA.equals("red") || colorA.equals("yellow");
        boolean bRedYellow = colorB.equals("red") || colorB.equals("yellow");
        if (aRedYellow && bRedYellow) {
            return true;
        }
        boolean aBlueGreen = colorA.equals("blue") || colorA.equals("green");
        boolean bBlueGreen = colorB.equals("blue") || colorB.equals("green");
        return aBlueGreen && bBlueGreen;
    }

    public static boolean isFavoredColor(String candidateColor, String lockedWinnerColor, int gameType) {
        if (candidateColor == null || lockedWinnerColor == null || lockedWinnerColor.isEmpty()) {
            return false;
        }
        if (candidateColor.equals(lockedWinnerColor)) {
            return true;
        }
        if (gameType == 2) {
            return isSameTeamColor(candidateColor, lockedWinnerColor);
        }
        return false;
    }

    public static int selectSmartFairRoll(
            int randomRoll,
            boolean isFavoredPlayer,
            int[] playerPieceSteps,
            int completedPieces,
            int favoredCompletedPieces,
            int gameType,
            int consecutiveSixes
    ) {
        int normalized = (randomRoll >= 1 && randomRoll <= 6) ? randomRoll : 1;
        int pantaValue = (gameType == 3) ? 1 : 4;

        if (isFavoredPlayer) {
            boolean anyAlive = false;
            boolean anyInBase = false;
            int homeFinishRoll = -1;
            for (int steps : playerPieceSteps) {
                if (steps == -1) {
                    anyInBase = true;
                } else if (steps >= 0 && steps < 56) {
                    anyAlive = true;
                    int needed = 56 - steps;
                    if (needed >= 1 && needed <= 6
                            && (needed != 6 || consecutiveSixes < 2)
                            && !doesRollAllowSameColorOverlap(needed, playerPieceSteps)) {
                        homeFinishRoll = needed;
                    }
                }
            }
            if (homeFinishRoll != -1) {
                return homeFinishRoll;
            }
            if (!anyAlive && anyInBase && consecutiveSixes < 2) {
                return 6;
            }
            int baseRoll = (normalized == 6 && consecutiveSixes >= 2) ? 4 : normalized;
            return resolveNoSameColorOverlapRoll(
                    baseRoll,
                    playerPieceSteps,
                    consecutiveSixes >= 2 ? 1 : 0,
                    0,
                    0,
                    0,
                    null,
                    null,
                    normalized
            );
        } else {
            // Opponent player: allow completing non-final pieces freely; only block the final match-winning piece
            boolean mustBlockCompletion = (gameType == 3) || (completedPieces >= pantaValue - 1);

            if (!mustBlockCompletion) {
                int baseRoll = (normalized == 6 && consecutiveSixes >= 2) ? 4 : normalized;
                return resolveNoSameColorOverlapRoll(
                        baseRoll,
                        playerPieceSteps,
                        consecutiveSixes >= 2 ? 1 : 0,
                        0,
                        0,
                        0,
                        null,
                        null,
                        normalized
                );
            }

            boolean[] blockedWinFaces = new boolean[7];
            int bestRoll = normalized;
            int bestScore = Integer.MIN_VALUE;
            for (int cand = 1; cand <= 6; cand++) {
                int score = (cand == normalized) ? 50 : 15;
                if (cand == 6 && consecutiveSixes >= 1) {
                    score -= 5000;
                }
                if (doesRollAllowSameColorOverlap(cand, playerPieceSteps)) {
                    score -= 10000;
                }
                for (int steps : playerPieceSteps) {
                    if (steps >= 0 && steps < 56) {
                        int next = steps + cand;
                        if (next == 56) {
                            blockedWinFaces[cand] = true;
                            score -= 500000;
                        }
                    }
                }
                if (score > bestScore) {
                    bestScore = score;
                    bestRoll = cand;
                }
            }
            return resolveNoSameColorOverlapRoll(
                    bestRoll,
                    playerPieceSteps,
                    consecutiveSixes,
                    0,
                    0,
                    0,
                    null,
                    blockedWinFaces,
                    normalized
            );
        }
    }

    private boolean isThreatenedByEnemyAtBlock(int block, String pieceColor) {
        return isThreatenedByEnemyAtBlock(block, pieceColor, false);
    }

    private boolean isThreatenedByEnemyAtBlock(int block, String pieceColor, boolean includeArrivingOwnToken) {
        if (block < 0 || block > 51 || safeSpots.contains(block)) {
            return false;
        }
        int existingOwn = countLiveTokensOfSideOnBlock(block, pieceColor);
        int mySideCount = includeArrivingOwnToken ? (existingOwn + 1) : Math.max(1, existingOwn);
        for (Player pl : players) {
            String enemyColor = pl.getColor();
            if (enemyColor.equals(pieceColor) || (gametype == 2 && isSameTeamColor(enemyColor, pieceColor))) {
                continue;
            }
            int enemySideCountAfterArrival = countLiveTokensOfSideOnBlock(block, enemyColor) + 1;
            if (!canSideCaptureEnemySide(enemySideCountAfterArrival, mySideCount)) {
                continue;
            }
            for (Piece ep : getPiecesByColor(enemyColor)) {
                if (ep.isAlive && !ep.hasCompletedItsPurpose && ep.numberOfSteps <= 50) {
                    int dist = (block - ep.currBlock + 52) % 52;
                    if (dist >= 1 && dist <= 6 && ep.numberOfSteps + dist <= 50) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean hasUnprotectedEnemyAtBlock(int block, String moverColor, boolean onlyNonFavoredTargets) {
        if (block < 0 || block > 51 || safeSpots.contains(block)) {
            return false;
        }
        int moverSideCountAfterArrival = countLiveTokensOfSideOnBlock(block, moverColor) + 1;
        for (Player pl : players) {
            String otherColor = pl.getColor();
            if (otherColor.equals(moverColor) || (gametype == 2 && isSameTeamColor(otherColor, moverColor))) {
                continue;
            }
            if (onlyNonFavoredTargets && d != null && isFavoredColor(otherColor, d.lockedWinnerColor, gametype)) {
                continue;
            }
            int enemySideCount = countLiveTokensOfSideOnBlock(block, otherColor);
            if (!canSideCaptureEnemySide(moverSideCountAfterArrival, enemySideCount)) {
                continue;
            }
            for (Piece ep : getPiecesByColor(otherColor)) {
                if (ep.isAlive && !ep.hasCompletedItsPurpose && ep.currBlock == block) {
                    return true;
                }
            }
        }
        return false;
    }

    public static String formatTeamBoardLabel(String color, String rawName) {
        String teamTag = ("blue".equalsIgnoreCase(color) || "green".equalsIgnoreCase(color))
                ? "Team A"
                : "Team B";
        if (rawName == null) {
            return teamTag;
        }
        String trimmed = rawName.trim();
        if (trimmed.isEmpty()
                || trimmed.matches("(?i)^p[1-4]$")
                || trimmed.matches("(?i)^player\\s*[1-4a-d]$")) {
            return teamTag;
        }
        if (trimmed.toLowerCase().startsWith("team a") || trimmed.toLowerCase().startsWith("team b")) {
            return trimmed;
        }
        return teamTag + " - " + trimmed;
    }

    public static boolean canAllowFavoredTokenCut(
            int gameType,
            int favoredTimesCut,
            int favoredTokenSteps,
            int favoredActiveAndCompletedCount,
            int favoredRemainingSteps,
            int minOpponentRemainingSteps,
            boolean opponentNearWin,
            boolean isFinalWinningToken
    ) {
        if (favoredTokenSteps < 0 || favoredTokenSteps > 50) {
            return false;
        }
        // Only protect a locked winner token in a genuine final-piece endgame crisis:
        // when the opponent is on their final winning token and cutting would leave the locked winner far behind.
        if (opponentNearWin && isFinalWinningToken && favoredRemainingSteps > minOpponentRemainingSteps + 24) {
            return false;
        }
        int minSafeActive = (gameType == 2) ? 2 : 1;
        if (opponentNearWin && favoredActiveAndCompletedCount <= minSafeActive && favoredTokenSteps >= 40) {
            return false;
        }
        if (gameType == 3) {
            if (opponentNearWin && favoredTokenSteps >= 38) {
                return false;
            }
            return favoredTimesCut < 3 && favoredTokenSteps <= 50;
        }
        // Allow cuts throughout the entire match (early, mid, and late game on all outer track steps 0..50)
        // so opponents never feel blocked from cutting locked winner tokens even after multiple cuts.
        int maxAllowedCuts = (gameType == 2) ? 14 : 10;
        return favoredTimesCut < maxAllowedCuts;
    }

    private boolean isSafeForOpponentToCutFavoredPiece(Piece fp) {
        if (d == null || d.lockedWinnerColor == null || fp == null || !fp.isAlive || fp.hasCompletedItsPurpose) {
            return false;
        }
        int pantaValue = (gametype == 3) ? 1 : 4;
        int favoredActiveAndCompleted = 0;
        int favoredRem = 0;
        int minOpponentRem = 9999;
        boolean opponentNearWin = false;

        if (gametype == 2) {
            String[] allColors = {"blue", "green", "red", "yellow"};
            int favTotalRem = 0;
            int oppTotalRem = 0;
            int oppTeamCompleted = 0;
            int maxOppSteps = 0;
            for (String col : allColors) {
                boolean fav = isFavoredColor(col, d.lockedWinnerColor, gametype);
                List<Piece> colPieces = getPiecesByColor(col);
                if (colPieces == null || colPieces.isEmpty()) {
                    continue;
                }
                int comp = 0;
                int rem = 0;
                for (Piece p : colPieces) {
                    if (p.hasCompletedItsPurpose || p.numberOfSteps >= 56 || p.isThisPlayerWon) {
                        comp++;
                        if (fav) {
                            favoredActiveAndCompleted++;
                        }
                    } else if (p.isAlive) {
                        if (fav) {
                            favoredActiveAndCompleted++;
                        } else if (p.numberOfSteps > maxOppSteps) {
                            maxOppSteps = p.numberOfSteps;
                        }
                        rem += Math.max(1, 56 - p.numberOfSteps);
                    } else {
                        rem += 62;
                    }
                }
                if (fav) {
                    favTotalRem += rem;
                } else {
                    oppTotalRem += rem;
                    oppTeamCompleted += comp;
                }
            }
            favoredRem = favTotalRem / 2;
            minOpponentRem = oppTotalRem / 2;
            opponentNearWin = (oppTeamCompleted >= 6)
                    || (oppTeamCompleted >= 5 && maxOppSteps >= 38)
                    || (minOpponentRem <= 52);
        } else {
            for (Player pl : players) {
                String col = pl.getColor();
                boolean fav = isFavoredColor(col, d.lockedWinnerColor, gametype);
                int comp = 0;
                int maxSteps = 0;
                int rem = (gametype == 3) ? 999 : 0;
                for (Piece p : getPiecesByColor(col)) {
                    int pRem;
                    if (p.hasCompletedItsPurpose || p.numberOfSteps >= 56) {
                        comp++;
                        if (fav) {
                            favoredActiveAndCompleted++;
                        }
                        pRem = 0;
                    } else if (p.isAlive) {
                        if (fav) {
                            favoredActiveAndCompleted++;
                        }
                        pRem = Math.max(1, 56 - p.numberOfSteps);
                        if (p.numberOfSteps > maxSteps) {
                            maxSteps = p.numberOfSteps;
                        }
                    } else {
                        pRem = 62;
                    }
                    if (gametype == 3) {
                        if (pRem < rem) {
                            rem = pRem;
                        }
                    } else {
                        rem += pRem;
                    }
                }
                if (fav) {
                    if (rem > favoredRem) {
                        favoredRem = rem;
                    }
                } else {
                    if (rem < minOpponentRem) {
                        minOpponentRem = rem;
                    }
                    if ((gametype == 3 && maxSteps >= 38)
                            || (gametype != 3 && comp >= pantaValue - 1)
                            || (gametype != 3 && comp >= pantaValue - 2 && maxSteps >= 42)) {
                        opponentNearWin = true;
                    }
                }
            }
        }
        return canAllowFavoredTokenCut(
                gametype,
                d.favoredTimesCut,
                fp.numberOfSteps,
                favoredActiveAndCompleted,
                favoredRem,
                minOpponentRem,
                opponentNearWin,
                false
        );
    }

    private int getMaxUnprotectedEnemyStepsAtBlock(int block, String moverColor, boolean onlyNonFavoredTargets) {
        if (block < 0 || block > 51 || safeSpots.contains(block)) {
            return -1;
        }
        int moverSideCountAfterArrival = countLiveTokensOfSideOnBlock(block, moverColor) + 1;
        int maxEnemySteps = -1;
        for (Player pl : players) {
            String otherColor = pl.getColor();
            if (otherColor.equals(moverColor) || (gametype == 2 && isSameTeamColor(otherColor, moverColor))) {
                continue;
            }
            if (onlyNonFavoredTargets && d != null && isFavoredColor(otherColor, d.lockedWinnerColor, gametype)) {
                continue;
            }
            int enemySideCount = countLiveTokensOfSideOnBlock(block, otherColor);
            if (!canSideCaptureEnemySide(moverSideCountAfterArrival, enemySideCount)) {
                continue;
            }
            for (Piece ep : getPiecesByColor(otherColor)) {
                if (ep.isAlive && !ep.hasCompletedItsPurpose && ep.currBlock == block) {
                    if (ep.numberOfSteps > maxEnemySteps) {
                        maxEnemySteps = ep.numberOfSteps;
                    }
                }
            }
        }
        return maxEnemySteps;
    }

    private int evaluateFavoredPieceAtBlockForOpponentCut(
            int block,
            String attackerColor,
            boolean opponentNearWin,
            boolean isFinalWinningToken,
            int favoredActiveAndCompletedCount,
            int favoredRemainingSteps,
            int minOpponentRemainingSteps
    ) {
        if (d == null || d.lockedWinnerColor == null || block < 0 || block > 51 || safeSpots.contains(block)) {
            return 0;
        }
        int attackerSideCountAfterArrival = countLiveTokensOfSideOnBlock(block, attackerColor) + 1;
        int favoredSideCount = countLiveTokensOfSideOnBlock(block, d.lockedWinnerColor);
        if (!canSideCaptureEnemySide(attackerSideCountAfterArrival, favoredSideCount)) {
            return 0;
        }
        int status = 0;
        String[] allColors = {"red", "green", "blue", "yellow"};
        for (String col : allColors) {
            if (isFavoredColor(col, d.lockedWinnerColor, gametype)) {
                List<Piece> fPieces = getPiecesByColor(col);
                if (fPieces != null) {
                    for (Piece fp : fPieces) {
                        if (fp.isAlive && !fp.hasCompletedItsPurpose && fp.currBlock == block) {
                            boolean safeToCut = canAllowFavoredTokenCut(
                                    gametype,
                                    d.favoredTimesCut,
                                    fp.numberOfSteps,
                                    favoredActiveAndCompletedCount,
                                    favoredRemainingSteps,
                                    minOpponentRemainingSteps,
                                    opponentNearWin,
                                    isFinalWinningToken
                            );
                            if (!safeToCut) {
                                return -1;
                            }
                            status = 1;
                        }
                    }
                }
            }
        }
        return status;
    }

    private boolean isThreatenedByFavoredAtBlock(int block) {
        if (d == null || d.lockedWinnerColor == null || block < 0 || block > 51 || safeSpots.contains(block)) {
            return false;
        }
        String[] allColors = {"red", "green", "blue", "yellow"};
        for (String col : allColors) {
            if (isFavoredColor(col, d.lockedWinnerColor, gametype)) {
                List<Piece> fPieces = getPiecesByColor(col);
                if (fPieces != null) {
                    for (Piece fp : fPieces) {
                        if (fp.isAlive && !fp.hasCompletedItsPurpose && fp.numberOfSteps <= 50) {
                            int dist = (block - fp.currBlock + 52) % 52;
                            if (dist >= 1 && dist <= 6 && fp.numberOfSteps + dist <= 50) {
                                return true;
                            }
                        }
                    }
                }
            }
        }
        return false;
    }

    private boolean wouldMovingExposeTeammateOnDeparture(Piece p) {
        if (p == null || !p.isAlive || p.hasCompletedItsPurpose) {
            return false;
        }
        int block = p.currBlock;
        if (block < 0 || block > 51 || safeSpots.contains(block)) {
            return false;
        }
        int remainingAllies = countLiveTokensOfSideOnBlock(block, p.colour) - 1;
        if (remainingAllies <= 0) {
            return false;
        }
        String[] allColors = {"red", "green", "blue", "yellow"};
        for (String enemyColor : allColors) {
            if (enemyColor.equals(p.colour) || (gametype == 2 && isSameTeamColor(p.colour, enemyColor))) {
                continue;
            }
            int enemyCount = countLiveTokensOfSideOnBlock(block, enemyColor);
            if (shouldCutRemainingAlliesOnDeparture(block, remainingAllies, enemyCount, safeSpots)) {
                return true;
            }
        }
        return false;
    }

    private int countRecentOccurrences(String rollColor, int candidateRoll) {
        if (d == null || rollColor == null || rollColor.isEmpty()) {
            return 0;
        }
        List<Integer> recent = d.recentRollsByColor.get(rollColor);
        if (recent == null || recent.isEmpty()) {
            return 0;
        }
        int count = 0;
        for (int v : recent) {
            if (v == candidateRoll) {
                count++;
            }
        }
        return count;
    }

    private int[] extractPieceSteps(List<Piece> pieces) {
        if (pieces == null || pieces.isEmpty()) {
            return new int[0];
        }
        int[] steps = new int[pieces.size()];
        for (int i = 0; i < pieces.size(); i++) {
            Piece p = pieces.get(i);
            if (p == null || p.hasCompletedItsPurpose || p.isThisPlayerWon || p.numberOfSteps >= 56) {
                steps[i] = 56;
            } else if (!p.isAlive) {
                steps[i] = -1;
            } else {
                steps[i] = Math.max(0, p.numberOfSteps);
            }
        }
        return steps;
    }

    private int[] buildRecentCountsByFace(String rollColor) {
        int[] counts = new int[7];
        for (int face = 1; face <= 6; face++) {
            counts[face] = countRecentOccurrences(rollColor, face);
        }
        return counts;
    }

    private boolean wouldPieceLandOnSameColorToken(Piece movingPiece, int roll, List<Piece> sameColorPieces) {
        if (movingPiece == null || sameColorPieces == null || roll < 1 || roll > 6) {
            return false;
        }
        int targetStep;
        if (!movingPiece.isAlive) {
            if (roll != 6) {
                return false;
            }
            targetStep = 0;
        } else {
            targetStep = movingPiece.numberOfSteps + roll;
            if (targetStep >= 56) {
                return false;
            }
        }
        for (Piece other : sameColorPieces) {
            if (other == null || other == movingPiece || !other.isAlive || other.hasCompletedItsPurpose || other.isThisPlayerWon) {
                continue;
            }
            if (other.numberOfSteps == targetStep) {
                return true;
            }
        }
        return false;
    }

    private int getTurnsSinceLastSixForColor(String rollColor) {
        if (d == null || rollColor == null || rollColor.isEmpty()) {
            return 0;
        }
        Integer turns = d.turnsSinceLastSixByColor.get(rollColor);
        return turns != null ? turns : 0;
    }

    private int recordAndReturnRoll(int chosenRoll, boolean isFavored, String rollColor) {
        if (d != null) {
            if (rollColor != null && !rollColor.isEmpty()) {
                Integer prev = d.lastRollByColor.get(rollColor);
                Integer secondPrev = d.secondLastRollByColor.get(rollColor);
                d.thirdLastRollByColor.put(rollColor, secondPrev != null ? secondPrev : 0);
                d.secondLastRollByColor.put(rollColor, prev != null ? prev : 0);
                d.lastRollByColor.put(rollColor, chosenRoll);

                List<Integer> recent = d.recentRollsByColor.get(rollColor);
                if (recent == null) {
                    recent = new ArrayList<>();
                    d.recentRollsByColor.put(rollColor, recent);
                }
                recent.add(chosenRoll);
                while (recent.size() > 5) {
                    recent.remove(0);
                }

                int prevTurnsSinceSix = getTurnsSinceLastSixForColor(rollColor);
                d.turnsSinceLastSixByColor.put(rollColor, chosenRoll == 6 ? 0 : (prevTurnsSinceSix + 1));
            }
            if (isFavored) {
                d.secondLastFavoredRoll = d.lastFavoredRoll;
                d.lastFavoredRoll = chosenRoll;
                d.turnsSinceFavoredCut++;
                if (chosenRoll == 6) {
                    d.turnsSinceLastFavoredSix = 0;
                } else {
                    d.turnsSinceLastFavoredSix++;
                }
            } else {
                d.secondLastOpponentRoll = d.lastOpponentRoll;
                d.lastOpponentRoll = chosenRoll;
                d.opponentTurnsSinceCutFavored++;
                if (chosenRoll == 6) {
                    d.turnsSinceLastOpponentSix = 0;
                } else {
                    d.turnsSinceLastOpponentSix++;
                }
            }
        }
        return chosenRoll;
    }

    private int selectSmartBoardDiceRoll(int randomRoll, Player currentPlayer) {
        int normalizedRoll = (randomRoll >= 1 && randomRoll <= 6) ? randomRoll : 1;
        String turnColor = currentPlayer.getColor();
        String currentColor = getActivePieceControlColor(turnColor);
        int playerLastRoll = (d != null && d.lastRollByColor.containsKey(turnColor)) ? d.lastRollByColor.get(turnColor) : 0;
        int playerSecondLastRoll = (d != null && d.secondLastRollByColor.containsKey(turnColor)) ? d.secondLastRollByColor.get(turnColor) : 0;
        int playerThirdLastRoll = (d != null && d.thirdLastRollByColor.containsKey(turnColor)) ? d.thirdLastRollByColor.get(turnColor) : 0;
        int playerTurnsSinceSix = getTurnsSinceLastSixForColor(turnColor);

        // Normal (non-locked) matches use fair, organic, anti-loop dice with no multiple-6 streaks,
        // no exact same-color token stacking numbers, and natural 6-drought relief.
        if (d == null || d.lockedWinnerColor == null || d.lockedWinnerColor.isEmpty() || currentWinnerPosition > 1) {
            int unlockedAlive = 0;
            int unlockedBase = 0;
            List<Piece> unlockedPieces = getPiecesByColor(currentColor);
            if (unlockedPieces != null) {
                for (Piece p : unlockedPieces) {
                    if (!p.hasCompletedItsPurpose && !p.isThisPlayerWon) {
                        if (p.isAlive) {
                            unlockedAlive++;
                        } else {
                            unlockedBase++;
                        }
                    }
                }
            }
            int[] unlockedSteps = extractPieceSteps(unlockedPieces);
            int cleanRoll = resolveNaturalAntiLoopRoll(
                    normalizedRoll,
                    d != null ? d.consecutiveSixCount : 0,
                    playerLastRoll,
                    playerSecondLastRoll,
                    playerThirdLastRoll,
                    countRecentOccurrences(turnColor, normalizedRoll),
                    unlockedAlive,
                    unlockedBase,
                    playerTurnsSinceSix,
                    (int) (Math.random() * 5)
            );
            cleanRoll = resolveNoSameColorOverlapRoll(
                    cleanRoll,
                    unlockedSteps,
                    d != null ? d.consecutiveSixCount : 0,
                    playerLastRoll,
                    playerSecondLastRoll,
                    playerThirdLastRoll,
                    buildRecentCountsByFace(turnColor),
                    null,
                    (int) (Math.random() * 6)
            );
            return recordAndReturnRoll(cleanRoll, false, turnColor);
        }

        boolean isFavored = isFavoredColor(currentColor, d.lockedWinnerColor, gametype);
        int pantaValue = (gametype == 3) ? 1 : 4;

        int favoredCompleted = 0;
        int favoredTeamCompleted = 0;
        int favoredActiveAndCompleted = 0;
        int favoredProgress = 0;
        int favoredRemainingSteps = 0;
        int maxOpponentCompleted = 0;
        int opponentTeamCompleted = 0;
        int maxOpponentProgress = 0;
        int minOpponentRemainingSteps = 9999;
        boolean anyOpponentAlive = false;
        boolean opponentNearWin = false;
        boolean anyOpponentOnFinalHomeStretch = false;

        if (gametype == 2) {
            String[] allColors = {"blue", "green", "red", "yellow"};
            int favTotalRem = 0;
            int favTotalProg = 0;
            int oppTotalRem = 0;
            int oppTotalProg = 0;
            int maxOppSteps = 0;
            for (String col : allColors) {
                boolean colIsFavored = isFavoredColor(col, d.lockedWinnerColor, gametype);
                List<Piece> colPieces = getPiecesByColor(col);
                if (colPieces == null || colPieces.isEmpty()) {
                    continue;
                }
                int comp = 0;
                int prog = 0;
                int remSteps = 0;
                for (Piece p : colPieces) {
                    if (p.hasCompletedItsPurpose || p.numberOfSteps >= 56 || p.isThisPlayerWon) {
                        comp++;
                        if (colIsFavored) {
                            favoredActiveAndCompleted++;
                        }
                        prog += 65;
                    } else if (p.isAlive) {
                        if (colIsFavored) {
                            favoredActiveAndCompleted++;
                        } else {
                            anyOpponentAlive = true;
                            if (p.numberOfSteps > maxOppSteps) {
                                maxOppSteps = p.numberOfSteps;
                            }
                        }
                        prog += p.numberOfSteps + 8;
                        remSteps += Math.max(1, 56 - p.numberOfSteps);
                    } else {
                        remSteps += 62;
                    }
                }
                if (colIsFavored) {
                    favoredTeamCompleted += comp;
                    if (comp > favoredCompleted) {
                        favoredCompleted = comp;
                    }
                    favTotalRem += remSteps;
                    favTotalProg += prog;
                } else {
                    opponentTeamCompleted += comp;
                    if (comp > maxOpponentCompleted) {
                        maxOpponentCompleted = comp;
                    }
                    oppTotalRem += remSteps;
                    oppTotalProg += prog;
                }
            }
            // Normalize 2-teammate totals to a single 4-piece scale (0..248) so all thresholds match seamlessly
            favoredRemainingSteps = favTotalRem / 2;
            favoredProgress = favTotalProg / 2;
            minOpponentRemainingSteps = oppTotalRem / 2;
            maxOpponentProgress = oppTotalProg / 2;
            opponentNearWin = (opponentTeamCompleted >= 6)
                    || (opponentTeamCompleted >= 5 && maxOppSteps >= 38)
                    || (minOpponentRemainingSteps <= 52);
            anyOpponentOnFinalHomeStretch = (opponentTeamCompleted >= 7 && maxOppSteps >= 50);
        } else {
            for (Player pl : players) {
                String col = pl.getColor();
                boolean colIsFavored = isFavoredColor(col, d.lockedWinnerColor, gametype);
                List<Piece> colPieces = getPiecesByColor(col);
                int comp = 0;
                int prog = 0;
                int maxSteps = 0;
                int remSteps = (gametype == 3) ? 999 : 0;
                for (Piece p : colPieces) {
                    int pRem;
                    if (p.hasCompletedItsPurpose || p.numberOfSteps >= 56) {
                        comp++;
                        if (colIsFavored) {
                            favoredActiveAndCompleted++;
                        }
                        prog += 65;
                        pRem = 0;
                    } else if (p.isAlive) {
                        if (colIsFavored) {
                            favoredActiveAndCompleted++;
                        }
                        prog += p.numberOfSteps + 8;
                        pRem = Math.max(1, 56 - p.numberOfSteps);
                        if (p.numberOfSteps > maxSteps) {
                            maxSteps = p.numberOfSteps;
                        }
                        if (!colIsFavored) {
                            anyOpponentAlive = true;
                        }
                    } else {
                        pRem = 62;
                    }
                    if (gametype == 3) {
                        if (pRem < remSteps) {
                            remSteps = pRem;
                        }
                    } else {
                        remSteps += pRem;
                    }
                }
                if (colIsFavored) {
                    if (comp > favoredCompleted) {
                        favoredCompleted = comp;
                    }
                    if (prog > favoredProgress) {
                        favoredProgress = prog;
                    }
                    if (remSteps > favoredRemainingSteps) {
                        favoredRemainingSteps = remSteps;
                    }
                } else {
                    if (comp > maxOpponentCompleted) {
                        maxOpponentCompleted = comp;
                    }
                    if (prog > maxOpponentProgress) {
                        maxOpponentProgress = prog;
                    }
                    if (remSteps < minOpponentRemainingSteps) {
                        minOpponentRemainingSteps = remSteps;
                    }
                    if ((gametype == 3 && maxSteps >= 38)
                            || (gametype != 3 && comp >= pantaValue - 1)
                            || (gametype != 3 && comp >= pantaValue - 2 && maxSteps >= 42)) {
                        opponentNearWin = true;
                    }
                    if ((gametype == 3 && maxSteps >= 50)
                            || (gametype != 3 && comp >= pantaValue - 1 && maxSteps >= 50)) {
                        anyOpponentOnFinalHomeStretch = true;
                    }
                }
            }
        }

        List<Piece> myPieces = getPiecesByColor(currentColor);
        int myCompleted = 0;
        int myProgress = 0;
        int aliveCount = 0;
        int baseCount = 0;
        int myRemainingSteps = (gametype == 3) ? 999 : 0;
        for (Piece p : myPieces) {
            int pRem;
            if (p.hasCompletedItsPurpose || p.numberOfSteps >= 56 || p.isThisPlayerWon) {
                myCompleted++;
                myProgress += 65;
                pRem = 0;
            } else if (p.isAlive) {
                aliveCount++;
                myProgress += p.numberOfSteps + 8;
                pRem = Math.max(1, 56 - p.numberOfSteps);
            } else {
                baseCount++;
                pRem = 62;
            }
            if (gametype == 3) {
                if (pRem < myRemainingSteps) {
                    myRemainingSteps = pRem;
                }
            } else {
                myRemainingSteps += pRem;
            }
        }

        int effectiveFavoredRem = (gametype == 2) ? favoredRemainingSteps : myRemainingSteps;
        boolean isEmergencyCatchUp = opponentNearWin
                || (gametype == 3 && minOpponentRemainingSteps <= 32 && myRemainingSteps > minOpponentRemainingSteps + 10)
                || (gametype != 3 && minOpponentRemainingSteps <= 125 && effectiveFavoredRem > minOpponentRemainingSteps + 24)
                || (gametype != 3 && maxOpponentCompleted >= 2 && effectiveFavoredRem > minOpponentRemainingSteps + 36);

        int[] mySteps = extractPieceSteps(myPieces);
        int[] recentCounts = buildRecentCountsByFace(turnColor);

        if (isFavored) {
            if (aliveCount == 0 && baseCount > 0) {
                boolean shouldOpenNow = (normalizedRoll == 6)
                        || opponentNearWin
                        || isEmergencyCatchUp
                        || (d.favoredTurnsWithoutOpen >= 3)
                        || (d.favoredTurnsWithoutOpen >= 2 && (anyOpponentAlive || d.favoredNeedsReopenAfterCut) && Math.random() < 0.45);
                if (d.consecutiveSixCount == 0 && shouldOpenNow) {
                    d.favoredTurnsWithoutOpen = 0;
                    d.favoredNeedsReopenAfterCut = false;
                    return recordAndReturnRoll(6, true, turnColor);
                }
                d.favoredTurnsWithoutOpen++;
                int safeWaitRoll = (normalizedRoll == 6 && d.consecutiveSixCount >= 1)
                        ? (1 + (int) (Math.random() * 5))
                        : normalizedRoll;
                return recordAndReturnRoll(safeWaitRoll, true, turnColor);
            }
            d.favoredTurnsWithoutOpen = 0;

            // Normal early & mid-game play: preserve genuine uniform 1..6 randomness (zero dice doubt),
            // never hand out a perfect number to sit two same-color tokens on the same square,
            // with smooth invisible pace matching when falling behind.
            if (!isEmergencyCatchUp) {
                // 1. After a token was cut, wait at least 3 turns before offering a subtle reopen assist,
                // or relieve an extended 6-drought when locked winner has <= 1 live token (only if start square is clear).
                if (!doesRollAllowSameColorOverlap(6, mySteps)
                        && ((d.favoredNeedsReopenAfterCut
                        && baseCount > 0
                        && d.consecutiveSixCount == 0
                        && d.turnsSinceFavoredCut >= 3
                        && d.turnsSinceLastFavoredSix >= 3
                        && Math.random() < 0.28)
                        || (shouldGrantSixDroughtRelief(true, aliveCount, baseCount, d.turnsSinceLastFavoredSix, d.consecutiveSixCount)
                        && (d.turnsSinceLastFavoredSix >= 10 || Math.random() < 0.38)))) {
                    d.favoredNeedsReopenAfterCut = false;
                    return recordAndReturnRoll(6, true, turnColor);
                }
                if (normalizedRoll == 6 && baseCount > 0 && !doesRollAllowSameColorOverlap(6, mySteps)) {
                    d.favoredNeedsReopenAfterCut = false;
                }

                // 2. Subtle home-stretch finish assist so locked winner converts home-column tokens cleanly without stalling.
                boolean isFavoredFinalToken = (gametype == 3)
                        || (gametype == 2 && favoredTeamCompleted >= 7)
                        || (gametype != 2 && myCompleted >= pantaValue - 1);
                double overshootFinishChance = isFavoredFinalToken ? 0.55 : 0.36;
                for (Piece p : myPieces) {
                    if (p.isAlive && !p.hasCompletedItsPurpose && p.numberOfSteps >= 50 && p.numberOfSteps < 56) {
                        int exactHomeRoll = 56 - p.numberOfSteps;
                        boolean wouldOvershoot = (p.numberOfSteps + normalizedRoll > 56);
                        boolean trailingOpponent = (effectiveFavoredRem > minOpponentRemainingSteps + 6);
                        if (exactHomeRoll >= 1 && exactHomeRoll <= 6
                                && (exactHomeRoll != 6 || d.consecutiveSixCount == 0)
                                && !doesRollAllowSameColorOverlap(exactHomeRoll, mySteps)
                                && ((wouldOvershoot && Math.random() < overshootFinishChance) || (trailingOpponent && Math.random() < 0.38))) {
                            return recordAndReturnRoll(exactHomeRoll, true, turnColor);
                        }
                    }
                }

                // 3. Smooth invisible pace recovery when trailing — avoids falling far behind while keeping 1s/2s natural.
                int naturalRoll = normalizedRoll;
                boolean needsPaceRecovery = shouldApplyMidGamePaceNudge(
                        effectiveFavoredRem,
                        minOpponentRemainingSteps,
                        d.favoredTimesCut,
                        naturalRoll
                );
                double nudgeChance = (effectiveFavoredRem > minOpponentRemainingSteps + 24) ? 0.52 : 0.36;
                if (needsPaceRecovery && Math.random() < nudgeChance) {
                    int[] strideCandidates = (Math.random() < 0.5) ? new int[]{5, 4, 3} : new int[]{4, 5, 3};
                    for (int sc : strideCandidates) {
                        if (sc == playerLastRoll || doesRollAllowSameColorOverlap(sc, mySteps)) {
                            continue;
                        }
                        boolean validNonCuttingMove = false;
                        boolean cutsAnyEnemy = false;
                        for (Piece p : myPieces) {
                            if (p.isAlive && canPieceLegallyAdvance(p, sc)) {
                                validNonCuttingMove = true;
                                if (p.numberOfSteps + sc <= 50) {
                                    int tBlock = (p.startPosition + p.numberOfSteps + sc) % 52;
                                    if (getMaxUnprotectedEnemyStepsAtBlock(tBlock, currentColor, false) >= 0) {
                                        cutsAnyEnemy = true;
                                    }
                                }
                            }
                        }
                        if (validNonCuttingMove && !cutsAnyEnemy) {
                            naturalRoll = sc;
                            break;
                        }
                    }
                }

                // Prevent consecutive multiple-6 streaks, loops, and same-color token stacking numbers naturally
                int cleanFavoredRoll = resolveNaturalAntiLoopRoll(
                        naturalRoll,
                        d.consecutiveSixCount,
                        playerLastRoll,
                        playerSecondLastRoll,
                        playerThirdLastRoll,
                        countRecentOccurrences(turnColor, naturalRoll),
                        aliveCount,
                        baseCount,
                        playerTurnsSinceSix,
                        (int) (Math.random() * 5)
                );
                cleanFavoredRoll = resolveNoSameColorOverlapRoll(
                        cleanFavoredRoll,
                        mySteps,
                        d.consecutiveSixCount,
                        playerLastRoll,
                        playerSecondLastRoll,
                        playerThirdLastRoll,
                        recentCounts,
                        null,
                        (int) (Math.random() * 6)
                );
                return recordAndReturnRoll(cleanFavoredRoll, true, turnColor);
            }

            // Emergency late-game comeback mode: only active when opponent is near win or locked winner is far behind.
            // Focuses purely on organic forward travel (4, 5, 3) and home completion — never sniper cuts or multiple-6 streaks.
            int[] candScores = new int[7];
            int bestCand = normalizedRoll;
            int bestScore = -100000;

            for (int cand = 1; cand <= 6; cand++) {
                if (shouldSuppressConsecutiveSix(d.consecutiveSixCount, cand)) {
                    candScores[cand] = -50000;
                    continue;
                }

                int maxPieceScore = -10000;
                int movableCount = 0;
                int jitter = (int) (Math.random() * 28);

                for (Piece p : myPieces) {
                    if (!canPieceLegallyAdvance(p, cand)) {
                        continue;
                    }
                    movableCount++;
                    int pScore = 0;

                    if (!p.isAlive && cand == 6) {
                        if (d.consecutiveSixCount == 0 && d.turnsSinceLastFavoredSix >= 2 && (aliveCount <= 1 || baseCount >= 2)) {
                            pScore = 155 + jitter;
                        } else {
                            pScore = 70 + jitter;
                        }
                    } else if (p.isAlive) {
                        int nextSteps = p.numberOfSteps + cand;
                        boolean currentlyInDanger = isThreatenedByEnemyAtBlock(p.currBlock, currentColor);

                        if (nextSteps == 56) {
                            pScore = 290 + jitter;
                        } else if (p.numberOfSteps <= 50 && nextSteps > 50) {
                            pScore = 195 + (currentlyInDanger ? 30 : 0) + jitter;
                        } else if (p.numberOfSteps > 50) {
                            pScore = 140 + cand * 4 + jitter;
                        } else {
                            int targetBlock = (p.startPosition + nextSteps) % 52;
                            boolean landsSafe = safeSpots.contains(targetBlock);
                            boolean landsInDanger = isThreatenedByEnemyAtBlock(targetBlock, currentColor, true);
                            boolean cutsEnemyOnNonNaturalRoll = (cand != normalizedRoll)
                                    && (getMaxUnprotectedEnemyStepsAtBlock(targetBlock, currentColor, false) >= 0);

                            if (cutsEnemyOnNonNaturalRoll) {
                                // Never pick a non-natural roll to cut an opponent token (eliminates sniper doubt)
                                pScore = -150 + jitter;
                            } else if (landsInDanger && p.numberOfSteps >= 36 && d.favoredTimesCut >= 2) {
                                pScore = -60 + cand;
                            } else {
                                int strideBonus = (cand == 5) ? 40 : ((cand == 4) ? 35 : (cand * 6));
                                pScore = 105 + strideBonus + (landsSafe ? 16 : 0) + (cand == normalizedRoll ? 32 : 0) + jitter;
                            }
                        }
                    }

                    if (pScore > maxPieceScore) {
                        maxPieceScore = pScore;
                    }
                }

                if (movableCount == 0) {
                    if (baseCount > 0 && cand == 6 && d.consecutiveSixCount == 0) {
                        maxPieceScore = 185;
                    } else {
                        maxPieceScore = -5000;
                    }
                }

                if (cand == 6 && d.turnsSinceLastFavoredSix < 2 && movableCount > 0 && aliveCount > 0 && cand != normalizedRoll) {
                    maxPieceScore -= 95;
                }

                if (maxPieceScore < 260) {
                    maxPieceScore -= computeRecentWindowLoopPenalty(
                            cand,
                            normalizedRoll,
                            playerLastRoll,
                            playerSecondLastRoll,
                            playerThirdLastRoll,
                            countRecentOccurrences(turnColor, cand)
                    );
                }

                if (doesRollAllowSameColorOverlap(cand, mySteps)) {
                    // Strictly avoid giving the exact number to land two same-color tokens on the same square
                    maxPieceScore -= 80000;
                }

                candScores[cand] = maxPieceScore;
                if (maxPieceScore > bestScore) {
                    bestScore = maxPieceScore;
                    bestCand = cand;
                }
            }

            if (!opponentNearWin
                    && !anyOpponentOnFinalHomeStretch
                    && !shouldSuppressConsecutiveSix(d.consecutiveSixCount, normalizedRoll)
                    && !doesRollAllowSameColorOverlap(normalizedRoll, mySteps)
                    && candScores[normalizedRoll] >= 95
                    && Math.random() < 0.55) {
                return recordAndReturnRoll(normalizedRoll, true, turnColor);
            }
            bestCand = resolveNoSameColorOverlapRoll(
                    bestCand,
                    mySteps,
                    d.consecutiveSixCount,
                    playerLastRoll,
                    playerSecondLastRoll,
                    playerThirdLastRoll,
                    recentCounts,
                    null,
                    (int) (Math.random() * 6)
            );
            return recordAndReturnRoll(bestCand, true, turnColor);
        } else {
            // Opponent turn: 100% authentic zero-doubt Ludo King feel.
            // Opponents open all 4 tokens naturally (per-player 6-drought relief), enter their home stretch freely
            // (no artificial step-50 wall), and in Team Up the first teammate can complete all 4 tokens.
            // Only the exact final match-winning step (step 56 on the final winning token) is gated.
            boolean opponentTeamReady = false;
            if (gametype == 2) {
                String oppTeammateColor = getTeammateColor(currentColor);
                opponentTeamReady = isColorAllPiecesCompleted(oppTeammateColor)
                        || ((currentColor.equals("red") || currentColor.equals("yellow"))
                                ? isredyellowreadytowin
                                : isbluegreenreadytowin);
            }

            int maxOpponentPieceSteps = 0;
            for (Piece p : myPieces) {
                if (p.isAlive && !p.hasCompletedItsPurpose && p.numberOfSteps > maxOpponentPieceSteps) {
                    maxOpponentPieceSteps = p.numberOfSteps;
                }
            }

            boolean isFinalWinningTokenForWinGate = isFinalMatchWinningToken(
                    gametype,
                    opponentTeamReady,
                    myCompleted,
                    pantaValue
            );

            boolean isFinalWinningTokenForCutCheck = isFinalWinningTokenForWinGate && maxOpponentPieceSteps >= 42;
            boolean favoredTrailing = effectiveFavoredRem > minOpponentRemainingSteps + 4;

            int[] candScores = new int[7];
            boolean[] candWinsMatch = new boolean[7];
            int bestCand = normalizedRoll;
            int bestScore = Integer.MIN_VALUE;
            int safeCutFavoredCand = -1;

            for (int cand = 1; cand <= 6; cand++) {
                int jitter = (int) (Math.random() * 28);
                int score = ((cand == normalizedRoll) ? 80 : 20) + jitter;

                // Universal no-multiple-6 rule (identical to locked winner & unlocked matches)
                if (shouldSuppressConsecutiveSix(d.consecutiveSixCount, cand)) {
                    score -= 120000;
                }

                // Strictly eliminate triple repeats (X-X-X), alternating loops (A-B-A-B), and 5-roll clustering
                score -= computeRecentWindowLoopPenalty(
                        cand,
                        normalizedRoll,
                        playerLastRoll,
                        playerSecondLastRoll,
                        playerThirdLastRoll,
                        countRecentOccurrences(turnColor, cand)
                );

                // Relieve extended per-player 6-drought when opponent has 0 live tokens so they never feel starved
                if (cand == 6 && shouldGrantSixDroughtRelief(false, aliveCount, baseCount, playerTurnsSinceSix, d.consecutiveSixCount)) {
                    score += 110;
                }

                // Never give the exact ("perfect") number to land two tokens of the same color on the same square
                boolean candOverlapsSameColor = doesRollAllowSameColorOverlap(cand, mySteps);
                if (candOverlapsSameColor) {
                    score -= 100000;
                }

                int movableForCand = 0;
                boolean candCutsFavoredSafely = false;
                boolean candHardBlocked = shouldSuppressConsecutiveSix(d.consecutiveSixCount, cand) || candOverlapsSameColor;

                for (Piece p : myPieces) {
                    if (!canPieceLegallyAdvance(p, cand)) {
                        continue;
                    }
                    movableForCand++;

                    if (p.isAlive) {
                        int nextSteps = p.numberOfSteps + cand;
                        if (isFinalWinningTokenForWinGate && nextSteps == 56) {
                            // Absolute hard win-gate: strictly prevent opponent from completing the exact final match-winning token
                            candWinsMatch[cand] = true;
                            score -= 10000000;
                            candHardBlocked = true;
                        } else if (shouldTrimOpponentFinalTokenSurge(isFinalWinningTokenForWinGate, favoredTrailing, p.numberOfSteps, cand)) {
                            // Smoothly trim big 5/6 surges on the opponent's final token so they advance with natural 1..4 moves
                            // instead of reaching step 55 early and sitting visibly stuck waiting for a 1.
                            score -= 220;
                        }

                        if (nextSteps <= 50) {
                            int targetBlock = (p.startPosition + nextSteps) % 52;
                            int cutFavoredStatus = evaluateFavoredPieceAtBlockForOpponentCut(
                                    targetBlock,
                                    currentColor,
                                    opponentNearWin,
                                    isFinalWinningTokenForCutCheck,
                                    favoredActiveAndCompleted,
                                    favoredRemainingSteps,
                                    minOpponentRemainingSteps
                            );
                            if (cutFavoredStatus == -1) {
                                // Only protect locked winner token in critical late-game crisis
                                score -= 85000;
                                candHardBlocked = true;
                            } else if (cutFavoredStatus == 1) {
                                candCutsFavoredSafely = true;
                                score += 120;
                            }
                        }
                    }
                }

                if (candCutsFavoredSafely && !candHardBlocked && !candWinsMatch[cand] && (cand != 6 || d.consecutiveSixCount == 0)) {
                    if (safeCutFavoredCand == -1
                            || cand == normalizedRoll
                            || (safeCutFavoredCand == 6 && cand != 6)) {
                        safeCutFavoredCand = cand;
                    }
                }

                boolean waitingOnHomeStretchWinGate = isFinalWinningTokenForWinGate
                        && aliveCount == 1
                        && maxOpponentPieceSteps > 50;
                if (aliveCount > 0 && movableForCand > 0) {
                    score += 35;
                } else if (aliveCount > 0 && movableForCand == 0 && !waitingOnHomeStretchWinGate) {
                    score -= 40;
                }

                candScores[cand] = score;
                if (score > bestScore) {
                    bestScore = score;
                    bestCand = cand;
                }
            }

            // Always allow natural opponent cuts when safe, with only a light organic assist if no cuts have happened yet
            if (safeCutFavoredCand != -1
                    && !candWinsMatch[safeCutFavoredCand]
                    && !doesRollAllowSameColorOverlap(safeCutFavoredCand, mySteps)
                    && candScores[safeCutFavoredCand] >= 0) {
                if (normalizedRoll == safeCutFavoredCand) {
                    return recordAndReturnRoll(safeCutFavoredCand, false, turnColor);
                }
                if (d.favoredTimesCut == 0 && d.opponentTurnsSinceCutFavored >= 6 && Math.random() < 0.24) {
                    return recordAndReturnRoll(safeCutFavoredCand, false, turnColor);
                }
            }

            // Whenever the genuine random roll is valid, non-winning, non-overlapping, and does not violate
            // no-multiple-6, anti-loop, or soft final-token surge pacing, return it directly for 100% authentic feel.
            if (!candWinsMatch[normalizedRoll]
                    && !shouldSuppressConsecutiveSix(d.consecutiveSixCount, normalizedRoll)
                    && !doesRollAllowSameColorOverlap(normalizedRoll, mySteps)
                    && candScores[normalizedRoll] >= 0) {
                return recordAndReturnRoll(normalizedRoll, false, turnColor);
            }
            bestCand = resolveNoSameColorOverlapRoll(
                    bestCand,
                    mySteps,
                    d.consecutiveSixCount,
                    playerLastRoll,
                    playerSecondLastRoll,
                    playerThirdLastRoll,
                    recentCounts,
                    candWinsMatch,
                    (int) (Math.random() * 6)
            );
            return recordAndReturnRoll(bestCand, false, turnColor);
        }
    }

    @Override
    public void onBackPressed() {
        if(quitgamelayout.getVisibility()==View.VISIBLE)
        { ingamenobtn.callOnClick(); } else
        { menuexitbtn.callOnClick(); }
    }
}