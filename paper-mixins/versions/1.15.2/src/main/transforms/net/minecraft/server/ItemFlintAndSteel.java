package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemFlintAndSteel implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ItemFlintAndSteel/a(ItemActionContext)/use GeneratorAccess", """
                        // CraftBukkit start - Store the clicked block
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockIgniteEvent(world, blockposition1, org.bukkit.event.block.BlockIgniteEvent.IgniteCause.FLINT_AND_STEEL, entityhuman).isCancelled()) {
                            itemactioncontext.getItemStack().damage(1, entityhuman, (entityhuman1) -> {
                                entityhuman1.broadcastItemBreak(itemactioncontext.getHand());
                            });
                            return EnumInteractionResult.PASS;
                        }
                        // CraftBukkit end
        """);
    }
}
