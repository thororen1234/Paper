package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlaceArmorStandDispenseBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PlaceArmorStandDispenseBehavior/execute(BlockSource, ItemStack)/call appendDefaultStackConfig", """
                // CraftBukkit start
                ItemStack singleItemStack = dispensed.copyWithCount(1);
                org.bukkit.block.Block block = org.bukkit.craftbukkit.block.CraftBlock.at(serverLevel, source.pos());
                org.bukkit.inventory.ItemStack craftItem = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(singleItemStack);

                org.bukkit.event.block.BlockDispenseEvent event = new org.bukkit.event.block.BlockDispenseEvent(block, craftItem.clone(), new org.bukkit.util.Vector(0, 0, 0));
                serverLevel.getCraftServer().getPluginManager().callEvent(event);

                if (event.isCancelled()) return DispenseResult.stoppingFailure();

                final ItemStack newStack = org.bukkit.craftbukkit.inventory.CraftItemStack.unwrap(event.getItem()); // Paper - use event itemstack (unwrap is fine here because the stack won't be modified)
                boolean shrink = true;
                if (!event.getItem().equals(craftItem)) {
                    shrink = false;
                    // Chain to handler for new item
                    if (source.behaviourLookup().changedDispenseBehaviour(dispensed, newStack)) {
                        return DispenseResult.redispense(newStack.copy());
                    }
                }
                // CraftBukkit end
        """);
        source.replace("PlaceArmorStandDispenseBehavior/execute(BlockSource, ItemStack)/call toYRot", """
                    armorStandx -> armorStandx.setYRot(direction.toYRot()), serverLevel, newStack, null // Paper - track changed items in the dispense event
        """);
        source.replace("PlaceArmorStandDispenseBehavior/execute(BlockSource, ItemStack)/call shrink", "            if (shrink) dispensed.shrink(1); // Paper\n");
    }
}
