package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ShearsDispenseItemBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ShearsDispenseItemBehavior/execute(BlockSource, ItemStack)/craftItem", """
                CraftItemStack craftItem = CraftItemStack.asCraftMirror(stack); // Paper - ignore stack size on damageable items
        """);
        source.replace("ShearsDispenseItemBehavior/execute(BlockSource, ItemStack)/call get", """
                    DispenseItemBehavior idispensebehavior = DispenserBlock.getDispenseBehavior(pointer, eventStack); // Paper - Fix NPE with equippable and items without behavior
        """);
        source.replace("ShearsDispenseItemBehavior/tryShearLivingEntity(ServerLevel, BlockPos, ItemStack, org.bukkit.block.Block, CraftItemStack)/use craftItem", """
                            // Paper start - Add drops to shear events
                            org.bukkit.event.block.BlockShearEntityEvent event = CraftEventFactory.callBlockShearEntityEvent(entityliving, bukkitBlock, craftItem, ishearable.generateDefaultDrops(worldserver, itemstack));
                            if (event.isCancelled()) {
                                // Paper end - Add drops to shear events
        """);
        source.replace("ShearsDispenseItemBehavior/tryShearLivingEntity(ServerLevel, BlockPos, ItemStack, org.bukkit.block.Block, CraftItemStack)/call shear", """
                            ishearable.shear(worldserver, SoundSource.BLOCKS, itemstack, CraftItemStack.asNMSCopy(event.getDrops())); // Paper - Add drops to shear events
        """);
    }
}
