package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EnchantmentFrostWalker implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        import org.bukkit.craftbukkit.util.CraftMagicNumbers;
        import org.bukkit.event.block.EntityBlockFormEvent;
        """);
        source.replace("after EnchantmentFrostWalker/a(EntityLiving, World, BlockPosition, int)/call get", "after EnchantmentFrostWalker/a(EntityLiving, World, BlockPosition, int)/call h", """
                                    // CraftBukkit Start - Call EntityBlockFormEvent for Frost Walker
                                    if (org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFormEvent(world, blockposition_mutableblockposition1, Blocks.FROSTED_ICE.getBlockData(), entityliving)) {
                                        world.a(blockposition_mutableblockposition1.h(), Blocks.FROSTED_ICE, MathHelper.nextInt(entityliving.getRandom(), 60, 120));
                                    }
                                    // CraftBukkit End
        """);
    }
}
