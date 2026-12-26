package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.structure.templatesystem;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StructureTemplateManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "StructureTemplateManager/readStructure(CompoundTag)/use i",
            //?} else {
            /*"after StructureTemplateManager/readStructure(CompoundTag)/i", "before StructureTemplateManager/readStructure(CompoundTag)/return",
            *///?}
            """
                structureTemplate.load(this.blockLookup, ca.spottedleaf.dataconverter.minecraft.MCDataConverter.convertTag(ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry.STRUCTURE, nbt, i, SharedConstants.getCurrentVersion().getDataVersion().getVersion())); // Paper
        """);
    }
}
