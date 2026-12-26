package io.papermc.paper.transforms.net.minecraft.world.entity.animal.equine;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SkeletonTrapGoal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after SkeletonTrapGoal/horse", "    private java.util.List<org.bukkit.entity.HumanEntity> eligiblePlayers; // Paper\n");
        source.replace("SkeletonTrapGoal/canUse()/call getX", """
                return !(this.eligiblePlayers = this.horse.level().findNearbyBukkitPlayers(this.horse.getX(), this.horse.getY(), this.horse.getZ(), 10.0, net.minecraft.world.entity.EntitySelector.PLAYER_AFFECTS_SPAWNING)).isEmpty(); // Paper - Affects Spawning API & SkeletonHorseTrapEvent
        """);
        source.insert("before SkeletonTrapGoal/tick()/call blockPosition", """
                if (!new com.destroystokyo.paper.event.entity.SkeletonHorseTrapEvent((org.bukkit.entity.SkeletonHorse) this.horse.getBukkitEntity(), this.eligiblePlayers).callEvent()) return; // Paper
        """);
        source.replace("SkeletonTrapGoal/tick()/call addFreshEntity", """
                    level.strikeLightning(bolt, org.bukkit.event.weather.LightningStrikeEvent.Cause.TRAP); // CraftBukkit
        """);
        source.replace("SkeletonTrapGoal/tick()/call addFreshEntityWithPassengers [1/2]", """
                        level.addFreshEntityWithPassengers(skeleton, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.TRAP); // CraftBukkit
        """);
        source.replace("SkeletonTrapGoal/tick()/call addFreshEntityWithPassengers [2/2]", """
                                    level.addFreshEntityWithPassengers(otherHorse, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.JOCKEY); // CraftBukkit
        """);
    }
}
