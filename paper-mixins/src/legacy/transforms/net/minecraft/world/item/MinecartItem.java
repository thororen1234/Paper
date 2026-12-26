package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MinecartItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before MinecartItem/anonymous/execute(BlockSource, ItemStack)/itemstack1", "before MinecartItem/anonymous/execute(BlockSource, ItemStack)/block2", """
                    ItemStack itemstack1 = stack.copyWithCount(1); // Paper - shrink below and single item in event
        """);
        source.replace("after MinecartItem/anonymous/execute(BlockSource, ItemStack)/call isCancelled", "before MinecartItem/anonymous/execute(BlockSource, ItemStack)/return [2/4]", """
                        // stack.grow(1); // Paper - shrink below
        """);
        source.insert("before MinecartItem/anonymous/execute(BlockSource, ItemStack)/call equals", """
                    boolean shrink = true; // Paper
        """);
        source.replace("after MinecartItem/anonymous/execute(BlockSource, ItemStack)/call equals", "after MinecartItem/anonymous/execute(BlockSource, ItemStack)/call grow [2/3]", """
                        shrink = false; // Paper - shrink below
        """);
        source.replace("before MinecartItem/anonymous/execute(BlockSource, ItemStack)/call addFreshEntity", "before MinecartItem/anonymous/execute(BlockSource, ItemStack)/return [4/4]", """
                    if (worldserver.addFreshEntity(entityminecartabstract) && shrink) stack.shrink(1); // Paper - actually handle here
                    // CraftBukkit end
        """);
        //? if >= 1.20.6 {
        source.insert("after MinecartItem/useOn(UseOnContext)/call isCancelled", """
                            if (context.getPlayer() != null) context.getPlayer().containerMenu.sendAllDataToRemote(); // Paper - Fix inventory desync
        """);
        //?}
    }
}
