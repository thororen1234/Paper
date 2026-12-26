package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FlowerPotBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after FlowerPotBlock/use(BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/not_equal_to", """
                    // Paper start
                    org.bukkit.entity.Player player1 = (org.bukkit.entity.Player) player.getBukkitEntity();
                    boolean placing = bl2;
                    org.bukkit.block.Block bukkitblock = org.bukkit.craftbukkit.block.CraftBlock.at(world, pos);
                    org.bukkit.inventory.ItemStack bukkititemstack = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(itemStack);
                    org.bukkit.Material mat = org.bukkit.craftbukkit.util.CraftMagicNumbers.getMaterial(content);
                    org.bukkit.inventory.ItemStack bukkititemstack1 = new org.bukkit.inventory.ItemStack(mat, 1);
                    org.bukkit.inventory.ItemStack whichitem = placing ? bukkititemstack : bukkititemstack1;

                    io.papermc.paper.event.player.PlayerFlowerPotManipulateEvent event = new io.papermc.paper.event.player.PlayerFlowerPotManipulateEvent(player1, bukkitblock, whichitem, placing);
                    player1.getServer().getPluginManager().callEvent(event);

                    if (event.isCancelled()) {
                        // Update client
                        player1.sendBlockChange(bukkitblock.getLocation(), bukkitblock.getBlockData());
                        player1.updateInventory();

                        return InteractionResult.PASS;
                    }
                    // Paper end
        """);
    }
}
