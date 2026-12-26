package io.papermc.paper.transforms.net.minecraft.core.component;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockTransformer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.insert("before BlockTransformer/transformBlock(UseOnContext)/serverPlayer", """
                                // Paper start - call EntityChangeBlockEvent
                                if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(player, pos, updatedShape)) {
                                    if (itemInHand.isStackable() && !player.hasInfiniteMaterials() && player instanceof ServerPlayer serverPlayer) {
                                        serverPlayer.containerMenu.forceHeldSlot(context.getHand());
                                    }
                                    return InteractionResult.PASS;
                                }
                                // Paper end - call EntityChangeBlockEvent
            """);
        } else {
            source.insert("before BlockTransformer/transformBlock(UseOnContext)/call playerHasBlockingItemUseIntent", """
                    // Paper start - EntityChangeBlockEvent/BlockDispenseEvent
                    return transformBlock(context, (player, pos, updatedShape, itemInHand) -> {
                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(player, pos, updatedShape)) {
                            if (itemInHand.isStackable() && !player.hasInfiniteMaterials() && player instanceof ServerPlayer serverPlayer) {
                                serverPlayer.containerMenu.forceHeldSlot(context.getHand());
                            }
                            return InteractionResult.PASS;
                        }
                        return null;
                    });
                }

                public interface BlockTransformEventCaller {
                    @Nullable InteractionResult callEvent(Player player, BlockPos pos, BlockState updatedShape, ItemStack itemInHand);
                }

                public InteractionResult transformBlock(final UseOnContext context, final @Nullable BlockTransformEventCaller eventCaller) {
                    // Paper end - EntityChangeBlockEvent/BlockDispenseEvent
            """);
            source.insert("before BlockTransformer/transformBlock(UseOnContext)/serverPlayer", """
                                // Paper start - EntityChangeBlockEvent
                                final net.minecraft.world.InteractionResult eventResult = eventCaller == null ? null : eventCaller.callEvent(player, pos, updatedShape, itemInHand);
                                if (eventResult != null) return eventResult;
                                // Paper end - EntityChangeBlockEvent
            """);
        }
    }
}
