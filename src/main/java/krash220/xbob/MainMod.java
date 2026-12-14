package krash220.xbob;

import java.util.function.Function;

import org.joml.Matrix3x2fStack;

import krash220.xbob.game.api.Config;
import krash220.xbob.game.api.Logger;
import krash220.xbob.game.api.Player;
import krash220.xbob.game.api.Player.ItemType;
import krash220.xbob.game.api.Render;
import krash220.xbob.game.api.bus.GuiBus;
import krash220.xbob.game.api.bus.PlayerBus;
import krash220.xbob.game.api.math.MatrixStack;
import net.neoforged.fml.ModContainer;

public class MainMod {

    private static final float MIN_ATTACK_SCALE = 1.4f;
    private static final float MAX_ATTACK_SCALE = 2.0f;
    private static final float MIN_ATTACK_DEGREES = 15f;
    private static final float MAX_ATTACK_DEGREES = 25f;
    private static final int ATTACK_ANIM_LEN = 200;

    private static final int CRIT_ANIM_LEN = 300;
    private static final float CRIT_SCALE = 2.0f;

    private static final String CONFIG_BOB = "bob";
    private static final String CONFIG_SNEAK = "sneak";
    private static final String CONFIG_ITEM = "item";
    private static final String CONFIG_AIM = "aim";
    private static final String CONFIG_SPEAR = "spear";
    private static final String CONFIG_XBOW = "xbow";
    private static final String CONFIG_EAT = "eat";
    private static final String CONFIG_ATK = "atk";

    private final MatrixStack matrix;

    private boolean isCrit;
    private int critDir = 1;
    private long attackAnim;
    private float attackAnimDegree;
    private float attackAnimScale;
    private float attackDamage;

    public MainMod(ModContainer modContainer) {
        Logger.info("Hello, {}!", CrosshairBobbingMod.MOD_NAME);

        this.matrix = new MatrixStack();
        GuiBus.registerRenderCrosshair(this::preRenderCrossHair, this::postRenderCrossHair);
        PlayerBus.registerAttack(this::onAttack);

        Config.define(CONFIG_BOB, true);
        Config.define(CONFIG_SNEAK, true);
        Config.define(CONFIG_ITEM, true);
        Config.define(CONFIG_AIM, true);
        Config.define(CONFIG_SPEAR, true);
        Config.define(CONFIG_XBOW, true);
        Config.define(CONFIG_EAT, true);
        Config.define(CONFIG_ATK, true);
        Config.load();
        Config.registerGui(modContainer);
    }

    public void preRenderCrossHair(Matrix3x2fStack guiPose, float partialTicks) {
        guiPose.pushMatrix();

        if (!Render.isDebugCrosshair() && Render.isCameraInitialized()) {
            this.matrix.identity();

            Render.updateCameraMatrix(this.matrix, partialTicks);

            if (Config.check(CONFIG_BOB)) {
                Render.bobView(this.matrix, partialTicks);
                Render.distortion(this.matrix, partialTicks);
                Render.modCamera(this.matrix);
            }

            float item = 1.0f - Player.changeItemProgress(partialTicks);
            float swing = Player.swingProgress(partialTicks);

            long now = System.currentTimeMillis();

            if (!this.isCrit && now < this.attackAnim + ATTACK_ANIM_LEN
                    || this.isCrit && now < this.attackAnim + CRIT_ANIM_LEN
                    || !Config.check(CONFIG_ATK)) {
                swing = 1.0f;
            }

            if (Config.check(CONFIG_ITEM)) {
                this.matrix.translate(item * 0.08, item * -0.3, 0.0);
            }

            float dist = Render.getCenterDepth(partialTicks);
            float[] pos = this.matrix.multiplyVector(0f, 0f, -dist, 1f);
            float[] rot = this.matrix.multiplyVector(0f, 1f, -dist, 1f);

            if (Math.abs(pos[3]) < 1.0e-6f || Math.abs(rot[3]) < 1.0e-6f) {
                return;
            }

            float offsetX = pos[0] / pos[3];
            float offsetY = pos[1] / pos[3];
            float rotOffX = rot[0] / rot[3] - pos[0] / pos[3];
            float rotOffY = rot[1] / rot[3] - pos[1] / pos[3];

            float angle = (float) Math.toDegrees(Math.atan2(rotOffX, rotOffY));
            float scale = 1.0f + interpolation(Math::sin, swing, 0.5 * Math.PI, Math.PI, false) * 0.2f;
            float scaleBow = 1.0f;

            if (Config.check(CONFIG_SPEAR)) {
                angle += interpolation(Math::sin, Player.spinProgress(partialTicks), 0, 0.5 * Math.PI, false) * -720f;
            }

            if (Config.check(CONFIG_SNEAK)) {
                angle += -Player.sneakProgress(partialTicks) * 70f;
            }

            ItemType using = Player.getUsingType();
            float usingProgress = Player.usingItemProgress(partialTicks);

            if (using == ItemType.EATING && Config.check(CONFIG_EAT)) {
                if (usingProgress < 0.2f) {
                    angle += interpolation(Math::sin, Math.min(1.0, usingProgress * 10.0), 0.0, 0.5 * Math.PI, false) * 135.0f;
                } else if (usingProgress < 0.9f) {
                    angle += interpolation(Math::sin, (usingProgress - 0.2) / 0.7, 0.0, 6.0 * Math.PI, false) * -30.0f + 45.0f;
                } else {
                    angle += interpolation(Math::sin, Math.min(1.0, (usingProgress - 0.9) * 10.0), 0.0, 0.5 * Math.PI, false) * -135.0f + 45.0f;
                }
            } else if (using == ItemType.CROSSBOW && Config.check(CONFIG_XBOW)) {
                if (usingProgress < 0.9f) {
                    angle += (float) (usingProgress / 0.9 * 360.0);
                } else {
                    angle += interpolation(Math::sin, Math.min(1.0, (usingProgress - 0.9) * 10.0), 0, 0.5 * Math.PI, false) * -180.0f + 180.0f;
                }
            }

            if (using == ItemType.CROSSBOW && Config.check(CONFIG_XBOW)) {
                if (usingProgress < 0.9f) {
                    scale *= (float) (interpolation(MainMod::fract, 1.0 - usingProgress / 0.9, 0, 5, false) * 0.8 + 1.0);
                }
            } else if ((using == ItemType.BOW || using == ItemType.SPEAR) && Config.check(CONFIG_AIM)) {
                scale *= interpolation(Math::sin, usingProgress, 0, 0.5 * Math.PI, false) * 0.5f + 1.0f;
                scaleBow *= interpolation(Math::sin, usingProgress, 0, 0.5 * Math.PI, false) * -0.6f + 1.0f;
            }

            if (Config.check(CONFIG_ATK)) {
                if (this.isCrit && now < this.attackAnim + CRIT_ANIM_LEN) {
                    float x = lerpTime(this.attackAnim, this.attackAnim + CRIT_ANIM_LEN, now);

                    angle += interpolation(Math::sin, x, 0, 0.5 * Math.PI, false) * 360.0f * this.critDir;
                    scale *= interpolation(Math::sin, x, 0, Math.PI, false) * (CRIT_SCALE - 1.0f) + 1.0f;
                } else if (now < this.attackAnim + ATTACK_ANIM_LEN) {
                    float x = lerpTime(this.attackAnim, this.attackAnim + ATTACK_ANIM_LEN, now);

                    if (this.attackDamage > 0.01f) {
                        angle += interpolation(Math::sin, x, 0.5 * Math.PI, Math.PI, false) * this.attackDamage * this.attackAnimDegree;
                        scale *= interpolation(Math::sin, x, 0.5 * Math.PI, Math.PI, false) * this.attackDamage * (this.attackAnimScale - 1.0f) + 1.0f;
                    } else {
                        offsetX += interpolation(Math::sin, x, 0, 4.0 * Math.PI, false) * 0.01f;
                    }
                }
            }

            float halfW = Render.getScaledWidth() * 0.5f;
            float halfH = Render.getScaledHeight() * 0.5f;

            offsetX *= halfW;
            offsetY *= halfH;

            guiPose.translate(halfW, halfH);
            guiPose.translate(offsetX, -offsetY);
            guiPose.rotate((float) Math.toRadians(angle));
            guiPose.scale(scale, scale);
            guiPose.scale(1.0f, scaleBow);
            guiPose.translate(-halfW, -halfH);
        }
    }

    public void postRenderCrossHair(Matrix3x2fStack guiPose, float partialTicks) {
        guiPose.popMatrix();
    }

    public void onAttack(float damage) {
        long now = System.currentTimeMillis();
        boolean crit = damage > 1.0f;

        if (crit || this.isCrit && now > this.attackAnim + CRIT_ANIM_LEN || !this.isCrit) {
            this.attackDamage = Math.min(1.0f, damage);
            this.attackAnim = now;

            float r = (float) Math.random();

            this.attackAnimDegree = r * (MAX_ATTACK_DEGREES - MIN_ATTACK_DEGREES) + MIN_ATTACK_DEGREES;
            this.attackAnimScale = r * (MAX_ATTACK_SCALE - MIN_ATTACK_SCALE) + MIN_ATTACK_SCALE;

            this.isCrit = crit;
            this.critDir *= -1;
        }
    }

    private float interpolation(Function<Double, Double> func, double x, double begin, double end, boolean beginZeroY) {
        x = Math.max(Math.min(1.0, x), 0.0);

        float y = func.apply((end - begin) * x + begin).floatValue();

        if (beginZeroY) {
            y -= func.apply(begin).floatValue();
        }

        return y;
    }

    private float lerpTime(long begin, long end, long now) {
        return (float) (now - begin) / (float) (end - begin);
    }

    private static double fract(double v) {
        return v - Math.floor(v);
    }
}
