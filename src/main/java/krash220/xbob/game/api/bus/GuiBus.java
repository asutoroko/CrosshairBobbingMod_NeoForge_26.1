package krash220.xbob.game.api.bus;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

import org.joml.Matrix3x2fStack;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;

public class GuiBus {

    private static boolean registered = false;
    private static boolean appliedInPre = false;

    private static final List<BiConsumer<Matrix3x2fStack, Float>> PRE = new ArrayList<>();
    private static final List<BiConsumer<Matrix3x2fStack, Float>> POST = new ArrayList<>();

    public static void registerRenderCrosshair(BiConsumer<Matrix3x2fStack, Float> pre, BiConsumer<Matrix3x2fStack, Float> post) {
        if (!registered) {
            NeoForge.EVENT_BUS.register(GuiBus.class);
            registered = true;
        }

        PRE.add(pre);
        POST.add(post);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void pre(RenderGuiLayerEvent.Pre event) {
        if (VanillaGuiLayers.CROSSHAIR.equals(event.getName()) && !event.isCanceled()) {
            appliedInPre = true;
            Matrix3x2fStack pose = event.getGuiGraphics().pose();
            float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);

            for (BiConsumer<Matrix3x2fStack, Float> handler : PRE) {
                handler.accept(pose, partialTick);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void post(RenderGuiLayerEvent.Post event) {
        if (VanillaGuiLayers.CROSSHAIR.equals(event.getName()) && appliedInPre) {
            appliedInPre = false;
            Matrix3x2fStack pose = event.getGuiGraphics().pose();
            float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);

            for (BiConsumer<Matrix3x2fStack, Float> handler : POST) {
                handler.accept(pose, partialTick);
            }
        }
    }
}
