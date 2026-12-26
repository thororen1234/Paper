package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FlowerPotBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after FlowerPotBlock/use(BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/not_equal_to", """
                    // Paper start - Add PlayerFlowerPotManipulateEvent
                    boolean placing = bl2; // OBFHELPER
                    org.bukkit.block.Block block = org.bukkit.craftbukkit.block.CraftBlock.at(world, pos);
                    org.bukkit.inventory.ItemStack placedStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(itemStack);
                    org.bukkit.inventory.ItemStack pottedStack = new org.bukkit.inventory.ItemStack(org.bukkit.craftbukkit.block.CraftBlockType.minecraftToBukkit(this.potted));
                    org.bukkit.inventory.ItemStack stack = placing ? placedStack : pottedStack;

                    io.papermc.paper.event.player.PlayerFlowerPotManipulateEvent event = new io.papermc.paper.event.player.PlayerFlowerPotManipulateEvent((org.bukkit.entity.Player) player.getBukkitEntity(), block, stack, placing);
                    if (!event.callEvent()) {
                        // Update client
                        player.containerMenu.sendAllDataToRemote();

                        return InteractionResult.PASS;
                    }
                    // Paper end - Add PlayerFlowerPotManipulateEvent
        """);
    }
}
