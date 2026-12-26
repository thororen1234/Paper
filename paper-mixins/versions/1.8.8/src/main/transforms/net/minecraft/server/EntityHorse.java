package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityHorse implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access List", """

        import org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason; // CraftBukkit
        """);
        source.insert("after EntityHorse/bQ", """
            public int maxDomestication = 100; // CraftBukkit - store max domestication value
        """);
        source.insert("head EntityHorse/cb()", """
                // PaperSpigot start - Configurable undead horse leashing
                if (this.world.paperSpigotConfig.allowUndeadHorseLeashing) {
                    return super.cb();
                }
                // PaperSpigot end
        """);
        source.replace("before EntityHorse/cZ()/return", "tail EntityHorse/cZ()", """
                return this.hasChest() /* && (i == 1 || i == 2) */ ? 17 : 2; // CraftBukkit - Remove type check
        """);
        source.replace("EntityHorse/loadChest()/call cZ", """
                this.inventoryChest = new InventoryHorseChest("HorseChest", this.cZ(), this); // CraftBukkit - add this horse
        """);
        source.replace("head EntityHorse/getMaxDomestication()", "tail EntityHorse/getMaxDomestication()", """
                return this.maxDomestication; // CraftBukkit - return stored max domestication instead of 100
        """);
        source.replace("EntityHorse/a(EntityHuman)/call heal", """
                                this.heal(f, RegainReason.EATING); // CraftBukkit
        """);
        source.insert("before EntityHorse/die(DamageSource)/if", """
                /* CraftBukkit start - Handle chest dropping in dropDeathLoot below
        """);
        source.insert("after EntityHorse/die(DamageSource)/if", """
                // CraftBukkit end */
            }
        """);
        source.insert("tail EntityHorse/die(DamageSource)", """
            // CraftBukkit start - Add method
            @Override
            protected void dropDeathLoot(boolean flag, int i) {
                super.dropDeathLoot(flag, i);

                // Moved from die method above
                if (!this.world.isClientSide) {
                    this.dropChest();
                }
        """);
        source.insert("after EntityHorse/die(DamageSource)", """
            // CraftBukkit end
        """);
        source.replace("EntityHorse/m()/call heal", """
                        this.heal(1.0F, RegainReason.REGEN); // CraftBukkit
        """);
        source.insert("after EntityHorse/b(NBTTagCompound)/call setString", """
                nbttagcompound.setInt("Bukkit.MaxDomestication", this.maxDomestication); // CraftBukkit
        """);
        source.insert("after EntityHorse/a(NBTTagCompound)/s1", """
                    // Spigot start
                    if ( s1 == null || s1.isEmpty() )
                    {
                        if (nbttagcompound.hasKey("OwnerName")) {
                        String owner = nbttagcompound.getString("OwnerName");
                            if (owner != null && !owner.isEmpty()) {
                                s1 = owner;
                            }
                        }
                    }
                    // Spigot end
        """);
        source.insert("after EntityHorse/a(NBTTagCompound)/if [2/10]", """

                // CraftBukkit start
                if (nbttagcompound.hasKey("Bukkit.MaxDomestication")) {
                    this.maxDomestication = nbttagcompound.getInt("Bukkit.MaxDomestication");
                }
                // CraftBukkit end
        """);
        source.insert("after EntityHorse/v(int)/call cG", """
                    // CraftBukkit start - fire HorseJumpEvent, use event power
        """);
        source.insert("tail EntityHorse/v(int)/block [3/6]", """
                    }

                    float power;
                    if (i >= 90) {
                        power = 1.0F;
        """);
        source.insert("before EntityHorse/v(int)/boolean_literal", """
                        power = 0.4F + 0.4F * (float) i / 90.0F;
                    }

                    org.bukkit.event.entity.HorseJumpEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callHorseJumpEvent(this, power);
                    if (!event.isCancelled()) {
        """);
        source.insert("after EntityHorse/v(int)/call dh", """
                        this.br = power;
        """);
        source.replace("after EntityHorse/v(int)/if [2/3]", "after EntityHorse/v(int)/if [3/3]", """
                    // CraftBukkit end
        """);
    }
}
