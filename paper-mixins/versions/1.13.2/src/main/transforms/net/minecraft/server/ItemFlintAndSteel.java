package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemFlintAndSteel implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ItemFlintAndSteel/a(ItemActionContext)/plus", """
                    // CraftBukkit start - Store the clicked block
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockIgniteEvent(world, blockposition, org.bukkit.event.block.BlockIgniteEvent.IgniteCause.FLINT_AND_STEEL, entityhuman).isCancelled()) {
                        itemactioncontext.getItemStack().damage(1, entityhuman);
                        return EnumInteractionResult.PASS;
                    }
                    // CraftBukkit end
        """);
    }
}
