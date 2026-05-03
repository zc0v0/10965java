package com.grasscuttinggame;

public interface Upgrade {
    String getName();
    String getDescription();
    void apply(Hand hand, GamePanel gamePanel);
    int getTier();
}

class TensionCompensationBasic implements Upgrade {
    private static final double MULTIPLIER = 1.3;
    
    @Override
    public String getName() {
        return "基础张力补偿算法";
    }
    
    @Override
    public String getDescription() {
        return "优化肌腱响应速度，攻击速度提升30%";
    }
    
    @Override
    public void apply(Hand hand, GamePanel gamePanel) {
        double currentSpeed = 8.0;
        double currentCooldown = 30.0;
        for (Finger finger : hand.getFingers()) {
            currentSpeed = finger.getAttackSpeed();
            currentCooldown = finger.getAttackCooldown();
            break;
        }
        hand.setAttackSpeedMultiplier(MULTIPLIER * (currentSpeed / 8.0));
    }
    
    @Override
    public int getTier() {
        return 1;
    }
}

class TensionCompensationAdvanced implements Upgrade {
    private static final double MULTIPLIER = 1.4;
    
    @Override
    public String getName() {
        return "高级张力补偿算法";
    }
    
    @Override
    public String getDescription() {
        return "实时预测性补偿，攻击速度再提升40%";
    }
    
    @Override
    public void apply(Hand hand, GamePanel gamePanel) {
        double currentSpeed = 8.0;
        for (Finger finger : hand.getFingers()) {
            currentSpeed = finger.getAttackSpeed();
            break;
        }
        hand.setAttackSpeedMultiplier(MULTIPLIER * (currentSpeed / 8.0));
    }
    
    @Override
    public int getTier() {
        return 2;
    }
}

class TensionCompensationUltra implements Upgrade {
    private static final double MULTIPLIER = 1.6;
    
    @Override
    public String getName() {
        return "终极张力补偿算法";
    }
    
    @Override
    public String getDescription() {
        return "量子级精准控制，攻击速度再提升60%";
    }
    
    @Override
    public void apply(Hand hand, GamePanel gamePanel) {
        double currentSpeed = 8.0;
        for (Finger finger : hand.getFingers()) {
            currentSpeed = finger.getAttackSpeed();
            break;
        }
        hand.setAttackSpeedMultiplier(MULTIPLIER * (currentSpeed / 8.0));
    }
    
    @Override
    public int getTier() {
        return 3;
    }
}

class NylonTendonBasic implements Upgrade {
    private static final double MULTIPLIER = 1.25;
    
    @Override
    public String getName() {
        return "超强力尼龙腱索（基础）";
    }
    
    @Override
    public String getDescription() {
        return "提升手指长度25%，攻击范围扩大";
    }
    
    @Override
    public void apply(Hand hand, GamePanel gamePanel) {
        double currentLength = 120.0;
        for (Finger finger : hand.getFingers()) {
            currentLength = finger.getLength();
            break;
        }
        hand.setFingerLength(currentLength * MULTIPLIER);
        hand.addUpgradeLevel(1);
    }
    
    @Override
    public int getTier() {
        return 1;
    }
}

class NylonTendonAdvanced implements Upgrade {
    private static final double MULTIPLIER = 1.35;
    
    @Override
    public String getName() {
        return "超强力尼龙腱索（高级）";
    }
    
    @Override
    public String getDescription() {
        return "弹性模量优化，手指长度再提升35%";
    }
    
    @Override
    public void apply(Hand hand, GamePanel gamePanel) {
        double currentLength = 120.0;
        for (Finger finger : hand.getFingers()) {
            currentLength = finger.getLength();
            break;
        }
        hand.setFingerLength(currentLength * MULTIPLIER);
        hand.addUpgradeLevel(1.5);
    }
    
    @Override
    public int getTier() {
        return 2;
    }
}

class NylonTendonUltra implements Upgrade {
    private static final double MULTIPLIER = 1.5;
    
    @Override
    public String getName() {
        return "超强力尼龙腱索（终极）";
    }
    
    @Override
    public String getDescription() {
        return "纳米纤维强化，手指长度再提升50%";
    }
    
    @Override
    public void apply(Hand hand, GamePanel gamePanel) {
        double currentLength = 120.0;
        for (Finger finger : hand.getFingers()) {
            currentLength = finger.getLength();
            break;
        }
        hand.setFingerLength(currentLength * MULTIPLIER);
        hand.addUpgradeLevel(2);
    }
    
    @Override
    public int getTier() {
        return 3;
    }
}

class CrushForceBasic implements Upgrade {
    private static final double MULTIPLIER = 1.5;
    
    @Override
    public String getName() {
        return "捏碎力增幅器（基础）";
    }
    
    @Override
    public String getDescription() {
        return "捏碎敌人时伤害提升50%";
    }
    
    @Override
    public void apply(Hand hand, GamePanel gamePanel) {
        hand.setCrushForce(MULTIPLIER);
    }
    
    @Override
    public int getTier() {
        return 1;
    }
}

class CrushForceAdvanced implements Upgrade {
    private static final double MULTIPLIER = 1.7;
    
    @Override
    public String getName() {
        return "捏碎力增幅器（高级）";
    }
    
    @Override
    public String getDescription() {
        return "液压助力系统，伤害再提升70%";
    }
    
    @Override
    public void apply(Hand hand, GamePanel gamePanel) {
        hand.setCrushForce(MULTIPLIER);
    }
    
    @Override
    public int getTier() {
        return 2;
    }
}

class CrushForceUltra implements Upgrade {
    private static final double MULTIPLIER = 2.0;
    
    @Override
    public String getName() {
        return "捏碎力增幅器（终极）";
    }
    
    @Override
    public String getDescription() {
        return "奇点压缩场，伤害再提升100%";
    }
    
    @Override
    public void apply(Hand hand, GamePanel gamePanel) {
        hand.setCrushForce(MULTIPLIER);
    }
    
    @Override
    public int getTier() {
        return 3;
    }
}

class DamageMultiplierBasic implements Upgrade {
    private static final double MULTIPLIER = 1.4;
    
    @Override
    public String getName() {
        return "基础伤害增幅";
    }
    
    @Override
    public String getDescription() {
        return "所有攻击伤害提升40%";
    }
    
    @Override
    public void apply(Hand hand, GamePanel gamePanel) {
        hand.setDamageMultiplier(MULTIPLIER);
    }
    
    @Override
    public int getTier() {
        return 1;
    }
}

class RotationSpeedUpgrade implements Upgrade {
    
    @Override
    public String getName() {
        return "旋转速度升级";
    }
    
    @Override
    public String getDescription() {
        return "手掌旋转速度提升100%，更鬼畜";
    }
    
    @Override
    public void apply(Hand hand, GamePanel gamePanel) {
        hand.setRotationSpeed(0.04);
        hand.addUpgradeLevel(1);
    }
    
    @Override
    public int getTier() {
        return 1;
    }
}

class RotationSpeedUpgrade2 implements Upgrade {
    
    @Override
    public String getName() {
        return "狂暴旋转升级";
    }
    
    @Override
    public String getDescription() {
        return "手掌旋转速度再提升150%，极度鬼畜";
    }
    
    @Override
    public void apply(Hand hand, GamePanel gamePanel) {
        hand.setRotationSpeed(0.1);
        hand.addUpgradeLevel(2);
    }
    
    @Override
    public int getTier() {
        return 2;
    }
}

class RangeExtenderBasic implements Upgrade {
    private static final double MULTIPLIER = 1.3;
    
    @Override
    public String getName() {
        return "攻击范围扩展（基础）";
    }
    
    @Override
    public String getDescription() {
        return "有效攻击半径提升30%";
    }
    
    @Override
    public void apply(Hand hand, GamePanel gamePanel) {
        hand.setRangeMultiplier(MULTIPLIER);
        hand.addUpgradeLevel(0.5);
    }
    
    @Override
    public int getTier() {
        return 1;
    }
}

class RangeExtenderAdvanced implements Upgrade {
    private static final double MULTIPLIER = 1.8;
    
    @Override
    public String getName() {
        return "攻击范围扩展（高级）";
    }
    
    @Override
    public String getDescription() {
        return "有效攻击半径再提升50%";
    }
    
    @Override
    public void apply(Hand hand, GamePanel gamePanel) {
        hand.setRangeMultiplier(MULTIPLIER);
        hand.addUpgradeLevel(1);
    }
    
    @Override
    public int getTier() {
        return 2;
    }
}

class InfiniteSpeedBoost implements Upgrade {
    private static double totalBoost = 1.0;
    private int instanceId;
    
    public InfiniteSpeedBoost(int id) {
        this.instanceId = id;
    }
    
    @Override
    public String getName() {
        return "⚡ 极速本能强化";
    }
    
    @Override
    public String getDescription() {
        return "攻击速度永久+15%（可无限叠加）";
    }
    
    @Override
    public void apply(Hand hand, GamePanel gamePanel) {
        totalBoost *= 1.15;
        for (Finger finger : hand.getFingers()) {
            double currentSpeed = finger.getAttackSpeed();
            finger.setAttackSpeed(currentSpeed * 1.15);
            double currentCooldown = finger.getAttackCooldown();
            finger.setAttackCooldown(currentCooldown / 1.15);
        }
        hand.addUpgradeLevel(0.5);
    }
    
    @Override
    public int getTier() {
        return 3;
    }
}

class InfiniteDamageBoost implements Upgrade {
    private int instanceId;
    
    public InfiniteDamageBoost(int id) {
        this.instanceId = id;
    }
    
    @Override
    public String getName() {
        return "💥 毁灭力增幅";
    }
    
    @Override
    public String getDescription() {
        return "所有伤害永久+20%（可无限叠加）";
    }
    
    @Override
    public void apply(Hand hand, GamePanel gamePanel) {
        for (Finger finger : hand.getFingers()) {
            finger.setDamage(finger.getAttackCooldown() < 30 ? 10 * 2 : 10 * 1.2);
        }
        hand.setCrushForce(hand.getFingers()[0].getAttackCooldown() < 30 ? 2 * 1.2 : 1.2);
        hand.addUpgradeLevel(0.5);
    }
    
    @Override
    public int getTier() {
        return 3;
    }
}

class InfiniteRangeBoost implements Upgrade {
    private static double totalRangeBoost = 1.0;
    private int instanceId;
    
    public InfiniteRangeBoost(int id) {
        this.instanceId = id;
    }
    
    @Override
    public String getName() {
        return "🎯 领域扩张";
    }
    
    @Override
    public String getDescription() {
        return "攻击范围永久+10%（可无限叠加）";
    }
    
    @Override
    public void apply(Hand hand, GamePanel gamePanel) {
        totalRangeBoost *= 1.1;
        for (Finger finger : hand.getFingers()) {
            finger.setAttackRange(finger.getAttackRange() * 1.1);
        }
        hand.setFingerLength(hand.getFingers()[0].getLength() * 1.05);
        hand.addUpgradeLevel(0.5);
    }
    
    @Override
    public int getTier() {
        return 3;
    }
}

class InfiniteFingerLength implements Upgrade {
    private int instanceId;
    
    public InfiniteFingerLength(int id) {
        this.instanceId = id;
    }
    
    @Override
    public String getName() {
        return "🪢 无限延伸腱索";
    }
    
    @Override
    public String getDescription() {
        return "手指长度永久+15%（可无限叠加）";
    }
    
    @Override
    public void apply(Hand hand, GamePanel gamePanel) {
        hand.setFingerLength(hand.getFingers()[0].getLength() * 1.15);
        hand.addUpgradeLevel(0.8);
    }
    
    @Override
    public int getTier() {
        return 3;
    }
}

class InfiniteRotation implements Upgrade {
    private int instanceId;
    
    public InfiniteRotation(int id) {
        this.instanceId = id;
    }
    
    @Override
    public String getName() {
        return "🌀 狂暴旋转";
    }
    
    @Override
    public String getDescription() {
        return "旋转速度永久+30%，更鬼畜！（可无限叠加）";
    }
    
    @Override
    public void apply(Hand hand, GamePanel gamePanel) {
        hand.setRotationSpeed(hand.getFingers()[0].getAttackCooldown() < 30 ? 0.1 * 1.3 : 0.02 * 1.3);
        hand.addUpgradeLevel(0.6);
    }
    
    @Override
    public int getTier() {
        return 3;
    }
}
