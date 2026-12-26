package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.MCVersions;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
//? if < 1.20.6 {
/*import ca.spottedleaf.dataconverter.minecraft.walkers.itemstack.DataWalkerItemLists;
*///?}
import ca.spottedleaf.dataconverter.types.MapType;

public final class V700 {

    //? if >= 1.20.6 {
    private static final int VERSION = MCVersions.V1_10_2 + 188;
    //?} else {
    /*protected static final int VERSION = MCVersions.V1_10_2 + 188;
    *///?}

    private static void registerMob(final String id) {
        //? if >= 1.20.6 {
        V100.registerEquipment(VERSION, id);
        //?} else {
        /*MCTypeRegistry.ENTITY.addWalker(VERSION, id, new DataWalkerItemLists("ArmorItems", "HandItems"));
        *///?}
    }

    public static void register() {
        MCTypeRegistry.ENTITY.addConverterForId("Guardian", new DataConverter<>(VERSION) {
            @Override
            public MapType<String> convert(final MapType<String> data, final long sourceVersion, final long toVersion) {
                if (data.getBoolean("Elder")) {
                    data.setString("id", "ElderGuardian");
                }
                data.remove("Elder");
                return null;
            }
        });

        registerMob("ElderGuardian");
    }

    private V700() {}
}
