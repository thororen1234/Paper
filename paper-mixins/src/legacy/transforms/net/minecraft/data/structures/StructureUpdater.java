package io.papermc.paper.transforms.net.minecraft.data.structures;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StructureUpdater implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "StructureUpdater/update(String, CompoundTag)/compoundTag",
            //?} else {
            /*"before StructureUpdater/update(String, CompoundTag)/compoundTag", "before StructureUpdater/update(String, CompoundTag)/call load",
            *///?}
            """
                CompoundTag compoundTag = ca.spottedleaf.dataconverter.minecraft.MCDataConverter.convertTag(ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry.STRUCTURE, nbt, i, net.minecraft.SharedConstants.getCurrentVersion().getDataVersion().getVersion()); // Paper
        """);
    }
}
