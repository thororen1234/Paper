package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemArmorStand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if < 1.14.4 {
        /*source.replace("before ItemArmorStand/a(ItemActionContext)/entityarmorstand", "before ItemArmorStand/a(ItemActionContext)/f", """
                                EntityArmorStand entityarmorstand = EntityTypes.ARMOR_STAND.create(world); // Paper
        """);
        *///?}
        source.insert("after ItemArmorStand/a(ItemActionContext)/call getTag", """
                                // CraftBukkit start
                                if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityPlaceEvent(itemactioncontext, entityarmorstand).isCancelled()) {
                                    return EnumInteractionResult.FAIL;
                                }
                                // CraftBukkit end
        """);
    }
}
