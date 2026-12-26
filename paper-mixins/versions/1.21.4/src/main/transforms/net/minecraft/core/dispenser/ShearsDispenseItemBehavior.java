package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ShearsDispenseItemBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ShearsDispenseItemBehavior/execute(BlockSource, ItemStack)/call isClientSide", """

                // CraftBukkit start
                org.bukkit.block.Block bukkitBlock = org.bukkit.craftbukkit.block.CraftBlock.at(serverLevel, blockSource.pos());
                org.bukkit.craftbukkit.inventory.CraftItemStack craftItem = org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(item); // Paper - ignore stack size on damageable items
                org.bukkit.event.block.BlockDispenseEvent event = new org.bukkit.event.block.BlockDispenseEvent(bukkitBlock, craftItem.clone(), new org.bukkit.util.Vector(0, 0, 0));
                if (!DispenserBlock.eventFired) {
                    serverLevel.getCraftServer().getPluginManager().callEvent(event);
                }

                if (event.isCancelled()) {
                    return item;
                }

                if (!event.getItem().equals(craftItem)) {
                    // Chain to handler for new item
                    ItemStack eventStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItem());
                    DispenseItemBehavior dispenseBehavior = DispenserBlock.getDispenseBehavior(blockSource, eventStack); // Paper - Fix NPE with equippable and items without behavior
                    if (dispenseBehavior != DispenseItemBehavior.NOOP && dispenseBehavior != this) {
                        dispenseBehavior.dispense(blockSource, eventStack);
                        return item;
                    }
                }
                // CraftBukkit end
        """);
        source.replace("ShearsDispenseItemBehavior/execute(BlockSource, ItemStack)/use blockPos", """
                    this.setSuccess(tryShearBeehive(serverLevel, blockPos) || tryShearLivingEntity(serverLevel, blockPos, item, bukkitBlock, craftItem)); // CraftBukkit
        """);
        source.replace("before ShearsDispenseItemBehavior/tryShearLivingEntity(ServerLevel, BlockPos, ItemStack)", "after ShearsDispenseItemBehavior/tryShearLivingEntity(ServerLevel, BlockPos, ItemStack)/pos", """
            private static boolean tryShearLivingEntity(ServerLevel level, BlockPos pos, ItemStack stack, org.bukkit.block.Block bukkitBlock, org.bukkit.craftbukkit.inventory.CraftItemStack craftItem) { // CraftBukkit - add args
        """);
        source.replace("ShearsDispenseItemBehavior/tryShearLivingEntity(ServerLevel, BlockPos, ItemStack)/use stack", """
                        // CraftBukkit start
                        // Paper start - Add drops to shear events
                        org.bukkit.event.block.BlockShearEntityEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callBlockShearEntityEvent(livingEntity, bukkitBlock, craftItem, shearable.generateDefaultDrops(level, stack));
                        if (event.isCancelled()) {
                            // Paper end - Add drops to shear events
                            continue;
                        }
                        // CraftBukkit end
                        shearable.shear(level, SoundSource.BLOCKS, stack, org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getDrops())); // Paper - Add drops to shear events
        """);
    }
}
