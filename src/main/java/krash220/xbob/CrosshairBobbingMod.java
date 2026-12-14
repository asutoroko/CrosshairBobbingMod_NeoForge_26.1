package krash220.xbob;

import krash220.xbob.game.api.Logger;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

@Mod(value = CrosshairBobbingMod.MOD_ID, dist = Dist.CLIENT)
public class CrosshairBobbingMod {

    public static final String MOD_ID = "xbob";
    public static final String MOD_NAME = "Crosshair Bobbing";

    private final MainMod mainMod;

    public CrosshairBobbingMod(IEventBus modEventBus, ModContainer modContainer) {
        Logger.info("Initializing {} (NeoForge 26.1)", MOD_NAME);
        this.mainMod = new MainMod(modContainer);
    }

    public MainMod getMainMod() {
        return this.mainMod;
    }
}
