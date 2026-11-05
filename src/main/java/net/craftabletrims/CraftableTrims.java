package net.craftabletrims;

// The mod is its data folder; this class only exists because the loaders want an entry point.
//? if fabric {
/*import net.fabricmc.api.ModInitializer;

public final class CraftableTrims implements ModInitializer {
    public static final String MOD_ID = "craftabletrims";

    @Override
    public void onInitialize() {
    }
}
*///?} else if neoforge {
import net.neoforged.fml.common.Mod;

@Mod(CraftableTrims.MOD_ID)
public final class CraftableTrims {
    public static final String MOD_ID = "craftabletrims";
}
//?} else {
/*import net.minecraftforge.fml.common.Mod;

@Mod(CraftableTrims.MOD_ID)
public final class CraftableTrims {
    public static final String MOD_ID = "craftabletrims";
}
*///?}
