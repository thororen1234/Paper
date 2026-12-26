package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FlowerPotBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before FlowerPotBlock/useItemOn(ItemStack, BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/call setBlock", """
                    // Paper start - Add PlayerFlowerPotManipulateEvent
                    org.bukkit.block.Block block = org.bukkit.craftbukkit.block.CraftBlock.at(world, pos);
                    org.bukkit.inventory.ItemStack placedStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(stack);

                    io.papermc.paper.event.player.PlayerFlowerPotManipulateEvent event = new io.papermc.paper.event.player.PlayerFlowerPotManipulateEvent((org.bukkit.entity.Player) player.getBukkitEntity(), block, placedStack, true);
                    if (!event.callEvent()) {
                        // Update client
                        player.containerMenu.sendAllDataToRemote();

                        return ItemInteractionResult.CONSUME;
                    }
                    // Paper end - Add PlayerFlowerPotManipulateEvent
        """);
        source.insert("after FlowerPotBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/itemStack", """
                    // Paper start - Add PlayerFlowerPotManipulateEvent
                    org.bukkit.block.Block block = org.bukkit.craftbukkit.block.CraftBlock.at(world, pos);
                    org.bukkit.inventory.ItemStack pottedStack = new org.bukkit.inventory.ItemStack(org.bukkit.craftbukkit.block.CraftBlockType.minecraftToBukkit(this.potted));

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
