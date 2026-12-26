package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Animal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Animal/loveCause", "    public @Nullable ItemStack breedItem; // CraftBukkit - Add breedItem variable\n");
        source.replace("Animal/actuallyHurt(ServerLevel, DamageSource, float)/dmg", """
            // CraftBukkit start - void -> boolean
            public boolean actuallyHurt(final ServerLevel level, final DamageSource source, final float dmg, final org.bukkit.event.entity.EntityDamageEvent event) {
                boolean damageResult = super.actuallyHurt(level, source, dmg, event);
                if (!damageResult) return false;
        """);
        source.replace("Animal/actuallyHurt(ServerLevel, DamageSource, float)/call actuallyHurt", """
                return true;
                // CraftBukkit end
        """);
        source.insert("after Animal/mobInteract(Player, InteractionHand)/call canFallInLove", """
                        final ItemStack breedCopy = itemStack.copy(); // Paper - Fix EntityBreedEvent copying
        """);
        source.replace("Animal/mobInteract(Player, InteractionHand)/call setInLove", """
                        this.setInLove(serverPlayer, breedCopy); // Paper - Fix EntityBreedEvent copying
        """);
        source.insert("before Animal/setInLove(Player)", "    @Deprecated @io.papermc.paper.annotation.DoNotUse // Paper - Fix EntityBreedEvent copying\n");
        source.replace("Animal/setInLove(Player)/access inLove", """
                // Paper start - Fix EntityBreedEvent copying
                this.setInLove(player, null);
            }

            public void setInLove(final @Nullable Player player, final @Nullable ItemStack breedItemCopy) {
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
        source.replace("before Animal/spawnChildFromBreeding(ServerLevel, Animal)/call finalizeSpawnChildFromBreeding", "after Animal/spawnChildFromBreeding(ServerLevel, Animal)/call addFreshEntityWithPassengers", """
                    // CraftBukkit start - Call EntityBreedEvent
                    ServerPlayer breeder = Optional.ofNullable(this.getLoveCause()).or(() -> Optional.ofNullable(partner.getLoveCause())).orElse(null);
                    int experience = this.getRandom().nextInt(7) + 1;
                    org.bukkit.event.entity.EntityBreedEvent entityBreedEvent = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityBreedEvent(offspring, this, partner, breeder, this.breedItem, experience);
                    if (entityBreedEvent.isCancelled()) {
                        this.resetLove();
                        partner.resetLove();
                        return;
                    }
                    experience = entityBreedEvent.getExperience();

                    this.finalizeSpawnChildFromBreeding(level, partner, offspring, experience);
                    level.addFreshEntityWithPassengers(offspring, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.BREEDING);
                    // CraftBukkit end - Call EntityBreedEvent
        """);
        source.replace("Animal/finalizeSpawnChildFromBreeding(ServerLevel, Animal, AgeableMob)/call ifPresent", """
                // CraftBukkit start - Call EntityBreedEvent
                this.finalizeSpawnChildFromBreeding(level, partner, offspring, this.getRandom().nextInt(7) + 1);
            }

            public void finalizeSpawnChildFromBreeding(final ServerLevel level, final Animal partner, final @Nullable AgeableMob offspring, final int experience) {
                // CraftBukkit end - Call EntityBreedEvent
                // Paper start - Call EntityBreedEvent
                ServerPlayer player = this.getLoveCause();
                if (player == null) player = partner.getLoveCause();
                if (player != null) {
                    // Paper end - Call EntityBreedEvent
                    player.awardStat(Stats.ANIMALS_BRED);
                    CriteriaTriggers.BRED_ANIMALS.trigger(player, this, partner, offspring);
                } // Paper - Call EntityBreedEvent
        """);
        source.replace("before Animal/finalizeSpawnChildFromBreeding(ServerLevel, Animal, AgeableMob)/call get", "after Animal/finalizeSpawnChildFromBreeding(ServerLevel, Animal, AgeableMob)/call getX", """
                if (experience > 0 && level.getGameRules().get(GameRules.MOB_DROPS)) { // Paper - Call EntityBreedEvent
                    level.addFreshEntity(new ExperienceOrb(level, this.position(), Vec3.ZERO, experience, org.bukkit.entity.ExperienceOrb.SpawnReason.BREED, player, offspring)); // Paper - Call EntityBreedEvent, add spawn context
        """);
    }
}
