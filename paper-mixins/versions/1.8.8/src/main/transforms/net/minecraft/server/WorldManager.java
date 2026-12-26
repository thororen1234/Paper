package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head WorldManager/a(String, double, double, double, float, float)", "tail WorldManager/a(String, double, double, double, float, float)", """
                // CraftBukkit - this.world.dimension
                this.a.getPlayerList().sendPacketNearby(d0, d1, d2, f > 1.0F ? (double) (16.0F * f) : 16.0D, this.world.dimension, new PacketPlayOutNamedSoundEffect(s, d0, d1, d2, f, f1));
        """);
        source.replace("head WorldManager/a(EntityHuman, String, double, double, double, float, float)", "tail WorldManager/a(EntityHuman, String, double, double, double, float, float)", """
                // CraftBukkit - this.world.dimension
                this.a.getPlayerList().sendPacketNearby(entityhuman, d0, d1, d2, f > 1.0F ? (double) (16.0F * f) : 16.0D, this.world.dimension, new PacketPlayOutNamedSoundEffect(s, d0, d1, d2, f, f1));
        """);
        source.replace("head WorldManager/a(EntityHuman, int, BlockPosition, int)", "tail WorldManager/a(EntityHuman, int, BlockPosition, int)", """
                // CraftBukkit - this.world.dimension
                this.a.getPlayerList().sendPacketNearby(entityhuman, (double) blockposition.getX(), (double) blockposition.getY(), (double) blockposition.getZ(), 64.0D, this.world.dimension, new PacketPlayOutWorldEvent(i, blockposition, j, false));
        """);
        source.insert("before WorldManager/b(int, BlockPosition, int)/while_loop", """
                // CraftBukkit start
                EntityHuman entityhuman = null;
                Entity entity = world.a(i); // PAIL Rename getEntity
                if (entity instanceof EntityHuman) entityhuman = (EntityHuman) entity;
                // CraftBukkit end

        """);
        source.insert("after WorldManager/b(int, BlockPosition, int)/d2", """

                        // CraftBukkit start
                        if (entityhuman != null && entityhuman instanceof EntityPlayer && !entityplayer.getBukkitEntity().canSee(((EntityPlayer) entityhuman).getBukkitEntity())) {
                            continue;
                        }
                        // CraftBukkit end
        """);
    }
}
