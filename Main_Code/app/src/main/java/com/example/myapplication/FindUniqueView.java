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

public class FindUniqueView extends View {
    private List<ShapeInfo> shapes;
    private ShapeInfo uniqueShape;
    private Paint paint;
    private Random random;
    private int gridColumns;
    private int gridRows;
    private float cellWidth;
    private float cellHeight;
    private GameConfig gameConfig;
    private OnUniqueFoundListener listener;
    private long levelStartTime;
    private boolean isLevelComplete;
    
    public interface OnUniqueFoundListener {
        void onUniqueFound(boolean correct);
        void onLevelComplete();
    }
    
    private static class ShapeInfo {
        Shape.ShapeColor color;
        Shape.ShapeType type;
        float x, y;
        float size;
        boolean isUnique;
        
        ShapeInfo(Shape.ShapeColor color, Shape.ShapeType type, float x, float y, float size, boolean isUnique) {
            this.color = color;
            this.type = type;
            this.x = x;
            this.y = y;
            this.size = size;
            this.isUnique = isUnique;
        }
    }

    public FindUniqueView(Context context) {
        super(context);
        init();
    }

    public FindUniqueView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public FindUniqueView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        shapes = new ArrayList<>();
        paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        random = new Random();
        gameConfig = new GameConfig();
        setBackgroundColor(Color.parseColor("#F5F5F5"));
    }
    
    public void setGameConfig(GameConfig config) {
        this.gameConfig = config;
        generateNewLevel();
    }
    
    public void setOnUniqueFoundListener(OnUniqueFoundListener listener) {
        this.listener = listener;
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w > 0 && h > 0) {
            calculateGrid();
            generateNewLevel();
        }
    }
    
    private void calculateGrid() {
        
        int totalShapes = getTotalShapesForDifficulty();
        
        
        gridColumns = (int) Math.ceil(Math.sqrt(totalShapes));
        gridRows = (int) Math.ceil((double) totalShapes / gridColumns);
        
        cellWidth = getWidth() / gridColumns;
        cellHeight = getHeight() / gridRows;
    }
    
    private int getTotalShapesForDifficulty() {
        if (gameConfig == null) {
            return 9; 
        }
        
        switch (gameConfig.getDifficulty()) {
            case EASY:
                return 9; 
            case MEDIUM:
                return 16; 
            case HARD:
                return 25; 
            case EXPERT:
                return 36; 
            default:
                return 16;
        }
    }
    
    private void generateNewLevel() {
        if (getWidth() == 0 || getHeight() == 0) {
            return;
        }
        
        shapes.clear();
        isLevelComplete = false;
        levelStartTime = System.currentTimeMillis();
        
        calculateGrid();
        int totalShapes = getTotalShapesForDifficulty();
        
        
        Shape.ShapeColor baseColor = Shape.ShapeColor.values()[random.nextInt(Shape.ShapeColor.values().length)];
        Shape.ShapeType baseType = Shape.ShapeType.values()[random.nextInt(Shape.ShapeType.values().length)];
        
        
        Shape.ShapeColor uniqueColor = baseColor;
        Shape.ShapeType uniqueType = baseType;
        
        
        if (random.nextBoolean()) {
            
            List<Shape.ShapeColor> otherColors = new ArrayList<>();
            for (Shape.ShapeColor color : Shape.ShapeColor.values()) {
                if (color != baseColor) {
                    otherColors.add(color);
                }
            }
            uniqueColor = otherColors.get(random.nextInt(otherColors.size()));
        } else {
            
            List<Shape.ShapeType> otherTypes = new ArrayList<>();
            for (Shape.ShapeType type : Shape.ShapeType.values()) {
                if (type != baseType) {
                    otherTypes.add(type);
                }
            }
            uniqueType = otherTypes.get(random.nextInt(otherTypes.size()));
        }
        
        
        List<Integer> positions = new ArrayList<>();
        for (int i = 0; i < totalShapes; i++) {
            positions.add(i);
        }
        Collections.shuffle(positions);
        
        int uniqueIndex = positions.get(0); 
        
        for (int i = 0; i < totalShapes; i++) {
            int row = i / gridColumns;
            int col = i % gridColumns;
            
            float x = col * cellWidth + cellWidth / 2;
            float y = row * cellHeight + cellHeight / 2;
            float size = Math.min(cellWidth, cellHeight) * 0.6f;
            
            boolean isUnique = (i == uniqueIndex);
            Shape.ShapeColor color = isUnique ? uniqueColor : baseColor;
            Shape.ShapeType type = isUnique ? uniqueType : baseType;
            
            ShapeInfo shape = new ShapeInfo(color, type, x, y, size, isUnique);
            shapes.add(shape);
            
            if (isUnique) {
                uniqueShape = shape;
            }
        }
        
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        
        for (ShapeInfo shape : shapes) {
            drawShape(canvas, shape);
        }
    }
    
    private void drawShape(Canvas canvas, ShapeInfo shape) {
        paint.setColor(shape.color.getColorValue());
        paint.setStyle(Paint.Style.FILL);
        paint.setAlpha(255);
        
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
            
            
            for (ShapeInfo shape : shapes) {
                float distance = (float) Math.sqrt(
                    Math.pow(x - shape.x, 2) + Math.pow(y - shape.y, 2)
                );
                
                if (distance <= shape.size / 2) {
                    
                    if (shape.isUnique) {
                        
                        isLevelComplete = true;
                        if (listener != null) {
                            listener.onUniqueFound(true);
                            listener.onLevelComplete();
                        }
                        
                        postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                gameConfig.increaseLevel();
                                generateNewLevel();
                            }
                        }, 1000);
                    } else {
                        
                        if (listener != null) {
                            listener.onUniqueFound(false);
                        }
                    }
                    return true;
                }
            }
        }
        return super.onTouchEvent(event);
    }
    
    public void reset() {
        if (gameConfig != null) {
            gameConfig.resetGameStartTime();
        }
        generateNewLevel();
    }
    
    public GameConfig getGameConfig() {
        return gameConfig;
    }
}

