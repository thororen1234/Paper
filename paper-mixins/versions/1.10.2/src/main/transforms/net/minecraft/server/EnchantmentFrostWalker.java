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
                                    org.bukkit.block.BlockState blockState = world.getWorld().getBlockAt(blockposition_mutableblockposition1.getX(), blockposition_mutableblockposition1.getY(), blockposition_mutableblockposition1.getZ()).getState();
                                    blockState.setType(CraftMagicNumbers.getMaterial(Blocks.FROSTED_ICE));

                                    EntityBlockFormEvent event = new EntityBlockFormEvent(entityliving.bukkitEntity, blockState.getBlock(), blockState);
                                    world.getServer().getPluginManager().callEvent(event);

                                    if (!event.isCancelled()) {
                                        blockState.update(true);
                                        world.a(blockposition_mutableblockposition1.h(), Blocks.FROSTED_ICE, MathHelper.nextInt(entityliving.getRandom(), 60, 120));
                                    }
                                    // CraftBukkit End
        """);
    }
}
