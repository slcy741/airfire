package edu.hitsz.aircraft;

import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.bullet.EnemyBullet;

import java.util.LinkedList;
import java.util.List;

/**
 * 精英敌机增强版（王牌敌机）
 * 扇形散射3颗子弹
 * @author hitsz
 */
public class EliteEnemyPlus extends AbstractEnemyAircraft {
    private int power = 15;
    private int direction = 1;

    public EliteEnemyPlus(int locationX, int locationY, int speedX, int speedY, int hp) {
        super(locationX, locationY, speedX, speedY, hp);
    }

    @Override
    public List<BaseBullet> shoot() {
        List<BaseBullet> res = new LinkedList<>();
        int x = this.getLocationX();
        int y = this.getLocationY() + direction * 2;
        int speedY = this.getSpeedY() + direction * 5;

        // 扇形散射：3颗子弹（左、中、右）
        // 左子弹：X轴速度-2，Y轴速度speedY
        BaseBullet bullet1 = new EnemyBullet(x - 8, y, -2, speedY, power);
        // 中子弹：X轴速度0，Y轴速度speedY
        BaseBullet bullet2 = new EnemyBullet(x, y, 0, speedY, power);
        // 右子弹：X轴速度+2，Y轴速度speedY
        BaseBullet bullet3 = new EnemyBullet(x + 8, y, +2, speedY, power);

        res.add(bullet1);
        res.add(bullet2);
        res.add(bullet3);

        return res;
    }
}