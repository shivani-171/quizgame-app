package com.example.quizgame;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import com.example.quizgame.databinding.ActivityLevelBinding;
import java.util.Random;

public class LevelActivity extends AppCompatActivity {

    private ActivityLevelBinding binding;
    private SharedPreferences prefs;
    private MediaPlayer clickSound, winSound;

    private final ActivityResultLauncher<Intent> gameLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    int earned = result.getData().getIntExtra("REWARD_COINS", 0);
                    addCoins(earned);
                    if (earned > 0) playWinSound();
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLevelBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        getWindow().setStatusBarColor(Color.TRANSPARENT);

        prefs = getSharedPreferences("QuizPrefs", MODE_PRIVATE);
        
        // clickSound = MediaPlayer.create(this, R.raw.click); // Uncomment when sound files added
        // winSound = MediaPlayer.create(this, R.raw.win);

        setupListeners();
        updateUI();
    }

    private void setupListeners() {
        binding.btnLevel1.setOnClickListener(v -> { playClickSound(); startQuiz(1); });
        binding.btnLevel2.setOnClickListener(v -> { playClickSound(); startQuiz(2); });

        binding.ivIconPuzzle.setOnClickListener(v -> { playClickSound(); gameLauncher.launch(new Intent(this, PuzzleActivity.class)); });
        binding.ivIconMemory.setOnClickListener(v -> { playClickSound(); gameLauncher.launch(new Intent(this, MemoryGameActivity.class)); });
        binding.ivIconTarget.setOnClickListener(v -> { playClickSound(); launchTargetGame(); });
        binding.ivIconWord.setOnClickListener(v -> { playClickSound(); gameLauncher.launch(new Intent(this, WordScrambleActivity.class)); });

        binding.ivSpinWheel.setOnClickListener(v -> showSpinDialog());
        binding.btnDailyChallenge.setOnClickListener(v -> startDailyChallenge());
        binding.ivLeaderboard.setOnClickListener(v -> Toast.makeText(this, "Leaderboard coming soon!", Toast.LENGTH_SHORT).show());
    }

    private void launchTargetGame() {
        Intent intent = new Intent(this, MiniGameActivity.class);
        intent.putExtra("GAME_TYPE", "target");
        gameLauncher.launch(intent);
    }

    private void showSpinDialog() {
        playClickSound();
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_result); // Reusing for speed, or create custom
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        
        TextView tvTitle = dialog.findViewById(R.id.tvResultTitle);
        tvTitle.setText("Lucky Spin 🎁");
        
        dialog.findViewById(R.id.btnPlayAgain).setOnClickListener(v -> {
            int prize = new Random().nextInt(100);
            addCoins(prize);
            Toast.makeText(this, "You won " + prize + " coins!", Toast.LENGTH_LONG).show();
            playWinSound();
            dialog.dismiss();
        });
        dialog.show();
    }

    private void startDailyChallenge() {
        playClickSound();
        Animation pulse = AnimationUtils.loadAnimation(this, R.anim.shake);
        binding.btnDailyChallenge.startAnimation(pulse);
        startQuiz(new Random().nextInt(10) + 1);
    }

    private void addCoins(int amount) {
        int currentCoins = prefs.getInt("total_coins", 0);
        prefs.edit().putInt("total_coins", currentCoins + amount).apply();
        updateUI();
    }

    private void updateUI() {
        binding.tvTotalCoins.setText(String.valueOf(prefs.getInt("total_coins", 0)));
    }

    private void playClickSound() { if (clickSound != null) clickSound.start(); }
    private void playWinSound() { if (winSound != null) winSound.start(); }

    private void startQuiz(int level) {
        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra("LEVEL_NUMBER", level);
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateUI();
    }
}
