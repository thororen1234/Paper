package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EquipmentDispenseItemBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("EquipmentDispenseItemBehavior/execute(BlockSource, ItemStack)/call execute", """
                return dispenseEquipment(source, dispensed, this) ? dispensed : super.execute(source, dispensed); // Paper - fix possible StackOverflowError
        """);
        source.insert("before EquipmentDispenseItemBehavior/dispenseEquipment(BlockSource, ItemStack)", """
            @Deprecated @io.papermc.paper.annotation.DoNotUse // Paper
        """);
        source.insert("before EquipmentDispenseItemBehavior/dispenseEquipment(BlockSource, ItemStack)/call pos", """
                // Paper start
                return dispenseEquipment(source, dispensed, null);
            }

            public static boolean dispenseEquipment(final BlockSource source, final ItemStack dispensed, final @org.jspecify.annotations.Nullable DispenseItemBehavior currentBehavior) {
                // Paper end
        """);
        source.replace("before EquipmentDispenseItemBehavior/dispenseEquipment(BlockSource, ItemStack)/call split", "after EquipmentDispenseItemBehavior/dispenseEquipment(BlockSource, ItemStack)/call setItemSlot", """
                ItemStack equip = dispensed.copyWithCount(1); // Paper - shrink below and single item in event
                // CraftBukkit start
                net.minecraft.world.level.Level world = source.level();
                org.bukkit.block.Block block = org.bukkit.craftbukkit.block.CraftBlock.at(world, source.pos());
                org.bukkit.inventory.ItemStack craftItem = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(equip);

                org.bukkit.event.block.BlockDispenseArmorEvent event = new org.bukkit.event.block.BlockDispenseArmorEvent(block, craftItem.clone(), target.getBukkitEntity());
                world.getCraftServer().getPluginManager().callEvent(event);

                if (event.isCancelled()) {
                    return false;
                }

                boolean shrink = true;
                if (!event.getItem().equals(craftItem)) {
                    shrink = false;
                    // Chain to handler for new item
                    ItemStack eventStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem());
                    DispenseItemBehavior dispenseItemBehavior = DispenserBlock.getDispenseBehavior(source, eventStack);
                    if (dispenseItemBehavior != DispenseItemBehavior.NOOP && (currentBehavior == null || dispenseItemBehavior != currentBehavior)) {
                        dispenseItemBehavior.dispense(source, eventStack);
                        return true;
                    }
                }

                target.setItemSlot(slot, org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem()));
                // CraftBukkit end
        """);
        source.insert("before EquipmentDispenseItemBehavior/dispenseEquipment(BlockSource, ItemStack)/return [2/2]", """
                if (shrink) dispensed.shrink(1); // Paper - shrink here
        """);
    }
}
