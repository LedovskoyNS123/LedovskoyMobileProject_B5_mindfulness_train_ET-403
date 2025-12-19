package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class StartActivity extends AppCompatActivity {
    private RadioGroup difficultyGroup;
    private RadioGroup modeGroup;
    private RadioGroup gameTypeGroup;
    private Button startButton;
    private Button settingsButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_start);
        
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
            getSupportActionBar().setDisplayShowCustomEnabled(true);
            android.view.LayoutInflater inflater = android.view.LayoutInflater.from(this);
            android.view.View customView = inflater.inflate(R.layout.action_bar_title, null);
            androidx.appcompat.app.ActionBar.LayoutParams layoutParams = new androidx.appcompat.app.ActionBar.LayoutParams(
                androidx.appcompat.app.ActionBar.LayoutParams.MATCH_PARENT,
                androidx.appcompat.app.ActionBar.LayoutParams.WRAP_CONTENT);
            layoutParams.gravity = android.view.Gravity.CENTER;
            getSupportActionBar().setCustomView(customView, layoutParams);
        }
        
        difficultyGroup = findViewById(R.id.difficultyGroup);
        modeGroup = findViewById(R.id.modeGroup);
        gameTypeGroup = findViewById(R.id.gameTypeGroup);
        startButton = findViewById(R.id.startButton);
        settingsButton = findViewById(R.id.settingsButton);
        
        
        RadioButton mediumDifficulty = findViewById(R.id.difficultyMedium);
        RadioButton classicMode = findViewById(R.id.modeClassic);
        RadioButton flyingType = findViewById(R.id.gameTypeFlying);
        if (mediumDifficulty != null) mediumDifficulty.setChecked(true);
        if (classicMode != null) classicMode.setChecked(true);
        if (flyingType != null) flyingType.setChecked(true);
        
        startButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startGame();
            }
        });
        
        settingsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openSettings();
            }
        });
        
        
        modeGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                RadioButton customMode = findViewById(R.id.modeCustom);
                if (customMode != null && customMode.isChecked()) {
                    settingsButton.setVisibility(View.VISIBLE);
                } else {
                    settingsButton.setVisibility(View.GONE);
                }
            }
        });
    }
    
    private void startGame() {
        GameConfig config = new GameConfig();
        
        
        int difficultyId = difficultyGroup.getCheckedRadioButtonId();
        if (difficultyId == R.id.difficultyEasy) {
            config.setDifficulty(GameConfig.Difficulty.EASY);
        } else if (difficultyId == R.id.difficultyMedium) {
            config.setDifficulty(GameConfig.Difficulty.MEDIUM);
        } else if (difficultyId == R.id.difficultyHard) {
            config.setDifficulty(GameConfig.Difficulty.HARD);
        } else if (difficultyId == R.id.difficultyExpert) {
            config.setDifficulty(GameConfig.Difficulty.EXPERT);
        }
        
        
        int modeId = modeGroup.getCheckedRadioButtonId();
        if (modeId == R.id.modeClassic) {
            config.setGameMode(GameConfig.GameMode.CLASSIC);
        } else if (modeId == R.id.modeCustom) {
            config.setGameMode(GameConfig.GameMode.CUSTOM);
            
            if (config.getTotalShapesCount() == 0) {
                Toast.makeText(this, "Настройте количество фигур", Toast.LENGTH_LONG).show();
                return;
            }
        }
        
        
        int gameTypeId = gameTypeGroup.getCheckedRadioButtonId();
        if (gameTypeId == R.id.gameTypeFlying) {
            config.setGameType(GameConfig.GameType.FLYING);
        } else if (gameTypeId == R.id.gameTypeFindUnique) {
            config.setGameType(GameConfig.GameType.FIND_UNIQUE);
        }
        
        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra("gameConfig", config);
        startActivity(intent);
    }
    
    private void openSettings() {
        Intent intent = new Intent(this, SettingsActivity.class);
        startActivityForResult(intent, 1);
    }
    
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == RESULT_OK) {
            Toast.makeText(this, "Настройки сохранены", Toast.LENGTH_LONG).show();
        }
    }
}

