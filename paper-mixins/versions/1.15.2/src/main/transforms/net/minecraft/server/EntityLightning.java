package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityLightning implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """

        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit
        """);
        source.insert("after EntityLightning/f", """
            public boolean isEffect; // CraftBukkit
            public boolean isSilent = false; // Spigot
        """);
        source.insert("after EntityLightning/<init>(World, double, double, double, boolean)/call super", """
                this.isEffect = flag; // CraftBukkit
        """);
        source.insert("before EntityLightning/getSoundCategory()", """
            // Spigot start
            public EntityLightning(World world, double d0, double d1, double d2, boolean isEffect, boolean isSilent)
            {
                this( world, d0, d1, d2, isEffect );
                this.isSilent = isSilent;
            }
            // Spigot end

        """);
        source.replace("after EntityLightning/tick()/call tick", "after EntityLightning/tick()/access ENTITY_LIGHTNING_BOLT_IMPACT", """
                if (!isSilent && this.lifeTicks == 2) { // Spigot
                    // CraftBukkit start - Use relative location for far away sounds
                    // this.world.playSound((EntityHuman) null, this.locX(), this.locY(), this.locZ(), SoundEffects.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.WEATHER, 10000.0F, 0.8F + this.random.nextFloat() * 0.2F);
                    float pitch = 0.8F + this.random.nextFloat() * 0.2F;
                    int viewDistance = ((WorldServer) this.world).getServer().getViewDistance() * 16;
                    for (EntityPlayer player : (List<EntityPlayer>) (List) this.world.getPlayers()) {
                        double deltaX = this.locX() - player.locX();
                        double deltaZ = this.locZ() - player.locZ();
                        double distanceSquared = deltaX * deltaX + deltaZ * deltaZ;
                        // Paper start - Limit lightning strike effect distance
                        if (distanceSquared <= this.world.paperConfig.sqrMaxLightningImpactSoundDistance) {
                            player.playerConnection.sendPacket(new PacketPlayOutNamedSoundEffect(SoundEffects.ENTITY_LIGHTNING_BOLT_IMPACT,
                                    SoundCategory.WEATHER, this.locX(), this.locY(), this.locZ(), 2.0f, 0.5F + this.random.nextFloat() * 0.2F));
                        }

                        if (world.paperConfig.sqrMaxThunderDistance != -1 && distanceSquared >= world.paperConfig.sqrMaxThunderDistance) {
                            continue;
                        }

                        // Paper end
                        if (distanceSquared > viewDistance * viewDistance) {
                            double deltaLength = Math.sqrt(distanceSquared);
                            double relativeX = player.locX() + (deltaX / deltaLength) * viewDistance;
                            double relativeZ = player.locZ() + (deltaZ / deltaLength) * viewDistance;
                            player.playerConnection.sendPacket(new PacketPlayOutNamedSoundEffect(SoundEffects.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.WEATHER, relativeX, this.locY(), relativeZ, 10000.0F, pitch));
                        } else {
                            player.playerConnection.sendPacket(new PacketPlayOutNamedSoundEffect(SoundEffects.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.WEATHER, this.locX(), this.locY(), this.locZ(), 10000.0F, pitch));
                        }
                    }
                    // CraftBukkit end
                    //this.world.playSound((EntityHuman) null, this.locX(), this.locY(), this.locZ(), SoundEffects.ENTITY_LIGHTNING_BOLT_IMPACT, SoundCategory.WEATHER, 2.0F, 0.5F + this.random.nextFloat() * 0.2F); // Paper - Limit lightning strike effect distance (the packet is now sent from inside the loop)
        """);
        source.replace("EntityLightning/tick()/greater_than_equal", """
                if (this.lifeTicks >= 0 && !this.isEffect) { // CraftBukkit - add !this.isEffect
        """);
        source.replace("head EntityLightning/a(int)/block [3/5]", "tail EntityLightning/a(int)/block [3/5]", """
                        // CraftBukkit start - add "!isEffect"
                        if (!isEffect && !CraftEventFactory.callBlockIgniteEvent(world, blockposition, this).isCancelled()) {
                            this.world.setTypeUpdate(blockposition, iblockdata);
                        }
                        // CraftBukkit end
        """);
        source.replace("head EntityLightning/a(int)/block [5/5]", "tail EntityLightning/a(int)/block [5/5]", """
                            // CraftBukkit start - add "!isEffect"
                            if (!isEffect && !CraftEventFactory.callBlockIgniteEvent(world, blockposition1, this).isCancelled()) {
                                this.world.setTypeUpdate(blockposition1, iblockdata);
                            }
                            // CraftBukkit end
        """);
    }
}
