package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.MCVersions;
//? if < 1.20.6 {
/*import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.minecraft.walkers.itemstack.DataWalkerItemLists;
*///?}

public final class V501 {

    //? if >= 1.20.6 {
    private static final int VERSION = MCVersions.V16W20A;
    //?} else {
    /*protected static final int VERSION = MCVersions.V16W20A;
    *///?}

    private static void registerMob(final String id) {
        //? if >= 1.20.6 {
        V100.registerEquipment(VERSION, id);
        //?} else {
        /*MCTypeRegistry.ENTITY.addWalker(VERSION, id, new DataWalkerItemLists("ArmorItems", "HandItems"));
        *///?}
    }

    public static void register() {
        registerMob("PolarBear");
    }

    private V501() {}
}
