package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ShulkerBoxDispenseBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ShulkerBoxDispenseBehavior/execute(BlockSource, ItemStack)/try", """
                    // CraftBukkit start
                    org.bukkit.block.Block bukkitBlock = org.bukkit.craftbukkit.block.CraftBlock.at(source.level(), source.pos());
                    org.bukkit.inventory.ItemStack craftItem = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(dispensed.copyWithCount(1));

                    org.bukkit.event.block.BlockDispenseEvent event = new org.bukkit.event.block.BlockDispenseEvent(bukkitBlock, craftItem.clone(), org.bukkit.craftbukkit.util.CraftVector.toBukkit(relativePos));
                    source.level().getCraftServer().getPluginManager().callEvent(event);

                    if (event.isCancelled()) {
                        return dispensed;
                    }

                    if (!event.getItem().equals(craftItem)) {
                        // Chain to handler for new item
                        ItemStack eventStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem());
                        DispenseItemBehavior dispenseBehavior = DispenserBlock.getDispenseBehavior(source, eventStack);
                        if (dispenseBehavior != DispenseItemBehavior.NOOP && dispenseBehavior != this) {
                            dispenseBehavior.dispense(source, eventStack);
                            return dispensed;
                        }
                    }
                    // CraftBukkit end
        """);
        source.replace("ShulkerBoxDispenseBehavior/execute(BlockSource, ItemStack)/call place", """
                        // Paper start - track changed items in the dispense event
                        this.setSuccess(blockItem.place(new DirectionalPlaceContext(source.level(), relativePos, facing, org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem()), clickedFace)).consumesAction());
                        if (this.isSuccess()) {
                            dispensed.shrink(1); // vanilla shrink is in the place function above, manually handle it here
                        }
                        // Paper end - track changed items in the dispense event
        """);
    }
}
