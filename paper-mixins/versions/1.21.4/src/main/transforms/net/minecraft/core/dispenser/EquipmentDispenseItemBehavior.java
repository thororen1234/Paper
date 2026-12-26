package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EquipmentDispenseItemBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head EquipmentDispenseItemBehavior/execute(BlockSource, ItemStack)/block", "tail EquipmentDispenseItemBehavior/execute(BlockSource, ItemStack)", """
                return dispenseEquipment(blockSource, item, this) ? item : super.execute(blockSource, item); // Paper - fix possible StackOverflowError
        """);
        source.insert("before EquipmentDispenseItemBehavior/dispenseEquipment(BlockSource, ItemStack)", """
            @Deprecated @io.papermc.paper.annotation.DoNotUse // Paper
        """);
        source.insert("head EquipmentDispenseItemBehavior/dispenseEquipment(BlockSource, ItemStack)", """
                // Paper start
                return dispenseEquipment(blockSource, item, null);
            }
            public static boolean dispenseEquipment(BlockSource blockSource, ItemStack item, @javax.annotation.Nullable DispenseItemBehavior currentBehavior) {
                // Paper end
        """);
        source.replace("before EquipmentDispenseItemBehavior/dispenseEquipment(BlockSource, ItemStack)/itemStack", "after EquipmentDispenseItemBehavior/dispenseEquipment(BlockSource, ItemStack)/use itemStack", """
                    ItemStack itemStack = item.copyWithCount(1); // Paper - shrink below and single item in event
                    // CraftBukkit start
                    net.minecraft.world.level.Level world = blockSource.level();
                    org.bukkit.block.Block block = org.bukkit.craftbukkit.block.CraftBlock.at(world, blockSource.pos());
                    org.bukkit.craftbukkit.inventory.CraftItemStack craftItem = org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemStack);

                    org.bukkit.event.block.BlockDispenseArmorEvent event = new org.bukkit.event.block.BlockDispenseArmorEvent(block, craftItem.clone(), (org.bukkit.craftbukkit.entity.CraftLivingEntity) livingEntity.getBukkitEntity());
                    if (!DispenserBlock.eventFired) {
                        world.getCraftServer().getPluginManager().callEvent(event);
                    }

                    if (event.isCancelled()) {
                        // stack.grow(1); // Paper - shrink below
                        return false;
                    }

                    boolean shrink = true; // Paper
                    if (!event.getItem().equals(craftItem)) {
                        shrink = false; // Paper - shrink below
                        // Chain to handler for new item
                        ItemStack eventStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem());
                        DispenseItemBehavior dispenseItemBehavior = DispenserBlock.getDispenseBehavior(blockSource, eventStack); // Paper - Fix NPE with equippable and items without behavior
                        if (dispenseItemBehavior != DispenseItemBehavior.NOOP && (currentBehavior == null || dispenseItemBehavior != currentBehavior)) { // Paper - fix possible StackOverflowError
                            dispenseItemBehavior.dispense(blockSource, eventStack);
                            return true;
                        }
                    }

                    livingEntity.setItemSlot(equipmentSlotForItem, org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem()));
                    // CraftBukkit end
        """);
        source.insert("before EquipmentDispenseItemBehavior/dispenseEquipment(BlockSource, ItemStack)/return [2/2]", """
                    if (shrink) item.shrink(1); // Paper - shrink here
        """);
    }
}
