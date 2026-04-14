package edu.hitsz.aircraft;

/**
 * 敌机工厂抽象类（工厂方法模式）
 * @author hitsz
 */
public abstract class EnemyFactory {

    /**
     * 创建敌机实例
     * @param x 坐标X
     * @param y 坐标Y
     * @param speedX X轴速度
     * @param speedY Y轴速度
     * @param hp 生命值
     * @return 对应类型的敌机实例
     */
    public abstract AbstractEnemyAircraft createEnemy(int x, int y, int speedX, int speedY, int hp);
}