package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.structure.templatesystem.loader;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TemplateSource implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("TemplateSource/readStructure(CompoundTag)/call load", """
                    structureTemplate.load(this.blockLookup, ca.spottedleaf.dataconverter.minecraft.MCDataConverter.convertTag(ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry.STRUCTURE, DataFixTypes.STRUCTURE, tag, version, ca.spottedleaf.dataconverter.minecraft.util.Version.getCurrentVersion())); // Paper - rewrite dataconverter system
            """);
        } else {
            source.replace("TemplateSource/readStructure(CompoundTag)/call load", """
                    return StructureTemplate.load(this.blockLookup, ca.spottedleaf.dataconverter.minecraft.MCDataConverter.convertTag(ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry.STRUCTURE, DataFixTypes.STRUCTURE, tag, version, ca.spottedleaf.dataconverter.minecraft.util.Version.getCurrentVersion())); // Paper - rewrite dataconverter system
            """);
        }
    }
}
