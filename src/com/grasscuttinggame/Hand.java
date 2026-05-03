package com.grasscuttinggame;

import java.awt.Graphics2D;
import java.awt.geom.Line2D;

public class Hand {
    private double centerX, centerY;
    private Finger[] fingers;
    private int fingerCount;
    
    private double upgradeLevel;
    private double attackSpeedMultiplier;
    private double damageMultiplier;
    private double rangeMultiplier;
    private double crushForce;
    
    private double rotationAngle;
    private double rotationSpeed;
    
    private double shakeIntensity;
    private double shakeTimer;
    
    public Hand(double centerX, double centerY) {
        this.centerX = centerX;
        this.centerY = centerY;
        this.fingerCount = 5;
        this.fingers = new Finger[fingerCount];
        
        this.upgradeLevel = 0;
        this.attackSpeedMultiplier = 1;
        this.damageMultiplier = 1;
        this.rangeMultiplier = 1;
        this.crushForce = 1;
        
        this.rotationAngle = 0;
        this.rotationSpeed = 0.02;
        
        this.shakeIntensity = 0;
        this.shakeTimer = 0;
        
        initFingers();
    }
    
    private void initFingers() {
        double baseRadius = 20;
        for (int i = 0; i < fingerCount; i++) {
            double angle = i * (Math.PI * 2 / fingerCount);
            double baseX = centerX + Math.cos(angle) * baseRadius;
            double baseY = centerY + Math.sin(angle) * baseRadius;
            fingers[i] = new Finger(baseX, baseY, i);
        }
    }
    
    public void update() {
        if (shakeTimer > 0) {
            shakeTimer--;
            shakeIntensity *= 0.9;
        }
        
        rotationAngle += rotationSpeed * (1 + upgradeLevel * 0.1);
        
        double baseRadius = 20;
        for (int i = 0; i < fingerCount; i++) {
            double angle = rotationAngle + i * (Math.PI * 2 / fingerCount);
            double baseX = centerX + Math.cos(angle) * baseRadius;
            double baseY = centerY + Math.sin(angle) * baseRadius;
            fingers[i].setBasePosition(baseX, baseY);
            fingers[i].update();
        }
    }
    
    public boolean canAttack() {
        for (Finger finger : fingers) {
            if (finger.canAttack()) {
                return true;
            }
        }
        return false;
    }
    
    public boolean isInReach(double targetX, double targetY) {
        double maxRange = 0;
        for (Finger finger : fingers) {
            maxRange = Math.max(maxRange, finger.getAttackRange() * rangeMultiplier);
        }
        
        double dist = Math.sqrt(
            Math.pow(targetX - centerX, 2) + 
            Math.pow(targetY - centerY, 2)
        );
        
        return dist <= maxRange;
    }
    
    public void attack(Enemy enemy) {
        Finger bestFinger = null;
        double bestDist = Double.MAX_VALUE;
        
        for (Finger finger : fingers) {
            if (finger.canAttack()) {
                double dist = Math.sqrt(
                    Math.pow(enemy.getX() - finger.getTipX(), 2) + 
                    Math.pow(enemy.getY() - finger.getTipY(), 2)
                );
                if (dist < bestDist) {
                    bestDist = dist;
                    bestFinger = finger;
                }
            }
        }
        
        if (bestFinger != null) {
            bestFinger.setDamage(10 * damageMultiplier);
            bestFinger.setCrushForce(crushForce);
            bestFinger.attack(enemy);
            
            if (enemy.isDead()) {
                shakeIntensity = 10;
                shakeTimer = 8;
            }
        }
    }
    
    public void draw(Graphics2D g2d) {
        double shakeX = 0, shakeY = 0;
        if (shakeTimer > 0) {
            shakeX = (Math.random() - 0.5) * shakeIntensity;
            shakeY = (Math.random() - 0.5) * shakeIntensity;
        }
        
        drawPalm(g2d, shakeX, shakeY);
        drawTendonNetwork(g2d, shakeX, shakeY);
        
        for (Finger finger : fingers) {
            finger.draw(g2d, upgradeLevel);
        }
        
        drawAttackRange(g2d, shakeX, shakeY);
    }
    
    private void drawPalm(Graphics2D g2d, double shakeX, double shakeY) {
        int palmRadius = 35 + (int)(upgradeLevel * 5);
        
        g2d.setColor(new java.awt.Color(
            (int)(60 + upgradeLevel * 15),
            (int)(120 + upgradeLevel * 10),
            (int)(180 + upgradeLevel * 5)
        ));
        g2d.fillOval(
            (int)(centerX + shakeX - palmRadius),
            (int)(centerY + shakeY - palmRadius),
            palmRadius * 2,
            palmRadius * 2
        );
        
        g2d.setColor(new java.awt.Color(
            (int)(80 + upgradeLevel * 20),
            (int)(160 + upgradeLevel * 15),
            (int)(220 + upgradeLevel * 10)
        ));
        int innerRadius = palmRadius - 10;
        g2d.fillOval(
            (int)(centerX + shakeX - innerRadius),
            (int)(centerY + shakeY - innerRadius),
            innerRadius * 2,
            innerRadius * 2
        );
        
        g2d.setColor(new java.awt.Color(
            (int)(100 + upgradeLevel * 25),
            (int)(200 + upgradeLevel * 10),
            255
        ));
        int coreRadius = innerRadius - 8;
        g2d.fillOval(
            (int)(centerX + shakeX - coreRadius),
            (int)(centerY + shakeY - coreRadius),
            coreRadius * 2,
            coreRadius * 2
        );
    }
    
    private void drawTendonNetwork(Graphics2D g2d, double shakeX, double shakeY) {
        int networkLines = 8 + (int)(upgradeLevel * 2);
        
        for (int i = 0; i < networkLines; i++) {
            double angle = rotationAngle + i * (Math.PI * 2 / networkLines);
            double innerRadius = 25;
            double outerRadius = 30 + upgradeLevel * 2;
            
            g2d.setColor(new java.awt.Color(
                (int)(150 + upgradeLevel * 10),
                (int)(140 + upgradeLevel * 8),
                (int)(120 + upgradeLevel * 5),
                150
            ));
            g2d.setStroke(new java.awt.BasicStroke(2.5f));
            g2d.draw(new Line2D.Double(
                centerX + shakeX + Math.cos(angle) * innerRadius,
                centerY + shakeY + Math.sin(angle) * innerRadius,
                centerX + shakeX + Math.cos(angle) * outerRadius,
                centerY + shakeY + Math.sin(angle) * outerRadius
            ));
        }
    }
    
    private void drawAttackRange(Graphics2D g2d, double shakeX, double shakeY) {
        if (upgradeLevel > 0) {
            double maxRange = 0;
            for (Finger finger : fingers) {
                maxRange = Math.max(maxRange, finger.getAttackRange() * rangeMultiplier);
            }
            
            double alpha = Math.min(0.3, 0.1 + upgradeLevel * 0.02);
            g2d.setColor(new java.awt.Color(
                (int)(50 + upgradeLevel * 20),
                (int)(150 + upgradeLevel * 10),
                (int)(200 + upgradeLevel * 5),
                (int)(alpha * 255)
            ));
            g2d.setStroke(new java.awt.BasicStroke(2 + (float)(upgradeLevel * 0.5)));
            g2d.drawOval(
                (int)(centerX + shakeX - maxRange),
                (int)(centerY + shakeY - maxRange),
                (int)(maxRange * 2),
                (int)(maxRange * 2)
            );
        }
    }
    
    public void addUpgradeLevel(double amount) {
        upgradeLevel += amount;
    }
    
    public void setAttackSpeedMultiplier(double multiplier) {
        this.attackSpeedMultiplier = multiplier;
        for (Finger finger : fingers) {
            finger.setAttackCooldown(30 / multiplier);
            finger.setAttackSpeed(8 * multiplier);
        }
    }
    
    public void setDamageMultiplier(double multiplier) {
        this.damageMultiplier = multiplier;
    }
    
    public void setRangeMultiplier(double multiplier) {
        this.rangeMultiplier = multiplier;
        for (Finger finger : fingers) {
            finger.setAttackRange(150 * multiplier);
        }
    }
    
    public void setCrushForce(double force) {
        this.crushForce = force;
    }
    
    public void setRotationSpeed(double speed) {
        this.rotationSpeed = speed;
    }
    
    public void setFingerLength(double length) {
        for (Finger finger : fingers) {
            finger.setLength(length);
        }
    }
    
    public double getCenterX() { return centerX; }
    public double getCenterY() { return centerY; }
    public double getUpgradeLevel() { return upgradeLevel; }
    public Finger[] getFingers() { return fingers; }
}
