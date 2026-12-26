package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StandingAndWallBlockItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("StandingAndWallBlockItem/getPlacementState(BlockPlaceContext)/call empty", """
                // return stateForPlacement != null && level.isUnobstructed(stateForPlacement, pos, CollisionContext.empty()) ? stateForPlacement : null;
                // CraftBukkit start
                if (stateForPlacement != null) {
                    boolean defaultReturn = level.isUnobstructed(stateForPlacement, pos, CollisionContext.empty());
                    org.bukkit.entity.Player player = (context.getPlayer() instanceof net.minecraft.server.level.ServerPlayer serverPlayer) ? serverPlayer.getBukkitEntity() : null;

                    org.bukkit.event.block.BlockCanBuildEvent event = new org.bukkit.event.block.BlockCanBuildEvent(org.bukkit.craftbukkit.block.CraftBlock.at(context.getLevel(), pos), player, stateForPlacement.asBlockData(), defaultReturn, org.bukkit.craftbukkit.CraftEquipmentSlot.getHand(context.getHand())); // Paper - Expose hand in BlockCanBuildEvent
                    context.getLevel().getCraftServer().getPluginManager().callEvent(event);

                    return (event.isBuildable()) ? stateForPlacement : null;
                } else {
                    return null;
                }
                // CraftBukkit end
        """);
    }
}
