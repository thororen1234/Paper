package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EquipChestBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("EquipChestBehavior/execute(BlockSource, ItemStack)/call set", """
                        // CraftBukkit start
                        if (slot != null/* && slot.set(dispensed)*/) {
                            ItemStack singleCopy = dispensed.copyWithCount(1);
                            org.bukkit.block.Block block = org.bukkit.craftbukkit.block.CraftBlock.at(source.level(), source.pos());
                            org.bukkit.inventory.ItemStack craftItem = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(singleCopy);
                            org.bukkit.event.block.BlockDispenseArmorEvent event = new org.bukkit.event.block.BlockDispenseArmorEvent(block, craftItem.clone(), abstractChestedHorse.getBukkitEntity());

                            if (!event.callEvent()) return DispenseResult.stoppingFailure();

                            boolean shrink = true;
                            final ItemStack eventStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem());
                            if (!event.getItem().equals(craftItem)) {
                                shrink = false;
                                if (source.behaviourLookup().changedDispenseBehaviour(dispensed, eventStack)) return DispenseResult.redispense(eventStack.copy());
                            }
                            if (!slot.set(eventStack)) continue; // Paper - only consume the item if the chest was equipped
                            // CraftBukkit end
        """);
        source.replace("EquipChestBehavior/execute(BlockSource, ItemStack)/call shrink", """
                            if (shrink) dispensed.shrink(1); // Paper - actually handle here
        """);
    }
}
