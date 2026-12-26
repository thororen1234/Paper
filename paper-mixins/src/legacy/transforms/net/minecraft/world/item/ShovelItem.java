package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ShovelItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ShovelItem/useOn(UseOnContext)/blockState3", """
                    Runnable afterAction = null; // Paper
        """);
        source.replace("after ShovelItem/useOn(UseOnContext)/call isAir", "after ShovelItem/useOn(UseOnContext)/float_literal", """
                        afterAction = () -> level.playSound(player, blockPos, SoundEvents.SHOVEL_FLATTEN, SoundSource.BLOCKS, 1.0F, 1.0F); // Paper
        """);
        source.insert("after ShovelItem/useOn(UseOnContext)/instance_of", """
                        afterAction = () -> { // Paper
        """);
        source.insert("after ShovelItem/useOn(UseOnContext)/call dowse", """
                        }; // Paper
        """);
        source.insert("before ShovelItem/useOn(UseOnContext)/call setBlock",
        //? if >= 1.20.4 {
            """
                            // Paper start
                            if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(context.getPlayer(), blockPos, blockState3)) {
                                return InteractionResult.PASS;
                            }
                            afterAction.run();
                            // Paper end
        """);
        //?} else {
        /*    """
                            // Paper start
                            if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(context.getPlayer(), blockPos, blockState3).isCancelled()) {
                                return InteractionResult.PASS;
                            }
                            afterAction.run();
                            // Paper end
        """);
        *///?}
    }
}
