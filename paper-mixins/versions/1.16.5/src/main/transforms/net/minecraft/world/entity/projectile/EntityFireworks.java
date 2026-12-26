package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityFireworks implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityFireworks", """
        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit

        """);
        source.replace("EntityFireworks/ridingEntity", """
            public EntityLiving ridingEntity; // Paper - public
            public java.util.UUID spawningEntity; // Paper
        """);
        source.insert("after EntityFireworks/<init>(World, ItemStack, Entity, double, double, double, boolean)", """

            // Spigot Start - copied from tick
            @Override
            public void inactiveTick() {
                this.ticksFlown += 1;

                if (!this.world.isClientSide && this.ticksFlown > this.expectedLifespan) {
                    // CraftBukkit start
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callFireworkExplodeEvent(this).isCancelled()) {
                        this.explode();
                    }
                    // CraftBukkit end
                }
                super.inactiveTick();
            }
            // Spigot End
        """);
        source.replace("after EntityFireworks/tick()/access noclip", "before EntityFireworks/tick()/boolean_literal", """
                    this.preOnHit(movingobjectposition); // CraftBukkit - projectile hit event
        """);
        source.replace("after EntityFireworks/tick()/greater_than", "after EntityFireworks/tick()/call explode", """
                    // CraftBukkit start
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callFireworkExplodeEvent(this).isCancelled()) {
                        this.explode();
                    }
                    // CraftBukkit end
        """);
        source.replace("after EntityFireworks/a(MovingObjectPositionEntity)/parenthesized", "after EntityFireworks/a(MovingObjectPositionEntity)/call explode", """
                    // CraftBukkit start
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callFireworkExplodeEvent(this).isCancelled()) {
                        this.explode();
                    }
                    // CraftBukkit end
        """);
        source.replace("after EntityFireworks/a(MovingObjectPositionBlock)/call s_", "after EntityFireworks/a(MovingObjectPositionBlock)/call explode", """
                    // CraftBukkit start
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callFireworkExplodeEvent(this).isCancelled()) {
                        this.explode();
                    }
                    // CraftBukkit end
        """);
        source.insert("head EntityFireworks/m()/block [4/9]", """
                        CraftEventFactory.entityDamage = this; // CraftBukkit
        """);
        source.insert("tail EntityFireworks/m()/block [4/9]", """
                        CraftEventFactory.entityDamage = null; // CraftBukkit
        """);
        source.insert("before EntityFireworks/m()/use f1", """
                                CraftEventFactory.entityDamage = this; // CraftBukkit
        """);
        source.insert("after EntityFireworks/m()/use f1", """
                                CraftEventFactory.entityDamage = null; // CraftBukkit
        """);
        source.insert("tail EntityFireworks/saveData(NBTTagCompound)", """
                // Paper start
                if (this.spawningEntity != null) {
                    nbttagcompound.setUUID("SpawningEntity", this.spawningEntity);
                }
                // Paper end
        """);
        source.replace("after EntityFireworks/loadData(NBTTagCompound)/if [2/2]", "tail EntityFireworks/loadData(NBTTagCompound)", """
                // Paper start
                if (nbttagcompound.hasUUID("SpawningEntity")) {
                    this.spawningEntity = nbttagcompound.getUUID("SpawningEntity");
                }
                // Paper end
        """);
    }
}
