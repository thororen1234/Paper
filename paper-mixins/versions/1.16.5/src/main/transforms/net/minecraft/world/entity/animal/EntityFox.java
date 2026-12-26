package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityFox implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before EntityFox/fa()/access FIRST_TRUSTED_PLAYER", "before EntityFox/fa()/return", """
                list.add((this.datawatcher.get(EntityFox.FIRST_TRUSTED_PLAYER)).orElse(null)); // CraftBukkit - decompile error
                list.add((this.datawatcher.get(EntityFox.SECOND_TRUSTED_PLAYER)).orElse(null)); // CraftBukkit - decompile error
        """);
        source.replace("before EntityFox/b(EntityItem)/call canPickup", "before EntityFox/b(EntityItem)/i", """
                if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityPickupItemEvent(this, entityitem, itemstack.getCount() - 1, !this.canPickup(itemstack)).isCancelled()) { // CraftBukkit - call EntityPickupItemEvent
                    itemstack = entityitem.getItemStack(); // CraftBukkit - update ItemStack from event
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
        source.insert("before EntityFox/f/n()/j", """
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
        source.insert("after EntityFox/e/g()/if [3/5]", """
                        // CraftBukkit start - call EntityBreedEvent
                        entityfox.setAgeRaw(-24000);
                        entityfox.setPositionRotation(this.animal.locX(), this.animal.locY(), this.animal.locZ(), 0.0F, 0.0F);
                        int experience = this.animal.getRandom().nextInt(7) + 1;
                        org.bukkit.event.entity.EntityBreedEvent entityBreedEvent = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityBreedEvent(entityfox, animal, partner, entityplayer, this.animal.breedItem, experience);
                        if (entityBreedEvent.isCancelled()) {
                            return;
                        }
                        experience = entityBreedEvent.getExperience();
                        // CraftBukkit end
        """);
        source.replace("before EntityFox/e/g()/int_literal [3/5]", "after EntityFox/e/g()/call addAllEntities", """
                        worldserver.addAllEntities(entityfox, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.BREEDING); // CraftBukkit - added SpawnReason
        """);
        source.replace("EntityFox/e/g()/plus", """
                            // CraftBukkit start - use event experience
                            if (experience > 0) {
                                this.b.addEntity(new EntityExperienceOrb(this.b, this.animal.locX(), this.animal.locY(), this.animal.locZ(), experience, org.bukkit.entity.ExperienceOrb.SpawnReason.BREED, entityplayer, entityfox)); // Paper
                            }
                            // CraftBukkit end
        """);
    }
}
