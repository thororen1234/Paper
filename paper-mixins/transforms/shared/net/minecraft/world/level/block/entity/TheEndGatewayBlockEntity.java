package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TheEndGatewayBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("TheEndGatewayBlockEntity/getPortalPosition(ServerLevel, BlockPos)/call dimension", """
                if (this.exitPortal == null && currentLevel.getTypeKey() == net.minecraft.world.level.dimension.LevelStem.END) { // CraftBukkit - work in alternate worlds
        """);
    }
}
