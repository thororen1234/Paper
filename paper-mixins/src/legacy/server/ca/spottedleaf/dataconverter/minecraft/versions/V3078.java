package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.MCVersions;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.minecraft.walkers.game_event.GameEventListenerWalker;
import ca.spottedleaf.dataconverter.minecraft.walkers.itemstack.DataWalkerItemLists;

public final class V3078 {

    //? if >= 1.20.6 {
    private static final int VERSION = MCVersions.V1_18_2 + 103;
    //?} else {
    /*protected static final int VERSION = MCVersions.V1_18_2 + 103;
    *///?}

    private static void registerMob(final String id) {
        //? if >= 1.20.6 {
        V100.registerEquipment(VERSION, id);
        //?} else {
        /*MCTypeRegistry.ENTITY.addWalker(VERSION, id, new DataWalkerItemLists("ArmorItems", "HandItems"));
        *///?}
    }

    public static void register() {
        registerMob("minecraft:frog");
        registerMob("minecraft:tadpole");
        MCTypeRegistry.TILE_ENTITY.addWalker(VERSION, "minecraft:sculk_shrieker", new GameEventListenerWalker());
    }
    //? if >= 1.20.6 {
    private V3078() {}
    //?}
}
