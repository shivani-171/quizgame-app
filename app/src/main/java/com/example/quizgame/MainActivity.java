package com.example.quizgame;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.view.View;
import android.view.Window;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.example.quizgame.databinding.ActivityMainBinding;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private List<Question> questionList;
    private int currentQuestionIndex = 0;
    private int score = 0;
    private int totalCoins = 0;
    private int currentLevel = 1;
    private DatabaseReference mDatabase;
    private CountDownTimer countDownTimer;
    private static final long TIMER_DURATION = 30000;
    
    private boolean isLifeline5050Used = false;
    private boolean isLifelineSkipUsed = false;
    private boolean isLifelineHintUsed = false;

    private final ActivityResultLauncher<Intent> miniGameLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    int earned = result.getData().getIntExtra("REWARD_COINS", 0);
                    totalCoins += earned;
                    Toast.makeText(this, "Bonus Coins: " + earned + "! Total: " + totalCoins, Toast.LENGTH_SHORT).show();
                }
                moveToNextQuestion();
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Transparent Status Bar
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        getWindow().setStatusBarColor(Color.TRANSPARENT);

        mDatabase = FirebaseDatabase.getInstance().getReference();
        totalCoins = getSharedPreferences("QuizPrefs", MODE_PRIVATE).getInt("total_coins", 0);
        currentLevel = getIntent().getIntExtra("LEVEL_NUMBER", 1);
        
        startNewGame();
    }

    private void startNewGame() {
        currentQuestionIndex = 0;
        score = 0;
        isLifeline5050Used = false;
        isLifelineSkipUsed = false;
        isLifelineHintUsed = false;
        
        binding.btnLifeline5050.setEnabled(true);
        binding.btnLifeline5050.setAlpha(1.0f);
        binding.btnLifelineSkip.setEnabled(true);
        binding.btnLifelineSkip.setAlpha(1.0f);
        binding.btnLifelineHint.setEnabled(true);
        binding.btnLifelineHint.setAlpha(1.0f);
        
        binding.tvScore.setText("Score: 0");
        
        loadQuestionsForLevel(currentLevel);
        Collections.shuffle(questionList);
        updateProgressBar();
        showQuestion();

        binding.btnOption1.setOnClickListener(v -> checkAnswer(0, (Button) v));
        binding.btnOption2.setOnClickListener(v -> checkAnswer(1, (Button) v));
        binding.btnOption3.setOnClickListener(v -> checkAnswer(2, (Button) v));
        binding.btnOption4.setOnClickListener(v -> checkAnswer(3, (Button) v));

        binding.btnLifeline5050.setOnClickListener(v -> use5050());
        binding.btnLifelineSkip.setOnClickListener(v -> useSkip());
        binding.btnLifelineHint.setOnClickListener(v -> useHint());
    }

    private void loadQuestionsForLevel(int level) {
        questionList = new ArrayList<>();
        switch (level) {
            case 1:
                questionList.add(new Question("Which language is used for Android development?", List.of("Java", "Kotlin", "Python", "C++"), 1));
                questionList.add(new Question("When was Java first released?", List.of("1991", "1995", "2000", "2008"), 1));
                questionList.add(new Question("What does HTML stand for?", List.of("HyperText Markup Language", "HighText Machine Language", "HyperText Marking Language", "HyperText Multi Language"), 0));
                break;
            case 2:
                questionList.add(new Question("If a plane crashes on the border, where do they bury the survivors?", List.of("USA", "Canada", "On the border", "You don't bury survivors"), 3));
                questionList.add(new Question("What is 15% of 200?", List.of("20", "25", "30", "35"), 2));
                questionList.add(new Question("Series: 2, 4, 8, 16, ...?", List.of("24", "30", "32", "64"), 2));
                break;
            case 3:
                questionList.add(new Question("I have keys, but no locks. What am I?", List.of("Map", "Keyboard", "Library", "Book"), 1));
                questionList.add(new Question("If 5 cats catch 5 mice in 5 mins, how long for 1 cat for 1 mouse?", List.of("1", "5", "10", "25"), 1));
                questionList.add(new Question("What goes up but never comes down?", List.of("Balloon", "Age", "Smoke", "Rain"), 1));
                break;
            case 4:
                questionList.add(new Question("What is the capital of Japan?", List.of("Seoul", "Beijing", "Tokyo", "Bangkok"), 2));
                questionList.add(new Question("Which is the largest ocean on Earth?", List.of("Atlantic", "Indian", "Arctic", "Pacific"), 3));
                questionList.add(new Question("What is 7 x 8?", List.of("54", "56", "58", "60"), 1));
                break;
            case 5:
                questionList.add(new Question("Who wrote 'Romeo and Juliet'?", List.of("Charles Dickens", "William Shakespeare", "Mark Twain", "Leo Tolstoy"), 1));
                questionList.add(new Question("What is the chemical symbol for Gold?", List.of("Gd", "Go", "Ag", "Au"), 3));
                questionList.add(new Question("How many continents are there?", List.of("5", "6", "7", "8"), 2));
                break;
            case 6:
                questionList.add(new Question("Which planet is the closest to the Sun?", List.of("Venus", "Mars", "Mercury", "Earth"), 2));
                questionList.add(new Question("What is the square root of 64?", List.of("6", "7", "8", "9"), 2));
                questionList.add(new Question("In which year did World War II end?", List.of("1943", "1944", "1945", "1946"), 2));
                break;
            case 7:
                questionList.add(new Question("What is the currency of the UK?", List.of("Euro", "Dollar", "Pound", "Yen"), 2));
                questionList.add(new Question("Which gas do plants absorb from the atmosphere?", List.of("Oxygen", "Nitrogen", "Carbon Dioxide", "Hydrogen"), 2));
                questionList.add(new Question("Who painted the Mona Lisa?", List.of("Van Gogh", "Picasso", "Da Vinci", "Michelangelo"), 2));
                break;
            case 8:
                questionList.add(new Question("What is the largest mammal in the world?", List.of("Elephant", "Blue Whale", "Giraffe", "Shark"), 1));
                questionList.add(new Question("How many sides does a hexagon have?", List.of("5", "6", "7", "8"), 1));
                questionList.add(new Question("Which country is known as the Land of the Rising Sun?", List.of("China", "Japan", "Thailand", "India"), 1));
                break;
            case 9:
                questionList.add(new Question("What is the freezing point of water?", List.of("-10°C", "0°C", "10°C", "100°C"), 1));
                questionList.add(new Question("Who is known as the Father of Computers?", List.of("Bill Gates", "Steve Jobs", "Charles Babbage", "Alan Turing"), 2));
                questionList.add(new Question("What is the capital of France?", List.of("Marseille", "Lyon", "Nice", "Paris"), 3));
                break;
            case 10:
                questionList.add(new Question("How many players are there in a cricket team?", List.of("9", "10", "11", "12"), 2));
                questionList.add(new Question("Which is the smallest country in the world?", List.of("Monaco", "Malta", "Vatican City", "San Marino"), 2));
                questionList.add(new Question("What is the main component of the Sun?", List.of("Liquid Lava", "Gas", "Molten Iron", "Rock"), 1));
                break;
        }
    }

    private void showQuestion() {
        if (currentQuestionIndex < questionList.size()) {
            resetOptions();
            Question currentQuestion = questionList.get(currentQuestionIndex);
            binding.tvQuestion.setText(currentQuestion.getQuestion());
            binding.btnOption1.setText(currentQuestion.getOptions().get(0));
            binding.btnOption2.setText(currentQuestion.getOptions().get(1));
            binding.btnOption3.setText(currentQuestion.getOptions().get(2));
            binding.btnOption4.setText(currentQuestion.getOptions().get(3));
            
            startTimer();
        } else {
            showResult();
        }
    }

    private void checkAnswer(int selectedIndex, Button selectedButton) {
        if (countDownTimer != null) countDownTimer.cancel();
        
        Question currentQuestion = questionList.get(currentQuestionIndex);
        boolean isCorrect = selectedIndex == currentQuestion.getCorrectAnswerIndex();
        
        if (isCorrect) {
            score++;
            selectedButton.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.correct_green));
            selectedButton.setTextColor(Color.WHITE);
        } else {
            Animation shake = AnimationUtils.loadAnimation(this, R.anim.shake);
            selectedButton.startAnimation(shake);
            selectedButton.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.wrong_red));
            selectedButton.setTextColor(Color.WHITE);
            showCorrectAnswer(currentQuestion.getCorrectAnswerIndex());
        }
        
        binding.tvScore.setText("Score: " + score);
        
        new Handler().postDelayed(() -> {
            if (isCorrect && (currentQuestionIndex + 1) % 2 == 0) {
                Intent intent = new Intent(this, MiniGameActivity.class);
                miniGameLauncher.launch(intent);
            } else {
                moveToNextQuestion();
            }
        }, 1200);
    }

    private void moveToNextQuestion() {
        currentQuestionIndex++;
        updateProgressBar();
        showQuestion();
    }

    private void use5050() {
        if (isLifeline5050Used) return;
        isLifeline5050Used = true;
        binding.btnLifeline5050.setEnabled(false);
        binding.btnLifeline5050.setAlpha(0.5f);

        int correctIndex = questionList.get(currentQuestionIndex).getCorrectAnswerIndex();
        List<Integer> wrongIndices = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            if (i != correctIndex) wrongIndices.add(i);
        }
        Collections.shuffle(wrongIndices);
        hideOption(wrongIndices.get(0));
        hideOption(wrongIndices.get(1));
    }

    private void useSkip() {
        if (isLifelineSkipUsed) return;
        isLifelineSkipUsed = true;
        binding.btnLifelineSkip.setEnabled(false);
        binding.btnLifelineSkip.setAlpha(0.5f);
        
        if (countDownTimer != null) countDownTimer.cancel();
        moveToNextQuestion();
    }

    private void useHint() {
        if (isLifelineHintUsed) return;
        
        if (totalCoins < 20) {
            Toast.makeText(this, "Need 20 coins for a hint!", Toast.LENGTH_SHORT).show();
            return;
        }

        isLifelineHintUsed = true;
        totalCoins -= 20;
        binding.btnLifelineHint.setEnabled(false);
        binding.btnLifelineHint.setAlpha(0.5f);

        Question q = questionList.get(currentQuestionIndex);
        int correctIndex = q.getCorrectAnswerIndex();
        String answer = q.getOptions().get(correctIndex);
        
        // Smarter Hint: Show first letter and length
        String hint = "Hint: Starts with '" + answer.charAt(0) + "' (" + answer.length() + " letters)";
        Toast.makeText(this, hint, Toast.LENGTH_LONG).show();
    }

    private void hideOption(int index) {
        switch (index) {
            case 0: binding.btnOption1.setVisibility(View.INVISIBLE); break;
            case 1: binding.btnOption2.setVisibility(View.INVISIBLE); break;
            case 2: binding.btnOption3.setVisibility(View.INVISIBLE); break;
            case 3: binding.btnOption4.setVisibility(View.INVISIBLE); break;
        }
    }

    private void resetOptions() {
        binding.btnOption1.setVisibility(View.VISIBLE);
        binding.btnOption2.setVisibility(View.VISIBLE);
        binding.btnOption3.setVisibility(View.VISIBLE);
        binding.btnOption4.setVisibility(View.VISIBLE);
        
        binding.btnOption1.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.white));
        binding.btnOption1.setTextColor(ContextCompat.getColor(this, R.color.level_text_purple));
        binding.btnOption2.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.white));
        binding.btnOption2.setTextColor(ContextCompat.getColor(this, R.color.level_text_purple));
        binding.btnOption3.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.white));
        binding.btnOption3.setTextColor(ContextCompat.getColor(this, R.color.level_text_purple));
        binding.btnOption4.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.white));
        binding.btnOption4.setTextColor(ContextCompat.getColor(this, R.color.level_text_purple));
    }

    private void showCorrectAnswer(int correctIndex) {
        switch (correctIndex) {
            case 0: binding.btnOption1.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.correct_green)); binding.btnOption1.setTextColor(Color.WHITE); break;
            case 1: binding.btnOption2.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.correct_green)); binding.btnOption2.setTextColor(Color.WHITE); break;
            case 2: binding.btnOption3.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.correct_green)); binding.btnOption3.setTextColor(Color.WHITE); break;
            case 3: binding.btnOption4.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.correct_green)); binding.btnOption4.setTextColor(Color.WHITE); break;
        }
    }

    private void startTimer() {
        if (countDownTimer != null) countDownTimer.cancel();
        countDownTimer = new CountDownTimer(TIMER_DURATION, 1000) {
            public void onTick(long millis) { binding.tvTimer.setText("⏱️ " + (millis / 1000) + "s"); }
            public void onFinish() { moveToNextQuestion(); }
        }.start();
    }

    private void updateProgressBar() {
        int progress = (int) (((float) currentQuestionIndex / questionList.size()) * 100);
        binding.pbProgress.setProgress(progress);
    }

    private void showResult() {
        if (countDownTimer != null) countDownTimer.cancel();

        getSharedPreferences("QuizPrefs", MODE_PRIVATE).edit()
                .putInt("total_coins", totalCoins)
                .apply();

        if (score >= (float) questionList.size() / 2) {
            getSharedPreferences("QuizPrefs", MODE_PRIVATE).edit()
                .putBoolean("level_" + (currentLevel + 1) + "_unlocked", true)
                .apply();
        }

        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_result);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.setCancelable(false);

        TextView tvTitle = dialog.findViewById(R.id.tvResultTitle);
        TextView tvStars = dialog.findViewById(R.id.tvStarRating);
        TextView tvScore = dialog.findViewById(R.id.tvFinalScore);
        TextView tvCoins = dialog.findViewById(R.id.tvFinalCoins);
        Button btnPlayAgain = dialog.findViewById(R.id.btnPlayAgain);
        Button btnHome = dialog.findViewById(R.id.btnHome);

        float percentage = ((float) score / questionList.size()) * 100;
        if (percentage >= 80) {
            tvTitle.setText("Amazing!");
            tvStars.setText("⭐⭐⭐");
        } else if (percentage >= 50) {
            tvTitle.setText("Good Job!");
            tvStars.setText("⭐⭐");
        } else {
            tvTitle.setText("Keep Practicing!");
            tvStars.setText("⭐");
        }

        tvScore.setText(score + "/" + questionList.size());
        tvCoins.setText(totalCoins + "");

        btnPlayAgain.setOnClickListener(v -> {
            dialog.dismiss();
            startNewGame();
        });

        btnHome.setOnClickListener(v -> {
            dialog.dismiss();
            finish();
        });

        dialog.show();
    }
}