package io.papermc.paper.transforms.net.minecraft.world.level.portal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TeleportTransition implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after TeleportTransition/postTeleportTransition", """
            // Paper start - additional transition data
            , org.bukkit.event.player.PlayerTeleportEvent.TeleportCause cause,
            PassengerTeleportationMode passengerTeleportationMode
        """);
        source.insert("before TeleportTransition/entity", """

            public enum PassengerTeleportationMode {
                RELATIVE,
                POSITION_RIDER
            }

            // Vanilla compat constructor
            public TeleportTransition(
                final ServerLevel newLevel,
                final Vec3 position,
                final Vec3 deltaMovement,
                final float yRot,
                final float xRot,
                final boolean missingRespawnBlock,
                final boolean asPassenger,
                final Set<Relative> relatives,
                final TeleportTransition.PostTeleportTransition postTeleportTransition
            ) {
                this(
                    newLevel,
                    position,
                    deltaMovement,
                    yRot,
                    xRot,
                    missingRespawnBlock,
                    asPassenger,
                    relatives,
                    postTeleportTransition,
                    org.bukkit.event.player.PlayerTeleportEvent.TeleportCause.UNKNOWN,
                    PassengerTeleportationMode.RELATIVE
                );
            }

            public TeleportTransition withChangedLocation(final org.bukkit.Location location) {
                return new TeleportTransition(
                    ((org.bukkit.craftbukkit.CraftWorld) location.getWorld()).getHandle(),
                    org.bukkit.craftbukkit.util.CraftLocation.toVec3(location),
                    this.deltaMovement(),
                    location.getYaw(),
                    location.getPitch(),
                    this.missingRespawnBlock(),
                    this.asPassenger(),
                    this.relatives(),
                    this.postTeleportTransition(),
                    this.cause(),
                    this.passengerTeleportationMode()
                );
            }

            public TeleportTransition withVelocity(final Vec3 velocity) {
                return new TeleportTransition(
                    this.newLevel(),
                    this.position(),
                    velocity,
                    this.yRot(),
                    this.xRot(),
                    this.missingRespawnBlock(),
                    this.asPassenger(),
                    this.relatives(),
                    this.postTeleportTransition(),
                    this.cause(),
                    this.passengerTeleportationMode()
                );
            }

            public TeleportTransition withRelatives(final Set<Relative> relatives) {
                return new TeleportTransition(
                    this.newLevel(),
                    this.position(),
                    this.deltaMovement(),
                    this.yRot(),
                    this.xRot(),
                    this.missingRespawnBlock(),
                    this.asPassenger(),
                    relatives,
                    this.postTeleportTransition(),
                    this.cause(),
                    this.passengerTeleportationMode()
                );
            }

            public TeleportTransition withCause(final org.bukkit.event.player.PlayerTeleportEvent.TeleportCause cause) {
                return new TeleportTransition(
                    this.newLevel(),
                    this.position(),
                    this.deltaMovement(),
                    this.yRot(),
                    this.xRot(),
                    this.missingRespawnBlock(),
                    this.asPassenger(),
                    this.relatives(),
                    this.postTeleportTransition(),
                    cause,
                    this.passengerTeleportationMode()
                );
            }
            // Paper end - additional transition data

        """);
        source.insert("after TeleportTransition/withRotation(float, float)/call postTeleportTransition", """
                    // Paper start - keep additional data
                    , this.cause(),
                    this.passengerTeleportationMode()
                    // Paper end - keep additional data
        """);
        source.insert("after TeleportTransition/withPosition(Vec3)/call postTeleportTransition", """
                    // Paper start - keep additional data
                    , this.cause(),
                    this.passengerTeleportationMode()
                    // Paper end - keep additional data
        """);
        source.insert("after TeleportTransition/transitionAsPassenger()/call postTeleportTransition", """
                    // Paper start - keep additional data
                    , this.cause(),
                    this.passengerTeleportationMode()
                    // Paper end - keep additional data
        """);
    }
}
