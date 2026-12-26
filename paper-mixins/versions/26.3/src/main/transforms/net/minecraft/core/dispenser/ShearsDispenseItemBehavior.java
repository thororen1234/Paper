package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ShearsDispenseItemBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ShearsDispenseItemBehavior/execute(BlockSource, ItemStack)/call isClientSide", """
                // CraftBukkit start
                org.bukkit.block.Block bukkitBlock = org.bukkit.craftbukkit.block.CraftBlock.at(level, source.pos());
                org.bukkit.inventory.ItemStack craftItem = org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(dispensed); // Paper - ignore stack size on damageable items
                org.bukkit.event.block.BlockDispenseEvent event = new org.bukkit.event.block.BlockDispenseEvent(bukkitBlock, craftItem.clone(), new org.bukkit.util.Vector(0, 0, 0));
                level.getCraftServer().getPluginManager().callEvent(event);

                if (event.isCancelled()) {
                    this.setSuccess(false);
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
        source.replace("ShearsDispenseItemBehavior/execute(BlockSource, ItemStack)/call setSuccess", """
                    this.setSuccess(tryShearBeehive(level, dispensed, pos) || tryShearEntity(level, pos, dispensed, bukkitBlock, craftItem)); // CraftBukkit
        """);
        source.replace("ShearsDispenseItemBehavior/tryShearEntity(ServerLevel, BlockPos, ItemStack)/pos", """
            private static boolean tryShearEntity(final ServerLevel level, final BlockPos pos, final ItemStack tool, org.bukkit.block.Block bukkitBlock, org.bukkit.inventory.ItemStack craftItem) { // CraftBukkit - add args
        """);
        source.replace("ShearsDispenseItemBehavior/tryShearEntity(ServerLevel, BlockPos, ItemStack)/call shear", """
                        // CraftBukkit start
                        // Paper start - Add drops to shear events
                        org.bukkit.event.block.BlockShearEntityEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callBlockShearEntityEvent(entity, bukkitBlock, craftItem, shearable.generateDefaultDrops(level, tool));
                        if (event.isCancelled()) {
                            // Paper end - Add drops to shear events
                            continue;
                        }
                        // CraftBukkit end
                        shearable.shear(level, SoundSource.BLOCKS, tool, org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getDrops())); // Paper - Add drops to shear events
        """);
    }
}
