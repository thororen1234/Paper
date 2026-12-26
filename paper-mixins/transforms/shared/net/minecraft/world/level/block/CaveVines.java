package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CaveVines implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before CaveVines/use(Entity, BlockState, Level, BlockPos)/call dropFromBlockInteractLootTable", """
                        // CraftBukkit start - call entity change block event
                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(sourceEntity, pos, state.setValue(CaveVines.BERRIES, false))) {
                            return InteractionResult.SUCCESS;
                        }
                        // CraftBukkit end - call entity change block event
                        java.util.List<net.minecraft.world.item.ItemStack> drops = new java.util.ArrayList<>(); // Paper - call player harvest block event - store drops from loottable
        """);
        source.replace("CaveVines/use(Entity, BlockState, Level, BlockPos)/call popResource", """
                            (serverlvl, itemStack) -> drops.add(itemStack) // Paper - call player harvest block event - store drops from loottable
        """);
        source.insert("before CaveVines/use(Entity, BlockState, Level, BlockPos)/call getRandom", """
                        // Paper start - call player harvest block event
                        if (sourceEntity instanceof net.minecraft.world.entity.player.Player player) {
                            org.bukkit.event.player.PlayerHarvestBlockEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerHarvestBlockEvent(
                                level, pos, player, net.minecraft.world.InteractionHand.MAIN_HAND, drops
                            );
                            if (event.isCancelled()) {
                                return InteractionResult.SUCCESS; // We need to return a success either way, because making it PASS or FAIL will result in a bug where cancelling while harvesting w/ block in hand places block
                            }
                            for (org.bukkit.inventory.ItemStack itemStack : event.getItemsHarvested()) {
                                Block.popResource(level, pos, org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(itemStack));
                            }
                        } else {
                            for (net.minecraft.world.item.ItemStack itemStack : drops) {
                                Block.popResource(level, pos, itemStack);
                            }
                        }
                        // Paper end - call player harvest block event
        """);
    }
}
