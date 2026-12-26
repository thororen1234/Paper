package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StandingAndWallBlockItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("StandingAndWallBlockItem/getPlacementState(BlockPlaceContext)/event", """
                    BlockCanBuildEvent event = new BlockCanBuildEvent(CraftBlock.at(world, blockposition), player, CraftBlockData.fromData(iblockdata1), defaultReturn, org.bukkit.craftbukkit.CraftEquipmentSlot.getHand(context.getHand())); // Paper - Expose hand in BlockCanBuildEvent
        """);
    }
}
