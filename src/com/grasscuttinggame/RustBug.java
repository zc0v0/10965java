package com.grasscuttinggame;

import java.awt.Graphics2D;
import java.awt.geom.Line2D;
import java.awt.geom.Ellipse2D;

public class RustBug extends Enemy {
    private int legCount;
    private double[] legAngles;
    private double animationTimer;
    private double wiggleIntensity;
    
    public RustBug(double x, double y, Hand target, int wave) {
        super(x, y, target, wave);
        this.legCount = 6;
        this.legAngles = new double[legCount];
        this.animationTimer = 0;
        this.wiggleIntensity = 0.3;
    }
    
    @Override
    protected void initStats() {
        this.baseHealth = 10;
        this.baseSpeed = 1.5;
        this.baseScoreValue = 10;
        this.health = this.baseHealth;
        this.maxHealth = this.baseHealth;
        this.speed = this.baseSpeed;
        this.size = 20;
        this.scoreValue = this.baseScoreValue;
        this.trailMaxLength = 8;
    }
    
    @Override
    public void update() {
        super.update();
        
        animationTimer += 0.2;
        for (int i = 0; i < legCount; i++) {
            legAngles[i] = Math.sin(animationTimer + i * 0.5) * wiggleIntensity;
        }
    }
    
    @Override
    public void draw(Graphics2D g2d) {
        java.awt.Color baseColor = new java.awt.Color(180, 100, 40);
        
        if (dead) {
            drawDeathEffect(g2d, baseColor);
            return;
        }
        
        drawTrail(g2d, baseColor);
        
        double shakeX = 0, shakeY = 0;
        if (shakeTimer > 0) {
            shakeX = (Math.random() - 0.5) * shakeIntensity;
            shakeY = (Math.random() - 0.5) * shakeIntensity;
        }
        
        drawBody(g2d, shakeX, shakeY);
        drawLegs(g2d, shakeX, shakeY);
        drawHead(g2d, shakeX, shakeY);
        drawHealthBar(g2d, shakeX, shakeY);
    }
    
    private void drawBody(Graphics2D g2d, double shakeX, double shakeY) {
        double bodyWidth = size;
        double bodyHeight = size * 0.7;
        
        g2d.setColor(new java.awt.Color(160, 80, 30));
        g2d.fill(new Ellipse2D.Double(
            x + shakeX - bodyWidth / 2,
            y + shakeY - bodyHeight / 2,
            bodyWidth,
            bodyHeight
        ));
        
        g2d.setColor(new java.awt.Color(200, 120, 60));
        g2d.fill(new Ellipse2D.Double(
            x + shakeX - bodyWidth / 2 + 2,
            y + shakeY - bodyHeight / 2 + 2,
            bodyWidth - 4,
            bodyHeight - 4
        ));
        
        g2d.setColor(new java.awt.Color(140, 60, 20));
        g2d.setStroke(new java.awt.BasicStroke(1.5f));
        for (int i = 0; i < 3; i++) {
            double rustX = x + shakeX + (Math.random() - 0.5) * bodyWidth * 0.6;
            double rustY = y + shakeY + (Math.random() - 0.5) * bodyHeight * 0.6;
            g2d.fillOval((int)rustX - 2, (int)rustY - 2, 4, 4);
        }
    }
    
    private void drawLegs(Graphics2D g2d, double shakeX, double shakeY) {
        double legLength = size * 0.8;
        double baseAngle = angle;
        
        g2d.setColor(new java.awt.Color(120, 60, 20));
        g2d.setStroke(new java.awt.BasicStroke(2.5f));
        
        for (int i = 0; i < legCount / 2; i++) {
            double offsetAngle = (i - legCount / 4.0) * 0.4;
            double legAngleTop = baseAngle + Math.PI / 2 + offsetAngle + legAngles[i];
            double legAngleBottom = baseAngle - Math.PI / 2 + offsetAngle + legAngles[i + 3];
            
            double bodyRadius = size * 0.35;
            
            double startTopX = x + shakeX + Math.cos(legAngleTop - Math.PI) * bodyRadius;
            double startTopY = y + shakeY + Math.sin(legAngleTop - Math.PI) * bodyRadius;
            double endTopX = startTopX + Math.cos(legAngleTop) * legLength;
            double endTopY = startTopY + Math.sin(legAngleTop) * legLength;
            
            double startBottomX = x + shakeX + Math.cos(legAngleBottom + Math.PI) * bodyRadius;
            double startBottomY = y + shakeY + Math.sin(legAngleBottom + Math.PI) * bodyRadius;
            double endBottomX = startBottomX + Math.cos(legAngleBottom) * legLength;
            double endBottomY = startBottomY + Math.sin(legAngleBottom) * legLength;
            
            g2d.draw(new Line2D.Double(startTopX, startTopY, endTopX, endTopY));
            g2d.draw(new Line2D.Double(startBottomX, startBottomY, endBottomX, endBottomY));
            
            g2d.fillOval((int)endTopX - 2, (int)endTopY - 2, 4, 4);
            g2d.fillOval((int)endBottomX - 2, (int)endBottomY - 2, 4, 4);
        }
    }
    
    private void drawHead(Graphics2D g2d, double shakeX, double shakeY) {
        double headSize = size * 0.5;
        double headX = x + shakeX + Math.cos(angle) * size * 0.3;
        double headY = y + shakeY + Math.sin(angle) * size * 0.3;
        
        g2d.setColor(new java.awt.Color(140, 70, 30));
        g2d.fillOval(
            (int)(headX - headSize / 2),
            (int)(headY - headSize / 2),
            (int)headSize,
            (int)headSize
        );
        
        g2d.setColor(java.awt.Color.RED);
        double eyeOffset = headSize * 0.25;
        double eyeSize = 3;
        g2d.fillOval(
            (int)(headX + Math.cos(angle + 0.5) * eyeOffset - eyeSize / 2),
            (int)(headY + Math.sin(angle + 0.5) * eyeOffset - eyeSize / 2),
            (int)eyeSize,
            (int)eyeSize
        );
        g2d.fillOval(
            (int)(headX + Math.cos(angle - 0.5) * eyeOffset - eyeSize / 2),
            (int)(headY + Math.sin(angle - 0.5) * eyeOffset - eyeSize / 2),
            (int)eyeSize,
            (int)eyeSize
        );
        
        g2d.setColor(new java.awt.Color(100, 50, 15));
        g2d.setStroke(new java.awt.BasicStroke(1.5f));
        double antennaLength = size * 0.6;
        g2d.draw(new Line2D.Double(
            headX,
            headY,
            headX + Math.cos(angle + 0.8) * antennaLength,
            headY + Math.sin(angle + 0.8) * antennaLength
        ));
        g2d.draw(new Line2D.Double(
            headX,
            headY,
            headX + Math.cos(angle - 0.8) * antennaLength,
            headY + Math.sin(angle - 0.8) * antennaLength
        ));
    }
    
    private void drawHealthBar(Graphics2D g2d, double shakeX, double shakeY) {
        if (health >= maxHealth) return;
        
        double barWidth = size;
        double barHeight = 4;
        double barX = x + shakeX - barWidth / 2;
        double barY = y + shakeY - size * 0.8;
        
        g2d.setColor(java.awt.Color.DARK_GRAY);
        g2d.fillRect((int)barX, (int)barY, (int)barWidth, (int)barHeight);
        
        double healthPercent = health / maxHealth;
        g2d.setColor(new java.awt.Color(200, 50, 50));
        g2d.fillRect((int)barX, (int)barY, (int)(barWidth * healthPercent), (int)barHeight);
    }
}
