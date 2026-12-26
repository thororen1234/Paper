package io.papermc.paper.transforms.net.minecraft.world.level.dimension.end;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DragonRespawnStage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("DragonRespawnStage/anonymous/tick(ServerLevel, EnderDragonFight, List<EndCrystal>, int)/call discard", """
                            crystal.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.EXPLODE); // CraftBukkit - add Bukkit remove cause
        """);
    }
}
