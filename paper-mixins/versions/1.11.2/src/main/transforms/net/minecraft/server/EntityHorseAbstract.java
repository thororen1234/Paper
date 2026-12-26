package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityHorseAbstract implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        import org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason; // CraftBukkit
        """);
        source.insert("after EntityHorseAbstract/bF", """
            public int maxDomestication = 100; // CraftBukkit - store max domestication value
        """);
        source.replace("head EntityHorseAbstract/a(EntityHuman)", "tail EntityHorseAbstract/a(EntityHuman)", """
                return world.paperConfig.allowLeashingUndeadHorse ? super.a(entityhuman) : super.a(entityhuman) && this.getMonsterType() != EnumMonsterType.UNDEAD; // Paper
        """);
        source.replace("before EntityHorseAbstract/dx()", "head EntityHorseAbstract/dx()", """
            public void dx() { // PAIL: protected-> public, rename
        """);
        source.replace("EntityHorseAbstract/dx()/call di", """
                this.inventoryChest = new InventoryHorseChest("HorseChest", this.di(), this); // CraftBukkit
        """);
        source.replace("head EntityHorseAbstract/getMaxDomestication()", "tail EntityHorseAbstract/getMaxDomestication()", """
                return this.maxDomestication; // CraftBukkit - return stored max domestication instead of 100
        """);
        source.replace("EntityHorseAbstract/b(EntityHuman, ItemStack)/call heal", """
                    this.heal(f, RegainReason.EATING); // CraftBukkit
        """);
        source.replace("head EntityHorseAbstract/die(DamageSource)", "after EntityHorseAbstract/die(DamageSource)/call die", """
                // super.die(damagesource); // Moved down
        """);
        source.insert("tail EntityHorseAbstract/die(DamageSource)", """
                super.die(damagesource); // CraftBukkit
        """);
        source.replace("EntityHorseAbstract/n()/call heal", """
                        this.heal(1.0F, RegainReason.REGEN); // CraftBukkit
        """);
        source.insert("after EntityHorseAbstract/b(NBTTagCompound)/if [1/2]", """
                nbttagcompound.setInt("Bukkit.MaxDomestication", this.maxDomestication); // CraftBukkit
        """);
        source.insert("after EntityHorseAbstract/a(NBTTagCompound)/if [2/5]", """
                // CraftBukkit start
                if (nbttagcompound.hasKey("Bukkit.MaxDomestication")) {
                    this.maxDomestication = nbttagcompound.getInt("Bukkit.MaxDomestication");
                }
                // CraftBukkit end
        """);
        source.insert("head EntityHorseAbstract/b(int)", """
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
