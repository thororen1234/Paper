package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Fox implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head Fox/dropAllDeathLoot(DamageSource)", "after Fox/dropAllDeathLoot(DamageSource)/itemstack", """
            // Paper start - Cancellable death event
            protected org.bukkit.event.entity.EntityDeathEvent dropAllDeathLoot(DamageSource source) {
                ItemStack itemstack = this.getItemBySlot(EquipmentSlot.MAINHAND).copy(); // Paper - modified by supercall

                org.bukkit.event.entity.EntityDeathEvent deathEvent = super.dropAllDeathLoot(source);

                // Below is code to drop

                if (deathEvent == null || deathEvent.isCancelled()) {
                    return deathEvent;
                }
                // Paper end
        """);
        source.replace("before Fox/dropAllDeathLoot(DamageSource)/call dropAllDeathLoot", "tail Fox/dropAllDeathLoot(DamageSource)", """
                return deathEvent; // Paper
        """);
        source.replace("after Fox/FoxBreedGoal/breed()/greater_than", "after Fox/FoxBreedGoal/breed()/new ExperienceOrb", """
                                this.level.addFreshEntity(new ExperienceOrb(this.level, this.animal.getX(), this.animal.getY(), this.animal.getZ(), experience, org.bukkit.entity.ExperienceOrb.SpawnReason.BREED, entityplayer, entityfox)); // Paper
        """);
    }
}
