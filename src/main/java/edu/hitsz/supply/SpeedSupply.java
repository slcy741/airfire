package edu.hitsz.supply;

import edu.hitsz.aircraft.HeroAircraft;

/**
 * 速度道具
 * @author hitsz
 */
public class SpeedSupply extends AbstractSupply {
    public SpeedSupply(int locationX, int locationY, int speedX, int speedY) {
        super(locationX, locationY, speedX, speedY);
    }

    @Override
    public void active(HeroAircraft heroAircraft) {
        System.out.println("SpeedSupply active! 英雄机移动速度提升");
        // 速度逻辑：英雄机由鼠标控制，此处仅输出提示
        this.vanish();
    }
}