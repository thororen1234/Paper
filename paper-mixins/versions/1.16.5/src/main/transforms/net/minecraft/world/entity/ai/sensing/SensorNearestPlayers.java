package io.papermc.paper.transforms.net.minecraft.world.entity.ai.sensing;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SensorNearestPlayers implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("SensorNearestPlayers/a(WorldServer, EntityLiving)/stream", """
                // Paper start - remove streams in favour of lists
                List<EntityHuman> players = new java.util.ArrayList<>(worldserver.getPlayers());
                players.removeIf(player -> !IEntitySelector.notSpectator().test(player) || !entityliving.a(player, 16.0D)); // Paper - removeIf only re-allocates once compared to iterator
                players.sort(Comparator.comparingDouble(entityliving::h));
        """);
        source.replace("before SensorNearestPlayers/a(WorldServer, EntityLiving)/call getClass", "after SensorNearestPlayers/a(WorldServer, EntityLiving)/list", "");
        source.insert("after SensorNearestPlayers/a(WorldServer, EntityLiving)/behaviorcontroller", """
                behaviorcontroller.setMemory(MemoryModuleType.NEAREST_PLAYERS, players);
        """);
        source.replace("before SensorNearestPlayers/a(WorldServer, EntityLiving)/access NEAREST_PLAYERS", "tail SensorNearestPlayers/a(WorldServer, EntityLiving)", """
                EntityHuman nearest = null, nearestTargetable = null;
                for (EntityHuman player : players) {
                    if (Sensor.a(entityliving, player)) {
                        if (nearest == null) nearest = player;
                        if (IEntitySelector.canAITarget().test(player)) {
                            nearestTargetable = player;
                            break; // Both variables are assigned, no reason to loop further
                        }
                    }
                }
                behaviorcontroller.setMemory(MemoryModuleType.NEAREST_VISIBLE_PLAYER, nearest);
                behaviorcontroller.setMemory(MemoryModuleType.NEAREST_VISIBLE_TARGETABLE_PLAYER, nearestTargetable);
                // Paper end
        """);
    }
}
