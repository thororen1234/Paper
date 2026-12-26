package io.papermc.paper.transforms.net.minecraft.world.entity.monster.piglin;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityPiglinAbstract implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head EntityPiglinAbstract/c(WorldServer)", "after EntityPiglinAbstract/c(WorldServer)/call a", """
                EntityPigZombie entitypigzombie = (EntityPigZombie) this.a(EntityTypes.ZOMBIFIED_PIGLIN, true, org.bukkit.event.entity.EntityTransformEvent.TransformReason.PIGLIN_ZOMBIFIED, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.PIGLIN_ZOMBIFIED); // CraftBukkit - add spawn and transform reasons
        """);
        source.replace("head EntityPiglinAbstract/getGoalTarget()/block", "tail EntityPiglinAbstract/getGoalTarget()", """
                return (EntityLiving) this.bg.getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null); // CraftBukkit - decompile error
        """);
    }
}
