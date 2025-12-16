package com.example.noiseauthapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.firebase.auth.FirebaseAuth;

import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private TextView tvResult, tvStreak, tvWins, tvLosses, tvCurrentStreak;
    private Button btnHeads, btnTails, btnRestart;
    private Random random;
    private int totalWins = 0, totalLosses = 0;
    private int currentWinStreak = 0, currentLoseStreak = 0;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        tvResult = findViewById(R.id.tvResult);
        tvStreak = findViewById(R.id.tvStreak);
        tvWins = findViewById(R.id.tvWins);
        tvLosses = findViewById(R.id.tvLosses);
        tvCurrentStreak = findViewById(R.id.tvCurrentStreak);
        btnHeads = findViewById(R.id.btnHeads);
        btnTails = findViewById(R.id.btnTails);
        btnRestart = findViewById(R.id.btnRestart);

        random = new Random();

        btnHeads.setOnClickListener(v -> tossCoin("Heads"));
        btnTails.setOnClickListener(v -> tossCoin("Tails"));
        btnRestart.setOnClickListener(v -> restartGame());

        updateDisplay();
    }

    private void tossCoin(String guess) {
        String result = random.nextBoolean() ? "Heads" : "Tails";

        if (guess.equals(result)) {
            tvResult.setText("You guessed " + guess + "!\nResult: " + result + "\n🎉 You win!");
            totalWins++;
            currentWinStreak++;
            currentLoseStreak = 0; // Reset lose streak
        } else {
            tvResult.setText("You guessed " + guess + "!\nResult: " + result + "\n😢 You lose!");
            totalLosses++;
            currentLoseStreak++;
            currentWinStreak = 0; // Reset win streak
        }

        updateDisplay();

        btnHeads.setEnabled(false);
        btnTails.setEnabled(false);

        // Re-enable buttons after 1.5 seconds
        btnHeads.postDelayed(() -> {
            btnHeads.setEnabled(true);
            btnTails.setEnabled(true);
        }, 1500);
    }

    private void updateDisplay() {
        // Update individual win/loss displays
        tvWins.setText(String.valueOf(totalWins));
        tvLosses.setText(String.valueOf(totalLosses));

        // Update combined streak text (for backward compatibility)
        tvStreak.setText("Wins: " + totalWins + " | Losses: " + totalLosses);

        // Update current streak display
        if (currentWinStreak > 0) {
            tvCurrentStreak.setText("🔥 Win Streak: " + currentWinStreak);
        } else if (currentLoseStreak > 0) {
            tvCurrentStreak.setText("💔 Lose Streak: " + currentLoseStreak);
        } else {
            tvCurrentStreak.setText("Make your first guess!");
        }
    }

    private void restartGame() {
        // Reset only the current game state, not the total score
        currentWinStreak = 0;
        currentLoseStreak = 0;
        tvResult.setText("Guess the coin!");
        updateDisplay();
        Toast.makeText(this, "Game restarted! Score preserved.", Toast.LENGTH_SHORT).show();
    }

    private void logout() {
        mAuth.signOut();
        startActivity(new Intent(MainActivity.this, LoginActivity.class));
        finish();
    }

    // Toolbar menu (burger)
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            logout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}