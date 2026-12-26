package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemFlintAndSteel implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.block.CraftBlockState;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        // CraftBukkit end
        """);
        source.insert("head ItemFlintAndSteel/interactWith(ItemStack, EntityHuman, World, BlockPosition, EnumDirection, float, float, float)", """
                BlockPosition clicked = blockposition; // CraftBukkit
        """);
        source.insert("before ItemFlintAndSteel/interactWith(ItemStack, EntityHuman, World, BlockPosition, EnumDirection, float, float, float)/plus", """
                        // CraftBukkit start - Store the clicked block
                        if (CraftEventFactory.callBlockIgniteEvent(world, blockposition.getX(), blockposition.getY(), blockposition.getZ(), org.bukkit.event.block.BlockIgniteEvent.IgniteCause.FLINT_AND_STEEL, entityhuman).isCancelled()) {
                            itemstack.damage(1, entityhuman);
                            return false;
                        }

                        CraftBlockState blockState = CraftBlockState.getBlockState(world, blockposition.getX(), blockposition.getY(), blockposition.getZ());
                        // CraftBukkit end
        """);
        source.insert("after ItemFlintAndSteel/interactWith(ItemStack, EntityHuman, World, BlockPosition, EnumDirection, float, float, float)/call getBlockData", """

                        // CraftBukkit start
                        org.bukkit.event.block.BlockPlaceEvent placeEvent = CraftEventFactory.callBlockPlaceEvent(world, entityhuman, blockState, clicked.getX(), clicked.getY(), clicked.getZ());

                        if (placeEvent.isCancelled() || !placeEvent.canBuild()) {
                            placeEvent.getBlockPlaced().setTypeIdAndData(0, (byte) 0, false);
                            return false;
                        }
                        // CraftBukkit end
        """);
    }
}
