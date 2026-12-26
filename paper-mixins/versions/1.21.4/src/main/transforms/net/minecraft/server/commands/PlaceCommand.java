package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlaceCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PlaceCommand/placeStructure(CommandSourceStack, Holder.Reference<Structure>, BlockPos)/boundingBox", """
                    structureStart.generationEventCause = org.bukkit.event.world.AsyncStructureGenerateEvent.Cause.COMMAND; // CraftBukkit - set AsyncStructureGenerateEvent.Cause.COMMAND as generation cause
        """);
    }
}
