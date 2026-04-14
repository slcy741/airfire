package edu.hitsz.supply;

import edu.hitsz.aircraft.HeroAircraft;
import edu.hitsz.basic.AbstractFlyingObject;
import edu.hitsz.application.Main;

/**
 * 道具抽象父类
 * @author hitsz
 */
public abstract class AbstractSupply extends AbstractFlyingObject {

    public AbstractSupply(int locationX, int locationY, int speedX, int speedY) {
        super(locationX, locationY, speedX, speedY);
    }

    @Override
    public void forward() {
        super.forward();
        // 道具出界判定
        if (locationY >= Main.WINDOW_HEIGHT) {
            vanish();
        }
    }

    // 道具生效抽象方法
    public abstract void active(HeroAircraft heroAircraft);
}