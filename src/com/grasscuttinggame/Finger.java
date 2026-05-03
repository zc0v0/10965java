package com.grasscuttinggame;

import java.awt.Graphics2D;
import java.awt.geom.Line2D;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;

public class Finger {
    private static final int MAX_TRAIL_LENGTH = 20;
    
    private double baseX, baseY;
    private double tipX, tipY;
    private double targetTipX, targetTipY;
    private double length;
    private int index;
    
    private double angle;
    private double angularVelocity;
    private double angleOffset;
    
    private double attackTimer;
    private double attackCooldown;
    private boolean isAttacking;
    private boolean isRetracting;
    private double attackSpeed;
    private double attackRange;
    
    private List<Point2D.Double> trail;
    private List<Double> trailAngles;
    private double trailCounter;
    
    private double shakeIntensity;
    private double shakeTimer;
    
    private double damage;
    private double crushForce;
    
    public Finger(double baseX, double baseY, int index) {
        this.baseX = baseX;
        this.baseY = baseY;
        this.index = index;
        this.length = 120;
        this.angularVelocity = 0;
        this.angleOffset = index * (Math.PI * 2 / 5);
        this.angle = angleOffset;
        
        this.attackCooldown = 30;
        this.attackTimer = 0;
        this.isAttacking = false;
        this.isRetracting = false;
        this.attackSpeed = 8;
        this.attackRange = 150;
        
        this.trail = new ArrayList<>();
        this.trailAngles = new ArrayList<>();
        this.trailCounter = 0;
        
        this.shakeIntensity = 0;
        this.shakeTimer = 0;
        
        this.damage = 10;
        this.crushForce = 1;
        
        this.tipX = baseX + Math.cos(angle) * length;
        this.tipY = baseY + Math.sin(angle) * length;
        this.targetTipX = tipX;
        this.targetTipY = tipY;
    }
    
    public void update() {
        if (shakeTimer > 0) {
            shakeTimer--;
            shakeIntensity *= 0.95;
        }
        
        trailCounter++;
        if (trailCounter >= 0.5) {
            trailCounter = 0;
            trail.add(0, new Point2D.Double(tipX, tipY));
            trailAngles.add(0, angle);
            if (trail.size() > MAX_TRAIL_LENGTH) {
                trail.remove(trail.size() - 1);
                trailAngles.remove(trailAngles.size() - 1);
            }
        }
        
        if (isAttacking) {
            updateAttack();
        } else {
            updateIdle();
        }
        
        tipX += (targetTipX - tipX) * 0.3;
        tipY += (targetTipY - tipY) * 0.3;
        
        if (attackTimer > 0) {
            attackTimer--;
        }
    }
    
    private void updateIdle() {
        angleOffset += 0.02 * (1 + crushForce * 0.1);
        double targetAngle = angleOffset + Math.sin(System.currentTimeMillis() * 0.003 + index) * 0.2;
        
        double angleDiff = targetAngle - angle;
        while (angleDiff > Math.PI) angleDiff -= Math.PI * 2;
        while (angleDiff < -Math.PI) angleDiff += Math.PI * 2;
        
        angularVelocity += angleDiff * 0.1;
        angularVelocity *= 0.9;
        angle += angularVelocity;
        
        targetTipX = baseX + Math.cos(angle) * length;
        targetTipY = baseY + Math.sin(angle) * length;
    }
    
    private void updateAttack() {
        if (isRetracting) {
            double distToBase = Math.sqrt(
                Math.pow(tipX - baseX, 2) + 
                Math.pow(tipY - baseY, 2)
            );
            
            if (distToBase < length * 1.1) {
                isRetracting = false;
                isAttacking = false;
                attackTimer = attackCooldown;
            } else {
                double dirX = (baseX - tipX) / distToBase;
                double dirY = (baseY - tipY) / distToBase;
                targetTipX = tipX + dirX * attackSpeed * 1.5;
                targetTipY = tipY + dirY * attackSpeed * 1.5;
            }
        } else {
            double distToTarget = Math.sqrt(
                Math.pow(targetTipX - tipX, 2) + 
                Math.pow(targetTipY - tipY, 2)
            );
            
            if (distToTarget < 10) {
                isRetracting = true;
                shakeIntensity = 15;
                shakeTimer = 10;
            } else {
                double dirX = (targetTipX - tipX) / distToTarget;
                double dirY = (targetTipY - tipY) / distToTarget;
                tipX += dirX * attackSpeed;
                tipY += dirY * attackSpeed;
            }
        }
        
        angle = Math.atan2(tipY - baseY, tipX - baseX);
    }
    
    public boolean canAttack() {
        return !isAttacking && attackTimer <= 0;
    }
    
    public void attack(Enemy enemy) {
        if (!canAttack()) return;
        
        isAttacking = true;
        isRetracting = false;
        targetTipX = enemy.getX();
        targetTipY = enemy.getY();
        
        enemy.takeDamage(damage * crushForce);
        
        if (enemy.isDead()) {
            shakeIntensity = 20;
            shakeTimer = 15;
        }
    }
    
    public void draw(Graphics2D g2d, double upgradeLevel) {
        double actualTrailLength = Math.min(MAX_TRAIL_LENGTH, 5 + upgradeLevel * 3);
        
        for (int i = 0; i < Math.min(trail.size(), (int)actualTrailLength); i++) {
            Point2D.Double point = trail.get(i);
            double trailAngle = trailAngles.get(i);
            float alpha = (float) (1.0 - (i / actualTrailLength));
            alpha = Math.max(0, alpha * 0.5f);
            
            g2d.setColor(new java.awt.Color(
                (int)(50 + upgradeLevel * 20),
                (int)(150 + upgradeLevel * 10),
                (int)(200 + upgradeLevel * 5),
                (int)(alpha * 255)
            ));
            
            double trailLength = length * (1 - i * 0.02);
            double trailBaseX = point.x - Math.cos(trailAngle) * trailLength * 0.8;
            double trailBaseY = point.y - Math.sin(trailAngle) * trailLength * 0.8;
            
            g2d.setStroke(new java.awt.BasicStroke(
                Math.max(1, 4 - i * 0.2f)
            ));
            g2d.draw(new Line2D.Double(trailBaseX, trailBaseY, point.x, point.y));
        }
        
        drawTendons(g2d, upgradeLevel);
        drawFinger(g2d, upgradeLevel);
        drawTip(g2d, upgradeLevel);
    }
    
    private void drawTendons(Graphics2D g2d, double upgradeLevel) {
        int tendonCount = 3 + (int)(upgradeLevel * 0.5);
        double tendonWidth = 2 + upgradeLevel * 0.5;
        
        for (int i = 0; i < tendonCount; i++) {
            double offset = (i - tendonCount / 2.0) * 5;
            double offsetAngle = angle + Math.PI / 2;
            double perpX = Math.cos(offsetAngle);
            double perpY = Math.sin(offsetAngle);
            
            g2d.setColor(new java.awt.Color(
                (int)(180 + upgradeLevel * 10),
                (int)(160 + upgradeLevel * 5),
                (int)(140 + upgradeLevel * 3)
            ));
            g2d.setStroke(new java.awt.BasicStroke((float)tendonWidth));
            g2d.draw(new Line2D.Double(
                baseX + perpX * offset,
                baseY + perpY * offset,
                tipX + perpX * offset * 0.3,
                tipY + perpY * offset * 0.3
            ));
        }
    }
    
    private void drawFinger(Graphics2D g2d, double upgradeLevel) {
        double shakeX = 0, shakeY = 0;
        if (shakeTimer > 0) {
            shakeX = (Math.random() - 0.5) * shakeIntensity;
            shakeY = (Math.random() - 0.5) * shakeIntensity;
        }
        
        double fingerWidth = 6 + upgradeLevel * 1;
        g2d.setColor(new java.awt.Color(
            (int)(80 + upgradeLevel * 20),
            (int)(180 + upgradeLevel * 10),
            (int)(220 + upgradeLevel * 5)
        ));
        g2d.setStroke(new java.awt.BasicStroke((float)fingerWidth));
        g2d.draw(new Line2D.Double(
            baseX + shakeX,
            baseY + shakeY,
            tipX + shakeX,
            tipY + shakeY
        ));
        
        g2d.setColor(new java.awt.Color(
            (int)(100 + upgradeLevel * 20),
            (int)(200 + upgradeLevel * 10),
            (int)(240 + upgradeLevel * 5)
        ));
        g2d.setStroke(new java.awt.BasicStroke((float)(fingerWidth * 0.6)));
        g2d.draw(new Line2D.Double(
            baseX + shakeX,
            baseY + shakeY,
            tipX + shakeX,
            tipY + shakeY
        ));
    }
    
    private void drawTip(Graphics2D g2d, double upgradeLevel) {
        double shakeX = 0, shakeY = 0;
        if (shakeTimer > 0) {
            shakeX = (Math.random() - 0.5) * shakeIntensity;
            shakeY = (Math.random() - 0.5) * shakeIntensity;
        }
        
        int tipSize = 10 + (int)(upgradeLevel * 2);
        
        g2d.setColor(new java.awt.Color(
            (int)(120 + upgradeLevel * 20),
            (int)(220 + upgradeLevel * 10),
            (int)(255)
        ));
        g2d.fillOval(
            (int)(tipX + shakeX - tipSize / 2),
            (int)(tipY + shakeY - tipSize / 2),
            tipSize,
            tipSize
        );
        
        g2d.setColor(new java.awt.Color(
            (int)(200 + upgradeLevel * 10),
            (int)(240 + upgradeLevel * 5),
            255
        ));
        g2d.fillOval(
            (int)(tipX + shakeX - tipSize / 4),
            (int)(tipY + shakeY - tipSize / 4),
            tipSize / 2,
            tipSize / 2
        );
    }
    
    public void setBasePosition(double x, double y) {
        this.baseX = x;
        this.baseY = y;
    }
    
    public void setAttackCooldown(double cooldown) {
        this.attackCooldown = cooldown;
    }
    
    public void setAttackSpeed(double speed) {
        this.attackSpeed = speed;
    }
    
    public void setAttackRange(double range) {
        this.attackRange = range;
    }
    
    public void setDamage(double damage) {
        this.damage = damage;
    }
    
    public void setCrushForce(double force) {
        this.crushForce = force;
    }
    
    public void setLength(double length) {
        this.length = length;
    }
    
    public double getTipX() { return tipX; }
    public double getTipY() { return tipY; }
    public double getAttackRange() { return attackRange; }
    public double getLength() { return length; }
    public double getAttackSpeed() { return attackSpeed; }
    public double getAttackCooldown() { return attackCooldown; }
}
