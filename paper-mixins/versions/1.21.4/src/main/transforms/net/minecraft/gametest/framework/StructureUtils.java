package io.papermc.paper.transforms.net.minecraft.gametest.framework;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StructureUtils implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before StructureUtils/clearSpaceForStructure(BoundingBox, ServerLevel)/member_reference", "tail StructureUtils/clearSpaceForStructure(BoundingBox, ServerLevel)", """
                entitiesOfClass.forEach(entity -> entity.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DISCARD)); // Paper
        """);
    }
}
