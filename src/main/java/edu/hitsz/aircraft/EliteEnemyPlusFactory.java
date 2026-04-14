package edu.hitsz.aircraft;

/**
 * 王牌敌机（EliteEnemyPlus）工厂
 * @author hitsz
 */
public class EliteEnemyPlusFactory extends EnemyFactory {
    @Override
    public AbstractEnemyAircraft createEnemy(int x, int y, int speedX, int speedY, int hp) {
        return new EliteEnemyPlus(x, y, speedX, speedY, hp);
    }
}