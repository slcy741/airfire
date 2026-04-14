package edu.hitsz.supply;

import edu.hitsz.aircraft.HeroAircraft;

/**
 * 护盾道具
 * @author hitsz
 */
public class ShieldSupply extends AbstractSupply {
    public ShieldSupply(int locationX, int locationY, int speedX, int speedY) {
        super(locationX, locationY, speedX, speedY);
    }

    @Override
    public void active(HeroAircraft heroAircraft) {
        System.out.println("ShieldSupply active! 英雄机获得护盾，5秒内免疫伤害");
        // 护盾逻辑：此处仅输出提示，实际护盾需结合碰撞检测实现
        this.vanish();
    }
}