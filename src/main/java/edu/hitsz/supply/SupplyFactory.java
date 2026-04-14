package edu.hitsz.supply;

/**
 * 道具简单工厂
 * @author hitsz
 */
public class SupplyFactory {

    // 道具类型常量
    public static final int TYPE_BLOOD = 0;
    public static final int TYPE_FIRE = 1;
    public static final int TYPE_FIRE_PLUS = 2;
    public static final int TYPE_SHIELD = 3;
    public static final int TYPE_SPEED = 4;

    /**
     * 创建道具实例
     * @param type 道具类型
     * @param x 坐标X
     * @param y 坐标Y
     * @param speedX X轴速度
     * @param speedY Y轴速度
     * @return 对应类型的道具实例
     */
    public static AbstractSupply createSupply(int type, int x, int y, int speedX, int speedY) {
        return switch (type) {
            case TYPE_BLOOD -> new BloodSupply(x, y, speedX, speedY);
            case TYPE_FIRE -> new FireSupply(x, y, speedX, speedY);
            case TYPE_FIRE_PLUS -> new FirePlusSupply(x, y, speedX, speedY);
            case TYPE_SHIELD -> new ShieldSupply(x, y, speedX, speedY);
            case TYPE_SPEED -> new SpeedSupply(x, y, speedX, speedY);
            default -> throw new IllegalArgumentException("无效的道具类型: " + type);
        };
    }
}