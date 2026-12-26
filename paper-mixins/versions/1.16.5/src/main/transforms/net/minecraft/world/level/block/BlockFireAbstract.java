package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockFireAbstract implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access item", """
        import net.minecraft.world.item.context.ItemActionContext;
        """);
        source.insert("after BlockFireAbstract/a(IBlockData, World, BlockPosition, Entity)/world", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(world, blockposition)).callEvent()) { return; } // Paper
        """);
        source.replace("after BlockFireAbstract/a(IBlockData, World, BlockPosition, Entity)/equal_to", "after BlockFireAbstract/a(IBlockData, World, BlockPosition, Entity)/call setOnFire", """
                        // CraftBukkit start
                        org.bukkit.event.entity.EntityCombustEvent event = new org.bukkit.event.entity.EntityCombustByBlockEvent(org.bukkit.craftbukkit.block.CraftBlock.at(world, blockposition), entity.getBukkitEntity(), 8);
                        world.getServer().getPluginManager().callEvent(event);

                        if (!event.isCancelled()) {
                            entity.setOnFire(event.getDuration(), false);
                        }
                        // CraftBukkit end
        """);
        source.insert("before BlockFireAbstract/onPlace(IBlockData, World, BlockPosition, IBlockData, boolean)", """
            // Paper start - ItemActionContext param
            @Override public void onPlace(IBlockData iblockdata, World world, BlockPosition blockposition, IBlockData iblockdata1, boolean flag) { this.onPlace(iblockdata, world, blockposition, iblockdata1, flag, null); }
        """);
        source.replace("head BlockFireAbstract/onPlace(IBlockData, World, BlockPosition, IBlockData, boolean)", "after BlockFireAbstract/onPlace(IBlockData, World, BlockPosition, IBlockData, boolean)/flag", """
            public void onPlace(IBlockData iblockdata, World world, BlockPosition blockposition, IBlockData iblockdata1, boolean flag, ItemActionContext itemActionContext) {
                // Paper end
        """);
        source.replace("before BlockFireAbstract/onPlace(IBlockData, World, BlockPosition, IBlockData, boolean)/call get", "before BlockFireAbstract/onPlace(IBlockData, World, BlockPosition, IBlockData, boolean)/return", """
                            ((BlockPortalShape) optional.get()).createPortal(itemActionContext); // Paper - pass ItemActionContext param
        """);
        source.replace("after BlockFireAbstract/onPlace(IBlockData, World, BlockPosition, IBlockData, boolean)/call canPlace", "after BlockFireAbstract/onPlace(IBlockData, World, BlockPosition, IBlockData, boolean)/boolean_literal", """
                        fireExtinguished(world, blockposition); // CraftBukkit - fuel block broke
        """);
        source.replace("head BlockFireAbstract/a(World)", "tail BlockFireAbstract/a(World)", """
                return world.getTypeKey() == net.minecraft.world.level.dimension.DimensionManager.OVERWORLD || world.getTypeKey() == net.minecraft.world.level.dimension.DimensionManager.THE_NETHER; // CraftBukkit - getTypeKey()
        """);
        source.insert("tail BlockFireAbstract", """

            // CraftBukkit start
            protected void fireExtinguished(GeneratorAccess world, BlockPosition position) {
                if (!org.bukkit.craftbukkit.event.CraftEventFactory.callBlockFadeEvent(world, position, Blocks.AIR.getBlockData()).isCancelled()) {
                    world.a(position, false);
                }
            }
            // CraftBukkit end
        """);
    }
}
