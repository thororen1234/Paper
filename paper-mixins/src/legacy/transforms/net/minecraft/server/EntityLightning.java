package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityLightning implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use java", """

        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit
        """);
        source.insert("after EntityLightning/d", """
            public boolean isEffect; // CraftBukkit
            public boolean isSilent = false; // Spigot
        """);
        source.insert("after EntityLightning/<init>(World, double, double, double, boolean)/call super", """
                this.isEffect = flag; // CraftBukkit
        """);
        source.replace("head EntityLightning/<init>(World, double, double, double, boolean)/block [3/5]", "tail EntityLightning/<init>(World, double, double, double, boolean)/block [3/5]", """
                        // CraftBukkit start
                        if (!CraftEventFactory.callBlockIgniteEvent(world, blockposition.getX(), blockposition.getY(), blockposition.getZ(), this).isCancelled()) {
                            world.setTypeUpdate(blockposition, Blocks.FIRE.getBlockData());
                        }
                        // CraftBukkit end
        """);
        source.replace("head EntityLightning/<init>(World, double, double, double, boolean)/block [5/5]", "tail EntityLightning/<init>(World, double, double, double, boolean)/block [5/5]", """
                            // CraftBukkit start
                            if (!CraftEventFactory.callBlockIgniteEvent(world, blockposition1.getX(), blockposition1.getY(), blockposition1.getZ(), this).isCancelled()) {
                                world.setTypeUpdate(blockposition1, Blocks.FIRE.getBlockData());
                            }
                            // CraftBukkit end
        """);
        source.insert("after EntityLightning/<init>(World, double, double, double, boolean)", """

            // Spigot start
            public EntityLightning(World world, double d0, double d1, double d2, boolean isEffect, boolean isSilent)
            {
                this( world, d0, d1, d2, isEffect );
                this.isSilent = isSilent;
            }
            // Spigot end
        """);
        //? if >= 1.10.2 {
        source.replace("after EntityLightning/m()/call m", "after EntityLightning/m()/access dn", """
                if (!isSilent && this.lifeTicks == 2) { // Spigot
                    // CraftBukkit start - Use relative location for far away sounds
                    // this.world.a((EntityHuman) null, this.locX, this.locY, this.locZ, SoundEffects.dn, SoundCategory.WEATHER, 10000.0F, 0.8F + this.random.nextFloat() * 0.2F);
                    float pitch = 0.8F + this.random.nextFloat() * 0.2F;
                    int viewDistance = ((WorldServer) this.world).getServer().getViewDistance() * 16;
                    for (EntityPlayer player : (List<EntityPlayer>) (List) this.world.players) {
                        double deltaX = this.locX - player.locX;
                        double deltaZ = this.locZ - player.locZ;
                        double distanceSquared = deltaX * deltaX + deltaZ * deltaZ;
                        if (distanceSquared > viewDistance * viewDistance) {
                            double deltaLength = Math.sqrt(distanceSquared);
                            double relativeX = player.locX + (deltaX / deltaLength) * viewDistance;
                            double relativeZ = player.locZ + (deltaZ / deltaLength) * viewDistance;
                            player.playerConnection.sendPacket(new PacketPlayOutNamedSoundEffect(SoundEffects.dn, SoundCategory.WEATHER, relativeX, this.locY, relativeZ, 10000.0F, pitch));
                        } else {
                            player.playerConnection.sendPacket(new PacketPlayOutNamedSoundEffect(SoundEffects.dn, SoundCategory.WEATHER, this.locX, this.locY, this.locZ, 10000.0F, pitch));
                        }
                    }
                    // CraftBukkit end
        """);
        //?} else {
        /*source.replace("after EntityLightning/m()/call m", "after EntityLightning/m()/access di", """
                if (!isSilent && this.lifeTicks == 2) { // Spigot
                    // CraftBukkit start - Use relative location for far away sounds
                    // this.world.a((EntityHuman) null, this.locX, this.locY, this.locZ, SoundEffects.dc, SoundCategory.d, 10000.0F, 0.8F + this.random.nextFloat() * 0.2F);
                    float pitch = 0.8F + this.random.nextFloat() * 0.2F;
                    int viewDistance = ((WorldServer) this.world).getServer().getViewDistance() * 16;
                    for (EntityPlayer player : (List<EntityPlayer>) (List) this.world.players) {
                        double deltaX = this.locX - player.locX;
                        double deltaZ = this.locZ - player.locZ;
                        double distanceSquared = deltaX * deltaX + deltaZ * deltaZ;
                        if (distanceSquared > viewDistance * viewDistance) {
                            double deltaLength = Math.sqrt(distanceSquared);
                            double relativeX = player.locX + (deltaX / deltaLength) * viewDistance;
                            double relativeZ = player.locZ + (deltaZ / deltaLength) * viewDistance;
                            player.playerConnection.sendPacket(new PacketPlayOutNamedSoundEffect(SoundEffects.di, SoundCategory.WEATHER, relativeX, this.locY, relativeZ, 10000.0F, pitch));
                        } else {
                            player.playerConnection.sendPacket(new PacketPlayOutNamedSoundEffect(SoundEffects.di, SoundCategory.WEATHER, this.locX, this.locY, this.locZ, 10000.0F, pitch));
                        }
                    }
                    // CraftBukkit end
        """);
        *///?}
        source.replace("after EntityLightning/m()/call getType", "after EntityLightning/m()/call getBlockData", """
                                // CraftBukkit start - add "!isEffect"
                                if (!isEffect && !CraftEventFactory.callBlockIgniteEvent(world, blockposition.getX(), blockposition.getY(), blockposition.getZ(), this).isCancelled()) {
                                    this.world.setTypeUpdate(blockposition, Blocks.FIRE.getBlockData());
                                }
                                // CraftBukkit end
        """);
        source.replace("EntityLightning/m()/greater_than_equal", """
                if (this.lifeTicks >= 0 && !this.isEffect) { // CraftBukkit - add !this.isEffect
        """);
    }
}
