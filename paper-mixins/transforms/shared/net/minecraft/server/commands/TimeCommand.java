package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TimeCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("TimeCommand/suggestTimeMarkers(CommandSourceStack, SuggestionsBuilder, Holder<WorldClock>)/call map", """
                        source.getLevel().clockManager().commandTimeMarkersForClock(clock).map(ResourceKey::identifier), builder // Paper - per-world time
            """);
        } else {
            source.replace("TimeCommand/suggestTimeMarker(TimeCommand.ClockGetter)/call map", """
                        return SuggestionContext.suggestResource(((net.minecraft.server.level.ServerLevel) context.getSource().level()).clockManager().commandTimeMarkersForClock(clock).map(ResourceKey::identifier), builder); // Paper - per-world time
            """);
        }
        source.replace("TimeCommand/queryTime(CommandSourceStack, Holder<WorldClock>)/call getServer", """
                ServerClockManager clockManager = source.getLevel().clockManager(); // Paper - per-world time
        """);
        source.replace("TimeCommand/queryTimelineTicks(CommandSourceStack, Holder<WorldClock>, Holder<Timeline>)/call getServer", """
                ServerClockManager clockManager = source.getLevel().clockManager(); // Paper - per-world time
        """);
        source.replace("TimeCommand/queryTimelineRepetitions(CommandSourceStack, Holder<WorldClock>, Holder<Timeline>)/call getServer", """
                ServerClockManager clockManager = source.getLevel().clockManager(); // Paper - per-world time
        """);
        source.replace("before TimeCommand/setTotalTicks(CommandSourceStack, Holder<WorldClock>, int)/call getServer", "after TimeCommand/setTotalTicks(CommandSourceStack, Holder<WorldClock>, int)/call create", """
                // Paper start - per-world time
                ServerClockManager clockManager = source.getLevel().clockManager();
                long currentTotalTicks = clockManager.getInstance(clock).totalTicks();
                org.bukkit.event.world.ClockTimeSkipEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.createTimeSkipEvent(source, clock, totalTicks - currentTotalTicks);
                final long newTotalTicks;
                final boolean cancelled = !event.callEvent();
                if (!cancelled) {
                    newTotalTicks = Math.max(currentTotalTicks + event.getSkipAmount(), 0L);
                } else {
                    newTotalTicks = totalTicks; // just pass it through
                }
                if (currentTotalTicks == newTotalTicks) {
                    throw ERROR_ALREADY_AT_TIME.create(clock.getRegisteredName(), newTotalTicks);
        """);
        source.replace("before TimeCommand/setTotalTicks(CommandSourceStack, Holder<WorldClock>, int)/call setTotalTicks", "after TimeCommand/setTotalTicks(CommandSourceStack, Holder<WorldClock>, int)/return", """
                if (!cancelled) clockManager.setTotalTicks(clock, newTotalTicks);
                source.sendSuccess(() -> Component.translatable("commands.time.set.absolute", clock.getRegisteredName(), newTotalTicks), true);
                return wrapTime(newTotalTicks);
                // Paper end - per-world time
        """);
        source.replace("before TimeCommand/addTime(CommandSourceStack, Holder<WorldClock>, int)/call getServer", "after TimeCommand/addTime(CommandSourceStack, Holder<WorldClock>, int)/call addTicks", """
                // Paper start - per-world time
                ServerClockManager clockManager = source.getLevel().clockManager();
                org.bukkit.event.world.ClockTimeSkipEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.createTimeSkipEvent(source, clock, time);
                if (event.callEvent()) {
                    clockManager.addTicks(clock, event.getSkipAmount());
                }
                // Paper end - per-world time
        """);
        source.replace("before TimeCommand/setTimeToTimeMarker(CommandSourceStack, Holder<WorldClock>, ResourceKey<ClockTimeMarker>)/call getServer", "after TimeCommand/setTimeToTimeMarker(CommandSourceStack, Holder<WorldClock>, ResourceKey<ClockTimeMarker>)/call moveToTimeMarker", """
                ServerClockManager clockManager = source.getLevel().clockManager(); // Paper - per-world time
                ServerClockManager.MoveResult moveResult = moveToTimeMarker(clock, timeMarkerId, clockManager, source); // Paper - time skip event
        """);
        source.insert("before TimeCommand/setPaused(CommandSourceStack, Holder<WorldClock>, boolean)", """
            // Paper start - time skip event
            private static ServerClockManager.MoveResult moveToTimeMarker(final Holder<WorldClock> clock, final ResourceKey<ClockTimeMarker> timeMarkerId, final ServerClockManager clockManager, final CommandSourceStack source) {
                final ServerClockManager.TimerMove timerMove = clockManager.resolveTimerMove(clock, timeMarkerId);
                if (timerMove == null) return ServerClockManager.MoveResult.NO_TIME_MARKER_FOUND;

                // We consider it an attempted move even if the marker occurs at this point in time for event calling purposes.
                final org.bukkit.event.world.ClockTimeSkipEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.createTimeSkipEvent(source, clock, timerMove.targetTime() - timerMove.currentTime());
                if (!event.callEvent() || event.getSkipAmount() == 0) return ServerClockManager.MoveResult.NOT_MOVED;

                clockManager.setTotalTicks(clock, timerMove.currentTime() + event.getSkipAmount());
                return ServerClockManager.MoveResult.MOVED;
            }
            // Paper end - time skip event

        """);
        source.replace("TimeCommand/setPaused(CommandSourceStack, Holder<WorldClock>, boolean)/call getServer", """
                ServerClockManager clockManager = source.getLevel().clockManager(); // Paper - per-world time
        """);
        source.replace("TimeCommand/setRate(CommandSourceStack, Holder<WorldClock>, float)/call getServer", """
                ServerClockManager clockManager = source.getLevel().clockManager(); // Paper - per-world time
        """);
    }
}
