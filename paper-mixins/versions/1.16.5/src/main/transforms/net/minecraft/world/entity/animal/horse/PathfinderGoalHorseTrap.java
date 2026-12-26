package io.papermc.paper.transforms.net.minecraft.world.entity.animal.horse;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalHorseTrap implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PathfinderGoalHorseTrap", """
        import org.bukkit.entity.HumanEntity;

        import java.util.List;

        """);
        source.insert("after PathfinderGoalHorseTrap/a", """
            private List<HumanEntity> eligiblePlayers; // Paper
        """);
        source.replace("head PathfinderGoalHorseTrap/a()/block", "tail PathfinderGoalHorseTrap/a()", """
                return !(eligiblePlayers = this.a.world.findNearbyBukkitPlayers(this.a.locX(), this.a.locY(), this.a.locZ(), 10.0D, false)).isEmpty(); // Paper
        """);
        source.insert("after PathfinderGoalHorseTrap/e()/worldserver", """
                if (!new com.destroystokyo.paper.event.entity.SkeletonHorseTrapEvent((org.bukkit.entity.SkeletonHorse) this.a.getBukkitEntity(), eligiblePlayers).callEvent()) return; // Paper
        """);
        source.replace("after PathfinderGoalHorseTrap/e()/call setEffect", "after PathfinderGoalHorseTrap/e()/call addEntity", """
                worldserver.strikeLightning(entitylightning, org.bukkit.event.weather.LightningStrikeEvent.Cause.TRAP); // CraftBukkit
        """);
        source.replace("before PathfinderGoalHorseTrap/e()/call startRiding [1/2]", "after PathfinderGoalHorseTrap/e()/call addAllEntities [1/2]", """
                if (entityskeleton != null) entityskeleton.startRiding(this.a); // CraftBukkit
                worldserver.addAllEntities(entityskeleton, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.TRAP); // CraftBukkit
        """);
        source.insert("before PathfinderGoalHorseTrap/e()/entityskeleton1", """
                    if (entityhorseabstract == null) continue; // CraftBukkit
        """);
        source.replace("before PathfinderGoalHorseTrap/e()/use entityskeleton1", "before PathfinderGoalHorseTrap/e()/call i", """
                    if (entityskeleton1 != null) entityskeleton1.startRiding(entityhorseabstract); // CraftBukkit
        """);
        source.replace("after PathfinderGoalHorseTrap/e()/call i", "tail PathfinderGoalHorseTrap/e()/block [2/2]", """
                    worldserver.addAllEntities(entityhorseabstract, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.JOCKEY); // CraftBukkit
        """);
    }
}
