package io.papermc.paper.transforms.net.minecraft.world.entity.monster.illager;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Pillager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Pillager/pickUpItem(ServerLevel, ItemEntity)/call discard", """
                        entity.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.PICKUP); // CraftBukkit - add Bukkit remove cause
        """);
    }
}
