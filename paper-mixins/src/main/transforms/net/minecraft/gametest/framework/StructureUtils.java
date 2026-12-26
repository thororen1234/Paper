package io.papermc.paper.transforms.net.minecraft.gametest.framework;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StructureUtils implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 26.4.1 {
        source.replace("StructureUtils/clearSpaceForStructure(BoundingBox, ServerLevel)/use livingEntities", """
                livingEntities.forEach(entity -> entity.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DISCARD)); // Paper
        """);
        //?} else {
        /*source.replace("StructureUtils/clearSpaceForStructure(BoundingBox, ServerLevel)/member_reference", """
                livingEntities.forEach(entity -> entity.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DISCARD)); // Paper
        """);
        *///?}
    }
}
