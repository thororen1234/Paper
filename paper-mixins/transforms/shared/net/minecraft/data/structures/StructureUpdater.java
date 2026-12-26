package io.papermc.paper.transforms.net.minecraft.data.structures;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StructureUpdater implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("StructureUpdater/update(String, CompoundTag)/call getDataFixer", """
                CompoundTag updated = ca.spottedleaf.dataconverter.minecraft.MCDataConverter.convertTag(ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry.STRUCTURE, DataFixTypes.STRUCTURE, tag, fromVersion, ca.spottedleaf.dataconverter.minecraft.util.Version.getCurrentVersion()); // Paper - rewrite dataconverter system
        """);
    }
}
