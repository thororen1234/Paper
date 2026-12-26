package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BedBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BedBlock/destroyOnUse(BlockState, Level, BlockPos, Player)/pos", """
                org.bukkit.block.BlockState blockState = org.bukkit.craftbukkit.block.CraftBlock.at(level, pos).getState(); // CraftBukkit - capture BlockState before remove block
        """);
        source.replace("BedBlock/destroyOnUse(BlockState, Level, BlockPos, Player)/call explode", """
                level.explode(null, level.damageSources().badRespawnPointExplosion(boomPos).causingBlockSnapshot(blockState), null, boomPos, 5.0F, true, Level.ExplosionInteraction.BLOCK); // CraftBukkit - add state
        """);
    }
}
