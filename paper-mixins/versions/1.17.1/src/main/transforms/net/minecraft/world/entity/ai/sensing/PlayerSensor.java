package io.papermc.paper.transforms.net.minecraft.world.entity.ai.sensing;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlayerSensor implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after PlayerSensor/doTick(ServerLevel, LivingEntity)/world", "after PlayerSensor/doTick(ServerLevel, LivingEntity)/list", """
                // Paper start - remove streams
                List<Player> players = (List)world.getNearbyPlayers(entity, entity.getX(), entity.getY(), entity.getZ(), 16.0D, EntitySelector.NO_SPECTATORS);
                players.sort((e1, e2) -> Double.compare(entity.distanceToSqr(e1), entity.distanceToSqr(e2)));
        """);
        source.replace("after PlayerSensor/doTick(ServerLevel, LivingEntity)/brain", "tail PlayerSensor/doTick(ServerLevel, LivingEntity)", """

                brain.setMemory(MemoryModuleType.NEAREST_PLAYERS, players);

                Player firstTargetable = null;
                Player firstAttackable = null;
                for (int index = 0, len = players.size(); index < len; ++index) {
                    Player player = players.get(index);
                    if (firstTargetable == null && isEntityTargetable(entity, player)) {
                        firstTargetable = player;
                    }
                    if (firstAttackable == null && isEntityAttackable(entity, player)) {
                        firstAttackable = player;
                    }

                    if (firstAttackable != null && firstTargetable != null) {
                        break;
                    }
                }

                brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_PLAYER, firstTargetable);
                brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER, Optional.ofNullable(firstAttackable));
                // Paper end - remove streams
        """);
    }
}
