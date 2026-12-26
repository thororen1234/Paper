package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemArmorStand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ItemArmorStand/a(ItemActionContext)/call addAllEntities", "before ItemArmorStand/a(ItemActionContext)/f", """
                            // Paper - moved down
        """);
        source.replace("ItemArmorStand/a(ItemActionContext)/call addEntity", """
                            // CraftBukkit start
                            if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityPlaceEvent(itemactioncontext, entityarmorstand).isCancelled()) {
                                return EnumInteractionResult.FAIL;
                            }
                            // CraftBukkit end
                            worldserver.addAllEntities(entityarmorstand); // Paper - moved down
        """);
    }
}
