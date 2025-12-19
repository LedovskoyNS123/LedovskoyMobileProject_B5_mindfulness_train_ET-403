package com.example.myapplication;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.HashMap;
import java.util.Map;

public class SettingsActivity extends AppCompatActivity {
    private LinearLayout settingsContainer;
    private Map<String, EditText> editTextMap;
    private Button saveButton;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Настройка фигур");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        
        settingsContainer = findViewById(R.id.settingsContainer);
        saveButton = findViewById(R.id.saveButton);
        editTextMap = new HashMap<>();
        prefs = getSharedPreferences("ShapeSettings", MODE_PRIVATE);
        
        createSettingsFields();
        loadSettings();
        
        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveSettings();
            }
        });
    }
    
    private void createSettingsFields() {
        Shape.ShapeColor[] colors = Shape.ShapeColor.values();
        Shape.ShapeType[] types = Shape.ShapeType.values();
        
        for (Shape.ShapeColor color : colors) {
            TextView colorHeader = new TextView(this);
            colorHeader.setText(getColorName(color) + ":");
            colorHeader.setTextSize(18f);
            colorHeader.setTypeface(null, android.graphics.Typeface.BOLD);
            colorHeader.setPadding(0, 16, 0, 8);
            colorHeader.setTextColor(getColorValue(color));
            settingsContainer.addView(colorHeader);
            
            for (Shape.ShapeType type : types) {
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setPadding(8, 8, 8, 8);
                
                
                TextView shapeIcon = new TextView(this);
                shapeIcon.setText(getShapeIcon(type));
                shapeIcon.setTextSize(24f);
                shapeIcon.setPadding(0, 0, 16, 0);
                shapeIcon.setTextColor(getColorValue(color));
                shapeIcon.setMinWidth(80);
                
                
                TextView typeName = new TextView(this);
                typeName.setText(getTypeName(type));
                typeName.setTextSize(16f);
                typeName.setPadding(0, 0, 16, 0);
                typeName.setMinWidth(120);
                
                
                EditText editText = new EditText(this);
                editText.setHint("0");
                editText.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
                editText.setMinWidth(100);
                editText.setLayoutParams(new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f));
                
                String key = color.getName() + "_" + type.name();
                editTextMap.put(key, editText);
                
                row.addView(shapeIcon);
                row.addView(typeName);
                row.addView(editText);
                settingsContainer.addView(row);
            }
        }
    }
    
    private String getColorName(Shape.ShapeColor color) {
        switch (color) {
            case RED: return "Красный";
            case BLUE: return "Синий";
            case GREEN: return "Зеленый";
            case YELLOW: return "Желтый";
            case MAGENTA: return "Пурпурный";
            case CYAN: return "Голубой";
            default: return color.getName();
        }
    }
    
    private int getColorValue(Shape.ShapeColor color) {
        return color.getColorValue();
    }
    
    private String getShapeIcon(Shape.ShapeType type) {
        switch (type) {
            case CIRCLE: return "●";
            case SQUARE: return "■";
            case TRIANGLE: return "▲";
            default: return "○";
        }
    }
    
    private String getTypeName(Shape.ShapeType type) {
        switch (type) {
            case CIRCLE: return "Круг";
            case SQUARE: return "Квадрат";
            case TRIANGLE: return "Треугольник";
            default: return type.name();
        }
    }
    
    private void loadSettings() {
        for (Map.Entry<String, EditText> entry : editTextMap.entrySet()) {
            int value = prefs.getInt(entry.getKey(), 0);
            entry.getValue().setText(String.valueOf(value));
        }
    }
    
    private void saveSettings() {
        SharedPreferences.Editor editor = prefs.edit();
        boolean hasAnyShape = false;
        
        for (Map.Entry<String, EditText> entry : editTextMap.entrySet()) {
            String text = entry.getValue().getText().toString();
            int value = 0;
            if (!text.isEmpty()) {
                try {
                    value = Integer.parseInt(text);
                    if (value < 0) value = 0;
                    if (value > 50) {
                        Toast.makeText(this, "Максимум 50 фигур", 
                            Toast.LENGTH_SHORT).show();
                        value = 50;
                        entry.getValue().setText("50");
                    }
                } catch (NumberFormatException e) {
                    value = 0;
                }
            }
            editor.putInt(entry.getKey(), value);
            if (value > 0) hasAnyShape = true;
        }
        
        editor.apply();
        
        if (hasAnyShape) {
            Toast.makeText(this, "Настройки сохранены", Toast.LENGTH_LONG).show();
            setResult(RESULT_OK);
            finish();
        } else {
            Toast.makeText(this, "Установите хотя бы одну фигуру", Toast.LENGTH_LONG).show();
        }
    }
    
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}

