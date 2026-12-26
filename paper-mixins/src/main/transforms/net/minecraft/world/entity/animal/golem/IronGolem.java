package io.papermc.paper.transforms.net.minecraft.world.entity.animal.golem;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IronGolem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("IronGolem/doPush(Entity)/call setTarget", """
                    this.setTarget((LivingEntity)entity, org.bukkit.event.entity.EntityTargetLivingEntityEvent.TargetReason.COLLISION); // CraftBukkit - set reason
        """);
        source.replace("IronGolem/checkSpawnObstruction(LevelReader)/call entityCanStandOn", """
                if (!below.entityCanStandOn(level, belowPos, this) && !this.level().paperConfig().entities.spawning.ironGolemsCanSpawnInAir) { // Paper - Add option to allow iron golems to spawn in air
        """);
    }
}
