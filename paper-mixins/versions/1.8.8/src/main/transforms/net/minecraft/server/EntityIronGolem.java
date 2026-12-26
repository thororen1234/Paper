package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityIronGolem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after EntityIronGolem/s(Entity)/call bc", "after EntityIronGolem/s(Entity)/type_cast", """
                    this.setGoalTarget((EntityLiving) entity, org.bukkit.event.entity.EntityTargetLivingEntityEvent.TargetReason.COLLISION, true); // CraftBukkit - set reason
        """);
        source.replace("head EntityIronGolem/PathfinderGoalNearestGolemTarget/<init>(EntityCreature, Class<T>, int, boolean, boolean, Predicate<? super T>)/anonymous/apply(Object)", "tail EntityIronGolem/PathfinderGoalNearestGolemTarget/<init>(EntityCreature, Class<T>, int, boolean, boolean, Predicate<? super T>)/anonymous/apply(Object)", """
                            return this.a((T) object); // CraftBukkit - fix decompiler error
        """);
    }
}
