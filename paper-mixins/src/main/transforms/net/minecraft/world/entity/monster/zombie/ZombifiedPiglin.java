package io.papermc.paper.transforms.net.minecraft.world.entity.monster.zombie;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ZombifiedPiglin implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ZombifiedPiglin/ticksUntilNextAlert", "    private HurtByTargetGoal hurtByTargetGoal; // Paper - fix PigZombieAngerEvent cancellation\n");
        source.replace("ZombifiedPiglin/addBehaviourGoals()/call setAlertOthers", """
                this.targetSelector.addGoal(1, this.hurtByTargetGoal = (new HurtByTargetGoal(this)).setAlertOthers()); // Paper - fix PigZombieAngerEvent cancellation
        """);
        source.replace("ZombifiedPiglin/alertOthers()/call setTarget", """
                    .forEach(other -> other.setTarget(this.getTarget(), org.bukkit.event.entity.EntityTargetEvent.TargetReason.TARGET_ATTACKED_NEARBY_ENTITY)); // CraftBukkit
        """);
        source.replace("ZombifiedPiglin/setTarget(LivingEntity)/target", """
            public boolean setTarget(final @Nullable LivingEntity target, org.bukkit.event.entity.EntityTargetEvent.@Nullable TargetReason reason) { // CraftBukkit - signature
        """);
        source.replace("ZombifiedPiglin/setTarget(LivingEntity)/call setTarget", "        return super.setTarget(target, reason); // CraftBukkit\n");
        source.replace("ZombifiedPiglin/startPersistentAngerTimer()/call sample", """
                // CraftBukkit start
                net.minecraft.world.entity.Entity entity = EntityReference.getLivingEntity(this.getPersistentAngerTarget(), this.level());
                org.bukkit.event.entity.PigZombieAngerEvent event = new org.bukkit.event.entity.PigZombieAngerEvent((org.bukkit.entity.PigZombie) this.getBukkitEntity(), (entity == null) ? null : entity.getBukkitEntity(), PERSISTENT_ANGER_TIME.sample(this.random));
                if (!event.callEvent()) {
                    this.setPersistentAngerTarget(null);
                    this.hurtByTargetGoal.stop();
                    return;
                }
                this.setTimeToRemainAngry(event.getNewAnger());
                // CraftBukkit end
        """);
    }
}
