package io.papermc.paper.transforms.net.minecraft.core.dispenser;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ShearsDispenseItemBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after ShearsDispenseItemBehavior/execute(BlockSource, ItemStack)/call at", "after ShearsDispenseItemBehavior/execute(BlockSource, ItemStack)/craftItem", """
                CraftItemStack craftItem = CraftItemStack.asCraftMirror(stack); // Paper - ignore stack size on damageable items
        """);
        source.replace("before ShearsDispenseItemBehavior/tryShearLivingEntity(ServerLevel, BlockPos, org.bukkit.block.Block, CraftItemStack)/call isCancelled", "before ShearsDispenseItemBehavior/tryShearLivingEntity(ServerLevel, BlockPos, org.bukkit.block.Block, CraftItemStack)/continue", """
                            // Paper start - Add drops to shear events
                            org.bukkit.event.block.BlockShearEntityEvent event = CraftEventFactory.callBlockShearEntityEvent(entityliving, bukkitBlock, craftItem, ishearable.generateDefaultDrops());
                            if (event.isCancelled()) {
                                // Paper end - Add drops to shear events
        """);
        source.replace("ShearsDispenseItemBehavior/tryShearLivingEntity(ServerLevel, BlockPos, org.bukkit.block.Block, CraftItemStack)/call shear", """
                            ishearable.shear(SoundSource.BLOCKS, CraftItemStack.asNMSCopy(event.getDrops())); // Paper - Add drops to shear events
        """);
    }
}
