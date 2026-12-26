package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityLargeFireball implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        import org.bukkit.event.entity.ExplosionPrimeEvent; // CraftBukkit
        """);
        source.insert("tail EntityLargeFireball/<init>(World)", """
                isIncendiary = this.world.getGameRules().getBoolean("mobGriefing"); // CraftBukkit
        """);
        source.insert("tail EntityLargeFireball/<init>(World, EntityLiving, double, double, double)", """
                isIncendiary = this.world.getGameRules().getBoolean("mobGriefing"); // CraftBukkit
        """);
        source.replace("EntityLargeFireball/a(MovingObjectPosition)/type_cast",
        //? if >= 1.13.2 {
            """
                    // CraftBukkit start - fire ExplosionPrimeEvent
                    ExplosionPrimeEvent event = new ExplosionPrimeEvent((org.bukkit.entity.Explosive) this.getBukkitEntity());
                    this.world.getServer().getPluginManager().callEvent(event);

                    if (!event.isCancelled()) {
                        // give 'this' instead of (Entity) null so we know what causes the damage
                        this.world.createExplosion(this, this.locX, this.locY, this.locZ, event.getRadius(), event.getFire(), isIncendiary);
                    }
                    // CraftBukkit end
        """);
        //?} else {
        /*    """
                    // CraftBukkit start - fire ExplosionPrimeEvent
                    ExplosionPrimeEvent event = new ExplosionPrimeEvent((org.bukkit.entity.Explosive) org.bukkit.craftbukkit.entity.CraftEntity.getEntity(this.world.getServer(), this));
                    this.world.getServer().getPluginManager().callEvent(event);

                    if (!event.isCancelled()) {
                        // give 'this' instead of (Entity) null so we know what causes the damage
                        this.world.createExplosion(this, this.locX, this.locY, this.locZ, event.getRadius(), event.getFire(), isIncendiary);
                    }
                    // CraftBukkit end
        """);
        *///?}
        source.replace("after EntityLargeFireball/a(NBTTagCompound)/int_literal", "after EntityLargeFireball/a(NBTTagCompound)/assignment", """
                    // CraftBukkit - set bukkitYield when setting explosionpower
                    bukkitYield = this.yield = nbttagcompound.getInt("ExplosionPower");
        """);
    }
}
