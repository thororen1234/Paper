package io.papermc.paper.transforms.net.minecraft.world.entity.animal.horse;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SkeletonTrapGoal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after SkeletonTrapGoal/horse", """
            private java.util.List<org.bukkit.entity.HumanEntity> eligiblePlayers; // Paper
        """);
        source.replace("head SkeletonTrapGoal/canUse()/block", "tail SkeletonTrapGoal/canUse()",
        //? if >= 1.20.4 {
            """
                return !(eligiblePlayers = this.horse.level().findNearbyBukkitPlayers(this.horse.getX(), this.horse.getY(), this.horse.getZ(), 10.0D, net.minecraft.world.entity.EntitySelector.PLAYER_AFFECTS_SPAWNING)).isEmpty(); // Paper - Affects Spawning API & SkeletonHorseTrapEvent
        """);
        source.insert("after SkeletonTrapGoal/tick()/call level",
        //?} else if >= 1.19.4 {
        /*    """
                return !(eligiblePlayers = this.horse.level.findNearbyBukkitPlayers(this.horse.getX(), this.horse.getY(), this.horse.getZ(), 10.0D, net.minecraft.world.entity.EntitySelector.PLAYER_AFFECTS_SPAWNING)).isEmpty(); // Paper - Affects Spawning API & SkeletonHorseTrapEvent
        """);
        source.insert("after SkeletonTrapGoal/tick()/worldserver",
        *///?} else {
        /*    """
                return !(eligiblePlayers = this.horse.level.findNearbyBukkitPlayers(this.horse.getX(), this.horse.getY(), this.horse.getZ(), 10.0D, false)).isEmpty(); // Paper
        """);
        source.insert("after SkeletonTrapGoal/tick()/worldserver",
        *///?}
            """
                if (!new com.destroystokyo.paper.event.entity.SkeletonHorseTrapEvent((org.bukkit.entity.SkeletonHorse) this.horse.getBukkitEntity(), eligiblePlayers).callEvent()) return; // Paper
        """);
    }
}
