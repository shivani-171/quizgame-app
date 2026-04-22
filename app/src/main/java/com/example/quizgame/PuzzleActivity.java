package com.example.quizgame;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.quizgame.databinding.ActivityPuzzleBinding;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PuzzleActivity extends AppCompatActivity {

    private ActivityPuzzleBinding binding;
    private List<String> tileList = new ArrayList<>();
    private Button[] buttons = new Button[9];
    private int emptyPos = 8;
    private int coinsEarned = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPuzzleBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        initPuzzle();
        binding.btnShuffle.setOnClickListener(v -> shufflePuzzle());
    }

    private void initPuzzle() {
        binding.glPuzzleGrid.removeAllViews();
        tileList.clear();
        for (int i = 1; i <= 8; i++) tileList.add(String.valueOf(i));
        tileList.add(""); // Empty tile

        for (int i = 0; i < 9; i++) {
            buttons[i] = new Button(this);
            buttons[i].setLayoutParams(new GridLayout.LayoutParams(
                    GridLayout.spec(GridLayout.UNDEFINED, 1f),
                    GridLayout.spec(GridLayout.UNDEFINED, 1f)
            ));
            buttons[i].setTextSize(24);
            buttons[i].setBackgroundColor(Color.WHITE);
            buttons[i].setTextColor(Color.BLACK);
            
            final int pos = i;
            buttons[i].setOnClickListener(v -> moveTile(pos));
            binding.glPuzzleGrid.addView(buttons[i]);
        }
        updateGrid();
    }

    private void shufflePuzzle() {
        Collections.shuffle(tileList);
        for (int i = 0; i < 9; i++) {
            if (tileList.get(i).equals("")) emptyPos = i;
        }
        updateGrid();
    }

    private void moveTile(int pos) {
        if (isAdjacent(pos, emptyPos)) {
            Collections.swap(tileList, pos, emptyPos);
            emptyPos = pos;
            updateGrid();
            checkWin();
        }
    }

    private boolean isAdjacent(int p1, int p2) {
        int r1 = p1 / 3, c1 = p1 % 3;
        int r2 = p2 / 3, c2 = p2 % 3;
        return Math.abs(r1 - r2) + Math.abs(c1 - c2) == 1;
    }

    private void updateGrid() {
        for (int i = 0; i < 9; i++) {
            buttons[i].setText(tileList.get(i));
            buttons[i].setVisibility(tileList.get(i).equals("") ? View.INVISIBLE : View.VISIBLE);
        }
    }

    private void checkWin() {
        boolean win = true;
        for (int i = 0; i < 8; i++) {
            if (!tileList.get(i).equals(String.valueOf(i + 1))) {
                win = false;
                break;
            }
        }
        if (win) {
            coinsEarned = 50;
            Toast.makeText(this, "Puzzle Solved! +50 Coins", Toast.LENGTH_LONG).show();
            finishGame();
        }
    }

    private void finishGame() {
        Intent intent = new Intent();
        intent.putExtra("REWARD_COINS", coinsEarned);
        setResult(Activity.RESULT_OK, intent);
        finish();
    }
}
