package io.papermc.paper.transforms.net.minecraft.server.players;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SleepStatus implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before SleepStatus/areEnoughDeepSleeping(int, List<ServerPlayer>)/call count", "after SleepStatus/areEnoughDeepSleeping(int, List<ServerPlayer>)/call sleepersNeeded", """
                // CraftBukkit start
                int deepSleepers = (int)players.stream().filter(player -> player.isSleepingLongEnough() || player.fauxSleeping).count();
                boolean anyDeepSleep = players.stream().anyMatch(Player::isSleepingLongEnough);
                return anyDeepSleep && deepSleepers >= this.sleepersNeeded(sleepPercentageNeeded);
                // CraftBukkit end
        """);
        if (source.version().equals("26.3")) {
            source.insert("after SleepStatus/update(List<ServerPlayer>)/use this [4/7]", "        boolean anySleep = false; // CraftBukkit\n");
            source.replace("SleepStatus/update(List<ServerPlayer>)/call isSleeping", """
                            if (player.isSleeping() || player.fauxSleeping) { // CraftBukkit
            """);
            source.insert("after SleepStatus/update(List<ServerPlayer>)/if [2/2]", """
                            // CraftBukkit start
                            if (player.isSleeping()) {
                                anySleep = true;
                            }
                            // CraftBukkit end
            """);
            source.replace("SleepStatus/update(List<ServerPlayer>)/greater_than", """
                    return anySleep && (oldSleepingPlayers > 0 || this.sleepingPlayers > 0) && (oldActivePlayers != this.activePlayers || oldSleepingPlayers != this.sleepingPlayers); // CraftBukkit
            """);
        } else {
            source.insert("after SleepStatus/update(List<ServerPlayer>)/use this [4/7]", "        int ignoredSleepers = 0; // CraftBukkit\n");
            source.insert("after SleepStatus/update(List<ServerPlayer>)/postfix_increment [2/2]", """
                            } else if (player.fauxSleeping) { // CraftBukkit
                                ignoredSleepers++;
            """);
            source.insert("before SleepStatus/update(List<ServerPlayer>)/greater_than", """
                    if (this.sleepingPlayers > 0) this.sleepingPlayers += ignoredSleepers; // CraftBukkit - only count ignored players while someone is in bed
            """);
        }
    }
}
