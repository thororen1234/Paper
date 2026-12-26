package io.papermc.paper.transforms.net.minecraft.world.level.dimension.end;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DragonRespawnAnimation implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("DragonRespawnAnimation/anonymous/tick(ServerLevel, EndDragonFight, List<EndCrystal>, int, BlockPos)/call discard", """
                            endCrystal.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.EXPLODE); // CraftBukkit - add Bukkit remove cause
        """);
    }
}
