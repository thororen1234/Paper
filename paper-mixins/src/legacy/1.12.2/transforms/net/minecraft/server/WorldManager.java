package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head WorldManager/a(EntityHuman, SoundEffect, SoundCategory, double, double, double, float, float)", "tail WorldManager/a(EntityHuman, SoundEffect, SoundCategory, double, double, double, float, float)", """
                // CraftBukkit - this.world.dimension, // Paper - this.world.dimension -> this.world
                this.a.getPlayerList().sendPacketNearby(entityhuman, d0, d1, d2, f > 1.0F ? (double) (16.0F * f) : 16.0D, this.world, new PacketPlayOutNamedSoundEffect(soundeffect, soundcategory, d0, d1, d2, f, f1));
        """);
        source.replace("head WorldManager/a(EntityHuman, int, BlockPosition, int)", "tail WorldManager/a(EntityHuman, int, BlockPosition, int)", """
                // CraftBukkit - this.world.dimension
                this.a.getPlayerList().sendPacketNearby(entityhuman, (double) blockposition.getX(), (double) blockposition.getY(), (double) blockposition.getZ(), 64.0D, this.world, new PacketPlayOutWorldEvent(i, blockposition, j, false));
        """);
        source.replace("head WorldManager/b(int, BlockPosition, int)", "after WorldManager/b(int, BlockPosition, int)/call v", """
                // Iterator iterator = this.a.getPlayerList().v().iterator(); // Paper
        """);
        source.insert("before WorldManager/b(int, BlockPosition, int)/while_loop", """
                // CraftBukkit start
                EntityHuman entityhuman = null;
                Entity entity = world.getEntity(i);
                if (entity instanceof EntityHuman) entityhuman = (EntityHuman) entity;
                // CraftBukkit end

                // Paper start
                java.util.List<? extends EntityHuman> list = entity != null ? entity.world.players : this.a.getPlayerList().v();
                Iterator<? extends EntityHuman> iterator = list.iterator();
        """);
        source.replace("WorldManager/b(int, BlockPosition, int)/call next", """
                    EntityHuman human = iterator.next();
                    if (!(human instanceof EntityPlayer)) continue;
                    EntityPlayer entityplayer = (EntityPlayer) human;
                    // Paper end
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
