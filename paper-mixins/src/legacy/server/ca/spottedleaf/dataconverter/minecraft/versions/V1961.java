package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.MCVersions;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V1961 {

    //? if >= 1.20.6 {
    private static final int VERSION = MCVersions.V1_14_2_PRE3 + 1;
    //?} else {
    /*protected static final int VERSION = MCVersions.V1_14_2_PRE3 + 1;

    private V1961() {}
    *///?}

    public static void register() {
        MCTypeRegistry.CHUNK.addStructureConverter(new DataConverter<>(VERSION) {
            @Override
            public MapType<String> convert(final MapType<String> data, final long sourceVersion, final long toVersion) {
                final MapType<String> level = data.getMap("Level");
                if (level == null) {
                    return null;
                }

                level.remove("isLightOn");

                return null;
            }
        });
    }

    //? if >= 1.20.6 {
    private V1961() {}
    //?}
}
