package krash220.xbob.game.api;

import krash220.xbob.mixin.CameraAccessor;
import krash220.xbob.mixin.ItemInHandRendererAccessor;
import krash220.xbob.mixin.LivingEntityAccessor;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Items;

public class Player {

    private static Pose lastPose;
    private static float lastHandHeight;
    private static int lastSlot = -1;

    public static float spinProgress(float partialTicks) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;

        if (player != null && player.isAutoSpinAttack()) {
            return Mth.clamp((20 - ((LivingEntityAccessor) player).xbob$getAutoSpinAttackTicks() + partialTicks) / 20.0f, 0.0f, 1.0f);
        }

        return 0.0f;
    }

    public static float sneakProgress(float partialTicks) {
        Minecraft mc = Minecraft.getInstance();
        Camera camera = mc.gameRenderer.getMainCamera();
        Entity entity = camera.entity();

        if (entity != null) {
            Pose pose = entity.getPose();

            if (pose != Pose.STANDING) {
                lastPose = pose;
            }

            if ((pose == Pose.STANDING && lastPose == Pose.CROUCHING) || pose == Pose.CROUCHING) {
                float standing = entity.getEyeHeight(Pose.STANDING);
                float crouching = entity.getEyeHeight(Pose.CROUCHING);
                float diff = crouching - standing;

                if (Math.abs(diff) > 1.0e-5f) {
                    float eyeHeight = ((CameraAccessor) camera).xbob$getEyeHeight();
                    float eyeHeightOld = ((CameraAccessor) camera).xbob$getEyeHeightOld();

                    return (Mth.lerp(partialTicks, eyeHeightOld, eyeHeight) - standing) / diff;
                }
            }
        }

        return 0.0f;
    }

    public static float swingProgress(float partialTicks) {
        Minecraft mc = Minecraft.getInstance();
        Camera camera = mc.gameRenderer.getMainCamera();
        LocalPlayer player = mc.player;

        if (player != null && camera.entity() == player && player.swinging) {
            return player.getAttackAnim(partialTicks);
        }

        return 1.0f;
    }

    public static float usingItemProgress(float partialTicks) {
        Minecraft mc = Minecraft.getInstance();
        Camera camera = mc.gameRenderer.getMainCamera();
        LocalPlayer player = mc.player;

        if (player != null && camera.entity() == player && player.isUsingItem()) {
            ItemStack item = player.getUseItem();
            int useDuration = item.getUseDuration(player);
            float f = useDuration - (player.getUseItemRemainingTicks() - partialTicks + 1.0f);
            ItemUseAnimation anim = item.getUseAnimation();

            if (anim == ItemUseAnimation.BOW) {
                return Math.min(f / 20.0f, 1.0f);
            } else if (anim == ItemUseAnimation.TRIDENT) {
                return Math.min(f / 10.0f, 1.0f);
            } else if (useDuration > 0) {
                return f / (float) useDuration;
            }
        }

        return 1.0f;
    }

    public static float getItemShake(float partialTicks) {
        Minecraft mc = Minecraft.getInstance();
        Camera camera = mc.gameRenderer.getMainCamera();
        LocalPlayer player = mc.player;

        if (player != null && camera.entity() == player && player.isUsingItem()) {
            ItemStack item = player.getUseItem();
            int useDuration = item.getUseDuration(player);
            float f = useDuration - (player.getUseItemRemainingTicks() - partialTicks + 1.0f);
            float f0 = 0.1f;
            ItemUseAnimation anim = item.getUseAnimation();

            if (anim == ItemUseAnimation.CROSSBOW && !CrossbowItem.isCharged(item) && player.getUseItemRemainingTicks() > 0) {
                int chargeDuration = CrossbowItem.getChargeDuration(item, player);
                f0 = chargeDuration > 0 ? Math.min(f / (float) chargeDuration, 1.0f) : 1.0f;
            } else if (anim == ItemUseAnimation.BOW) {
                f0 = f / 20.0f;
                f0 = (f0 * f0 + f0 * 2.0f) / 3.0f;
                f0 = Math.min(f0, 1.0f);
            } else if (anim == ItemUseAnimation.TRIDENT) {
                f0 = Math.min(f / 10.0f, 1.0f);
            } else {
                return 0.0f;
            }

            return Mth.sin((f - 0.1f) * 1.3f) * (f0 - 0.1f);
        }

        return 0.0f;
    }

    public static ItemType getUsingType() {
        Minecraft mc = Minecraft.getInstance();
        Camera camera = mc.gameRenderer.getMainCamera();
        LocalPlayer player = mc.player;

        if (player != null && camera.entity() == player && player.isUsingItem()) {
            ItemStack item = player.getUseItem();

            switch (item.getUseAnimation()) {
                case EAT:
                case DRINK:
                    return ItemType.EATING;
                case BOW:
                    return ItemType.BOW;
                case TRIDENT:
                    return ItemType.SPEAR;
                default:
                    break;
            }

            if (item.is(Items.CROSSBOW) && !CrossbowItem.isCharged(item)) {
                return ItemType.CROSSBOW;
            }
        }

        return ItemType.NONE;
    }

    public static float changeItemProgress(float partialTicks) {
        Minecraft mc = Minecraft.getInstance();
        ItemInHandRenderer fp = mc.gameRenderer.itemInHandRenderer;
        ItemInHandRendererAccessor accessor = (ItemInHandRendererAccessor) fp;
        Camera camera = mc.gameRenderer.getMainCamera();
        LocalPlayer player = mc.player;

        if (player != null && camera.entity() == player && !player.isHandsBusy() && !player.isUsingItem() && !player.swinging) {
            float prevHeight = accessor.xbob$getPrevMainHandHeight();
            float height = (accessor.xbob$getMainHandHeight() - prevHeight) * partialTicks + prevHeight;
            int selectedSlot = player.getInventory().getSelectedSlot();

            if (player.getMainHandItem().getItem() == accessor.xbob$getMainHandItem().getItem() && lastSlot == selectedSlot) {
                lastHandHeight = Math.max(lastHandHeight, height);
                return lastHandHeight;
            } else {
                lastSlot = selectedSlot;
                lastHandHeight = 0.0f;
                return height;
            }
        }

        lastHandHeight = 1.0f;
        return 1.0f;
    }

    public enum ItemType {
        NONE,
        EATING,
        BOW,
        SPEAR,
        CROSSBOW
    }
}
