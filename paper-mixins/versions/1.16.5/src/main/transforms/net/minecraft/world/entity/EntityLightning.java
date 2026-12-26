package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityLightning implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityLightning", """
        // CraftBukkit start
        import net.minecraft.network.protocol.game.PacketPlayOutNamedSoundEffect;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        // CraftBukkit end

        """);
        source.replace("after EntityLightning/b", "after EntityLightning/d", """
            private int d; public int getFlashCount() { return d; } public void setFlashCount(int flashes) { this.d = flashes; } // Paper - OBFHELPER
        """);
        source.insert("after EntityLightning/f", """
            public boolean isSilent = false; // Spigot
        """);
        source.insert("before EntityLightning/getSoundCategory()", """
            // Paper start
            public int getLifeTicks() {
                return lifeTicks;
            }

            public void setLifeTicks(int lifeTicks) {
                this.lifeTicks = lifeTicks;
            }
            // Paper end

        """);
        source.replace("after EntityLightning/tick()/call tick", "before EntityLightning/tick()/enumdifficulty", """
                if (!isSilent && this.lifeTicks == 2) { // Spigot
        """);
        source.replace("before EntityLightning/tick()/access ENTITY_LIGHTNING_BOLT_THUNDER", "after EntityLightning/tick()/access ENTITY_LIGHTNING_BOLT_IMPACT", """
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
        //            this.world.playSound((EntityHuman) null, this.locX(), this.locY(), this.locZ(), SoundEffects.ENTITY_LIGHTNING_BOLT_IMPACT, SoundCategory.WEATHER, 2.0F, 0.5F + this.random.nextFloat() * 0.2F); // Paper - Limit lightning strike effect distance (the packet is now sent from inside the loop)
        """);
        source.replace("before EntityLightning/tick()/greater_than_equal", "before EntityLightning/tick()/instance_of", """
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
