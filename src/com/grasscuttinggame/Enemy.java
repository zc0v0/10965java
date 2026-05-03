package com.grasscuttinggame;

import java.awt.Graphics2D;
import java.util.List;
import java.util.ArrayList;
import java.awt.geom.Point2D;

public abstract class Enemy {
    protected double x, y;
    protected double health;
    protected double maxHealth;
    protected double baseHealth;
    protected double speed;
    protected double baseSpeed;
    protected double size;
    protected int scoreValue;
    protected int baseScoreValue;
    
    protected boolean dead;
    protected double deathTimer;
    protected double maxDeathTime;
    
    protected Hand target;
    
    protected List<Point2D.Double> trail;
    protected int trailMaxLength;
    
    protected double angle;
    protected double angularVelocity;
    
    protected double shakeIntensity;
    protected double shakeTimer;
    
    protected int currentWave;
    
    public Enemy(double x, double y, Hand target, int wave) {
        this.x = x;
        this.y = y;
        this.target = target;
        this.currentWave = wave;
        this.dead = false;
        this.deathTimer = 0;
        this.maxDeathTime = 20;
        
        this.trail = new ArrayList<>();
        this.trailMaxLength = 10;
        
        this.angle = 0;
        this.angularVelocity = 0;
        
        this.shakeIntensity = 0;
        this.shakeTimer = 0;
        
        initStats();
        applyWaveMultiplier();
    }
    
    protected void applyWaveMultiplier() {
        double healthMultiplier = 1.0;
        double speedMultiplier = 1.0;
        double scoreMultiplier = 1.0;
        
        if (currentWave <= 3) {
            healthMultiplier = 0.6;
            speedMultiplier = 0.8;
            scoreMultiplier = 0.5;
        } else if (currentWave <= 5) {
            healthMultiplier = 0.8;
            speedMultiplier = 0.9;
            scoreMultiplier = 0.7;
        } else if (currentWave <= 10) {
            healthMultiplier = 1.0;
            speedMultiplier = 1.0;
            scoreMultiplier = 1.0;
        } else {
            int extraWaves = currentWave - 10;
            int extraTens = extraWaves / 10;
            healthMultiplier = 1.0 + extraTens * 0.2;
            speedMultiplier = 1.0 + extraTens * 0.1;
            scoreMultiplier = 1.0 + extraTens * 0.3;
        }
        
        this.maxHealth = this.baseHealth * healthMultiplier;
        this.health = this.maxHealth;
        this.speed = this.baseSpeed * speedMultiplier;
        this.scoreValue = (int)(this.baseScoreValue * scoreMultiplier);
        this.scoreValue = Math.max(1, this.scoreValue);
    }
    
    protected abstract void initStats();
    
    public void update() {
        if (dead) {
            deathTimer++;
            return;
        }
        
        if (shakeTimer > 0) {
            shakeTimer--;
            shakeIntensity *= 0.9;
        }
        
        trail.add(new Point2D.Double(x, y));
        if (trail.size() > trailMaxLength) {
            trail.remove(0);
        }
        
        moveTowardsTarget();
        updateRotation();
    }
    
    protected void moveTowardsTarget() {
        double dx = target.getCenterX() - x;
        double dy = target.getCenterY() - y;
        double distance = Math.sqrt(dx * dx + dy * dy);
        
        if (distance > 0) {
            double dirX = dx / distance;
            double dirY = dy / distance;
            
            x += dirX * speed;
            y += dirY * speed;
        }
    }
    
    protected void updateRotation() {
        double targetAngle = Math.atan2(
            target.getCenterY() - y,
            target.getCenterX() - x
        );
        
        double angleDiff = targetAngle - angle;
        while (angleDiff > Math.PI) angleDiff -= Math.PI * 2;
        while (angleDiff < -Math.PI) angleDiff += Math.PI * 2;
        
        angularVelocity += angleDiff * 0.1;
        angularVelocity *= 0.9;
        angle += angularVelocity;
    }
    
    public void takeDamage(double damage) {
        health -= damage;
        
        shakeIntensity = 8;
        shakeTimer = 6;
        
        if (health <= 0) {
            die();
        }
    }
    
    protected void die() {
        dead = true;
        health = 0;
    }
    
    public abstract void draw(Graphics2D g2d);
    
    protected void drawTrail(Graphics2D g2d, java.awt.Color baseColor) {
        for (int i = 0; i < trail.size(); i++) {
            Point2D.Double point = trail.get(i);
            float alpha = (float) (1.0 - (i / (double)trailMaxLength));
            alpha *= 0.5f;
            
            int red = baseColor.getRed();
            int green = baseColor.getGreen();
            int blue = baseColor.getBlue();
            
            g2d.setColor(new java.awt.Color(
                Math.min(255, red),
                Math.min(255, green),
                Math.min(255, blue),
                (int)(alpha * 255)
            ));
            
            float trailSize = (float)(size * (1 - i * 0.08));
            g2d.fillOval(
                (int)(point.x - trailSize / 2),
                (int)(point.y - trailSize / 2),
                (int)trailSize,
                (int)trailSize
            );
        }
    }
    
    protected void drawDeathEffect(Graphics2D g2d, java.awt.Color baseColor) {
        if (!dead) return;
        
        double progress = deathTimer / maxDeathTime;
        float alpha = (float)(1 - progress);
        float explosionSize = (float)(size * (1 + progress * 3));
        
        int red = baseColor.getRed();
        int green = baseColor.getGreen();
        int blue = baseColor.getBlue();
        
        g2d.setColor(new java.awt.Color(
            Math.min(255, red),
            Math.min(255, green),
            Math.min(255, blue),
            (int)(alpha * 200)
        ));
        g2d.fillOval(
            (int)(x - explosionSize / 2),
            (int)(y - explosionSize / 2),
            (int)explosionSize,
            (int)explosionSize
        );
        
        for (int i = 0; i < 8; i++) {
            double particleAngle = i * Math.PI / 4 + progress * 2;
            double particleDist = progress * size * 2;
            int px = (int)(x + Math.cos(particleAngle) * particleDist);
            int py = (int)(y + Math.sin(particleAngle) * particleDist);
            
            g2d.setColor(new java.awt.Color(
                Math.min(255, red + 50),
                Math.min(255, green + 30),
                Math.min(255, blue + 20),
                (int)(alpha * 150)
            ));
            g2d.fillOval(px - 3, py - 3, 6, 6);
        }
    }
    
    public double getX() { return x; }
    public double getY() { return y; }
    public double getSize() { return size; }
    public int getScoreValue() { return scoreValue; }
    public boolean isDead() { return dead; }
    public boolean isFullyDead() { return dead && deathTimer >= maxDeathTime; }
}
