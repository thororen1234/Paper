package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EnderEyeItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EnderEyeItem/useOn(UseOnContext)/call pushEntitiesUp", """
                // Paper start
                if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(context.getPlayer(), pos, newState)) {
                    return InteractionResult.PASS;
                }
                // Paper end
        """);
        if (source.version().equals("26.3")) {
            source.replace("EnderEyeItem/useOn(UseOnContext)/call globalLevelEvent", """
                        // CraftBukkit start - Use relative location for far away sounds
                        // level.globalLevelEvent(LevelEvent.SOUND_END_PORTAL_SPAWN, blockPos.offset(1, 0, 1), 0);
                        int viewDistance = level.getCraftServer().getViewDistance() * 16;
                        BlockPos soundPos = blockPos.offset(1, 0, 1);
                        final ServerLevel serverLevel = (ServerLevel) level; // Paper - respect global sound events gamerule - ensured by isClientSide check above
                        for (ServerPlayer player : serverLevel.getPlayersForGlobalSoundGamerule()) { // Paper - respect global sound events gamerule
                            double deltaX = soundPos.getX() - player.getX();
                            double deltaZ = soundPos.getZ() - player.getZ();
                            double distanceSquared = deltaX * deltaX + deltaZ * deltaZ;
                            final double soundRadiusSquared = serverLevel.getGlobalSoundRangeSquared(config -> config.endPortalSoundRadius); // Paper - respect global sound events gamerule
                            if (!serverLevel.getGameRules().get(net.minecraft.world.level.gamerules.GameRules.GLOBAL_SOUND_EVENTS) && distanceSquared > soundRadiusSquared) continue; // Spigot // Paper - respect global sound events gamerule
                            if (distanceSquared > viewDistance * viewDistance) {
                                double deltaLength = Math.sqrt(distanceSquared);
                                double relativeX = player.getX() + (deltaX / deltaLength) * viewDistance;
                                double relativeZ = player.getZ() + (deltaZ / deltaLength) * viewDistance;
                                player.connection.send(new net.minecraft.network.protocol.game.ClientboundLevelEventPacket(LevelEvent.SOUND_END_PORTAL_SPAWN, new BlockPos((int) relativeX, (int) soundPos.getY(), (int) relativeZ), 0, true));
                            } else {
                                player.connection.send(new net.minecraft.network.protocol.game.ClientboundLevelEventPacket(LevelEvent.SOUND_END_PORTAL_SPAWN, soundPos, 0, true));
                            }
                        }
                        // CraftBukkit end
            """);
        } else {
            source.replace("EnderEyeItem/useOn(UseOnContext)/call globalLevelEvent", """
                        // CraftBukkit start - Use relative location for far away sounds
                        // level.globalLevelEvent(LevelEvent.SOUND_END_PORTAL_SPAWN, blockPos.offset(1, 0, 1), 0);
                        int viewDistance = level.getCraftServer().getViewDistance() * 16;
                        BlockPos soundPos = blockPos.offset(1, 0, 1);
                        final ServerLevel serverLevel = (ServerLevel) level; // Paper - respect global sound events gamerule - ensured by isClientSide check above
                        for (ServerPlayer player : serverLevel.getPlayersForGlobalSoundGamerule()) { // Paper - respect global sound events gamerule
                            double deltaX = soundPos.getX() - player.getX();
                            double deltaZ = soundPos.getZ() - player.getZ();
                            double distanceSquared = deltaX * deltaX + deltaZ * deltaZ;
                            final double soundRadiusSquared = serverLevel.getGlobalSoundRangeSquared(config -> config.misc.soundRadius.endPortal); // Paper - respect global sound events gamerule
                            if (!serverLevel.getGameRules().get(net.minecraft.world.level.gamerules.GameRules.GLOBAL_SOUND_EVENTS) && distanceSquared > soundRadiusSquared) continue; // Spigot // Paper - respect global sound events gamerule
                            if (distanceSquared > viewDistance * viewDistance) {
                                double deltaLength = Math.sqrt(distanceSquared);
                                double relativeX = player.getX() + (deltaX / deltaLength) * viewDistance;
                                double relativeZ = player.getZ() + (deltaZ / deltaLength) * viewDistance;
                                player.connection.send(new net.minecraft.network.protocol.game.ClientboundLevelEventPacket(LevelEvent.SOUND_END_PORTAL_SPAWN, new BlockPos((int) relativeX, (int) soundPos.getY(), (int) relativeZ), 0, true));
                            } else {
                                player.connection.send(new net.minecraft.network.protocol.game.ClientboundLevelEventPacket(LevelEvent.SOUND_END_PORTAL_SPAWN, soundPos, 0, true));
                            }
                        }
                        // CraftBukkit end
            """);
        }
        source.replace("EnderEyeItem/use(Level, Player, InteractionHand)/call addFreshEntity", """
                    // CraftBukkit start
                    if (!level.addFreshEntity(eyeOfEnder)) {
                        return InteractionResult.FAIL;
                    }
                    // CraftBukkit end
        """);
    }
}
