package com.example.myapplication;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class AttentionTrainingView extends View {
    private List<Shape> shapes;
    private Paint paint;
    private Random random;
    private long lastUpdateTime;
    private GameConfig gameConfig;
    private long lastLevelIncreaseTime;
    private static final long LEVEL_INCREASE_INTERVAL = 30000; 
    private Shape firstSelectedShape;
    private OnPairMatchedListener pairMatchedListener;
    
    public interface OnPairMatchedListener {
        void onPairMatched(boolean correct);
        void onLevelComplete();
    }

    public AttentionTrainingView(Context context) {
        super(context);
        init();
    }

    public AttentionTrainingView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public AttentionTrainingView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        shapes = new ArrayList<>();
        paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        random = new Random();
        lastUpdateTime = System.currentTimeMillis();
        lastLevelIncreaseTime = System.currentTimeMillis();
        gameConfig = new GameConfig();
        

        setBackgroundColor(Color.parseColor("#F5F5F5"));
    }
    
    public void setGameConfig(GameConfig config) {
        this.gameConfig = config;
        lastLevelIncreaseTime = System.currentTimeMillis();
        firstSelectedShape = null;
        resetSelections();
        float width = getWidth();
        float height = getHeight();
        if (width > 0 && height > 0) {
            createShapes(width, height);
            invalidate();
        }
    }
    
    public void setOnPairMatchedListener(OnPairMatchedListener listener) {
        this.pairMatchedListener = listener;
    }
    
    private void resetSelections() {
        if (shapes != null) {
            for (Shape shape : shapes) {
                shape.resetSelection();
            }
        }
        firstSelectedShape = null;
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
        
        if (gameConfig == null) {
            gameConfig = new GameConfig();
        }
        
        float speedMultiplier = gameConfig.getCurrentSpeedMultiplier();
        
        if (gameConfig.getGameMode() == GameConfig.GameMode.CUSTOM) {
            Map<String, Integer> shapeCounts = gameConfig.getAllShapeCounts();
            Shape.ShapeColor[] colors = Shape.ShapeColor.values();
            Shape.ShapeType[] types = Shape.ShapeType.values();
            
            for (Shape.ShapeColor color : colors) {
                for (Shape.ShapeType type : types) {
                    int count = gameConfig.getShapeCount(color.getName(), type.name());
                    for (int i = 0; i < count; i++) {
                        float x = 50 + random.nextFloat() * (width - 100);
                        float y = 50 + random.nextFloat() * (height - 100);
                        shapes.add(new Shape(x, y, width, height, color, type, speedMultiplier));
                    }
                }
            }
        } else {
            int numShapes = gameConfig.getDifficulty().getDefaultShapes();
            if (numShapes % 2 != 0) {
                numShapes++;
            }
            
            Shape.ShapeColor[] colors = Shape.ShapeColor.values();
            Shape.ShapeType[] types = Shape.ShapeType.values();

            for (int i = 0; i < numShapes / 2; i++) {
                Shape.ShapeColor color = colors[random.nextInt(colors.length)];
                Shape.ShapeType type = types[random.nextInt(types.length)];
                

                for (int j = 0; j < 2; j++) {
                    float x = 50 + random.nextFloat() * (width - 100);
                    float y = 50 + random.nextFloat() * (height - 100);
                    shapes.add(new Shape(x, y, width, height, color, type, speedMultiplier));
                }
            }
            

            java.util.Collections.shuffle(shapes);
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
        
        for (Shape shape : shapes) {
            shape.update(deltaTime, width, height);
            shape.draw(canvas, paint);
        }
        

        invalidate();
    }
    
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            float x = event.getX();
            float y = event.getY();
            
            
            Shape touchedShape = null;
            for (Shape shape : shapes) {
                if (shape.isPointInside(x, y) && shape.isVisible() && !shape.isMatched()) {
                    touchedShape = shape;
                    break;
                }
            }
            
            if (touchedShape != null) {
                if (firstSelectedShape == null) {
                    firstSelectedShape = touchedShape;
                    touchedShape.setSelected(true);
                    invalidate();
                } else {
                    if (firstSelectedShape == touchedShape) {
                        firstSelectedShape.setSelected(false);
                        firstSelectedShape = null;
                        invalidate();
                    } else {
                        if (firstSelectedShape.isSameAs(touchedShape)) {
                            firstSelectedShape.setMatched(true);
                            touchedShape.setMatched(true);
                            firstSelectedShape.setSelected(false);
                            touchedShape.setSelected(false);

                            if (gameConfig != null) {
                                gameConfig.increaseLevel();
                                

                                float newSpeedMultiplier = gameConfig.getCurrentSpeedMultiplier();
                                for (Shape shape : shapes) {
                                    shape.setSpeedMultiplier(newSpeedMultiplier);
                                }
                                
                                if (pairMatchedListener != null) {
                                    pairMatchedListener.onPairMatched(true);
                                    pairMatchedListener.onLevelComplete();
                                }
                            }
                            
                            firstSelectedShape = null;
                            

                            postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    resetSelections();
                                    float width = getWidth();
                                    float height = getHeight();
                                    if (width > 0 && height > 0) {
                                        createShapes(width, height);
                                        invalidate();
                                    }
                                }
                            }, 1000);
                            
                        } else {
                            
                            firstSelectedShape.setSelected(false);
                            firstSelectedShape = touchedShape;
                            touchedShape.setSelected(true);
                            
                            if (pairMatchedListener != null) {
                                pairMatchedListener.onPairMatched(false);
                            }
                        }
                        invalidate();
                    }
                }
                return true;
            }
        }
        return super.onTouchEvent(event);
    }

    public void reset() {
        if (gameConfig != null) {
            gameConfig.resetGameStartTime();
        }
        resetSelections();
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

