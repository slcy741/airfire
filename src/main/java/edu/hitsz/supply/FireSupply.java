package edu.hitsz.supply;

import edu.hitsz.aircraft.HeroAircraft;

/**
 * 火力道具
 * @author hitsz
 */
public class FireSupply extends AbstractSupply {

    public FireSupply(int locationX, int locationY, int speedX, int speedY) {
        super(locationX, locationY, speedX, speedY);
    }

    @Override
    public void active(HeroAircraft heroAircraft) {
        System.out.println("FireSupply active! 英雄机火力提升，单次射击子弹数+1");
        // 第18行修改后 ↓
        heroAircraft.setShootNum(Math.min(heroAircraft.getShootNum() + 1, 3)); // 最多3颗
        this.vanish();
    }
}