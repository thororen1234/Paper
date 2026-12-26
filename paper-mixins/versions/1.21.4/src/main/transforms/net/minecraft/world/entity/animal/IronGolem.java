package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IronGolem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("IronGolem/doPush(Entity)/type_cast", """
                    this.setTarget((LivingEntity)entity, org.bukkit.event.entity.EntityTargetLivingEntityEvent.TargetReason.COLLISION, true); // CraftBukkit - set reason
        """);
        source.replace("IronGolem/checkSpawnObstruction(LevelReader)/use blockState", """
                if (!blockState.entityCanStandOn(level, blockPos1, this) && !this.level().paperConfig().entities.spawning.ironGolemsCanSpawnInAir) { // Paper - Add option to allow iron golems to spawn in air
        """);
    }
}
