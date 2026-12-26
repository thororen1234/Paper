package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ShovelItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ShovelItem/useOn(UseOnContext)/call above", """
                    Runnable afterAction = null; // Paper
        """);
        source.replace("ShovelItem/useOn(UseOnContext)/access BLOCKS", """
                        afterAction = () -> level.playSound(player, clickedPos, SoundEvents.SHOVEL_FLATTEN, SoundSource.BLOCKS, 1.0F, 1.0F); // Paper
        """);
        source.insert("before ShovelItem/useOn(UseOnContext)/call isClientSide", """
                        afterAction = () -> { // Paper
        """);
        source.insert("before ShovelItem/useOn(UseOnContext)/use Boolean", """
                        }; // Paper
        """);
        source.insert("before ShovelItem/useOn(UseOnContext)/call setBlock", """
                            // Paper start
                            if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(context.getPlayer(), clickedPos, blockState2)) {
                                return InteractionResult.PASS;
                            }
                            afterAction.run();
                            // Paper end
        """);
    }
}
