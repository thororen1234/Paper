package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityLightning implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use java", """

        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit
        """);
        source.insert("before EntityLightning/<init>(World, double, double, double)", """
            // CraftBukkit start
            public boolean isEffect = false;

            public boolean isSilent = false; // Spigot
        \s\s\s\s
        """);
        source.insert("head EntityLightning/<init>(World, double, double, double)", """
                this(world, d0, d1, d2, false);
            }

            public EntityLightning(World world, double d0, double d1, double d2, boolean isEffect) {
                // CraftBukkit end
        """);
        source.insert("after EntityLightning/<init>(World, double, double, double)/call super", """

                // CraftBukkit - Set isEffect
                this.isEffect = isEffect;

        """);
        source.replace("EntityLightning/<init>(World, double, double, double)/string_literal", """
                // CraftBukkit - add "!isEffect"
                if (!isEffect && !world.isClientSide && world.getGameRules().getBoolean("doFireTick") && (world.getDifficulty() == EnumDifficulty.NORMAL || world.getDifficulty() == EnumDifficulty.HARD) && world.areChunksLoaded(blockposition, 10)) {
        """);
        source.replace("head EntityLightning/<init>(World, double, double, double)/block [3/5]", "tail EntityLightning/<init>(World, double, double, double)/block [3/5]", """
                        // CraftBukkit start
                        if (!CraftEventFactory.callBlockIgniteEvent(world, blockposition.getX(), blockposition.getY(), blockposition.getZ(), this).isCancelled()) {
                            world.setTypeUpdate(blockposition, Blocks.FIRE.getBlockData());
                        }
                        // CraftBukkit end
        """);
        source.replace("head EntityLightning/<init>(World, double, double, double)/block [5/5]", "tail EntityLightning/<init>(World, double, double, double)/block [5/5]", """
                            // CraftBukkit start
                            if (!CraftEventFactory.callBlockIgniteEvent(world, blockposition1.getX(), blockposition1.getY(), blockposition1.getZ(), this).isCancelled()) {
                                world.setTypeUpdate(blockposition1, Blocks.FIRE.getBlockData());
                            }
                            // CraftBukkit end
        """);
        source.insert("after EntityLightning/<init>(World, double, double, double)/if [1/3]", """
            }
        """);
        source.insert("tail EntityLightning/<init>(World, double, double, double)", """
            // Spigot start
            public EntityLightning(World world, double d0, double d1, double d2, boolean isEffect, boolean isSilent)
            {
                this( world, d0, d1, d2, isEffect );
                this.isSilent = isSilent;
        """);
        source.insert("after EntityLightning/<init>(World, double, double, double)", """
            // Spigot end
        """);
        source.replace("after EntityLightning/t_()/call t_", "after EntityLightning/t_()/plus [1/3]", """
                if (!isSilent && this.lifeTicks == 2) { // Spigot
                    // CraftBukkit start - Use relative location for far away sounds
                    //this.world.makeSound(this.locX, this.locY, this.locZ, "ambient.weather.thunder", 10000.0F, 0.8F + this.random.nextFloat() * 0.2F);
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
                            player.playerConnection.sendPacket(new PacketPlayOutNamedSoundEffect("ambient.weather.thunder", relativeX, this.locY, relativeZ, 10000.0F, pitch));
                        } else {
                            player.playerConnection.sendPacket(new PacketPlayOutNamedSoundEffect("ambient.weather.thunder", this.locX, this.locY, this.locZ, 10000.0F, pitch));
                        }
                    }
                    // CraftBukkit end
        """);
        source.insert("before EntityLightning/t_()/call getType", """
                        // CraftBukkit - add "!isEffect"
        """);
        source.replace("after EntityLightning/t_()/call getType", "after EntityLightning/t_()/call getBlockData", """
                            // CraftBukkit start
                            if (!isEffect && !CraftEventFactory.callBlockIgniteEvent(world, blockposition.getX(), blockposition.getY(), blockposition.getZ(), this).isCancelled()) {
                                this.world.setTypeUpdate(blockposition, Blocks.FIRE.getBlockData());
                            }
                            // CraftBukkit end
        """);
        source.replace("EntityLightning/t_()/greater_than_equal", """
                if (this.lifeTicks >= 0 && !this.isEffect) { // CraftBukkit - add !this.isEffect
        """);
    }
}
