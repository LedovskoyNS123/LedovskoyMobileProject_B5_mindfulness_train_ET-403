package com.example.myapplication;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

import java.util.Random;

public class    Shape {
    public enum ShapeType {
        CIRCLE, SQUARE, TRIANGLE
    }
    
    public enum ShapeColor {
        RED(Color.RED, "RED"),
        BLUE(Color.BLUE, "BLUE"),
        GREEN(Color.GREEN, "GREEN"),
        YELLOW(Color.YELLOW, "YELLOW"),
        MAGENTA(Color.MAGENTA, "MAGENTA"),
        CYAN(Color.CYAN, "CYAN");
        
        private int colorValue;
        private String name;
        
        ShapeColor(int colorValue, String name) {
            this.colorValue = colorValue;
            this.name = name;
        }
        
        public int getColorValue() {
            return colorValue;
        }
        
        public String getName() {
            return name;
        }
    }

    private float x, y;
    private float speedX, speedY;
    private int color;
    private ShapeColor shapeColor;
    private float size;
    private ShapeType type;
    private long lifeTime;
    private long maxLifeTime;
    private boolean isVisible;
    private Random random;
    private float speedMultiplier;
    private boolean isSelected;
    private boolean isMatched;

    public Shape(float x, float y, float screenWidth, float screenHeight) {
        this(x, y, screenWidth, screenHeight, null, null, 1.0f);
    }
    
    public Shape(float x, float y, float screenWidth, float screenHeight, 
                 ShapeColor color, ShapeType type, float speedMultiplier) {
        random = new Random();
        this.x = x;
        this.y = y;
        this.size = 40 + random.nextFloat() * 60; 
        this.speedMultiplier = speedMultiplier;
        
        
        float baseSpeed = 8.0f * speedMultiplier;
        this.speedX = (random.nextFloat() - 0.5f) * baseSpeed;
        this.speedY = (random.nextFloat() - 0.5f) * baseSpeed;
        
        
        if (color != null && type != null) {
            this.shapeColor = color;
            this.color = color.getColorValue();
            this.type = type;
        } else {
            
            this.shapeColor = ShapeColor.values()[random.nextInt(ShapeColor.values().length)];
            this.color = this.shapeColor.getColorValue();
            ShapeType[] types = ShapeType.values();
            this.type = types[random.nextInt(types.length)];
        }
        
        
        this.maxLifeTime = 3000 + random.nextInt(5000); 
        this.lifeTime = 0;
        this.isVisible = true;
        this.isSelected = false;
        this.isMatched = false;
    }
    
    public void setSpeedMultiplier(float multiplier) {
        this.speedMultiplier = multiplier;
        
        float baseSpeed = 8.0f * speedMultiplier;
        float currentSpeedX = Math.abs(speedX) / (speedMultiplier > 0 ? speedMultiplier : 1.0f);
        float currentSpeedY = Math.abs(speedY) / (speedMultiplier > 0 ? speedMultiplier : 1.0f);
        speedX = (speedX < 0 ? -1 : 1) * currentSpeedX * speedMultiplier;
        speedY = (speedY < 0 ? -1 : 1) * currentSpeedY * speedMultiplier;
    }

    public void update(long deltaTime, float screenWidth, float screenHeight) {
        lifeTime += deltaTime;
        
        
        x += speedX;
        y += speedY;
        
        
        if (x <= size || x >= screenWidth - size) {
            speedX = -speedX;
            x = Math.max(size, Math.min(screenWidth - size, x));
        }
        if (y <= size || y >= screenHeight - size) {
            speedY = -speedY;
            y = Math.max(size, Math.min(screenHeight - size, y));
        }
        
        
        if (lifeTime > maxLifeTime) {
            
            x = size + random.nextFloat() * (screenWidth - 2 * size);
            y = size + random.nextFloat() * (screenHeight - 2 * size);
            lifeTime = 0;
            maxLifeTime = 3000 + random.nextInt(5000);
            
            float baseSpeed = 8.0f * speedMultiplier;
            speedX = (random.nextFloat() - 0.5f) * baseSpeed;
            speedY = (random.nextFloat() - 0.5f) * baseSpeed;
            isVisible = true;
        }
        
        
        float fadeProgress = (float) lifeTime / maxLifeTime;
        if (fadeProgress < 0.1f) {
            
            isVisible = true;
        } else if (fadeProgress > 0.9f) {
            
            isVisible = fadeProgress < 1.0f;
        }
    }

    public void draw(Canvas canvas, Paint paint) {
        if (!isVisible) return;
        
        paint.setColor(color);
        paint.setStyle(Paint.Style.FILL);
        
        float alpha = 1.0f;
        float fadeProgress = (float) lifeTime / maxLifeTime;
        if (fadeProgress < 0.1f) {
            alpha = fadeProgress / 0.1f; 
        } else if (fadeProgress > 0.9f) {
            alpha = (1.0f - fadeProgress) / 0.1f; 
        }
        paint.setAlpha((int) (255 * alpha));
        
        switch (type) {
            case CIRCLE:
                canvas.drawCircle(x, y, size / 2, paint);
                break;
            case SQUARE:
                canvas.drawRect(x - size / 2, y - size / 2, 
                               x + size / 2, y + size / 2, paint);
                break;
            case TRIANGLE:
                drawTriangle(canvas, paint, x, y, size);
                break;
        }
        
        
        if (isSelected) {
            
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.YELLOW);
            paint.setAlpha((int) (100 * alpha)); 
            
            float glowSize = size * 1.5f; 
            
            switch (type) {
                case CIRCLE:
                    canvas.drawCircle(x, y, glowSize / 2, paint);
                    break;
                case SQUARE:
                    canvas.drawRect(x - glowSize / 2, y - glowSize / 2, 
                                   x + glowSize / 2, y + glowSize / 2, paint);
                    break;
                case TRIANGLE:
                    Path glowTrianglePath = new Path();
                    float glowHalfSize = glowSize / 2;
                    glowTrianglePath.moveTo(x, y - glowHalfSize);
                    glowTrianglePath.lineTo(x - glowHalfSize, y + glowHalfSize);
                    glowTrianglePath.lineTo(x + glowHalfSize, y + glowHalfSize);
                    glowTrianglePath.close();
                    canvas.drawPath(glowTrianglePath, paint);
                    break;
            }
            
            
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(12f);
            paint.setColor(Color.YELLOW);
            paint.setAlpha((int) (255 * alpha));
            switch (type) {
                case CIRCLE:
                    canvas.drawCircle(x, y, size / 2 + 8, paint);
                    break;
                case SQUARE:
                    canvas.drawRect(x - size / 2 - 8, y - size / 2 - 8, 
                                   x + size / 2 + 8, y + size / 2 + 8, paint);
                    break;
                case TRIANGLE:
                    Path trianglePath = new Path();
                    float halfSize = (size + 16) / 2;
                    trianglePath.moveTo(x, y - halfSize);
                    trianglePath.lineTo(x - halfSize, y + halfSize);
                    trianglePath.lineTo(x + halfSize, y + halfSize);
                    trianglePath.close();
                    canvas.drawPath(trianglePath, paint);
                    break;
            }
            
            
            paint.setStrokeWidth(6f);
            paint.setColor(Color.WHITE);
            paint.setAlpha((int) (255 * alpha));
            switch (type) {
                case CIRCLE:
                    canvas.drawCircle(x, y, size / 2 + 10, paint);
                    break;
                case SQUARE:
                    canvas.drawRect(x - size / 2 - 10, y - size / 2 - 10, 
                                   x + size / 2 + 10, y + size / 2 + 10, paint);
                    break;
                case TRIANGLE:
                    Path whiteTrianglePath = new Path();
                    float whiteHalfSize = (size + 20) / 2;
                    whiteTrianglePath.moveTo(x, y - whiteHalfSize);
                    whiteTrianglePath.lineTo(x - whiteHalfSize, y + whiteHalfSize);
                    whiteTrianglePath.lineTo(x + whiteHalfSize, y + whiteHalfSize);
                    whiteTrianglePath.close();
                    canvas.drawPath(whiteTrianglePath, paint);
                    break;
            }
        }
        
        
        if (isMatched) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(10f);
            paint.setColor(Color.GREEN);
            paint.setAlpha((int) (255 * alpha));
            switch (type) {
                case CIRCLE:
                    canvas.drawCircle(x, y, size / 2 + 8, paint);
                    break;
                case SQUARE:
                    canvas.drawRect(x - size / 2 - 8, y - size / 2 - 8, 
                                   x + size / 2 + 8, y + size / 2 + 8, paint);
                    break;
                case TRIANGLE:
                    Path trianglePath2 = new Path();
                    float halfSize2 = (size + 16) / 2;
                    trianglePath2.moveTo(x, y - halfSize2);
                    trianglePath2.lineTo(x - halfSize2, y + halfSize2);
                    trianglePath2.lineTo(x + halfSize2, y + halfSize2);
                    trianglePath2.close();
                    canvas.drawPath(trianglePath2, paint);
                    break;
            }
        }
        
        
        paint.setAlpha(255);
        paint.setStyle(Paint.Style.FILL);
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

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public float getSize() {
        return size;
    }

    public ShapeType getType() {
        return type;
    }
    
    public ShapeColor getShapeColor() {
        return shapeColor;
    }
    
    public String getColorName() {
        return shapeColor != null ? shapeColor.getName() : "UNKNOWN";
    }
    
    public boolean isPointInside(float touchX, float touchY) {
        float distance = (float) Math.sqrt(Math.pow(touchX - x, 2) + Math.pow(touchY - y, 2));
        return distance <= size / 2;
    }
    
    public boolean isSameAs(Shape other) {
        if (other == null) return false;
        return this.type == other.type && this.shapeColor == other.shapeColor;
    }
    
    public void setSelected(boolean selected) {
        this.isSelected = selected;
    }
    
    public boolean isSelected() {
        return isSelected;
    }
    
    public void setMatched(boolean matched) {
        this.isMatched = matched;
    }
    
    public boolean isMatched() {
        return isMatched;
    }
    
    public void resetSelection() {
        this.isSelected = false;
        this.isMatched = false;
    }
    
    public boolean isVisible() {
        return isVisible;
    }
}

