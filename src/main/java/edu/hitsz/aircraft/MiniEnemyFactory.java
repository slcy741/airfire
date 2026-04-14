package edu.hitsz.aircraft;

/**
 * 小型敌机工厂
 * @author hitsz
 */
public class MiniEnemyFactory extends EnemyFactory {
    @Override
    public AbstractEnemyAircraft createEnemy(int x, int y, int speedX, int speedY, int hp) {
        return new MiniEnemy(x, y, speedX, speedY, hp);
    }
}