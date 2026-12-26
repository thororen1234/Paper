package io.papermc.paper.transforms.net.minecraft.world.entity.animal.equine;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractHorse implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after AbstractHorse/owner", "    public int maxDomestication = 100; // CraftBukkit - store max domestication value\n");
        source.replace("AbstractHorse/isPushable()/primitive_type", """
            public boolean isCollidable(boolean ignoreClimbing) { // Paper - Climbing should not bypass cramming gamerule
        """);
        source.replace("AbstractHorse/createInventory()/call getInventorySize", """
                this.inventory = new SimpleContainer(this.getInventorySize(), (org.bukkit.entity.AbstractHorse) this.getBukkitEntity()); // CraftBukkit
        """);
        source.replace("AbstractHorse/getMaxTemper()/return", "        return this.maxDomestication; // CraftBukkit - return stored max domestication instead\n");
        source.replace("AbstractHorse/handleEating(Player, ItemStack)/call setInLove [1/2]", """
                        this.setInLove(player, itemStack.copy()); // Paper - Fix EntityBreedEvent copying
        """);
        source.replace("AbstractHorse/handleEating(Player, ItemStack)/call setInLove [2/2]", """
                        this.setInLove(player, itemStack.copy()); // Paper - Fix EntityBreedEvent copying
        """);
        if (source.version().equals("26.3")) {
            source.replace("AbstractHorse/handleEating(Player, ItemStack)/call heal", """
                        this.heal(heal, org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.EATING); // CraftBukkit
            """);
            source.replace("AbstractHorse/aiStep()/call heal", """
                            this.heal(1.0F, org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.REGEN); // CraftBukkit
            """);
        } else {
            source.replace("AbstractHorse/handleEating(Player, ItemStack)/call healNaturally", """
                        this.healNaturally(heal, org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.EATING); // CraftBukkit
            """);
            source.replace("AbstractHorse/aiStep()/call healNaturally", """
                            this.healNaturally(1.0F, org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.REGEN); // CraftBukkit
            """);
        }
        source.insert("before AbstractHorse/mobInteract(Player, InteractionHand)", """
            // Paper start - Horse API
            public void setMouthOpen(boolean open) {
                this.setFlag(FLAG_OPEN_MOUTH, open);
            }

            public boolean isMouthOpen() {
                return this.getFlag(FLAG_OPEN_MOUTH);
            }
            // Paper end - Horse API

        """);
        source.insert("after AbstractHorse/addAdditionalSaveData(ValueOutput)/call store", """
                output.putInt("Bukkit.MaxDomestication", this.maxDomestication); // Paper - max domestication
        """);
        source.insert("after AbstractHorse/readAdditionalSaveData(ValueInput)/call level", """
                this.maxDomestication = input.getIntOr("Bukkit.MaxDomestication", this instanceof Llama ? 30 : 100); // Paper - max domestication
        """);
        source.insert("before AbstractHorse/handleStartJump(int)/access allowStandSliding", """
                // CraftBukkit start
                float power;
                if (jumpScale >= 90) {
                    power = 1.0F;
                } else {
                    power = 0.4F + 0.4F * (float) jumpScale / 90.0F;
                }
                if (!org.bukkit.craftbukkit.event.CraftEventFactory.callHorseJumpEvent(this, power)) {
                    return;
                }
                // CraftBukkit end
        """);
    }
}
