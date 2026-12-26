package io.papermc.paper.transforms.net.minecraft.world.item.equipment;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Equippable implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Equippable/swapWithEquipmentSlot(ItemStack, Player)/call level", """
                        // Paper start
                        final io.papermc.paper.event.player.PlayerSwapWithEquipmentSlotEvent event = new io.papermc.paper.event.player.PlayerSwapWithEquipmentSlotEvent(
                            (org.bukkit.entity.Player) player.getBukkitEntity(),
                            org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(inHand),
                            org.bukkit.craftbukkit.CraftEquipmentSlot.getSlot(this.slot),
                            org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitCopy(inEquipmentSlot)
                        );
                        event.callEvent();
                        if (event.isCancelled()) {
                            ((org.bukkit.entity.Player) player.getBukkitEntity()).updateInventory();
                            return InteractionResult.FAIL;
                        }
                        // Paper end
        """);
    }
}
