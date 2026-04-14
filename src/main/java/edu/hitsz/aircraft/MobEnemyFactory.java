package edu.hitsz.aircraft;

/**
 * 普通敌机工厂
 * @author hitsz
 */
public class MobEnemyFactory extends EnemyFactory {
    @Override
    public AbstractEnemyAircraft createEnemy(int x, int y, int speedX, int speedY, int hp) {
        return new MobEnemy(x, y, speedX, speedY, hp);
    }
}