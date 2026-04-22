package com.example.quizgame;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.quizgame.databinding.ActivityWordScrambleBinding;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class WordScrambleActivity extends AppCompatActivity {

    private ActivityWordScrambleBinding binding;
    private String currentWord;
    private String scrambledWord;
    private int coinsEarned = 0;
    private int round = 1;
    private final Random random = new Random();

    private final String[] words = {"ANDROID", "STUDIO", "LAYOUT", "ACTIVITY", "WIDGET", "GRADLE", "KOTLIN", "FIREBASE"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityWordScrambleBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        nextRound();

        binding.btnCheck.setOnClickListener(v -> {
            String input = binding.etWordInput.getText().toString().toUpperCase().trim();
            if (input.equals(currentWord)) {
                coinsEarned += 20;
                Toast.makeText(this, "Correct! +20 Coins", Toast.LENGTH_SHORT).show();
                if (round < 3) {
                    round++;
                    nextRound();
                } else {
                    finishGame();
                }
            } else {
                Toast.makeText(this, "Wrong! Try again", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void nextRound() {
        binding.etWordInput.setText("");
        currentWord = words[random.nextInt(words.length)];
        scrambledWord = scramble(currentWord);
        binding.tvScrambledWord.setText(scrambledWord);
        binding.tvRound.setText("Round: " + round + "/3");
    }

    private String scramble(String word) {
        List<Character> letters = new ArrayList<>();
        for (char c : word.toCharArray()) letters.add(c);
        Collections.shuffle(letters);
        StringBuilder sb = new StringBuilder();
        for (char c : letters) sb.append(c);
        return sb.toString();
    }

    private void finishGame() {
        Intent intent = new Intent();
        intent.putExtra("REWARD_COINS", coinsEarned);
        setResult(Activity.RESULT_OK, intent);
        finish();
    }
}
