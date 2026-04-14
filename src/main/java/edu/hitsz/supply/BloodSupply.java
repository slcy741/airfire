package edu.hitsz.supply;

import edu.hitsz.aircraft.HeroAircraft;

/**
 * 加血道具
 * @author hitsz
 */
public class BloodSupply extends AbstractSupply {

    // 加血值
    private int blood = 30;

    public BloodSupply(int locationX, int locationY, int speedX, int speedY) {
        super(locationX, locationY, speedX, speedY);
    }

    @Override
    public void active(HeroAircraft heroAircraft) {
        // 恢复血量，不超过初始最大血量（100）
        int currentHp = heroAircraft.getHp();
        int newHp = Math.min(currentHp + blood, 100);
        heroAircraft.decreaseHp(-(newHp - currentHp)); // 反向扣血实现加血
        this.vanish(); // 道具消失
    }
}