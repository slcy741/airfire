package edu.hitsz.aircraft;

import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.application.Main;

import java.util.List;

/**
 * 敌机抽象父类
 * @author hitsz
 */
public abstract class AbstractEnemyAircraft extends AbstractAircraft {

    public AbstractEnemyAircraft(int locationX, int locationY, int speedX, int speedY, int hp) {
        super(locationX, locationY, speedX, speedY, hp);
    }

    @Override
    public void forward() {
        super.forward();
        // 敌机通用出界判定
        if (locationY >= Main.WINDOW_HEIGHT) {
            vanish();
        }
    }

    // 敌机射击抽象方法（精英敌机实现，普通敌机空实现）
    @Override
    public abstract List<BaseBullet> shoot();
}