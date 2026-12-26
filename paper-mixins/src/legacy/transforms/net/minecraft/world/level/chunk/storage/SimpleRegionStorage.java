package io.papermc.paper.transforms.net.minecraft.world.level.chunk.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SimpleRegionStorage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.21.1 {
        source.replace("head SimpleRegionStorage", "after SimpleRegionStorage/worker", """
            public final IOWorker worker; // Paper - public
        """);
        //?}
        source.insert("before SimpleRegionStorage/upgradeChunkTag(CompoundTag, int)", """
            // Paper start - rewrite data conversion system
            private ca.spottedleaf.dataconverter.minecraft.datatypes.MCDataType getDataConverterType() {
                if (this.dataFixType == DataFixTypes.ENTITY_CHUNK) {
                    return ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry.ENTITY_CHUNK;
                } else if (this.dataFixType == DataFixTypes.POI_CHUNK) {
                    return ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry.POI_CHUNK;
                } else {
                    throw new UnsupportedOperationException("For " + this.dataFixType.name());
                }
            }
            // Paper end - rewrite data conversion system

        """);
        source.replace("head SimpleRegionStorage/upgradeChunkTag(CompoundTag, int)", "tail SimpleRegionStorage/upgradeChunkTag(CompoundTag, int)", """
                // Paper start - rewrite data conversion system
                final int dataVer = NbtUtils.getDataVersion(nbt, oldVersion);
                return ca.spottedleaf.dataconverter.minecraft.MCDataConverter.convertTag(this.getDataConverterType(), nbt, dataVer, net.minecraft.SharedConstants.getCurrentVersion().getDataVersion().getVersion());
                // Paper end - rewrite data conversion system
        """);
        source.replace("head SimpleRegionStorage/upgradeChunkTag(Dynamic<Tag>, int)", "tail SimpleRegionStorage/upgradeChunkTag(Dynamic<Tag>, int)", """
                // Paper start - rewrite data conversion system
                final CompoundTag converted = ca.spottedleaf.dataconverter.minecraft.MCDataConverter.convertTag(this.getDataConverterType(), (CompoundTag)nbt.getValue(), oldVersion, net.minecraft.SharedConstants.getCurrentVersion().getDataVersion().getVersion());
                return new Dynamic<>(net.minecraft.nbt.NbtOps.INSTANCE, converted);
                // Paper end - rewrite data conversion system
        """);
    }
}
