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
        source.replace("after EntityFireworks/tick()/greater_than", "after EntityFireworks/tick()/call i", """
                    // CraftBukkit start
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callFireworkExplodeEvent(this).isCancelled()) {
                        this.world.broadcastEntityEffect(this, (byte) 17);
                        this.i();
                    }
                    // CraftBukkit end
        """);
        source.insert("head EntityFireworks/i()/block [4/9]", """
                        CraftEventFactory.entityDamage = this; // CraftBukkit
        """);
        source.insert("tail EntityFireworks/i()/block [4/9]", """
                        CraftEventFactory.entityDamage = null; // CraftBukkit
        """);
        source.insert("before EntityFireworks/i()/use f1", """
                                CraftEventFactory.entityDamage = this; // CraftBukkit
        """);
        source.insert("after EntityFireworks/i()/use f1", """
                                CraftEventFactory.entityDamage = null; // CraftBukkit
        """);
        source.insert("tail EntityFireworks/b(NBTTagCompound)", """
                // Paper start
                if (spawningEntity != null) {
                    nbttagcompound.setUUID("SpawningEntity", spawningEntity);
                }
                // Paper end

        """);
        source.replace("after EntityFireworks/a(NBTTagCompound)/if", "tail EntityFireworks/a(NBTTagCompound)", """
                // Paper start
                if (nbttagcompound.hasUUID("SpawningEntity")) {
                    spawningEntity = nbttagcompound.getUUID("SpawningEntity");
                }
                // Paper end
        """);
    }
}
