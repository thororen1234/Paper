package io.papermc.paper.transforms.net.minecraft.server.waypoints;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerWaypointManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ServerWaypointManager/call create", """
            // Paper start - optimize ServerWaypointManager with locator bar disabled
            public boolean locatorBarEnabled; // Avoid a gamerule lookup for each player

            public ServerWaypointManager(net.minecraft.server.level.ServerLevel serverLevel) {
                this.locatorBarEnabled = serverLevel.getGameRules().get(GameRules.LOCATOR_BAR);
            }
            // Paper end - optimize ServerWaypointManager with locator bar disabled
        """);
        source.insert("before ServerWaypointManager/trackWaypoint(WaypointTransmitter)/player", """
                if (!this.locatorBarEnabled) return; // Paper - optimize ServerWaypointManager with locator bar disabled
        """);
        source.insert("before ServerWaypointManager/updateWaypoint(WaypointTransmitter)/call contains", """
                if (!this.locatorBarEnabled) return; // Paper - optimize ServerWaypointManager with locator bar disabled
        """);
        source.insert("before ServerWaypointManager/addPlayer(ServerPlayer)/waypoint", """
                if (this.locatorBarEnabled) { // Paper - optimize ServerWaypointManager with locator bar disabled
        """);
        source.insert("after ServerWaypointManager/addPlayer(ServerPlayer)/enhanced_for_loop", """
                } // Paper - optimize ServerWaypointManager with locator bar disabled
        """);
        source.insert("before ServerWaypointManager/updatePlayer(ServerPlayer)/call row", """
                if (!this.locatorBarEnabled) return; // Paper - optimize ServerWaypointManager with locator bar disabled
        """);
        source.insert("before ServerWaypointManager/remakeConnections(WaypointTransmitter)/player", """
                if (!this.locatorBarEnabled) return; // Paper - optimize ServerWaypointManager with locator bar disabled
        """);
        source.replace("before ServerWaypointManager/isLocatorBarEnabledFor(ServerPlayer)", "after ServerWaypointManager/isLocatorBarEnabledFor(ServerPlayer)/call get", """
            // Paper start - optimize ServerWaypointManager with locator bar disabled
            // Avoid a gamerule lookup for each player
            private boolean isLocatorBarEnabledFor(final ServerPlayer player) {
                return locatorBarEnabled;
            // Paper end - optimize ServerWaypointManager with locator bar disabled
        """);
    }
}
