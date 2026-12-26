package io.papermc.paper.transforms.net.minecraft.world.clock;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerClockManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ServerClockManager/clocks", "    private @org.jspecify.annotations.Nullable ServerLevel level; // Paper - per-world time\n");
        source.insert("before ServerClockManager/init(MinecraftServer)/access server", """
                // Paper start - per-world time
                this.init(server, null);
            }
            public void init(final MinecraftServer server, @org.jspecify.annotations.Nullable final ServerLevel level) {
                this.level = level;
                // Paper end - per-world time
        """);
        source.replace("ServerClockManager/tick()/call get", "        boolean advanceTime = this.advanceTime(); // Paper - per-world time\n");
        source.replace("ServerClockManager/addTicks(Holder<WorldClock>, int)/clock", """
            // Paper start - time skip event
            public record TimerMove(long currentTime, long targetTime) {

            }

            public @org.jspecify.annotations.Nullable TimerMove resolveTimerMove(final Holder<WorldClock> clock, final ResourceKey<ClockTimeMarker> timeMarkerId) {
                final ServerClockManager.ServerClockInstance instance = this.getInstance(clock);
                final ClockTimeMarker timeMarker = instance.timeMarkers.get(timeMarkerId);
                if (timeMarker == null) return null;

                return new TimerMove(
                    instance.totalTicks,
                    timeMarker.resolveTimeToMoveTo(instance.totalTicks)
                );
            }
            // Paper end - time skip event

            public void addTicks(final Holder<WorldClock> clock, final long ticks) { // Paper
        """);
        source.replace("before ServerClockManager/modifyClock(Holder<WorldClock>, Consumer<? super ServerClockManager.ServerClockInstance>)/call of", "after ServerClockManager/modifyClock(Holder<WorldClock>, Consumer<? super ServerClockManager.ServerClockInstance>)/call getGameTime", """
                // Paper start - per-world time
                this.broadcastUpdates(clock, instance);
        """);
        source.insert("before ServerClockManager/modifyClock(Holder<WorldClock>, Consumer<? super ServerClockManager.ServerClockInstance>)/call getAllLevels", """
                if (this.level != null) {
                    this.level.environmentAttributes().invalidateTickCache();
                } else {
        """);
        source.insert("after ServerClockManager/modifyClock(Holder<WorldClock>, Consumer<? super ServerClockManager.ServerClockInstance>)/enhanced_for_loop", """
                }
                // Paper end - per-world time
        """);
        source.replace("ServerClockManager/createFullSyncPacket()/call mapValues", """
                // Paper start - per-player time
                return this.createFullSyncPacket(null);
            }

            public ClientboundSetTimePacket createFullSyncPacket(final net.minecraft.server.level.ServerPlayer player) {
                final Map<Holder<WorldClock>, ClockNetworkState> updates = new HashMap<>(this.clocks.size());
                this.clocks.forEach((clock, instance) -> updates.put(clock, this.packNetworkState(clock, instance, player)));
                return new ClientboundSetTimePacket(this.getGameTime(), updates);
                // Paper end - per-player time
        """);
        source.replace("ServerClockManager/getGameTime()/call overworld", """
                return this.level != null ? this.level.getGameTime() : this.server.overworld().getGameTime(); // Paper - per-world time
            }

            // Paper start - per-world time; per-player time
            private void broadcastUpdates(final Holder<WorldClock> clock, final ServerClockManager.ServerClockInstance instance) {
                for (final net.minecraft.server.level.ServerPlayer player : this.level != null ? this.level.players() : this.server.getPlayerList().getPlayers()) {
                    final var packet = new net.minecraft.network.protocol.game.ClientboundSetTimePacket(
                        this.getGameTime(),
                        java.util.Map.of(clock, this.packNetworkState(clock, instance, player))
                    );
                    player.connection.send(packet);
                }
            }

            private ClockNetworkState packNetworkState(
                final Holder<WorldClock> clock,
                final ServerClockManager.ServerClockInstance instance,
                final net.minecraft.server.level.ServerPlayer player
            ) {
                if (player != null && player.level().dimensionType().defaultClock().filter(clock::equals).isPresent()) {
                    final boolean paused = !player.relativeTime || instance.paused || !this.advanceTime();
                    return new ClockNetworkState(player.getPlayerTime(), instance.partialTick, paused ? 0.0F : instance.rate);
                }
                return instance.packNetworkState(this.advanceTime());
            }

            private boolean advanceTime() {
                return this.level != null ? this.level.getGameRules().get(GameRules.ADVANCE_TIME) : this.server.getGlobalGameRules().get(GameRules.ADVANCE_TIME);
        """);
        source.insert("after ServerClockManager/getGameTime()", "    // Paper end - per-world time; per-player time\n");
        source.replace("before ServerClockManager/ServerClockInstance/packNetworkState(MinecraftServer)", "after ServerClockManager/ServerClockInstance/packNetworkState(MinecraftServer)/call get", """
                public ClockNetworkState packNetworkState(final boolean advanceTime) { // Paper - per-world time
        """);
    }
}
