package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class HangingEntityItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before HangingEntityItem/useOn(UseOnContext)/call playPlacementSound", """
                        // CraftBukkit start - fire HangingPlaceEvent
                        org.bukkit.entity.Player bukkitPlayer = player == null ? null : (org.bukkit.entity.Player) player.getBukkitEntity();
                        org.bukkit.block.Block blockClicked = org.bukkit.craftbukkit.block.CraftBlock.at(level, blockPos);
                        org.bukkit.block.BlockFace blockFace = org.bukkit.craftbukkit.block.CraftBlock.notchToBlockFace(clickedFace);
                        org.bukkit.inventory.EquipmentSlot hand = org.bukkit.craftbukkit.CraftEquipmentSlot.getHand(context.getHand());

                        org.bukkit.event.hanging.HangingPlaceEvent event = new org.bukkit.event.hanging.HangingPlaceEvent((org.bukkit.entity.Hanging) entity.getBukkitEntity(), bukkitPlayer, blockClicked, blockFace, hand, org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(itemInHand));
                        level.getCraftServer().getPluginManager().callEvent(event);

                        if (event.isCancelled()) {
                            if (player != null) player.containerMenu.sendAllDataToRemote(); // Paper - Fix inventory desync
                            return InteractionResult.FAIL;
                        }
                        // CraftBukkit end
        """);
    }
}
