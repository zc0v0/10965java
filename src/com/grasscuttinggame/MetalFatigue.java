package com.grasscuttinggame;

import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.Line2D;

public class MetalFatigue extends Enemy {
    private int segmentCount;
    private double[] segmentOffsets;
    private double animationTimer;
    private double crackPhase;
    private double[] crackAngles;
    
    public MetalFatigue(double x, double y, Hand target, int wave) {
        super(x, y, target, wave);
        this.segmentCount = 4;
        this.segmentOffsets = new double[segmentCount];
        this.animationTimer = 0;
        this.crackPhase = 0;
        this.crackAngles = new double[] {0.2, 1.2, 2.1, 3.0, 4.5, 5.2};
    }
    
    @Override
    protected void initStats() {
        this.baseHealth = 25;
        this.baseSpeed = 1.0;
        this.baseScoreValue = 25;
        this.health = this.baseHealth;
        this.maxHealth = this.baseHealth;
        this.speed = this.baseSpeed;
        this.size = 30;
        this.scoreValue = this.baseScoreValue;
        this.trailMaxLength = 12;
    }
    
    @Override
    public void update() {
        super.update();
        
        animationTimer += 0.15;
        crackPhase += 0.1;
        
        for (int i = 0; i < segmentCount; i++) {
            segmentOffsets[i] = Math.sin(animationTimer + i * 0.8) * 3;
        }
    }
    
    @Override
    public void draw(Graphics2D g2d) {
        java.awt.Color baseColor = new java.awt.Color(120, 120, 140);
        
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
        
        drawMainBody(g2d, shakeX, shakeY);
        drawCracks(g2d, shakeX, shakeY);
        drawFloatingParticles(g2d, shakeX, shakeY);
        drawHealthBar(g2d, shakeX, shakeY);
    }
    
    private void drawMainBody(Graphics2D g2d, double shakeX, double shakeY) {
        double bodySize = size;
        double halfSize = bodySize / 2;
        
        g2d.setColor(new java.awt.Color(100, 100, 120));
        for (int i = 0; i < segmentCount; i++) {
            double offsetX = segmentOffsets[i] * Math.cos(angle + Math.PI / 2);
            double offsetY = segmentOffsets[i] * Math.sin(angle + Math.PI / 2);
            
            double segX = x + shakeX + offsetX + 
                Math.cos(angle) * (i - segmentCount / 2.0 + 0.5) * (bodySize / segmentCount);
            double segY = y + shakeY + offsetY + 
                Math.sin(angle) * (i - segmentCount / 2.0 + 0.5) * (bodySize / segmentCount);
            
            g2d.fill(new Rectangle2D.Double(
                segX - halfSize / segmentCount,
                segY - halfSize / segmentCount,
                halfSize / segmentCount * 2,
                halfSize / segmentCount * 2
            ));
        }
        
        g2d.setColor(new java.awt.Color(140, 140, 160));
        g2d.fill(new Rectangle2D.Double(
            x + shakeX - halfSize * 0.8,
            y + shakeY - halfSize * 0.8,
            halfSize * 1.6,
            halfSize * 1.6
        ));
        
        g2d.setColor(new java.awt.Color(160, 160, 180));
        g2d.setStroke(new java.awt.BasicStroke(2.5f));
        g2d.draw(new Rectangle2D.Double(
            x + shakeX - halfSize * 0.8,
            y + shakeY - halfSize * 0.8,
            halfSize * 1.6,
            halfSize * 1.6
        ));
        
        g2d.setColor(new java.awt.Color(80, 80, 100));
        g2d.setStroke(new java.awt.BasicStroke(1.5f));
        for (int i = 0; i < 3; i++) {
            double lineOffset = (i - 1) * (halfSize * 0.3);
            g2d.draw(new Line2D.Double(
                x + shakeX + Math.cos(angle + Math.PI / 2) * lineOffset - 
                    Math.cos(angle) * halfSize * 0.6,
                y + shakeY + Math.sin(angle + Math.PI / 2) * lineOffset - 
                    Math.sin(angle) * halfSize * 0.6,
                x + shakeX + Math.cos(angle + Math.PI / 2) * lineOffset + 
                    Math.cos(angle) * halfSize * 0.6,
                y + shakeY + Math.sin(angle + Math.PI / 2) * lineOffset + 
                    Math.sin(angle) * halfSize * 0.6
            ));
        }
    }
    
    private void drawCracks(Graphics2D g2d, double shakeX, double shakeY) {
        double halfSize = size / 2;
        
        g2d.setColor(new java.awt.Color(60, 60, 80));
        g2d.setStroke(new java.awt.BasicStroke(1.5f));
        
        for (int i = 0; i < crackAngles.length; i++) {
            double crackAngle = crackAngles[i] + crackPhase * 0.05;
            double crackLength = halfSize * 0.6 + Math.sin(animationTimer + i) * 5;
            
            double startX = x + shakeX + Math.cos(crackAngle) * halfSize * 0.2;
            double startY = y + shakeY + Math.sin(crackAngle) * halfSize * 0.2;
            double endX = startX + Math.cos(crackAngle) * crackLength;
            double endY = startY + Math.sin(crackAngle) * crackLength;
            
            g2d.draw(new Line2D.Double(startX, startY, endX, endY));
            
            for (int j = 0; j < 2; j++) {
                double branchRatio = 0.4 + j * 0.3;
                double branchX = startX + (endX - startX) * branchRatio;
                double branchY = startY + (endY - startY) * branchRatio;
                double branchAngle = crackAngle + (j == 0 ? 0.5 : -0.5);
                double branchLength = crackLength * 0.3;
                
                g2d.draw(new Line2D.Double(
                    branchX, branchY,
                    branchX + Math.cos(branchAngle) * branchLength,
                    branchY + Math.sin(branchAngle) * branchLength
                ));
            }
        }
        
        double healthPercent = health / maxHealth;
        if (healthPercent < 0.5) {
            g2d.setColor(new java.awt.Color(255, 100, 100, (int)((1 - healthPercent) * 200)));
            g2d.setStroke(new java.awt.BasicStroke(2.0f));
            for (int i = 0; i < crackAngles.length; i++) {
                if (i % 2 == 0) {
                    double crackAngle = crackAngles[i] + crackPhase * 0.05;
                    double pulseIntensity = Math.sin(animationTimer * 2) * 0.3 + 0.7;
                    
                    double startX = x + shakeX + Math.cos(crackAngle) * halfSize * 0.1;
                    double startY = y + shakeY + Math.sin(crackAngle) * halfSize * 0.1;
                    double endX = startX + Math.cos(crackAngle) * halfSize * 0.5 * pulseIntensity;
                    double endY = startY + Math.sin(crackAngle) * halfSize * 0.5 * pulseIntensity;
                    
                    g2d.draw(new Line2D.Double(startX, startY, endX, endY));
                }
            }
        }
    }
    
    private void drawFloatingParticles(Graphics2D g2d, double shakeX, double shakeY) {
        g2d.setColor(new java.awt.Color(100, 100, 120, 100));
        
        for (int i = 0; i < 5; i++) {
            double particleAngle = i * Math.PI * 2 / 5 + animationTimer * 0.5;
            double particleDist = size * 0.7 + Math.sin(animationTimer + i * 1.5) * 10;
            double particleSize = 3 + Math.sin(animationTimer * 2 + i) * 1;
            
            int px = (int)(x + shakeX + Math.cos(particleAngle) * particleDist);
            int py = (int)(y + shakeY + Math.sin(particleAngle) * particleDist);
            
            g2d.fillOval(
                (int)(px - particleSize / 2),
                (int)(py - particleSize / 2),
                (int)particleSize,
                (int)particleSize
            );
        }
    }
    
    private void drawHealthBar(Graphics2D g2d, double shakeX, double shakeY) {
        if (health >= maxHealth) return;
        
        double barWidth = size;
        double barHeight = 5;
        double barX = x + shakeX - barWidth / 2;
        double barY = y + shakeY - size * 0.8;
        
        g2d.setColor(java.awt.Color.DARK_GRAY);
        g2d.fillRect((int)barX, (int)barY, (int)barWidth, (int)barHeight);
        
        double healthPercent = health / maxHealth;
        g2d.setColor(new java.awt.Color(180, 180, 200));
        g2d.fillRect((int)barX, (int)barY, (int)(barWidth * healthPercent), (int)barHeight);
    }
}
