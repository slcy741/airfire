package edu.hitsz.aircraft;

/**
 * 精英敌机工厂
 * @author hitsz
 */
public class EliteEnemyFactory extends EnemyFactory {
    @Override
    public AbstractEnemyAircraft createEnemy(int x, int y, int speedX, int speedY, int hp) {
        return new EliteEnemy(x, y, speedX, speedY, hp);
    }
}