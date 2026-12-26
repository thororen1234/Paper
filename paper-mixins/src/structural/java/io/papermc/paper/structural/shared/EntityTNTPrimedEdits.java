package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class EntityTNTPrimedEdits {

    private EntityTNTPrimedEdits() {
    }

    public static void preserveCannonBehavior(final Source source) {
        source.insert("tail EntityTNTPrimed", """

            // Paper start - Old TNT cannon behaviors
            @Override
            public double getDistance(double d0, double d1, double d2) {
                if (!world.paperConfig.oldCannonBehaviors) return super.getDistance(d0, d1, d2);

                double newX = this.locX - d0;
                double newY = this.locY + this.getHeadHeight() - d1;
                double newZ = this.locZ - d2;

                return (double) MathHelper.sqrt(newX * newX + newY * newY + newZ * newZ);
            }

            @Override
            public boolean pushedByWater() {
                return !world.paperConfig.oldCannonBehaviors && super.pushedByWater();
            }

            /**
             * Author: Jedediah Smith <jedediah@silencegreys.com>
             */
            @Override
            public boolean doWaterMovement() {
                if (!world.paperConfig.oldCannonBehaviors) return super.doWaterMovement();

                // Preserve velocity while calling the super method
                double oldMotX = this.motX;
                double oldMotY = this.motY;
                double oldMotZ = this.motZ;

                super.doWaterMovement();

                this.motX = oldMotX;
                this.motY = oldMotY;
                this.motZ = oldMotZ;

                if (this.inWater) {
                    // Send position and velocity updates to nearby players on every tick while the TNT is in water.
                    // This does pretty well at keeping their clients in sync with the server.
                    EntityTrackerEntry ete = ((WorldServer) this.getWorld()).getTracker().trackedEntities.get(this.getId());
                    if (ete != null) {
                        PacketPlayOutEntityVelocity velocityPacket = new PacketPlayOutEntityVelocity(this);
                        PacketPlayOutEntityTeleport positionPacket = new PacketPlayOutEntityTeleport(this);

                        ete.trackedPlayers.stream().filter(viewer -> (viewer.locX - this.locX) * (viewer.locY - this.locY) * (viewer.locZ - this.locZ) < 16 * 16).forEach(viewer -> {
                            viewer.playerConnection.sendPacket(velocityPacket);
                            viewer.playerConnection.sendPacket(positionPacket);
                        });
                    }
                }

                return this.inWater;
            }
            // Paper end
        """);
    }
}
