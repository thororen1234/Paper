package io.papermc.paper.transforms.net.minecraft.data.structures;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StructureUpdater implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("StructureUpdater/update(String, CompoundTag)/compoundTag", """
                CompoundTag compoundTag = ca.spottedleaf.dataconverter.minecraft.MCDataConverter.convertTag(ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry.STRUCTURE, tag, dataVersion, net.minecraft.SharedConstants.getCurrentVersion().getDataVersion().getVersion()); // Paper
        """);
    }
}
