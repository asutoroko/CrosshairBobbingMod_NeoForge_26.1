package krash220.xbob.game.api;

import org.joml.Vector3f;

import krash220.xbob.game.api.math.MatrixStack;
import krash220.xbob.mixin.GameRendererAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class Render {

    public static int getScaledWidth() {
        return Minecraft.getInstance().getWindow().getGuiScaledWidth();
    }

    public static int getScaledHeight() {
        return Minecraft.getInstance().getWindow().getGuiScaledHeight();
    }

    public static boolean isDebugCrosshair() {
        Minecraft mc = Minecraft.getInstance();
        return mc.options.hideGui
                || mc.player == null
                || mc.debugEntries.isCurrentlyEnabled(DebugScreenEntries.THREE_DIMENSIONAL_CROSSHAIR);
    }

    public static boolean isCameraInitialized() {
        Minecraft mc = Minecraft.getInstance();
        return mc.gameRenderer.getGameRenderState().levelRenderState.cameraRenderState.initialized;
    }

    public static void updateCameraMatrix(MatrixStack mat, float partialTicks) {
        Minecraft mc = Minecraft.getInstance();
        CameraRenderState cameraState = mc.gameRenderer.getGameRenderState().levelRenderState.cameraRenderState;
        mat.mat.last().pose().mul(cameraState.projectionMatrix);
    }

    public static void bobView(MatrixStack mat, float partialTicks) {
        Minecraft mc = Minecraft.getInstance();
        CameraRenderState cameraState = mc.gameRenderer.getGameRenderState().levelRenderState.cameraRenderState;
        GameRendererAccessor accessor = (GameRendererAccessor) mc.gameRenderer;

        accessor.xbob$bobHurt(cameraState, mat.mat);
        if (mc.options.bobView().get()) {
            accessor.xbob$bobView(cameraState, mat.mat);
        }
    }

    public static void distortion(MatrixStack mat, float partialTicks) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) {
            return;
        }

        float screenEffectScale = mc.options.screenEffectScale().get().floatValue();
        float portalIntensity = Mth.lerp(partialTicks, player.oPortalEffectIntensity, player.portalEffectIntensity);
        float nauseaIntensity = player.getEffectBlendFactor(MobEffects.NAUSEA, partialTicks);
        float spinningEffectIntensity = Math.max(portalIntensity, nauseaIntensity) * (screenEffectScale * screenEffectScale);

        if (spinningEffectIntensity > 0.0f) {
            float skew = 5.0f / (spinningEffectIntensity * spinningEffectIntensity + 5.0f) - spinningEffectIntensity * 0.04f;
            skew *= skew;

            Vector3f axis = new Vector3f(0.0f, Mth.SQRT_OF_TWO / 2.0f, Mth.SQRT_OF_TWO / 2.0f);
            GameRendererAccessor accessor = (GameRendererAccessor) mc.gameRenderer;
            float angleDeg = accessor.xbob$getSpinningEffectTime() + partialTicks * accessor.xbob$getSpinningEffectSpeed();

            mat.rotate(angleDeg, axis.x(), axis.y(), axis.z());
            mat.scale(1.0f / skew, 1.0f, 1.0f);
            mat.rotate(-angleDeg, axis.x(), axis.y(), axis.z());
        }
    }

    public static void modCamera(MatrixStack mat) {
        Minecraft mc = Minecraft.getInstance();
        float roll = mc.gameRenderer.getMainCamera().getRoll();
        if (Math.abs(roll) > 1.0e-4f) {
            mat.rotate(roll, 0.0f, 0.0f, 1.0f);
        }
    }

    public static float getCenterDepth(float partialTicks) {
        Minecraft mc = Minecraft.getInstance();
        Entity entity = mc.getCameraEntity();

        if (entity != null && mc.level != null) {
            Vec3 eyePos = entity.getEyePosition(partialTicks);
            Vec3 viewVec = entity.getViewVector(partialTicks);
            Vec3 target = eyePos.add(viewVec.x * 1000.0, viewVec.y * 1000.0, viewVec.z * 1000.0);
            HitResult result = mc.level.clip(new ClipContext(eyePos, target, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, entity));

            if (result.getType() != HitResult.Type.MISS) {
                return (float) result.getLocation().distanceTo(eyePos);
            }
        }

        return 1000.0f;
    }
}
