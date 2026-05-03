package com.grasscuttinggame;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class UpgradeSystem {
    private List<Upgrade> availableUpgrades;
    private List<Upgrade> currentOptions;
    private List<Upgrade> purchasedUpgrades;
    private Random random;
    private int infiniteUpgradeCounter;
    
    public UpgradeSystem() {
        availableUpgrades = new ArrayList<>();
        currentOptions = new ArrayList<>();
        purchasedUpgrades = new ArrayList<>();
        random = new Random();
        infiniteUpgradeCounter = 0;
        
        initAvailableUpgrades();
    }
    
    private void initAvailableUpgrades() {
        availableUpgrades.add(new TensionCompensationBasic());
        availableUpgrades.add(new TensionCompensationAdvanced());
        availableUpgrades.add(new TensionCompensationUltra());
        availableUpgrades.add(new NylonTendonBasic());
        availableUpgrades.add(new NylonTendonAdvanced());
        availableUpgrades.add(new NylonTendonUltra());
        availableUpgrades.add(new CrushForceBasic());
        availableUpgrades.add(new CrushForceAdvanced());
        availableUpgrades.add(new CrushForceUltra());
        availableUpgrades.add(new DamageMultiplierBasic());
        availableUpgrades.add(new RotationSpeedUpgrade());
        availableUpgrades.add(new RotationSpeedUpgrade2());
        availableUpgrades.add(new RangeExtenderBasic());
        availableUpgrades.add(new RangeExtenderAdvanced());
    }
    
    private List<Upgrade> getInfiniteUpgrades() {
        List<Upgrade> infinite = new ArrayList<>();
        infiniteUpgradeCounter++;
        infinite.add(new InfiniteSpeedBoost(infiniteUpgradeCounter));
        infinite.add(new InfiniteDamageBoost(infiniteUpgradeCounter + 1));
        infinite.add(new InfiniteRangeBoost(infiniteUpgradeCounter + 2));
        infinite.add(new InfiniteFingerLength(infiniteUpgradeCounter + 3));
        infinite.add(new InfiniteRotation(infiniteUpgradeCounter + 4));
        return infinite;
    }
    
    public void generateRandomUpgrades() {
        currentOptions.clear();
        
        List<Upgrade> available = new ArrayList<>();
        for (Upgrade upgrade : availableUpgrades) {
            if (!purchasedUpgrades.contains(upgrade)) {
                available.add(upgrade);
            }
        }
        
        if (available.isEmpty()) {
            List<Upgrade> infiniteOptions = getInfiniteUpgrades();
            int optionsCount = Math.min(3, infiniteOptions.size());
            
            for (int i = 0; i < optionsCount; i++) {
                if (infiniteOptions.isEmpty()) break;
                
                int index = random.nextInt(infiniteOptions.size());
                currentOptions.add(infiniteOptions.get(index));
                infiniteOptions.remove(index);
            }
            return;
        }
        
        int optionsCount = Math.min(3, available.size());
        
        for (int i = 0; i < optionsCount; i++) {
            if (available.isEmpty()) break;
            
            int index = random.nextInt(available.size());
            currentOptions.add(available.get(index));
            available.remove(index);
        }
    }
    
    public boolean selectUpgrade(int index) {
        if (index < 0 || index >= currentOptions.size()) {
            return false;
        }
        
        Upgrade selected = currentOptions.get(index);
        purchasedUpgrades.add(selected);
        
        return true;
    }
    
    public List<Upgrade> getCurrentOptions() {
        return currentOptions;
    }
    
    public List<Upgrade> getPurchasedUpgrades() {
        return purchasedUpgrades;
    }
}
