package com.grasscuttinggame;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

public class UIManager {
    private GamePanel gamePanel;
    private Font titleFont;
    private Font infoFont;
    private Font upgradeFont;
    
    public UIManager(GamePanel gamePanel) {
        this.gamePanel = gamePanel;
        titleFont = new Font("Microsoft YaHei", Font.BOLD, 24);
        infoFont = new Font("Microsoft YaHei", Font.PLAIN, 16);
        upgradeFont = new Font("Microsoft YaHei", Font.PLAIN, 14);
    }
    
    public void draw(Graphics2D g2d) {
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        
        if (gamePanel.isUpgradePhase()) {
            drawUpgradeScreen(g2d);
        } else {
            drawHUD(g2d);
        }
    }
    
    private void drawHUD(Graphics2D g2d) {
        int margin = 20;
        int yOffset = margin;
        int currentWave = gamePanel.getCurrentWave();
        
        String waveText = "第 " + currentWave + " 轮";
        int waveBoxWidth = Math.max(120, g2d.getFontMetrics(titleFont).stringWidth(waveText) + 30);
        
        g2d.setColor(new Color(0, 0, 0, 150));
        g2d.fillRoundRect(margin - 10, margin - 10, waveBoxWidth + 80, 120, 10, 10);
        
        g2d.setColor(new Color(255, 200, 100));
        g2d.setFont(titleFont);
        g2d.drawString(waveText, margin, yOffset);
        yOffset += 30;
        
        g2d.setColor(new Color(100, 200, 255));
        g2d.setFont(infoFont);
        g2d.drawString("机械绞肉风暴", margin, yOffset);
        yOffset += 22;
        
        g2d.setColor(Color.WHITE);
        g2d.setFont(infoFont);
        g2d.drawString("分数: " + gamePanel.getScore(), margin, yOffset);
        yOffset += 20;
        g2d.drawString("击杀: " + gamePanel.getKills(), margin, yOffset);
        yOffset += 20;
        
        double upgradeLevel = gamePanel.getHand().getUpgradeLevel();
        g2d.setColor(new Color(
            (int)(100 + upgradeLevel * 20),
            (int)(200 + upgradeLevel * 5),
            255
        ));
        g2d.drawString("进化等级: " + String.format("%.1f", upgradeLevel), margin, yOffset);
        
        drawNextUpgradeProgress(g2d);
    }
    
    private void drawNextUpgradeProgress(Graphics2D g2d) {
        int barX = Main.WIDTH - 220;
        int barY = 20;
        int barWidth = 200;
        int barHeight = 25;
        
        int kills = gamePanel.getKills();
        int killsForUpgrade = gamePanel.getKillsPerWave();
        int progress = kills % killsForUpgrade;
        int nextUpgrade = killsForUpgrade - progress;
        int currentWave = gamePanel.getCurrentWave();
        
        g2d.setColor(new Color(0, 0, 0, 150));
        g2d.fillRoundRect(barX - 10, barY - 10, barWidth + 20, barHeight + 45, 10, 10);
        
        g2d.setColor(new Color(50, 50, 80));
        g2d.fillRoundRect(barX, barY, barWidth, barHeight, 5, 5);
        
        double percent = (double)progress / killsForUpgrade;
        g2d.setColor(new Color(
            (int)(80 + percent * 100),
            (int)(180 + percent * 50),
            (int)(220 + percent * 30)
        ));
        g2d.fillRoundRect(barX, barY, (int)(barWidth * percent), barHeight, 5, 5);
        
        g2d.setColor(Color.WHITE);
        g2d.setFont(infoFont);
        String text = "下次进化: " + nextUpgrade + " 击杀";
        int textX = barX + (barWidth - g2d.getFontMetrics().stringWidth(text)) / 2;
        g2d.drawString(text, textX, barY + 18);
        
        g2d.setColor(new Color(255, 200, 100));
        String waveInfo = "当前: 第 " + currentWave + " 轮";
        int waveX = barX + (barWidth - g2d.getFontMetrics().stringWidth(waveInfo)) / 2;
        g2d.drawString(waveInfo, waveX, barY + barHeight + 18);
        
        g2d.setColor(new Color(100, 200, 255));
        g2d.drawString("已进化: " + (currentWave - 1) + " 次", barX, barY + barHeight + 38);
    }
    
    private void drawUpgradeScreen(Graphics2D g2d) {
        double upgradeLevel = gamePanel.getHand().getUpgradeLevel();
        
        g2d.setColor(new Color(0, 0, 0, 180));
        g2d.fillRect(0, 0, Main.WIDTH, Main.HEIGHT);
        
        g2d.setColor(new Color(
            (int)(100 + upgradeLevel * 15),
            (int)(180 + upgradeLevel * 10),
            255
        ));
        g2d.setFont(titleFont.deriveFont(36.0f));
        String title = "进化时刻！";
        int titleX = (Main.WIDTH - g2d.getFontMetrics().stringWidth(title)) / 2;
        g2d.drawString(title, titleX, 100);
        
        g2d.setColor(Color.WHITE);
        g2d.setFont(infoFont);
        String subtitle = "选择一项升级:";
        int subtitleX = (Main.WIDTH - g2d.getFontMetrics().stringWidth(subtitle)) / 2;
        g2d.drawString(subtitle, subtitleX, 140);
        
        List<Upgrade> options = gamePanel.getUpgradeSystem().getCurrentOptions();
        
        if (options.isEmpty()) {
            g2d.setColor(new Color(200, 200, 200));
            String noUpgradeText = "已达到最大进化等级！点击继续";
            int noUpgradeX = (Main.WIDTH - g2d.getFontMetrics().stringWidth(noUpgradeText)) / 2;
            g2d.drawString(noUpgradeText, noUpgradeX, Main.HEIGHT / 2);
            return;
        }
        
        int cardWidth = 220;
        int cardHeight = 150;
        int spacing = 30;
        int totalWidth = cardWidth * options.size() + spacing * (options.size() - 1);
        int startX = (Main.WIDTH - totalWidth) / 2;
        int startY = 180;
        
        for (int i = 0; i < options.size(); i++) {
            Upgrade upgrade = options.get(i);
            int cardX = startX + i * (cardWidth + spacing);
            
            drawUpgradeCard(g2d, upgrade, cardX, startY, cardWidth, cardHeight, i, upgradeLevel);
        }
        
        g2d.setColor(new Color(150, 150, 150));
        g2d.setFont(infoFont.deriveFont(14.0f));
        String hint = "点击升级卡片选择";
        int hintX = (Main.WIDTH - g2d.getFontMetrics().stringWidth(hint)) / 2;
        g2d.drawString(hint, hintX, startY + cardHeight + 40);
    }
    
    private void drawUpgradeCard(Graphics2D g2d, Upgrade upgrade, int x, int y, 
                                   int width, int height, int index, double upgradeLevel) {
        Color borderColor = getTierColor(upgrade.getTier());
        
        g2d.setColor(new Color(30, 30, 50));
        g2d.fill(new RoundRectangle2D.Double(x, y, width, height, 15, 15));
        
        g2d.setColor(borderColor);
        g2d.setStroke(new java.awt.BasicStroke(3.0f));
        g2d.draw(new RoundRectangle2D.Double(x, y, width, height, 15, 15));
        
        g2d.setColor(new Color(
            (int)(100 + upgradeLevel * 15),
            (int)(180 + upgradeLevel * 10),
            255,
            100
        ));
        g2d.fill(new RoundRectangle2D.Double(x + 5, y + 5, width - 10, 40, 10, 10));
        
        g2d.setColor(Color.WHITE);
        g2d.setFont(upgradeFont.deriveFont(Font.BOLD, 15.0f));
        String name = upgrade.getName();
        int nameX = x + (width - g2d.getFontMetrics().stringWidth(name)) / 2;
        g2d.drawString(name, nameX, y + 30);
        
        g2d.setColor(new Color(200, 200, 200));
        g2d.setFont(upgradeFont.deriveFont(13.0f));
        String desc = upgrade.getDescription();
        
        int maxLineLength = 20;
        int lineY = y + 65;
        int lineSpacing = 20;
        
        if (desc.length() <= maxLineLength) {
            int descX = x + (width - g2d.getFontMetrics().stringWidth(desc)) / 2;
            g2d.drawString(desc, descX, lineY);
        } else {
            int mid = desc.length() / 2;
            while (mid < desc.length() && mid < maxLineLength && desc.charAt(mid) != ' ') {
                mid++;
            }
            
            String line1 = desc.substring(0, mid).trim();
            String line2 = desc.substring(mid).trim();
            
            int line1X = x + (width - g2d.getFontMetrics().stringWidth(line1)) / 2;
            g2d.drawString(line1, line1X, lineY);
            
            int line2X = x + (width - g2d.getFontMetrics().stringWidth(line2)) / 2;
            g2d.drawString(line2, line2X, lineY + lineSpacing);
        }
        
        g2d.setColor(borderColor);
        g2d.setFont(upgradeFont.deriveFont(12.0f));
        String tierText = getTierText(upgrade.getTier());
        int tierX = x + (width - g2d.getFontMetrics().stringWidth(tierText)) / 2;
        g2d.drawString(tierText, tierX, y + height - 15);
        
        g2d.setColor(new Color(100, 200, 255, 50));
        g2d.setStroke(new java.awt.BasicStroke(1.0f, java.awt.BasicStroke.CAP_ROUND, 
                java.awt.BasicStroke.JOIN_ROUND, 10.0f, new float[] {5.0f}, 0.0f));
        g2d.draw(new RoundRectangle2D.Double(x + 3, y + 3, width - 6, height - 6, 12, 12));
    }
    
    private Color getTierColor(int tier) {
        switch (tier) {
            case 1: return new Color(100, 200, 100);
            case 2: return new Color(100, 150, 255);
            case 3: return new Color(255, 150, 50);
            default: return new Color(150, 150, 150);
        }
    }
    
    private String getTierText(int tier) {
        switch (tier) {
            case 1: return "【基础】";
            case 2: return "【高级】";
            case 3: return "【终极】";
            default: return "";
        }
    }
    
    public void handleClick(int x, int y) {
        if (!gamePanel.isUpgradePhase()) return;
        
        List<Upgrade> options = gamePanel.getUpgradeSystem().getCurrentOptions();
        
        if (options.isEmpty()) {
            gamePanel.selectUpgrade(-1);
            return;
        }
        
        int cardWidth = 220;
        int cardHeight = 150;
        int spacing = 30;
        int totalWidth = cardWidth * options.size() + spacing * (options.size() - 1);
        int startX = (Main.WIDTH - totalWidth) / 2;
        int startY = 180;
        
        for (int i = 0; i < options.size(); i++) {
            int cardX = startX + i * (cardWidth + spacing);
            if (x >= cardX && x <= cardX + cardWidth && 
                y >= startY && y <= startY + cardHeight) {
                gamePanel.selectUpgrade(i);
                break;
            }
        }
    }
}
