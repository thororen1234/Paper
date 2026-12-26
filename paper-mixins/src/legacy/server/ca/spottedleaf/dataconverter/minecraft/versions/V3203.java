package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.MCVersions;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.minecraft.walkers.itemstack.DataWalkerItemLists;

public final class V3203 {

    private static final int VERSION = MCVersions.V1_19_2 + 83;

    private static void registerMob(final String id) {
        //? if >= 1.20.6 {
        V100.registerEquipment(VERSION, id);
        //?} else {
        /*MCTypeRegistry.ENTITY.addWalker(VERSION, id, new DataWalkerItemLists("ArmorItems", "HandItems"));
        *///?}
    }

    public static void register() {
        registerMob("minecraft:camel");
    }
    //? if >= 1.20.6 {
    private V3203() {}
    //?}
}
