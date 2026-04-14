package edu.hitsz.aircraft;

import edu.hitsz.bullet.BaseBullet;

import java.util.LinkedList;
import java.util.List;

/**
 * BOSS敌机
 * @author hitsz
 */
public class BossEnemy extends AbstractEnemyAircraft {
    public BossEnemy(int locationX, int locationY, int speedX, int speedY, int hp) {
        super(locationX, locationY, speedX, speedY, hp);
    }

    @Override
    public List<BaseBullet> shoot() {
        return new LinkedList<>(); // 暂不实现射击逻辑
    }
    // 直接粘贴这3行到BossEnemy类中
    public boolean isValid() {
        return this.getHp() > 0; // 最简逻辑：血量>0则有效，也可保留你原有敌机的isValid逻辑
    }
}