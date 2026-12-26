package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityFox implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.15.2 {
        source.replace("before EntityFox/eE()/access FIRST_TRUSTED_PLAYER", "before EntityFox/eE()/return", """
                list.add((this.datawatcher.get(EntityFox.FIRST_TRUSTED_PLAYER)).orElse(null)); // CraftBukkit - decompile error
                list.add((this.datawatcher.get(EntityFox.SECOND_TRUSTED_PLAYER)).orElse(null)); // CraftBukkit - decompile error
        """);
        //?} else {
        /*source.replace("before EntityFox/ek()/access bB", "before EntityFox/ek()/return", """
                list.add(((Optional<UUID>) this.datawatcher.get(EntityFox.bB)).orElse(null)); // CraftBukkit - decompile error
                list.add(((Optional<UUID>) this.datawatcher.get(EntityFox.bC)).orElse(null)); // CraftBukkit - decompile error
        """);
        *///?}
        source.replace("before EntityFox/a(EntityItem)/call g", "before EntityFox/a(EntityItem)/i", """
                if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityPickupItemEvent(this, entityitem, itemstack.getCount() - 1, !this.g(itemstack)).isCancelled()) { // CraftBukkit - call EntityPickupItemEvent
        """);
        source.replace("head EntityFox/d(DamageSource)", "after EntityFox/d(DamageSource)/itemstack", """
            protected org.bukkit.event.entity.EntityDeathEvent d(DamageSource damagesource) { // Paper
                ItemStack itemstack = this.getEquipment(EnumItemSlot.MAINHAND).cloneItemStack(); // Paper

                // Paper start - Cancellable death event
                org.bukkit.event.entity.EntityDeathEvent deathEvent = super.d(damagesource);

                // Below is code to drop

                if (deathEvent == null || deathEvent.isCancelled()) {
                    return deathEvent;
                }
                // Paper end
        """);
        source.replace("before EntityFox/d(DamageSource)/call d", "tail EntityFox/d(DamageSource)", """
                return deathEvent; // Paper
        """);
        source.insert("before EntityFox/f/m()/j", """
                            // CraftBukkit start - call EntityChangeBlockEvent
                            if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(EntityFox.this, this.e, iblockdata.set(BlockSweetBerryBush.a, 1)).isCancelled()) {
                                return;
                            }
                            // CraftBukkit end
        """);
        source.replace("head EntityFox/r/<init>()", "before EntityFox/r/<init>()/call a", """
                    super(); // CraftBukkit - decompile error
        """);
        source.replace("head EntityFox/t/<init>()", "after EntityFox/t/<init>()/call super", """
                    super(); // CraftBukkit - decompile error
        """);
        source.replace("before EntityFox/a/<init>(Class, boolean, boolean, Predicate)", "head EntityFox/a/<init>(Class, boolean, boolean, Predicate)", """
                public a(Class oclass, boolean flag, boolean flag1, Predicate<EntityLiving> predicate) { // CraftBukkit - decompile error
        """);
        source.replace("after EntityFox/a/c()/modifiers", "after EntityFox/a/c()/call setGoalTarget", """
                    EntityFox.this.setGoalTarget(this.j, org.bukkit.event.entity.EntityTargetEvent.TargetReason.TARGET_ATTACKED_OWNER, true); // CraftBukkit
        """);
        source.insert("after EntityFox/e/g()/if [3/5]", """
                        // CraftBukkit start - call EntityBreedEvent
                        int experience = this.animal.getRandom().nextInt(7) + 1;
                        org.bukkit.event.entity.EntityBreedEvent entityBreedEvent = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityBreedEvent(entityfox, animal, partner, entityplayer, this.animal.breedItem, experience);
                        if (entityBreedEvent.isCancelled()) {
                            return;
                        }
                        experience = entityBreedEvent.getExperience();
                        // CraftBukkit end
        """);
        source.replace("after EntityFox/e/g()/float_literal", "before EntityFox/e/g()/call broadcastEntityEffect", """
                        this.b.addEntity(entityfox, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.BREEDING); // CraftBukkit - added SpawnReason
        """);
        source.replace("EntityFox/e/g()/plus",
        //? if >= 1.15.2 {
            """
                            // CraftBukkit start - use event experience
                            if (experience > 0) {
                                this.b.addEntity(new EntityExperienceOrb(this.b, this.animal.locX(), this.animal.locY(), this.animal.locZ(), experience));
                            }
                            // CraftBukkit end
        """);
        //?} else {
        /*    """
                            // CraftBukkit start - use event experience
                            if (experience > 0) {
                                this.b.addEntity(new EntityExperienceOrb(this.b, this.animal.locX, this.animal.locY, this.animal.locZ, experience));
                            }
                            // CraftBukkit end
        """);
        *///?}
    }
}
