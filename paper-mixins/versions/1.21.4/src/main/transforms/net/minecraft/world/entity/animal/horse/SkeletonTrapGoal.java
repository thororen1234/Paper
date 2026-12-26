package io.papermc.paper.transforms.net.minecraft.world.entity.animal.horse;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SkeletonTrapGoal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after SkeletonTrapGoal/horse", """
            private java.util.List<org.bukkit.entity.HumanEntity> eligiblePlayers; // Paper
        """);
        source.replace("head SkeletonTrapGoal/canUse()/block", "tail SkeletonTrapGoal/canUse()", """
                return !(this.eligiblePlayers = this.horse.level().findNearbyBukkitPlayers(this.horse.getX(), this.horse.getY(), this.horse.getZ(), 10.0, net.minecraft.world.entity.EntitySelector.PLAYER_AFFECTS_SPAWNING)).isEmpty(); // Paper - Affects Spawning API & SkeletonHorseTrapEvent
        """);
        source.insert("before SkeletonTrapGoal/tick()/call blockPosition", """
                if (!new com.destroystokyo.paper.event.entity.SkeletonHorseTrapEvent((org.bukkit.entity.SkeletonHorse) this.horse.getBukkitEntity(), this.eligiblePlayers).callEvent()) return; // Paper
        """);
        source.replace("SkeletonTrapGoal/tick()/call addFreshEntity", """
                    serverLevel.strikeLightning(lightningBolt, org.bukkit.event.weather.LightningStrikeEvent.Cause.TRAP); // CraftBukkit
        """);
        source.replace("SkeletonTrapGoal/tick()/use skeleton [3/3]", """
                        serverLevel.addFreshEntityWithPassengers(skeleton, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.TRAP); // CraftBukkit
        """);
        source.replace("after SkeletonTrapGoal/tick()/call push", "tail SkeletonTrapGoal/tick()/block [6/6]", """
                                    serverLevel.addFreshEntityWithPassengers(abstractHorse, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.JOCKEY); // CraftBukkit
        """);
    }
}
