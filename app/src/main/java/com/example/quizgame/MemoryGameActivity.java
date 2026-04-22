package com.example.quizgame;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.quizgame.databinding.ActivityMemoryGameBinding;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MemoryGameActivity extends AppCompatActivity {

    private ActivityMemoryGameBinding binding;
    private List<String> cardValues;
    private Button firstCard, secondCard;
    private boolean isBusy = false;
    private int pairsFound = 0;
    private int coinsEarned = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMemoryGameBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupGame();
    }

    private void setupGame() {
        cardValues = new ArrayList<>();
        String[] icons = {"🍎", "🍌", "🍇", "🍒", "🍓", "🍍"};
        for (String icon : icons) {
            cardValues.add(icon);
            cardValues.add(icon);
        }
        Collections.shuffle(cardValues);

        for (int i = 0; i < cardValues.size(); i++) {
            Button card = new Button(this);
            card.setLayoutParams(new GridLayout.LayoutParams(
                    GridLayout.spec(GridLayout.UNDEFINED, 1f),
                    GridLayout.spec(GridLayout.UNDEFINED, 1f)
            ));
            card.setText("?");
            card.setTextSize(30);
            final int index = i;
            card.setOnClickListener(v -> onCardClicked(card, index));
            binding.glMemoryGrid.addView(card);
        }
    }

    private void onCardClicked(Button card, int index) {
        if (isBusy || card == firstCard || card.getText().toString().equals("")) return;

        card.setText(cardValues.get(index));

        if (firstCard == null) {
            firstCard = card;
        } else {
            secondCard = card;
            isBusy = true;
            checkMatch();
        }
    }

    private void checkMatch() {
        if (firstCard.getText().equals(secondCard.getText())) {
            pairsFound++;
            coinsEarned += 15;
            binding.tvPairsFound.setText("Pairs Found: " + pairsFound + "/6");
            
            new Handler().postDelayed(() -> {
                firstCard.setVisibility(View.INVISIBLE);
                secondCard.setVisibility(View.INVISIBLE);
                firstCard = null;
                secondCard = null;
                isBusy = false;
                if (pairsFound == 6) finishGame();
            }, 500);
        } else {
            new Handler().postDelayed(() -> {
                firstCard.setText("?");
                secondCard.setText("?");
                firstCard = null;
                secondCard = null;
                isBusy = false;
            }, 1000);
        }
    }

    private void finishGame() {
        Intent intent = new Intent();
        intent.putExtra("REWARD_COINS", coinsEarned);
        setResult(Activity.RESULT_OK, intent);
        finish();
    }
}
