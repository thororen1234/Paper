package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityFireworks implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access List", """
        import java.util.UUID;

        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit
        """);
        source.replace("EntityFireworks/e", """
            public UUID spawningEntity; // Paper
            private EntityLiving e;public EntityLiving getBoostedEntity() { return e; } // Paper - OBFHELPER
        """);
        source.insert("after EntityFireworks/<init>(World)", """

            // Spigot Start
            @Override
            public void inactiveTick() {
                this.ticksFlown += 1;
                super.inactiveTick();
            }
            // Spigot End
        """);
        source.replace(
            //? if >= 1.12.2 {
            "after EntityFireworks/B_()/greater_than", "after EntityFireworks/B_()/call k",
            //?} else {
            /*"after EntityFireworks/A_()/greater_than", "after EntityFireworks/A_()/call k",
            *///?}
            """
                    // CraftBukkit start
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callFireworkExplodeEvent(this).isCancelled()) {
                        this.world.broadcastEntityEffect(this, (byte) 17);
                        this.k();
                    }
                    // CraftBukkit end
        """);
        source.insert("head EntityFireworks/k()/block [4/9]", """
                        CraftEventFactory.entityDamage = this; // CraftBukkit
        """);
        source.insert("tail EntityFireworks/k()/block [4/9]", """
                        CraftEventFactory.entityDamage = null; // CraftBukkit
        """);
        source.insert("before EntityFireworks/k()/use f1", """
                                CraftEventFactory.entityDamage = this; // CraftBukkit
        """);
        source.insert("after EntityFireworks/k()/use f1", """
                                CraftEventFactory.entityDamage = null; // CraftBukkit
        """);
        source.insert("after EntityFireworks/b(NBTTagCompound)/if", """
                // Paper start
                if (spawningEntity != null) {
                    nbttagcompound.setUUID("SpawningEntity", spawningEntity);
                }
                // Paper end
        """);
        source.replace("after EntityFireworks/a(NBTTagCompound)/if [1/2]", "tail EntityFireworks/a(NBTTagCompound)", """
                // Paper start
                if (nbttagcompound.hasUUID("SpawningEntity")) {
                    spawningEntity = nbttagcompound.getUUID("SpawningEntity");
                }
                // Paper end
        """);
    }
}
