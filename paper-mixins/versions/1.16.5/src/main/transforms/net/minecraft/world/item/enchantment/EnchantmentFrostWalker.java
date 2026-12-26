package io.papermc.paper.transforms.net.minecraft.world.item.enchantment;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EnchantmentFrostWalker implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after EnchantmentFrostWalker/a(EntityLiving, World, BlockPosition, int)/equal_to", "after EnchantmentFrostWalker/a(EntityLiving, World, BlockPosition, int)/call nextInt", """
                                    // CraftBukkit Start - Call EntityBlockFormEvent for Frost Walker
                                    if (org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFormEvent(world, blockposition1, iblockdata, entityliving)) {
                                        world.getBlockTickList().a(blockposition1, Blocks.FROSTED_ICE, MathHelper.nextInt(entityliving.getRandom(), 60, 120));
                                    }
                                    // CraftBukkit End
        """);
    }
}
