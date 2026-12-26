package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MultifaceSpreader implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("MultifaceSpreader/SpreadConfig/placeBlock(LevelAccessor, MultifaceSpreader.SpreadPos, BlockState, boolean)/int_literal", """
                        return org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(level, pos.source(), pos.pos(), stateForPlacement, 2); // CraftBukkit
        """);
        source.replace("before MultifaceSpreader/SpreadPos", "tail MultifaceSpreader/SpreadPos", """
            public record SpreadPos(BlockPos pos, Direction face, BlockPos source) { // CraftBukkit
        """);
        source.replace("head MultifaceSpreader/SpreadType/anonymous/getSpreadPos(BlockPos, Direction, Direction)/block [1/3]", "tail MultifaceSpreader/SpreadType/anonymous/getSpreadPos(BlockPos, Direction, Direction) [1/3]", """
                        return new MultifaceSpreader.SpreadPos(pos, face, pos); // CraftBukkit
        """);
        source.replace("head MultifaceSpreader/SpreadType/anonymous/getSpreadPos(BlockPos, Direction, Direction)/block [2/3]", "tail MultifaceSpreader/SpreadType/anonymous/getSpreadPos(BlockPos, Direction, Direction) [2/3]", """
                        return new MultifaceSpreader.SpreadPos(pos.relative(face), spreadDirection, pos); // CraftBukkit
        """);
        source.replace("MultifaceSpreader/SpreadType/anonymous/getSpreadPos(BlockPos, Direction, Direction)/call getOpposite", """
                        return new MultifaceSpreader.SpreadPos(pos.relative(face).relative(spreadDirection), face.getOpposite(), pos); // CraftBukkit
        """);
    }
}
