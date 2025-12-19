package com.example.myapplication;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.Serializable;

public class MainActivity extends AppCompatActivity {
    private AttentionTrainingView attentionView;
    private FindUniqueView findUniqueView;
    private TextView levelTextView;
    private GameConfig gameConfig;
    private SharedPreferences prefs;
    private Handler handler;
    private Runnable updateLevelRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        attentionView = findViewById(R.id.attentionView);
        findUniqueView = findViewById(R.id.findUniqueView);
        levelTextView = findViewById(R.id.levelTextView);
        prefs = getSharedPreferences("ShapeSettings", MODE_PRIVATE);
        
        
        Serializable configSerializable = getIntent().getSerializableExtra("gameConfig");
        if (configSerializable instanceof GameConfig) {
            gameConfig = (GameConfig) configSerializable;
        } else {
            gameConfig = new GameConfig();
        }
        
        
        if (gameConfig.getGameMode() == GameConfig.GameMode.CUSTOM) {
            loadShapeSettings();
        }
        
        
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
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        
        
        setupGameView();
        
        
        View rootLayout = findViewById(R.id.mainRootLayout);
        if (rootLayout != null) {
            rootLayout.post(new Runnable() {
                @Override
                public void run() {
                    int actionBarHeight = 0;
                    if (getSupportActionBar() != null) {
                        actionBarHeight = getSupportActionBar().getHeight();
                    }
                    if (actionBarHeight == 0) {
                        
                        android.util.TypedValue tv = new android.util.TypedValue();
                        if (getTheme().resolveAttribute(android.R.attr.actionBarSize, tv, true)) {
                            actionBarHeight = android.util.TypedValue.complexToDimensionPixelSize(
                                tv.data, getResources().getDisplayMetrics());
                        }
                    }
                    
                    
                    int minimalPadding = (int) (actionBarHeight * 0.6f); 
                    rootLayout.setPadding(0, minimalPadding, 0, 0);
                }
            });
        }
        
        updateLevelDisplay();
        
        
        handler = new Handler();
        updateLevelRunnable = new Runnable() {
            @Override
            public void run() {
                if (gameConfig != null) {
                    updateLevelDisplay();
                    handler.postDelayed(this, 1000); 
                }
            }
        };
        handler.post(updateLevelRunnable);
    }
    
    private void setupGameView() {
        if (gameConfig.getGameType() == GameConfig.GameType.FLYING) {
            
            attentionView.setVisibility(View.VISIBLE);
            findUniqueView.setVisibility(View.GONE);
            attentionView.setGameConfig(gameConfig);
            attentionView.setOnPairMatchedListener(new AttentionTrainingView.OnPairMatchedListener() {
                @Override
                public void onPairMatched(boolean correct) {
                    if (correct) {
                        Toast.makeText(MainActivity.this, "Правильно! Пара найдена!", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(MainActivity.this, "Не совпадают", Toast.LENGTH_SHORT).show();
                    }
                }
                
                @Override
                public void onLevelComplete() {
                    
                    updateLevelDisplay();
                }
            });
        } else if (gameConfig.getGameType() == GameConfig.GameType.FIND_UNIQUE) {
            
            attentionView.setVisibility(View.GONE);
            findUniqueView.setVisibility(View.VISIBLE);
            findUniqueView.setGameConfig(gameConfig);
            findUniqueView.setOnUniqueFoundListener(new FindUniqueView.OnUniqueFoundListener() {
                @Override
                public void onUniqueFound(boolean correct) {
                    if (correct) {
                        Toast.makeText(MainActivity.this, "Правильно! Уровень пройден!", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(MainActivity.this, "Неправильно", Toast.LENGTH_SHORT).show();
                    }
                }
                
                @Override
                public void onLevelComplete() {
                    
                    updateLevelDisplay();
                }
            });
        }
    }
    
    private void loadShapeSettings() {
        Shape.ShapeColor[] colors = Shape.ShapeColor.values();
        Shape.ShapeType[] types = Shape.ShapeType.values();
        
        for (Shape.ShapeColor color : colors) {
            for (Shape.ShapeType type : types) {
                String key = color.getName() + "_" + type.name();
                int count = prefs.getInt(key, 0);
                gameConfig.setShapeCount(color.getName(), type.name(), count);
            }
        }
    }
    
    private void updateLevelDisplay() {
        if (levelTextView != null && gameConfig != null) {
            GameConfig currentConfig = gameConfig;
            if (attentionView != null && attentionView.getVisibility() == View.VISIBLE) {
                currentConfig = attentionView.getGameConfig();
            } else if (findUniqueView != null && findUniqueView.getVisibility() == View.VISIBLE) {
                currentConfig = findUniqueView.getGameConfig();
            }

            if (currentConfig != null) {
                
                String text = "Уровень: " + currentConfig.getCurrentLevel() +
                    " | Сложность: " + currentConfig.getDifficulty().getName();

                levelTextView.setText(text);
            }
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        
        if (id == R.id.action_reset) {
            GameConfig currentConfig = gameConfig;
            if (attentionView != null && attentionView.getVisibility() == View.VISIBLE) {
                currentConfig = attentionView.getGameConfig();
            } else if (findUniqueView != null && findUniqueView.getVisibility() == View.VISIBLE) {
                currentConfig = findUniqueView.getGameConfig();
            }
            
            if (currentConfig != null) {
                
                currentConfig.setDifficulty(GameConfig.Difficulty.EASY);
                currentConfig.resetGameStartTime();
            }
            
            if (attentionView != null && attentionView.getVisibility() == View.VISIBLE) {
                attentionView.reset();
            } else if (findUniqueView != null && findUniqueView.getVisibility() == View.VISIBLE) {
                findUniqueView.reset();
            }
            
            updateLevelDisplay();
            Toast.makeText(this, "Игра перезапущена", Toast.LENGTH_LONG).show();
            return true;
        } else if (id == android.R.id.home) {
            finish();
            return true;
        }
        
        return super.onOptionsItemSelected(item);
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        
        if (attentionView != null && gameConfig != null) {
            updateLevelDisplay();
            if (handler != null && updateLevelRunnable != null) {
                handler.post(updateLevelRunnable);
            }
        }
    }
    
    @Override
    protected void onPause() {
        super.onPause();
        if (handler != null && updateLevelRunnable != null) {
            handler.removeCallbacks(updateLevelRunnable);
        }
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (handler != null && updateLevelRunnable != null) {
            handler.removeCallbacks(updateLevelRunnable);
        }
    }
}

