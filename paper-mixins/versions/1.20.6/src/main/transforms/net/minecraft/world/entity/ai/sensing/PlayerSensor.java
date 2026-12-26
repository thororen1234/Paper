package io.papermc.paper.transforms.net.minecraft.world.entity.ai.sensing;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlayerSensor implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head PlayerSensor/doTick(ServerLevel, LivingEntity)/block", "after PlayerSensor/doTick(ServerLevel, LivingEntity)/list", """
                // Paper start - Perf: optimise nearby player retrieval & remove streams from hot code
                io.papermc.paper.util.player.NearbyPlayers nearbyPlayers = world.chunkSource.chunkMap.getNearbyPlayers();
                net.minecraft.world.phys.Vec3 entityPos = entity.position();
                com.destroystokyo.paper.util.maplist.ReferenceList<net.minecraft.server.level.ServerPlayer> nearby = nearbyPlayers.getPlayersByChunk(
                    entity.chunkPosition().x,
                    entity.chunkPosition().z,
                    io.papermc.paper.util.player.NearbyPlayers.NearbyMapType.GENERAL_REALLY_SMALL
                );

                List<Player> players = new java.util.ArrayList<>(nearby == null ? 0 : nearby.size());
                if (nearby != null) {
                    Object[] rawData = nearby.getRawData();
                    for (int index = 0, len = nearby.size(); index < len; ++index) {
                        net.minecraft.server.level.ServerPlayer player = (net.minecraft.server.level.ServerPlayer) rawData[index];
                        if (player.isSpectator()) {
                            continue;
                        }
                        if (player.distanceToSqr(entityPos.x, entityPos.y, entityPos.z) >= (16.0 * 16.0)) {
                            continue;
                        }
                        players.add(player);
                    }
                }
                players.sort(Comparator.comparingDouble(entity::distanceToSqr));
        """);
        source.replace("after PlayerSensor/doTick(ServerLevel, LivingEntity)/brain", "tail PlayerSensor/doTick(ServerLevel, LivingEntity)", """

                brain.setMemory(MemoryModuleType.NEAREST_PLAYERS, players);

                Player firstTargetable = null;
                Player firstAttackable = null;
                for (Player player : players) {
                    if (firstTargetable == null && Sensor.isEntityTargetable(entity, player)) {
                        firstTargetable = player;
                    }
                    if (firstAttackable == null && Sensor.isEntityAttackable(entity, player)) {
                        firstAttackable = player;
                    }

                    if (firstAttackable != null && firstTargetable != null) {
                        break;
                    }
                }
                brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_PLAYER, firstTargetable);
                brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER, Optional.ofNullable(firstAttackable));
                // Paper end - Perf: optimise nearby player retrieval & remove streams from hot code
        """);
    }
}
