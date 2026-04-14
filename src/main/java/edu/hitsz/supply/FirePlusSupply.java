package edu.hitsz.supply;

import edu.hitsz.aircraft.HeroAircraft;

/**
 * 超级火力道具
 * @author hitsz
 */
public class FirePlusSupply extends AbstractSupply {

    public FirePlusSupply(int locationX, int locationY, int speedX, int speedY) {
        super(locationX, locationY, speedX, speedY);
    }

    @Override
    public void active(HeroAircraft heroAircraft) {
        System.out.println("FirePlusSupply active! 英雄机超级火力激活，子弹威力翻倍");
        // 第18行修改后 ↓
        heroAircraft.setPower(heroAircraft.getPower() * 2);
        this.vanish();
    }
}