package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityFireball implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use java", """

        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit
        """);
        source.insert("after EntityFireball/dirZ", """
            public float bukkitYield = 1; // CraftBukkit
            public boolean isIncendiary = true; // CraftBukkit
        """);
        source.insert("before EntityFireball/<init>(World, EntityLiving, double, double, double)/call setSize", """
                this.projectileSource = (org.bukkit.entity.LivingEntity) entityliving.getBukkitEntity(); // CraftBukkit
        """);
        source.insert("after EntityFireball/<init>(World, EntityLiving, double, double, double)/access motX", """
                // CraftBukkit start - Added setDirection method
                this.setDirection(d0, d1, d2);
            }

            public void setDirection(double d0, double d1, double d2) {
                // CraftBukkit end
        """);
        source.insert("tail EntityFireball/t_()/block [14/20]", """

                        // CraftBukkit start - Fire ProjectileHitEvent
                        if (this.dead) {
                            CraftEventFactory.callProjectileHitEvent(this);
                        }
                        // CraftBukkit end
        """);
        source.insert("before EntityFireball/b(NBTTagCompound)/call a", """
                // CraftBukkit - Fix direction being mismapped to invalid variables
                nbttagcompound.set("power", this.a(new double[] { this.dirX, this.dirY, this.dirZ}));
        """);
        source.replace("after EntityFireball/a(NBTTagCompound)/equal_to", "before EntityFireball/a(NBTTagCompound)/nbttaglist", """
                // CraftBukkit start - direction -> power
                if (nbttagcompound.hasKeyOfType("power", 9)) {
                    NBTTagList nbttaglist = nbttagcompound.getList("power", 6);

                    this.dirX = nbttaglist.d(0);
                    this.dirY = nbttaglist.d(1);
                    this.dirZ = nbttaglist.d(2);
                } else if (nbttagcompound.hasKeyOfType("direction", 9)) {
        """);
        source.insert("after EntityFireball/a(NBTTagCompound)/access motZ", """
                // CraftBukkit end
        """);
        source.insert("before EntityFireball/damageEntity(DamageSource, float)/vec3d", """
                        // CraftBukkit start
                        if (CraftEventFactory.handleNonLivingEntityDamageEvent(this, damagesource, f)) {
                            return false;
                        }
                        // CraftBukkit end
        """);
        source.insert("after EntityFireball/damageEntity(DamageSource, float)/type_cast", """
                            this.projectileSource = (org.bukkit.projectiles.ProjectileSource) this.shooter.getBukkitEntity();
        """);
    }
}
