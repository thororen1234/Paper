package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockFlowerPot implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access VoxelShapeCollision", """

        import io.papermc.paper.event.player.PlayerFlowerPotManipulateEvent; // Paper
        """);
        source.insert("after BlockFlowerPot/interact(IBlockData, World, BlockPosition, EntityHuman, EnumHand, MovingObjectPositionBlock)/not_equal_to", """
                    // Paper start
                    org.bukkit.entity.Player player = (org.bukkit.entity.Player) entityhuman.getBukkitEntity();
                    boolean placing = flag1;
                    org.bukkit.block.Block bukkitblock = org.bukkit.craftbukkit.block.CraftBlock.at(world, blockposition);
                    org.bukkit.inventory.ItemStack bukkititemstack = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(itemstack);
                    org.bukkit.Material mat = org.bukkit.craftbukkit.util.CraftMagicNumbers.getMaterial(c);
                    org.bukkit.inventory.ItemStack bukkititemstack1 = new org.bukkit.inventory.ItemStack(mat, 1);
                    org.bukkit.inventory.ItemStack whichitem = placing ? bukkititemstack : bukkititemstack1;

                    PlayerFlowerPotManipulateEvent event = new PlayerFlowerPotManipulateEvent(player, bukkitblock, whichitem, placing);
                    player.getServer().getPluginManager().callEvent(event);

                    if (event.isCancelled()) {
                        // Update client
                        player.sendBlockChange(bukkitblock.getLocation(), bukkitblock.getBlockData());
                        player.updateInventory();

                        return EnumInteractionResult.PASS;
                    }
                    // Paper end

        """);
    }
}
