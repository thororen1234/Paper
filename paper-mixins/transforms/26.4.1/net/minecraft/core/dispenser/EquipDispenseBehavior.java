package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EquipDispenseBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before EquipDispenseBehavior/execute(BlockSource, ItemStack)/call split", "after EquipDispenseBehavior/execute(BlockSource, ItemStack)/call setItemSlot", """
                ItemStack equip = dispensed.copyWithCount(1); // Paper - shrink below and single item in event
                // CraftBukkit start
                net.minecraft.world.level.Level world = source.level();
                org.bukkit.block.Block block = org.bukkit.craftbukkit.block.CraftBlock.at(world, source.pos());
                org.bukkit.inventory.ItemStack craftItem = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(equip);

                org.bukkit.event.block.BlockDispenseArmorEvent event = new org.bukkit.event.block.BlockDispenseArmorEvent(block, craftItem.clone(), target.getBukkitEntity());
                world.getCraftServer().getPluginManager().callEvent(event);

                if (event.isCancelled()) return DispenseResult.failure();

                boolean shrink = true;
                if (!event.getItem().equals(craftItem)) {
                    shrink = false;
                    // Chain to handler for new item
                    ItemStack eventStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem());
                    if (source.behaviourLookup().changedDispenseBehaviour(dispensed, eventStack)) return DispenseResult.redispense(eventStack);
                }

                target.setItemSlot(slot, org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem()));
                // CraftBukkit end
        """);
        source.insert("before EquipDispenseBehavior/execute(BlockSource, ItemStack)/call success", "        if (shrink) dispensed.shrink(1); // Paper - shrink here\n");
    }
}
