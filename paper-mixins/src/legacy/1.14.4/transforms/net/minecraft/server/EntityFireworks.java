package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityFireworks implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access OptionalInt", """
        import java.util.UUID;

        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit
        """);
        //? if < 1.15.2 {
        /*source.replace("after EntityFireworks/c", "after EntityFireworks/d", """
            public static final DataWatcherObject<Boolean> d = DataWatcher.a(EntityFireworks.class, DataWatcherRegistry.i); // PAIL
        """);
        *///?}
        source.replace("EntityFireworks/ridingEntity", """
            private EntityLiving ridingEntity; public final EntityLiving getBoostedEntity() { return this.ridingEntity; } // Paper - OBFHELPER
            public UUID spawningEntity; // Paper
        """);
        source.insert("after EntityFireworks/<init>(EntityTypes<? extends EntityFireworks>, World)", """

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
        //? if >= 1.15.2 {
        source.insert("before EntityFireworks/tick()/return", """
                    // Paper start - Cancel hit for vanished players
                    if (this.spawningEntity != null && entity instanceof EntityPlayer && this.world instanceof WorldServer) {
                        Entity spawningEntity = ((WorldServer) this.world).getEntity(this.spawningEntity);
                        if (spawningEntity instanceof EntityPlayer) {
                            org.bukkit.entity.Player collided = (org.bukkit.entity.Player) entity.getBukkitEntity();
                            org.bukkit.entity.Player shooter = (org.bukkit.entity.Player) spawningEntity.getBukkitEntity();
                            if (!shooter.canSee(collided)) return false;
                        }
                    }
                    // Paper end
        """);
        //?}
        source.replace("after EntityFireworks/tick()/greater_than", "after EntityFireworks/tick()/call explode", """
                    // CraftBukkit start
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callFireworkExplodeEvent(this).isCancelled()) {
                        this.explode();
                    }
                    // CraftBukkit end
        """);
        source.replace(
            //? if >= 1.15.2 {
            "after EntityFireworks/a(MovingObjectPosition)/conditional_and", "before EntityFireworks/a(MovingObjectPosition)/access w",
            //?} else {
            /*"after EntityFireworks/a(MovingObjectPosition)/conditional_and", "before EntityFireworks/a(MovingObjectPosition)/access z",
            *///?}
            """
                    // CraftBukkit start
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callFireworkExplodeEvent(this).isCancelled()) {
                        this.explode();
                    }
                    // CraftBukkit end
        """);
        source.replace(
            //? if >= 1.15.2 {
            "after EntityFireworks/a(MovingObjectPosition)/call hasExplosions", "tail EntityFireworks/a(MovingObjectPosition)/block [6/6]",
            //?} else {
            /*"after EntityFireworks/a(MovingObjectPosition)/call l", "tail EntityFireworks/a(MovingObjectPosition)/block [6/6]",
            *///?}
            """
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
        source.insert("tail EntityFireworks/b(NBTTagCompound)", """
                // Paper start
                if (this.spawningEntity != null) {
                    nbttagcompound.setUUID("SpawningEntity", this.spawningEntity);
                }
                // Paper end
        """);
        source.replace("after EntityFireworks/a(NBTTagCompound)/if [2/2]", "tail EntityFireworks/a(NBTTagCompound)", """
                // Paper start
                if (nbttagcompound.hasUUID("SpawningEntity")) {
                    this.spawningEntity = nbttagcompound.getUUID("SpawningEntity");
                }
                // Paper end
        """);
    }
}
