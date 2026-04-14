package edu.hitsz.aircraft;

import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.bullet.EnemyBullet;

import java.util.LinkedList;
import java.util.List;

/**
 * 精英敌机（直射双排子弹）
 * 可射击、坠毁概率掉落道具
 * @author hitsz
 */
public class EliteEnemy extends AbstractEnemyAircraft {

    // 子弹威力
    private int power = 10;
    // 射击方向（向下）
    private int direction = 1;

    public EliteEnemy(int locationX, int locationY, int speedX, int speedY, int hp) {
        super(locationX, locationY, speedX, speedY, hp);
    }

    @Override
    public List<BaseBullet> shoot() {
        List<BaseBullet> res = new LinkedList<>();
        int x = this.getLocationX();
        int y = this.getLocationY() + direction * 2;
        int speedX = 0;
        int speedY = this.getSpeedY() + direction * 5;

        // 双排子弹：左右偏移5像素
        BaseBullet bullet1 = new EnemyBullet(x - 5, y, speedX, speedY, power);
        BaseBullet bullet2 = new EnemyBullet(x + 5, y, speedX, speedY, power);
        res.add(bullet1);
        res.add(bullet2);

        return res;
    }
}