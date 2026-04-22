package com.example.quizgame;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.quizgame.databinding.ActivityMiniGameBinding;
import java.util.Random;

public class MiniGameActivity extends AppCompatActivity {

    private ActivityMiniGameBinding binding;
    private int coinsEarned = 0;
    private long timeLeftInMillis = 20000;
    private CountDownTimer gameTimer;
    private final Random random = new Random();
    private boolean isGameRunning = false;
    private final Handler spawnHandler = new Handler();
    private Runnable spawnRunnable;
    private String gameType = "target"; // Defaulting to target game

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMiniGameBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        gameType = getIntent().getStringExtra("GAME_TYPE");
        if (gameType == null) gameType = "target";

        setupGameUI();

        binding.btnPlayMini.setOnClickListener(v -> {
            binding.clStartOverlay.setVisibility(View.GONE);
            startGame();
        });

        binding.btnSkipMini.setOnClickListener(v -> finishGame());
    }

    private void setupGameUI() {
        binding.tvMiniGameTitle.setText("Tap Target Challenge");
        binding.tvStartDesc.setText("Tap the moving circles to score!\nDon't let them escape!");
        binding.clMiniGameRoot.setBackgroundResource(R.drawable.bg_sky);
    }

    private void startGame() {
        isGameRunning = true;
        coinsEarned = 0;
        timeLeftInMillis = 20000;
        binding.tvCoinsEarned.setText("0");
        binding.pbTimerMini.setMax(200);

        startTimer(timeLeftInMillis);

        spawnRunnable = new Runnable() {
            @Override
            public void run() {
                if (isGameRunning) {
                    spawnMovingTarget();
                    spawnHandler.postDelayed(this, 700 + random.nextInt(400));
                }
            }
        };
        spawnHandler.post(spawnRunnable);
    }

    private void startTimer(long millis) {
        if (gameTimer != null) gameTimer.cancel();
        
        gameTimer = new CountDownTimer(millis, 100) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeftInMillis = millisUntilFinished;
                int seconds = (int) (millisUntilFinished / 1000);
                binding.tvTimerMini.setText(seconds + "s");
                binding.pbTimerMini.setProgress((int) (millisUntilFinished / 100));
            }

            @Override
            public void onFinish() {
                endGame();
            }
        }.start();
    }

    private void spawnMovingTarget() {
        final ImageView target = new ImageView(this);
        target.setImageResource(R.drawable.bg_circle); // Using bg_circle as the target
        target.setColorFilter(0xFFFF4081); // Pinkish color
        
        int size = 120 + random.nextInt(40);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(size, size);
        target.setLayoutParams(params);
        binding.flGameArea.addView(target);

        int startY = random.nextInt(Math.max(1, binding.flGameArea.getHeight() - size));
        boolean fromLeft = random.nextBoolean();
        
        target.setY(startY);
        target.setX(fromLeft ? -size : binding.flGameArea.getWidth());
        
        float endX = fromLeft ? binding.flGameArea.getWidth() : -size;
        
        target.animate()
                .translationX(endX)
                .setDuration(1500 + random.nextInt(1000))
                .setInterpolator(new LinearInterpolator())
                .withEndAction(() -> binding.flGameArea.removeView(target))
                .start();

        target.setOnClickListener(v -> {
            if (!isGameRunning) return;
            coinsEarned += 10;
            binding.tvCoinsEarned.setText(String.valueOf(coinsEarned));
            
            target.animate().scaleX(1.5f).scaleY(1.5f).alpha(0f).setDuration(100).withEndAction(() -> {
                binding.flGameArea.removeView(target);
            }).start();
        });
    }

    private void endGame() {
        isGameRunning = false;
        spawnHandler.removeCallbacks(spawnRunnable);
        binding.flGameArea.removeAllViews();
        showFinalResult();
    }

    private void showFinalResult() {
        Toast.makeText(this, "Time's Up! Coins: " + coinsEarned, Toast.LENGTH_LONG).show();
        new Handler().postDelayed(this::finishGame, 1500);
    }

    private void finishGame() {
        if (gameTimer != null) gameTimer.cancel();
        spawnHandler.removeCallbacks(spawnRunnable);
        Intent resultIntent = new Intent();
        resultIntent.putExtra("REWARD_COINS", coinsEarned);
        setResult(Activity.RESULT_OK, resultIntent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (gameTimer != null) gameTimer.cancel();
        spawnHandler.removeCallbacks(spawnRunnable);
    }
}
