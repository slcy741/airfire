package edu.hitsz.aircraft;

import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.bullet.HeroBullet;
import edu.hitsz.application.ImageManager;
import edu.hitsz.application.Main;

import java.util.LinkedList;
import java.util.List;

/**
 * 英雄飞机，游戏玩家操控（单例模式）
 * @author hitsz
 */
public class HeroAircraft extends AbstractAircraft {

    // 单例核心：私有静态实例（饿汉式，类加载时初始化）
    private static final HeroAircraft INSTANCE;

    //每次射击发射子弹数量
    private int shootNum = 1;

    //子弹威力
    private int power = 30;

    //子弹射击方向 (向上发射：-1，向下发射：1)
    private int direction = -1;

    // 速度加成（道具用）
    private int speedBoost = 0;
    // 超级火力道具持续时间（帧）
    private int firePlusDuration = 0;
    // 护盾状态
    private boolean isShielded = false;
    // 护盾持续时间（帧）
    private int shieldDuration = 0;

    // 静态代码块初始化单例（适配需要参数的场景）
    static {
        // 初始化参数：居中、底部位置，速度0，血量100
        INSTANCE = new HeroAircraft(
                Main.WINDOW_WIDTH / 2,
                Main.WINDOW_HEIGHT - (int) ImageManager.HERO_IMAGE.getHeight(),
                0, 0, 100
        );
    }

    // 私有构造方法：禁止外部new
    private HeroAircraft(int locationX, int locationY, int speedX, int speedY, int hp) {
        super(locationX, locationY, speedX, speedY, hp);
    }

    // 公有静态方法：获取单例实例
    public static HeroAircraft getInstance() {
        return INSTANCE;
    }

    @Override
    public void forward() {
        // 英雄机由鼠标控制，不通过forward函数移动
        // 处理道具持续时间递减
        if (firePlusDuration > 0) {
            firePlusDuration--;
            if (firePlusDuration == 0) {
                // 超级火力效果结束，恢复默认射击参数
                shootNum = 1;
                power = 30;
            }
        }
        if (shieldDuration > 0) {
            shieldDuration--;
            if (shieldDuration == 0) {
                isShielded = false;
            }
        }
    }

    @Override
    /**
     * 通过射击产生子弹
     * @return 射击出的子弹List
     */
    public List<BaseBullet> shoot() {
        List<BaseBullet> res = new LinkedList<>();
        int x = this.getLocationX();
        int y = this.getLocationY() + direction*2;
        int speedX = 0;
        int speedY = this.getSpeedY() + direction*5;
        BaseBullet bullet;
        for(int i=0; i<shootNum; i++){
            // 子弹发射位置相对飞机位置向前偏移
            // 多个子弹横向分散
            bullet = new HeroBullet(x + (i*2 - shootNum + 1)*10, y, speedX, speedY, power);
            res.add(bullet);
        }
        return res;
    }

    // 可选：重置英雄机状态（如重启游戏时）
    public void reset() {
        this.hp = this.maxHp;
        this.setLocation(
                Main.WINDOW_WIDTH / 2,
                Main.WINDOW_HEIGHT - (int) ImageManager.HERO_IMAGE.getHeight()
        );
        this.shootNum = 1;
        this.power = 30;
        this.speedBoost = 0;
        this.firePlusDuration = 0;
        this.isShielded = false;
        this.shieldDuration = 0;
    }

    // ******************** 道具相关方法 ********************
    // 增加射击数量（火力道具）
    public void increaseShootNum(int num) {
        this.shootNum += num;
        // 限制最大射击数量
        if (shootNum > 5) shootNum = 5;
    }

    // 增加子弹威力（超级火力道具）
    public void increasePower(int power, int duration) {
        this.power = power;
        this.shootNum = 3; // 超级火力默认3发子弹
        this.firePlusDuration = duration;
    }

    // 设置速度加成（速度道具）
    public void setSpeedBoost(int boost, int duration) {
        this.speedBoost = boost;
        // 可扩展：添加持续时间逻辑
    }

    // 获取速度加成
    public int getSpeedBoost() {
        return speedBoost;
    }

    // 激活护盾
    public void activateShield(int duration) {
        this.isShielded = true;
        this.shieldDuration = duration;
    }

    // 检查护盾状态
    public boolean isShielded() {
        return isShielded;
    }

    // 重写扣血方法，护盾生效时免伤
    @Override
    public void decreaseHp(int decrease) {
        if (isShielded) {
            return; // 护盾生效，不扣血
        }
        super.decreaseHp(decrease);
    }

    // 重置射击数量（用于火力道具结束）
    public void resetShootNum() {
        this.shootNum = 1;
    }

    // 重置子弹威力
    public void resetPower() {
        this.power = 30;
    }
    // 新增↓↓↓（类末尾）
    public int getPower() {
        return power;
    }
    public void setPower(int power) {
        this.power = power;
    }
    public int getShootNum() {
        return shootNum;
    }
    public void setShootNum(int shootNum) {
        this.shootNum = shootNum;
    }
}