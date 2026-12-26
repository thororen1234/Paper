package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityHorse implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """

        import org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason; // CraftBukkit
        """);
        source.insert("after EntityHorse/cg", """
            public int maxDomestication = 100; // CraftBukkit - store max domestication value
        """);
        source.insert("head EntityHorse/a(EntityHuman)", """
                if (world.paperConfig.allowLeashingUndeadHorse) { return super.a(entityhuman); } // Paper
        """);
        //? if >= 1.10.2 {
        source.replace("EntityHorse/loadChest()/call dN", """
                this.inventoryChest = new InventoryHorseChest("HorseChest", this.dN(), this); // CraftBukkit
        """);
        //?} else {
        /*source.replace("EntityHorse/loadChest()/call dJ", """
                this.inventoryChest = new InventoryHorseChest("HorseChest", this.dJ(), this); // CraftBukkit
        """);
        *///?}
        source.replace("head EntityHorse/getMaxDomestication()", "tail EntityHorse/getMaxDomestication()", """
                return this.maxDomestication; // CraftBukkit - return stored max domestication instead of 100
        """);
        source.replace("EntityHorse/a(EntityHuman, EnumHand, ItemStack)/call heal", """
                                this.heal(f, RegainReason.EATING); // CraftBukkit
        """);
        source.replace("head EntityHorse/die(DamageSource)", "before EntityHorse/die(DamageSource)/if", """
                // super.die(damagesource); // Moved down
        """);
        source.replace("after EntityHorse/die(DamageSource)/if", "tail EntityHorse/die(DamageSource)", """
                super.die(damagesource); // CraftBukkit
        """);
        source.replace("EntityHorse/n()/call heal", """
                        this.heal(1.0F, RegainReason.REGEN); // CraftBukkit
        """);
        source.insert("after EntityHorse/b(NBTTagCompound)/if [1/5]", """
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
        source.insert("after EntityHorse/a(NBTTagCompound)/if [2/9]", """

                // CraftBukkit start
                if (nbttagcompound.hasKey("Bukkit.MaxDomestication")) {
                    this.maxDomestication = nbttagcompound.getInt("Bukkit.MaxDomestication");
                }
                // CraftBukkit end
        """);
        source.insert("head EntityHorse/b(int)", """
                // CraftBukkit start
                float power;
                if (i >= 90) {
                    power = 1.0F;
                } else {
                    power = 0.4F + 0.4F * (float) i / 90.0F;
                }
                org.bukkit.event.entity.HorseJumpEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callHorseJumpEvent(this, power);
                if (event.isCancelled()) {
                    return;
                }
                // CraftBukkit end
        """);
    }
}
