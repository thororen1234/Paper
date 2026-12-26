package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemEndCrystal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ItemEndCrystal/a(ItemActionContext)/boolean_literal", """
                                // CraftBukkit start
                                if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityPlaceEvent(itemactioncontext, entityendercrystal).isCancelled()) {
                                    return EnumInteractionResult.FAIL;
                                }
                                // CraftBukkit end
        """);
    }
}
