package com.grasscuttinggame;

import javax.swing.JPanel;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import javax.swing.Timer;

public class GamePanel extends JPanel implements ActionListener {
    private static final int DELAY = 16;
    private Timer timer;
    private Random random;
    
    private Hand hand;
    private List<Enemy> enemies;
    private UpgradeSystem upgradeSystem;
    private UIManager uiManager;
    
    private int score;
    private int kills;
    private boolean gameRunning;
    private boolean upgradePhase;
    
    private int spawnTimer;
    private int spawnInterval;
    
    public GamePanel() {
        initPanel();
        initGame();
    }
    
    private void initPanel() {
        setPreferredSize(new Dimension(Main.WIDTH, Main.HEIGHT));
        setFocusable(true);
        setDoubleBuffered(true);
        
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                handleMouseClick(e.getX(), e.getY());
            }
        });
    }
    
    private void initGame() {
        random = new Random();
        score = 0;
        kills = 0;
        gameRunning = true;
        upgradePhase = false;
        spawnTimer = 0;
        spawnInterval = 60;
        
        hand = new Hand(Main.WIDTH / 2, Main.HEIGHT / 2);
        enemies = new ArrayList<>();
        upgradeSystem = new UpgradeSystem();
        uiManager = new UIManager(this);
        
        timer = new Timer(DELAY, this);
    }
    
    public void startGame() {
        timer.start();
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (gameRunning && !upgradePhase) {
            update();
        }
        repaint();
    }
    
    private void update() {
        hand.update();
        
        spawnTimer++;
        if (spawnTimer >= spawnInterval) {
            spawnEnemy();
            spawnTimer = 0;
            adjustSpawnRate();
        }
        
        updateEnemies();
        checkCollisions();
    }
    
    private void spawnEnemy() {
        int side = random.nextInt(4);
        int x = 0, y = 0;
        
        switch (side) {
            case 0:
                x = random.nextInt(Main.WIDTH);
                y = -30;
                break;
            case 1:
                x = Main.WIDTH + 30;
                y = random.nextInt(Main.HEIGHT);
                break;
            case 2:
                x = random.nextInt(Main.WIDTH);
                y = Main.HEIGHT + 30;
                break;
            case 3:
                x = -30;
                y = random.nextInt(Main.HEIGHT);
                break;
        }
        
        if (random.nextDouble() < 0.7) {
            enemies.add(new RustBug(x, y, hand));
        } else {
            enemies.add(new MetalFatigue(x, y, hand));
        }
    }
    
    private void adjustSpawnRate() {
        if (spawnInterval > 15) {
            spawnInterval -= 0.1;
        }
    }
    
    private void updateEnemies() {
        Iterator<Enemy> iterator = enemies.iterator();
        while (iterator.hasNext()) {
            Enemy enemy = iterator.next();
            enemy.update();
            if (enemy.isDead()) {
                iterator.remove();
            }
        }
    }
    
    private void checkCollisions() {
        for (Enemy enemy : enemies) {
            if (!enemy.isDead() && hand.canAttack()) {
                if (hand.isInReach(enemy.getX(), enemy.getY())) {
                    boolean wasAlive = !enemy.isDead();
                    hand.attack(enemy);
                    if (wasAlive && enemy.isDead()) {
                        addScore(enemy.getScoreValue());
                    }
                }
            }
        }
    }
    
    public void addScore(int points) {
        score += points;
        kills++;
        checkUpgradeThreshold();
    }
    
    private void checkUpgradeThreshold() {
        if (kills % 20 == 0 && kills > 0) {
            upgradePhase = true;
            upgradeSystem.generateRandomUpgrades();
        }
    }
    
    private void handleMouseClick(int x, int y) {
        if (upgradePhase) {
            uiManager.handleClick(x, y);
        }
    }
    
    public void selectUpgrade(int index) {
        List<Upgrade> options = upgradeSystem.getCurrentOptions();
        
        if (options.isEmpty() || index < 0) {
            upgradePhase = false;
            return;
        }
        
        if (upgradeSystem.selectUpgrade(index)) {
            List<Upgrade> upgrades = upgradeSystem.getPurchasedUpgrades();
            if (!upgrades.isEmpty()) {
                Upgrade lastUpgrade = upgrades.get(upgrades.size() - 1);
                lastUpgrade.apply(hand, this);
            }
            upgradePhase = false;
        }
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        drawBackground(g2d);
        
        for (Enemy enemy : enemies) {
            enemy.draw(g2d);
        }
        
        hand.draw(g2d);
        
        uiManager.draw(g2d);
    }
    
    private void drawBackground(Graphics2D g2d) {
        g2d.setColor(java.awt.Color.BLACK);
        g2d.fillRect(0, 0, Main.WIDTH, Main.HEIGHT);
        
        g2d.setColor(new java.awt.Color(20, 20, 30));
        for (int i = 0; i < Main.WIDTH; i += 50) {
            for (int j = 0; j < Main.HEIGHT; j += 50) {
                g2d.drawRect(i, j, 50, 50);
            }
        }
    }
    
    public int getScore() { return score; }
    public int getKills() { return kills; }
    public Hand getHand() { return hand; }
    public UpgradeSystem getUpgradeSystem() { return upgradeSystem; }
    public boolean isUpgradePhase() { return upgradePhase; }
    public List<Enemy> getEnemies() { return enemies; }
}
