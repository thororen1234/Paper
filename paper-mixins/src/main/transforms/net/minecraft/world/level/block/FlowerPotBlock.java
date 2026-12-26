package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FlowerPotBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before FlowerPotBlock/useItemOn(ItemStack, BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/call setBlockAndUpdate", """
                // Paper start - Add PlayerFlowerPotManipulateEvent
                org.bukkit.block.Block block = org.bukkit.craftbukkit.block.CraftBlock.at(level, pos);
                org.bukkit.inventory.ItemStack placedStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(itemStack);

                io.papermc.paper.event.player.PlayerFlowerPotManipulateEvent event = new io.papermc.paper.event.player.PlayerFlowerPotManipulateEvent((org.bukkit.entity.Player) player.getBukkitEntity(), block, placedStack, true);
                if (!event.callEvent()) {
                    // Update client
                    player.containerMenu.forceHeldSlot(hand);

                    return InteractionResult.CONSUME;
                }
                // Paper end - Add PlayerFlowerPotManipulateEvent
        """);
        source.insert("before FlowerPotBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/call addItem", """
                // Paper start - Add PlayerFlowerPotManipulateEvent
                org.bukkit.block.Block block = org.bukkit.craftbukkit.block.CraftBlock.at(level, pos);
                org.bukkit.inventory.ItemStack pottedStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(plant);

                io.papermc.paper.event.player.PlayerFlowerPotManipulateEvent event = new io.papermc.paper.event.player.PlayerFlowerPotManipulateEvent((org.bukkit.entity.Player) player.getBukkitEntity(), block, pottedStack, false);
                if (!event.callEvent()) {
                    // Update client
                    player.containerMenu.sendAllDataToRemote();

                    return InteractionResult.PASS;
                }
                // Paper end - Add PlayerFlowerPotManipulateEvent
        """);
    }
}
