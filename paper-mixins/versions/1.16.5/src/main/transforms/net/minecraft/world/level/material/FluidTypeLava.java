package io.papermc.paper.transforms.net.minecraft.world.level.material;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FluidTypeLava implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after FluidTypeLava/b(World, BlockPosition, Fluid, Random)/use IWorldReader", """
                                    // CraftBukkit start - Prevent lava putting something on fire
                                    if (world.getType(blockposition1).getBlock() != Blocks.FIRE) {
                                        if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockIgniteEvent(world, blockposition1, blockposition).isCancelled()) {
                                            continue;
                                        }
                                    }
                                    // CraftBukkit end
        """);
        source.insert("after FluidTypeLava/b(World, BlockPosition, Fluid, Random)/call isEmpty", """
                                // CraftBukkit start - Prevent lava putting something on fire
                                BlockPosition up = blockposition2.up();
                                if (world.getType(up).getBlock() != Blocks.FIRE) {
                                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockIgniteEvent(world, up, blockposition).isCancelled()) {
                                        continue;
                                    }
                                }
                                // CraftBukkit end
        """);
        source.replace("after FluidTypeLava/a(GeneratorAccess, BlockPosition, IBlockData, EnumDirection, Fluid)/instance_of", "after FluidTypeLava/a(GeneratorAccess, BlockPosition, IBlockData, EnumDirection, Fluid)/int_literal", """
                            // CraftBukkit start
                            if (!org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFormEvent(generatoraccess.getMinecraftWorld(), blockposition, Blocks.STONE.getBlockData(), 3)) {
                                return;
                            }
                            // CraftBukkit end
        """);
    }
}
