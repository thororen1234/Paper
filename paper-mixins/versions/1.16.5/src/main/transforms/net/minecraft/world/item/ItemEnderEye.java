package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemEnderEye implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ItemEnderEye/a(ItemActionContext)/call b [3/3]", "tail ItemEnderEye/a(ItemActionContext)/block [5/8]", """
                            // CraftBukkit start - Use relative location for far away sounds
                            // world.b(1038, blockposition1.b(1, 0, 1), 0);
                            int viewDistance = world.getServer().getViewDistance() * 16;
                            BlockPosition soundPos = blockposition1.b(1, 0, 1);
                            for (EntityPlayer player : world.getServer().getServer().getPlayerList().players) {
                                double deltaX = soundPos.getX() - player.locX();
                                double deltaZ = soundPos.getZ() - player.locZ();
                                double distanceSquared = deltaX * deltaX + deltaZ * deltaZ;
                                if (world.spigotConfig.endPortalSoundRadius > 0 && distanceSquared > world.spigotConfig.endPortalSoundRadius * world.spigotConfig.endPortalSoundRadius) continue; // Spigot
                                if (distanceSquared > viewDistance * viewDistance) {
                                    double deltaLength = Math.sqrt(distanceSquared);
                                    double relativeX = player.locX() + (deltaX / deltaLength) * viewDistance;
                                    double relativeZ = player.locZ() + (deltaZ / deltaLength) * viewDistance;
                                    player.playerConnection.sendPacket(new net.minecraft.network.protocol.game.PacketPlayOutWorldEvent(1038, new BlockPosition((int) relativeX, (int) soundPos.getY(), (int) relativeZ), 0, true));
                                } else {
                                    player.playerConnection.sendPacket(new net.minecraft.network.protocol.game.PacketPlayOutWorldEvent(1038, soundPos, 0, true));
                                }
                            }
                            // CraftBukkit end
        """);
        source.replace("ItemEnderEye/a(World, EntityHuman, EnumHand)/call addEntity", """
                            // CraftBukkit start
                            if (!world.addEntity(entityendersignal)) {
                                return new InteractionResultWrapper(EnumInteractionResult.FAIL, itemstack);
                            }
                            // CraftBukkit end
        """);
    }
}
