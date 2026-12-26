package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MultifaceSpreader implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("MultifaceSpreader/SpreadConfig/placeBlock(LevelAccessor, MultifaceSpreader.SpreadPos, BlockState, boolean)/call setBlock", """
                        return org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(level, spreadPos.source(), spreadPos.pos(), spreadState, Block.UPDATE_CLIENTS, true); // CraftBukkit
        """);
        source.replace("MultifaceSpreader/SpreadPos/pos", "    public record SpreadPos(BlockPos pos, Direction face, BlockPos source) { // CraftBukkit\n");
        source.replace("MultifaceSpreader/SpreadType/anonymous/getSpreadPos(BlockPos, Direction, Direction)/new MultifaceSpreader.SpreadPos [1/3]", """
                        return new MultifaceSpreader.SpreadPos(pos, spreadDirection, pos); // CraftBukkit
        """);
        source.replace("MultifaceSpreader/SpreadType/anonymous/getSpreadPos(BlockPos, Direction, Direction)/call relative [1/2]", """
                        return new MultifaceSpreader.SpreadPos(pos.relative(spreadDirection), fromFace, pos); // CraftBukkit
        """);
        source.replace("MultifaceSpreader/SpreadType/anonymous/getSpreadPos(BlockPos, Direction, Direction)/call getOpposite", """
                        return new MultifaceSpreader.SpreadPos(pos.relative(spreadDirection).relative(fromFace), spreadDirection.getOpposite(), pos); // CraftBukkit
        """);
    }
}
