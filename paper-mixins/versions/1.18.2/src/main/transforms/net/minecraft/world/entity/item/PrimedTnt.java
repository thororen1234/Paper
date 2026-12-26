package io.papermc.paper.transforms.net.minecraft.world.entity.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PrimedTnt implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after PrimedTnt/tick()/call move", """
                // Paper start - Configurable TNT entity height nerf
                if (this.level.paperConfig.entityTNTHeightNerf != 0 && this.getY() > this.level.paperConfig.entityTNTHeightNerf) {
                    this.discard();
                    return;
                }
                // Paper end
        """);
        source.insert("tail PrimedTnt/tick()", """
                // Paper start - Optional prevent TNT from moving in water
                if (!this.isRemoved() && this.wasTouchingWater && this.level.paperConfig.preventTntFromMovingInWater) {
                    /*
                     * Author: Jedediah Smith <jedediah@silencegreys.com>
                     */
                    // Send position and velocity updates to nearby players on every tick while the TNT is in water.
                    // This does pretty well at keeping their clients in sync with the server.
                    net.minecraft.server.level.ChunkMap.TrackedEntity ete = ((net.minecraft.server.level.ServerLevel)this.level).getChunkSource().chunkMap.entityMap.get(this.getId());
                    if (ete != null) {
                        net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket velocityPacket = new net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket(this);
                        net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket positionPacket = new net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket(this);

                        ete.seenBy.stream()
                            .filter(viewer -> (viewer.getPlayer().getX() - this.getX()) * (viewer.getPlayer().getY() - this.getY()) * (viewer.getPlayer().getZ() - this.getZ()) < 16 * 16)
                            .forEach(viewer -> {
                                viewer.send(velocityPacket);
                                viewer.send(positionPacket);
                            });
                    }
                }
                // Paper end
        """);
        source.insert("tail PrimedTnt/readAdditionalSaveData(CompoundTag)", """
                // Paper start - Try and load origin location from the old NBT tags for backwards compatibility
                if (nbt.contains("SourceLoc_x")) {
                    int srcX = nbt.getInt("SourceLoc_x");
                    int srcY = nbt.getInt("SourceLoc_y");
                    int srcZ = nbt.getInt("SourceLoc_z");
                    this.setOrigin(new org.bukkit.Location(level.getWorld(), srcX, srcY, srcZ));
                }
                // Paper end
        """);
        source.insert("tail PrimedTnt", """

            // Paper start - Optional prevent TNT from moving in water
            @Override
            public boolean isPushedByFluid() {
                return !level.paperConfig.preventTntFromMovingInWater && super.isPushedByFluid();
            }
            // Paper end
        """);
    }
}
