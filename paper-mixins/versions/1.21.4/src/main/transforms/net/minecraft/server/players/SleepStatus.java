package io.papermc.paper.transforms.net.minecraft.server.players;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SleepStatus implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head SleepStatus/areEnoughDeepSleeping(int, List<ServerPlayer>)", "tail SleepStatus/areEnoughDeepSleeping(int, List<ServerPlayer>)", """
                // CraftBukkit start
                int i = (int) sleepingPlayers.stream().filter(player -> player.isSleepingLongEnough() || player.fauxSleeping).count();
                boolean anyDeepSleep = sleepingPlayers.stream().anyMatch(Player::isSleepingLongEnough);
                return anyDeepSleep && i >= this.sleepersNeeded(requiredSleepPercentage);
                // CraftBukkit end
        """);
        source.insert("after SleepStatus/update(List<ServerPlayer>)/use this [4/7]", """
                boolean anySleep = false; // CraftBukkit
        """);
        source.replace("SleepStatus/update(List<ServerPlayer>)/call isSleeping", """
                        if (serverPlayer.isSleeping() || serverPlayer.fauxSleeping) { // CraftBukkit
        """);
        source.insert("tail SleepStatus/update(List<ServerPlayer>)/block [3/4]", """
                        // CraftBukkit start
                        if (serverPlayer.isSleeping()) {
                            anySleep = true;
                        }
                        // CraftBukkit end
        """);
        source.replace("before SleepStatus/update(List<ServerPlayer>)/use i", "tail SleepStatus/update(List<ServerPlayer>)", """
                return anySleep && (i1 > 0 || this.sleepingPlayers > 0) && (i != this.activePlayers || i1 != this.sleepingPlayers); // CraftBukkit
        """);
    }
}
