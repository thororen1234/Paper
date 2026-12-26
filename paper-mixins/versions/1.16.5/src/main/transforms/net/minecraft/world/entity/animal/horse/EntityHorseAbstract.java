package io.papermc.paper.transforms.net.minecraft.world.entity.animal.horse;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityHorseAbstract implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityHorseAbstract", """
        import org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason; // CraftBukkit

        """);
        source.insert("after EntityHorseAbstract/bv", """
            public int maxDomestication = 100; // CraftBukkit - store max domestication value
        """);
        source.replace("head EntityHorseAbstract/isCollidable()", "head EntityHorseAbstract/isCollidable()/block", """
            public boolean isCollidable(boolean ignoreClimbing) { // Paper
        """);
        source.replace("EntityHorseAbstract/loadChest()/assignment", """
                this.inventoryChest = new InventorySubcontainer(this.getChestSlots(), (org.bukkit.entity.AbstractHorse) this.getBukkitEntity()); // CraftBukkit
        """);
        source.replace("head EntityHorseAbstract/getMaxDomestication()", "tail EntityHorseAbstract/getMaxDomestication()", """
                return this.maxDomestication; // CraftBukkit - return stored max domestication instead of 100
        """);
        source.replace("EntityHorseAbstract/c(EntityHuman, ItemStack)/call heal", """
                    this.heal(f, RegainReason.EATING); // CraftBukkit
        """);
        source.replace("EntityHorseAbstract/movementTick()/call heal", """
                        this.heal(1.0F, RegainReason.REGEN); // CraftBukkit
        """);
        source.insert("after EntityHorseAbstract/saveData(NBTTagCompound)/if [1/2]", """
                nbttagcompound.setInt("Bukkit.MaxDomestication", this.maxDomestication); // CraftBukkit
        """);
        source.insert("after EntityHorseAbstract/loadData(NBTTagCompound)/if [2/4]", """
                // CraftBukkit start
                if (nbttagcompound.hasKey("Bukkit.MaxDomestication")) {
                    this.maxDomestication = nbttagcompound.getInt("Bukkit.MaxDomestication");
                }
                // CraftBukkit end
        """);
        source.insert("after EntityHorseAbstract/b(int)/i", """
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
        source.replace("head EntityHorseAbstract/getRidingPassenger()/block", "tail EntityHorseAbstract/getRidingPassenger()", """
                return this.passengers.isEmpty() ? null : (Entity) this.passengers.get(0); // Paper - do not copy list
        """);
    }
}
