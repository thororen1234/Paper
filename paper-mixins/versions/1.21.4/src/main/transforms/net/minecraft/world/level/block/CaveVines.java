package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CaveVines implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("CaveVines/use(Entity, BlockState, Level, BlockPos)/use Block", """
                    // CraftBukkit start
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(entity, pos, (BlockState) state.setValue(CaveVines.BERRIES, false))) {
                        return InteractionResult.SUCCESS;
                    }

                    if (entity instanceof net.minecraft.world.entity.player.Player) {
                        org.bukkit.event.player.PlayerHarvestBlockEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerHarvestBlockEvent(level, pos, (net.minecraft.world.entity.player.Player) entity, net.minecraft.world.InteractionHand.MAIN_HAND, java.util.Collections.singletonList(new ItemStack(Items.GLOW_BERRIES, 1)));
                        if (event.isCancelled()) {
                            return InteractionResult.SUCCESS; // We need to return a success either way, because making it PASS or FAIL will result in a bug where cancelling while harvesting w/ block in hand places block
                        }
                        for (org.bukkit.inventory.ItemStack itemStack : event.getItemsHarvested()) {
                            Block.popResource(level, pos, org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(itemStack));
                        }
                    } else {
                        Block.popResource(level, pos, new ItemStack(Items.GLOW_BERRIES, 1));
                    }
                    // CraftBukkit end
        """);
    }
}
