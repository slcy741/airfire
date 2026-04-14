package edu.hitsz.application;

import edu.hitsz.aircraft.*;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.basic.AbstractFlyingObject;
import edu.hitsz.supply.*;

import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.image.Image;

import java.util.LinkedList;
import java.util.List;
import java.util.Random;

/**
 * 游戏主面板，游戏启动
 * @author hitsz
 */
public class Game extends Pane {

    private int backGroundTop = 0;

    //游戏逻辑更新间隔
    private int timeInterval = 40;

    private final HeroAircraft heroAircraft;
    private final List<AbstractAircraft> enemyAircrafts;
    private final List<BaseBullet> heroBullets;
    private final List<BaseBullet> enemyBullets;
    // 新增：道具列表
    private final List<AbstractSupply> supplies;

    //屏幕中出现的敌机最大数量
    private final int enemyMaxNumber = 5;

    //敌机生成周期
    protected double enemySpawnCycle  =  20;
    private int enemySpawnCounter = 0;

    //英雄机和敌机射击周期
    protected double shootCycle = 20;
    private int shootCounter = 0;

    //当前玩家分数
    private int score = 0;

    //游戏结束标志
    private boolean gameOverFlag = false;

    //画布和画笔
    private final Canvas canvas;
    private final GraphicsContext gc;

    //JavaFX 提供的动画定时器
    private AnimationTimer timer;
    //上一帧时刻(纳秒)
    private long lastNanoTime = 0L;
    //累加器，记录两帧之间经过的实际时间
    private long nanoAccumulator = 0L;

    // 新增：随机数生成器
    private final Random random = new Random();

    // BOSS相关
    private boolean bossAppear = false;
    private BossEnemy bossEnemy = null;
    private final int bossScoreThreshold = 1000; // 达到1000分出现BOSS
    private final int bossHp = 500; // BOSS血量

    public Game() {
        setPrefSize(Main.WINDOW_WIDTH, Main.WINDOW_HEIGHT);
        setPickOnBounds(true);

        canvas = new Canvas(Main.WINDOW_WIDTH, Main.WINDOW_HEIGHT);
        gc = canvas.getGraphicsContext2D();
        getChildren().add(canvas);

        // 单例模式获取英雄机（仅修改这一行，其余不变）
        heroAircraft = HeroAircraft.getInstance();

        enemyAircrafts = new LinkedList<>();
        heroBullets = new LinkedList<>();
        enemyBullets = new LinkedList<>();
        // 初始化道具列表
        supplies = new LinkedList<>();

        // 启动英雄机鼠标监听（移动/拖拽即跟随）
        new HeroController(this, heroAircraft);

    }

    /**
     * 游戏启动入口，执行游戏逻辑
     */
    public void action() {

        if (timer != null) {
            return;
        }

        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (gameOverFlag) {
                    stop();
                    return;
                }
                if (lastNanoTime == 0L) {
                    lastNanoTime = now;
                    return;
                }

                //固定时间步长
                long delta = now - lastNanoTime;
                lastNanoTime = now;
                nanoAccumulator += delta;

                long stepNanos = timeInterval * 1_000_000L;
                while (nanoAccumulator >= stepNanos && !gameOverFlag) {
                    nanoAccumulator -= stepNanos;
                    tick();
                }
                //重绘界面
                render();
            }
        };
        timer.start();

    }

    private void tick() {
        // 检查BOSS生成条件
        checkBossSpawn();

        enemySpawnCounter++;
        if (enemySpawnCounter >= enemySpawnCycle && !bossAppear) {
            enemySpawnCounter = 0;
            // 产生普通敌机/精英敌机（随机）
            if (enemyAircrafts.size() < enemyMaxNumber) {
                AbstractAircraft enemy;
                if (random.nextDouble() < 0.4) { // 40%概率生成精英敌机
                    enemy = new EliteEnemy(
                            (int) (Math.random() * (Main.WINDOW_WIDTH - ImageManager.ELITE_ENEMY_IMAGE.getWidth())),
                            (int) (Math.random() * Main.WINDOW_HEIGHT * 0.05),
                            0,
                            8,
                            50
                    );
                } else if (random.nextDouble() < 0.1) { // 10%概率生成增强精英敌机
                    enemy = new EliteEnemyPlus(
                            (int) (Math.random() * (Main.WINDOW_WIDTH - ImageManager.ELITE_ENEMY_IMAGE.getWidth())),
                            (int) (Math.random() * Main.WINDOW_HEIGHT * 0.05),
                            0,
                            6,
                            80
                    );
                } else { // 50%概率生成普通敌机
                    enemy = new MobEnemy(
                            (int) (Math.random() * (Main.WINDOW_WIDTH - ImageManager.MOB_ENEMY_IMAGE.getWidth())),
                            (int) (Math.random() * Main.WINDOW_HEIGHT * 0.05),
                            0,
                            10,
                            30
                    );
                }
                enemyAircrafts.add(enemy);
            }
        }
        // 飞机射出子弹
        shootAction();
        // 子弹移动
        bulletsMoveAction();
        // 飞机移动
        aircraftMoveAction();
        // 道具移动
        suppliesMoveAction();
        // 撞击检测
        crashCheckAction();
        // 后处理
        postProcessAction();
        // 游戏结束检查
        checkResultAction();
    }

    // 检查BOSS生成
    private void checkBossSpawn() {
        if (score >= bossScoreThreshold && !bossAppear && bossEnemy == null) {
            bossEnemy = new BossEnemy(
                    Main.WINDOW_WIDTH / 2,
                    (int) (Main.WINDOW_HEIGHT * 0.1),
                    2,
                    0,
                    bossHp
            );
            enemyAircrafts.add(bossEnemy);
            bossAppear = true;
            // BOSS出现后暂停普通敌机生成
            enemySpawnCycle = Integer.MAX_VALUE;
        }
    }

    //***********************
    //      Action 各部分
    //***********************
    private void shootAction() {
        shootCounter++;
        if (shootCounter >= shootCycle) {
            shootCounter = 0;
            //英雄机射击
            heroBullets.addAll(heroAircraft.shoot());
            // 敌机射击（精英敌机 + BOSS）
            for (AbstractAircraft enemy : enemyAircrafts) {
                if (enemy instanceof EliteEnemy || enemy instanceof EliteEnemyPlus) {
                    enemyBullets.addAll(enemy.shoot());
                }
                if (enemy instanceof BossEnemy) {
                    enemyBullets.addAll(enemy.shoot());
                }
            }
        }
    }

    private void bulletsMoveAction() {
        for (BaseBullet bullet : heroBullets) {
            bullet.forward();
        }
        for (BaseBullet bullet : enemyBullets) {
            bullet.forward();
        }
    }

    // 新增：道具移动
    private void suppliesMoveAction() {
        for (AbstractSupply supply : supplies) {
            supply.forward();
        }
    }

    private void aircraftMoveAction() {
        for (AbstractAircraft enemyAircraft : enemyAircrafts) {
            enemyAircraft.forward();
            // BOSS移动逻辑（左右往返）
            if (enemyAircraft instanceof BossEnemy) {
                if (enemyAircraft.getLocationX() <= 0 || enemyAircraft.getLocationX() >= Main.WINDOW_WIDTH) {
                    enemyAircraft.setSpeedX(-enemyAircraft.getSpeedX());
                }
            }
        }
        // 英雄机速度加成生效（鼠标移动时）
        heroAircraft.forward();
    }

    /**
     * 碰撞检测：
     * 1. 敌机攻击英雄
     * 2. 英雄攻击/撞击敌机
     * 3. 英雄获得补给
     */
    private void crashCheckAction() {
        // 敌机子弹攻击英雄（护盾免伤）
        for (BaseBullet bullet : enemyBullets) {
            if (bullet.notValid()) continue;
            if (heroAircraft.crash(bullet)) {
                heroAircraft.decreaseHp(bullet.getPower());
                bullet.vanish();
            }
        }

        // 英雄子弹攻击敌机
        for (BaseBullet bullet : heroBullets) {
            if (bullet.notValid()) {
                continue;
            }
            for (AbstractAircraft enemyAircraft : enemyAircrafts) {
                if (enemyAircraft.notValid()) {
                    // 已被其他子弹击毁的敌机，不再检测
                    // 避免多个子弹重复击毁同一敌机的判定
                    continue;
                }
                if (enemyAircraft.crash(bullet)) {
                    // 敌机撞击到英雄机子弹
                    // 敌机损失一定生命值
                    enemyAircraft.decreaseHp(bullet.getPower());
                    bullet.vanish();
                    if (enemyAircraft.notValid()) {
                        // 计分
                        if (enemyAircraft instanceof MobEnemy) {
                            score += 10;
                        } else if (enemyAircraft instanceof EliteEnemy) {
                            score += 30;
                        } else if (enemyAircraft instanceof EliteEnemyPlus) {
                            score += 50;
                        } else if (enemyAircraft instanceof BossEnemy) {
                            score += 500;
                            bossAppear = false;
                            bossEnemy = null;
                            // BOSS被击败后恢复普通敌机生成
                            enemySpawnCycle = 20;
                        }
                        // 精英敌机/BOSS坠毁，概率生成道具
                        if ((enemyAircraft instanceof EliteEnemy || enemyAircraft instanceof EliteEnemyPlus || enemyAircraft instanceof BossEnemy)
                                && random.nextDouble() < 0.7) { // 70%概率掉落道具
                            generateSupply(enemyAircraft.getLocationX(), enemyAircraft.getLocationY());
                        }
                    }
                }
                // 英雄机 与 敌机 相撞，均损毁（护盾生效时英雄免伤）
                if (enemyAircraft.crash(heroAircraft) || heroAircraft.crash(enemyAircraft)) {
                    enemyAircraft.vanish();
                    if (!heroAircraft.isShielded()) {
                        heroAircraft.decreaseHp(Integer.MAX_VALUE);
                    }
                }
            }
        }

        // 英雄拾取道具
        for (AbstractSupply supply : supplies) {
            if (supply.notValid()) continue;
            if (heroAircraft.crash(supply)) {
                supply.active(heroAircraft); // 道具生效
            }
        }

    }

    // 新增：生成道具（扩展更多类型）
    private void generateSupply(int x, int y) {
        AbstractSupply supply;
        int type = random.nextInt(5); // 0:加血 1:火力 2:超级火力 3:速度 4:护盾
        switch (type) {
            case 0:
                supply = new BloodSupply(x, y, 0, 5);
                break;
            case 1:
                supply = new FireSupply(x, y, 0, 5);
                break;
            case 2:
                supply = new FirePlusSupply(x, y, 0, 5);
                break;
            case 3:
                supply = new SpeedSupply(x, y, 0, 5);
                break;
            case 4:
                supply = new ShieldSupply(x, y, 0, 5);
                break;
            default:
                supply = new BloodSupply(x, y, 0, 5);
                break;
        }
        supplies.add(supply);
    }

    /**
     * 后处理：
     * 1. 删除无效的子弹
     * 2. 删除无效的敌机
     * 3. 删除无效的道具
     */
    private void postProcessAction() {
        enemyBullets.removeIf(AbstractFlyingObject::notValid);
        heroBullets.removeIf(AbstractFlyingObject::notValid);
        enemyAircrafts.removeIf(AbstractFlyingObject::notValid);
        supplies.removeIf(AbstractFlyingObject::notValid); // 删除无效道具
    }


    /**
     * 检查游戏是否结束，若结束：关闭线程池
     */
    private void checkResultAction(){
        // 游戏结束检查英雄机是否存活
        if (heroAircraft.getHp() <= 0) {
            gameOverFlag = true;
            System.out.println("Game Over! Final Score: " + score);
        }
    };


    //***********************
    //      Render 各部分
    //***********************

    private void render() {
        // 背景滚动
        gc.clearRect(0, 0, Main.WINDOW_WIDTH, Main.WINDOW_HEIGHT);

        gc.drawImage(ImageManager.BACKGROUND_IMAGE, 0, this.backGroundTop - Main.WINDOW_HEIGHT);
        gc.drawImage(ImageManager.BACKGROUND_IMAGE, 0, this.backGroundTop);
        this.backGroundTop += 1;
        if (this.backGroundTop == Main.WINDOW_HEIGHT) {
            this.backGroundTop = 0;
        }

        // 先绘制子弹，后绘制飞机，再绘制道具
        paintImageWithPositionRevised(enemyBullets);
        paintImageWithPositionRevised(heroBullets);
        paintImageWithPositionRevised(enemyAircrafts);
        paintImageWithPositionRevised(supplies); // 绘制道具

        // 绘制英雄机（护盾生效时高亮/特效）
        if (heroAircraft.isShielded()) {
            gc.setStroke(Color.YELLOW);
            gc.setLineWidth(3);
            gc.strokeOval(
                    heroAircraft.getLocationX() - ImageManager.HERO_IMAGE.getWidth() / 2.0,
                    heroAircraft.getLocationY() - ImageManager.HERO_IMAGE.getHeight() / 2.0,
                    ImageManager.HERO_IMAGE.getWidth(),
                    ImageManager.HERO_IMAGE.getHeight()
            );
        }
        gc.drawImage(
                ImageManager.HERO_IMAGE,
                heroAircraft.getLocationX() - ImageManager.HERO_IMAGE.getWidth() / 2.0,
                heroAircraft.getLocationY() - ImageManager.HERO_IMAGE.getHeight() / 2.0
        );

        paintScoreAndLife();
        // 绘制BOSS血量（如果存在）
        if (bossEnemy != null && bossEnemy.isValid()) {
            paintBossHp();
        }
    }

    // 绘制BOSS血量条
    private void paintBossHp() {
        int x = Main.WINDOW_WIDTH / 4;
        int y = 60;
        int width = Main.WINDOW_WIDTH / 2;
        int height = 20;
        // 背景条
        gc.setFill(Color.GRAY);
        gc.fillRect(x, y, width, height);
        // 血量条
        double hpPercent = (double) bossEnemy.getHp() / bossHp;
        gc.setFill(Color.RED);
        gc.fillRect(x, y, width * hpPercent, height);
        // 文字
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 16));
        gc.fillText("BOSS HP: " + bossEnemy.getHp() + "/" + bossHp, x + 10, y + 15);
    }

    private void paintImageWithPositionRevised(List<? extends AbstractFlyingObject> objects) {
        if (objects.isEmpty()) {
            return;
        }

        for (AbstractFlyingObject object : objects) {
            Image image = object.getImage();
            if (image == null) {
                throw new IllegalStateException(objects.getClass().getName() + " has object without image: " + object.getClass().getName());
            }
            gc.drawImage(
                    image,
                    object.getLocationX() - image.getWidth() / 2.0,
                    object.getLocationY() - image.getHeight() / 2.0
            );
        }
    }

    private void paintScoreAndLife() {
        int x = 10;
        int y = 25;
        gc.setFill(Color.rgb(255, 0, 0));
        gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 22));
        gc.fillText("SCORE:" + this.score, x, y);
        y = y + 20;
        gc.fillText("LIFE:" + this.heroAircraft.getHp(), x, y);
        // 显示护盾状态
        if (heroAircraft.isShielded()) {
            y += 20;
            gc.fillText("SHIELD: ACTIVE", x, y);
        }
    }

}