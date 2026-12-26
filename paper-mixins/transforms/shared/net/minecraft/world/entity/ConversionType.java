package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ConversionType implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ConversionType/anonymous/convert(Mob, Mob, ConversionParams)/call remove", """
                            passenger.remove(Entity.RemovalReason.DISCARDED, org.bukkit.event.entity.EntityRemoveEvent.Cause.TRANSFORMATION); // CraftBukkit - add Bukkit remove cause
        """);
        source.insert("after ConversionType/anonymous/convert(Mob, Mob, ConversionParams)/if [7/7]", """
                    to.aware = from.aware; // Paper - Fix nerfed slime when splitting
        """);
    }
}
