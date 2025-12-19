package com.example.myapplication;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class MatchPairsView extends View {
    private List<MatchShape> shapes;
    private MatchShape firstSelected;
    private Paint paint;
    private Paint selectedPaint;
    private Random random;
    private long lastUpdateTime;
    private GameConfig gameConfig;
    private long lastLevelIncreaseTime;
    private OnPairMatchedListener listener;
    private int matchedPairs;
    private int totalPairs;
    private boolean isLevelComplete;
    
    public interface OnPairMatchedListener {
        void onPairMatched(boolean correct);
        void onLevelComplete();
    }
    
    private static class MatchShape {
        com.example.myapplication.Shape.ShapeColor color;
        com.example.myapplication.Shape.ShapeType type;
        float x, y;
        float speedX, speedY;
        float size;
        boolean isSelected;
        boolean isMatched;
        int pairId; 
        
        MatchShape(com.example.myapplication.Shape.ShapeColor color, com.example.myapplication.Shape.ShapeType type, float x, float y, 
              float speedX, float speedY, float size, int pairId) {
            this.color = color;
            this.type = type;
            this.x = x;
            this.y = y;
            this.speedX = speedX;
            this.speedY = speedY;
            this.size = size;
            this.isSelected = false;
            this.isMatched = false;
            this.pairId = pairId;
        }
    }

    public MatchPairsView(Context context) {
        super(context);
        init();
    }

    public MatchPairsView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public MatchPairsView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        shapes = new ArrayList<>();
        paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        selectedPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        selectedPaint.setStyle(Paint.Style.STROKE);
        selectedPaint.setStrokeWidth(8);
        selectedPaint.setColor(Color.YELLOW);
        random = new Random();
        lastUpdateTime = System.currentTimeMillis();
        lastLevelIncreaseTime = System.currentTimeMillis();
        gameConfig = new GameConfig();
        matchedPairs = 0;
        totalPairs = 0;
        isLevelComplete = false;
        setBackgroundColor(Color.parseColor("#F5F5F5"));
    }
    
    public void setGameConfig(GameConfig config) {
        this.gameConfig = config;
        lastLevelIncreaseTime = System.currentTimeMillis();
        matchedPairs = 0;
        isLevelComplete = false;
        float width = getWidth();
        float height = getHeight();
        if (width > 0 && height > 0) {
            createShapes(width, height);
            invalidate();
        }
    }
    
    public void setOnPairMatchedListener(OnPairMatchedListener listener) {
        this.listener = listener;
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        
        if (shapes.isEmpty() && w > 0 && h > 0) {
            createShapes(w, h);
        }
    }

    private void createShapes(float width, float height) {
        shapes.clear();
        firstSelected = null;
        matchedPairs = 0;
        isLevelComplete = false;
        
        if (gameConfig == null) {
            gameConfig = new GameConfig();
        }
        
        float speedMultiplier = gameConfig.getCurrentSpeedMultiplier();
        float baseSpeed = 5.0f * speedMultiplier;
        
        
        int pairsCount = getPairsCountForDifficulty();
        totalPairs = pairsCount;
        
        
        List<PairInfo> pairs = new ArrayList<>();
        for (int i = 0; i < pairsCount; i++) {
            com.example.myapplication.Shape.ShapeColor color = com.example.myapplication.Shape.ShapeColor.values()[
                random.nextInt(com.example.myapplication.Shape.ShapeColor.values().length)];
            com.example.myapplication.Shape.ShapeType type = com.example.myapplication.Shape.ShapeType.values()[
                random.nextInt(com.example.myapplication.Shape.ShapeType.values().length)];
            pairs.add(new PairInfo(color, type, i));
        }
        
        
        List<MatchShape> tempShapes = new ArrayList<>();
        for (PairInfo pair : pairs) {
            for (int j = 0; j < 2; j++) {
                float x = 50 + random.nextFloat() * (width - 100);
                float y = 50 + random.nextFloat() * (height - 100);
                float speedX = (random.nextFloat() - 0.5f) * baseSpeed;
                float speedY = (random.nextFloat() - 0.5f) * baseSpeed;
                float size = 50 + random.nextFloat() * 30;
                
                tempShapes.add(new MatchShape(pair.color, pair.type, x, y, speedX, speedY, size, pair.id));
            }
        }
        
        
        Collections.shuffle(tempShapes);
        shapes.addAll(tempShapes);
    }
    
    private int getPairsCountForDifficulty() {
        if (gameConfig == null) {
            return 5;
        }
        
        switch (gameConfig.getDifficulty()) {
            case EASY:
                return 4; 
            case MEDIUM:
                return 6; 
            case HARD:
                return 8; 
            case EXPERT:
                return 10; 
            default:
                return 6;
        }
    }
    
    private static class PairInfo {
        com.example.myapplication.Shape.ShapeColor color;
        com.example.myapplication.Shape.ShapeType type;
        int id;
        
        PairInfo(com.example.myapplication.Shape.ShapeColor color, com.example.myapplication.Shape.ShapeType type, int id) {
            this.color = color;
            this.type = type;
            this.id = id;
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        
        if (gameConfig == null) {
            return;
        }
        
        long currentTime = System.currentTimeMillis();
        long deltaTime = currentTime - lastUpdateTime;
        lastUpdateTime = currentTime;
        
        
        float width = getWidth();
        float height = getHeight();
        
        for (MatchShape shape : shapes) {
            if (!shape.isMatched) {
                updateShape(shape, deltaTime, width, height);
                drawShape(canvas, shape);
            }
        }
        
        
        invalidate();
    }
    
    private void updateShape(MatchShape shape, long deltaTime, float width, float height) {
        shape.x += shape.speedX * (deltaTime / 16.0f);
        shape.y += shape.speedY * (deltaTime / 16.0f);
        
        
        if (shape.x <= shape.size / 2 || shape.x >= width - shape.size / 2) {
            shape.speedX = -shape.speedX;
            shape.x = Math.max(shape.size / 2, Math.min(width - shape.size / 2, shape.x));
        }
        if (shape.y <= shape.size / 2 || shape.y >= height - shape.size / 2) {
            shape.speedY = -shape.speedY;
            shape.y = Math.max(shape.size / 2, Math.min(height - shape.size / 2, shape.y));
        }
    }
    
    private void drawShape(Canvas canvas, MatchShape shape) {
        paint.setColor(shape.color.getColorValue());
        paint.setStyle(Paint.Style.FILL);
        
        if (shape.isMatched) {
            paint.setAlpha(100); 
        } else {
            paint.setAlpha(255);
        }
        
        switch (shape.type) {
            case CIRCLE:
                canvas.drawCircle(shape.x, shape.y, shape.size / 2, paint);
                break;
            case SQUARE:
                canvas.drawRect(shape.x - shape.size / 2, shape.y - shape.size / 2,
                               shape.x + shape.size / 2, shape.y + shape.size / 2, paint);
                break;
            case TRIANGLE:
                drawTriangle(canvas, paint, shape.x, shape.y, shape.size);
                break;
        }
        
        
        if (shape.isSelected) {
            canvas.drawCircle(shape.x, shape.y, shape.size / 2 + 5, selectedPaint);
        }
        
        paint.setAlpha(255);
    }
    
    private void drawTriangle(Canvas canvas, Paint paint, float x, float y, float size) {
        Path path = new Path();
        float halfSize = size / 2;
        path.moveTo(x, y - halfSize);
        path.lineTo(x - halfSize, y + halfSize);
        path.lineTo(x + halfSize, y + halfSize);
        path.close();
        canvas.drawPath(path, paint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN && !isLevelComplete) {
            float x = event.getX();
            float y = event.getY();
            
            
            MatchShape touchedShape = null;
            for (MatchShape shape : shapes) {
                if (!shape.isMatched) {
                    float distance = (float) Math.sqrt(
                        Math.pow(x - shape.x, 2) + Math.pow(y - shape.y, 2)
                    );
                    
                    if (distance <= shape.size / 2) {
                        touchedShape = shape;
                        break;
                    }
                }
            }
            
            if (touchedShape != null) {
                if (firstSelected == null) {
                    
                    firstSelected = touchedShape;
                    touchedShape.isSelected = true;
                } else if (firstSelected == touchedShape) {
                    
                    firstSelected.isSelected = false;
                    firstSelected = null;
                } else {
                    
                    boolean isMatch = (firstSelected.pairId == touchedShape.pairId);
                    
                    if (isMatch) {
                        
                        firstSelected.isMatched = true;
                        touchedShape.isMatched = true;
                        firstSelected.isSelected = false;
                        touchedShape.isSelected = false;
                        matchedPairs++;
                        
                        if (listener != null) {
                            listener.onPairMatched(true);
                        }
                        
                        
                        if (matchedPairs >= totalPairs) {
                            isLevelComplete = true;
                            if (listener != null) {
                                listener.onLevelComplete();
                            }
                            
                            postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    gameConfig.increaseLevel();
                                    float width = getWidth();
                                    float height = getHeight();
                                    if (width > 0 && height > 0) {
                                        createShapes(width, height);
                                    }
                                }
                            }, 1500);
                        }
                        
                        firstSelected = null;
                    } else {
                        
                        firstSelected.isSelected = false;
                        touchedShape.isSelected = false;
                        firstSelected = null;
                        
                        if (listener != null) {
                            listener.onPairMatched(false);
                        }
                    }
                }
                invalidate();
                return true;
            }
        }
        return super.onTouchEvent(event);
    }
    
    public void reset() {
        if (gameConfig != null) {
            gameConfig.resetGameStartTime();
        }
        firstSelected = null;
        float width = getWidth();
        float height = getHeight();
        if (width > 0 && height > 0) {
            createShapes(width, height);
            invalidate();
        }
    }
    
    public GameConfig getGameConfig() {
        return gameConfig;
    }
}

