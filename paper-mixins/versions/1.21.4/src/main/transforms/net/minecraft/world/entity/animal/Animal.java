package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Animal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Animal/use UUID", """
            public ItemStack breedItem; // CraftBukkit - Add breedItem variable
        """);
        source.replace("head Animal/actuallyHurt(ServerLevel, DamageSource, float)", "after Animal/actuallyHurt(ServerLevel, DamageSource, float)/level", """
            // CraftBukkit start - void -> boolean
            public boolean actuallyHurt(ServerLevel level, DamageSource damageSource, float amount, org.bukkit.event.entity.EntityDamageEvent event) {
                boolean damageResult = super.actuallyHurt(level, damageSource, amount, event);
                if (!damageResult) return false;
        """);
        source.replace("before Animal/actuallyHurt(ServerLevel, DamageSource, float)/use level", "tail Animal/actuallyHurt(ServerLevel, DamageSource, float)", """
                return true;
                // CraftBukkit end
        """);
        source.insert("after Animal/mobInteract(Player, InteractionHand)/equal_to", """
                        final ItemStack breedCopy = itemInHand.copy(); // Paper - Fix EntityBreedEvent copying
        """);
        source.replace("Animal/mobInteract(Player, InteractionHand)/call setInLove", """
                        this.setInLove(player, breedCopy); // Paper - Fix EntityBreedEvent copying
        """);
        source.insert("before Animal/setInLove(Player)", """
            @Deprecated @io.papermc.paper.annotation.DoNotUse // Paper - Fix EntityBreedEvent copying
        """);
        source.replace("head Animal/setInLove(Player)", "after Animal/setInLove(Player)/access inLove", """
                // Paper start - Fix EntityBreedEvent copying
                this.setInLove(player, null);
            }
            public void setInLove(@Nullable Player player, @Nullable ItemStack breedItemCopy) {
                if (breedItemCopy != null) this.breedItem = breedItemCopy;
                // Paper end - Fix EntityBreedEvent copying
                // CraftBukkit start
                org.bukkit.event.entity.EntityEnterLoveModeEvent entityEnterLoveModeEvent = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityEnterLoveModeEvent(player, this, 600);
                if (entityEnterLoveModeEvent.isCancelled()) {
                    this.breedItem = null; // Paper - Fix EntityBreedEvent copying; clear if cancelled
                    return;
                }
                this.inLove = entityEnterLoveModeEvent.getTicksInLove();
                // CraftBukkit end
        """);
        source.insert("after Animal/setInLove(Player)/if", """
                // Paper - Fix EntityBreedEvent copying; set breed item in better place
        """);
        source.replace("before Animal/spawnChildFromBreeding(ServerLevel, Animal)/call finalizeSpawnChildFromBreeding", "after Animal/spawnChildFromBreeding(ServerLevel, Animal)/call addFreshEntityWithPassengers", """
                    // CraftBukkit start - call EntityBreedEvent
                    ServerPlayer breeder = Optional.ofNullable(this.getLoveCause()).or(() -> Optional.ofNullable(mate.getLoveCause())).orElse(null);
                    int experience = this.getRandom().nextInt(7) + 1;
                    org.bukkit.event.entity.EntityBreedEvent entityBreedEvent = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityBreedEvent(breedOffspring, this, mate, breeder, this.breedItem, experience);
                    if (entityBreedEvent.isCancelled()) {
                        return;
                    }
                    experience = entityBreedEvent.getExperience();
                    this.finalizeSpawnChildFromBreeding(level, mate, breedOffspring, experience);
                    level.addFreshEntityWithPassengers(breedOffspring, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.BREEDING);
                    // CraftBukkit end
        """);
        source.replace("head Animal/finalizeSpawnChildFromBreeding(ServerLevel, Animal, AgeableMob)", "after Animal/finalizeSpawnChildFromBreeding(ServerLevel, Animal, AgeableMob)/player", """
                // CraftBukkit start
                this.finalizeSpawnChildFromBreeding(level, animal, baby, this.getRandom().nextInt(7) + 1);
            }
            public void finalizeSpawnChildFromBreeding(ServerLevel level, Animal animal, @Nullable AgeableMob baby, int experience) {
                // CraftBukkit end
                // Paper start
                ServerPlayer player = this.getLoveCause();
                if (player == null) player = animal.getLoveCause();
                if (player != null) {
                    // Paper end
        """);
        source.replace("after Animal/finalizeSpawnChildFromBreeding(ServerLevel, Animal, AgeableMob)/use baby", "after Animal/finalizeSpawnChildFromBreeding(ServerLevel, Animal, AgeableMob)/call ifPresent", """
                } // Paper
        """);
        source.replace("Animal/finalizeSpawnChildFromBreeding(ServerLevel, Animal, AgeableMob)/plus", """
                    // CraftBukkit start - use event experience
                    if (experience > 0) {
                        level.addFreshEntity(new ExperienceOrb(level, this.getX(), this.getY(), this.getZ(), experience, org.bukkit.entity.ExperienceOrb.SpawnReason.BREED, player, baby)); // Paper
                    }
                    // CraftBukkit end
        """);
    }
}
