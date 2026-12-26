package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ZombifiedPiglin implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ZombifiedPiglin/ticksUntilNextAlert", """
            private HurtByTargetGoal pathfinderGoalHurtByTarget; // Paper - fix PigZombieAngerEvent cancellation
        """);
        source.replace("ZombifiedPiglin/addBehaviourGoals()/call setAlertOthers", """
                this.targetSelector.addGoal(1, this.pathfinderGoalHurtByTarget = (new HurtByTargetGoal(this)).setAlertOthers()); // Paper - fix PigZombieAngerEvent cancellation
        """);
        source.replace("before ZombifiedPiglin/alertOthers()/call setTarget", "tail ZombifiedPiglin/alertOthers()", """
                    .forEach(zombifiedPiglin -> zombifiedPiglin.setTarget(this.getTarget(), org.bukkit.event.entity.EntityTargetEvent.TargetReason.TARGET_ATTACKED_NEARBY_ENTITY, true)); // CraftBukkit
        """);
        source.replace("head ZombifiedPiglin/setTarget(LivingEntity)", "after ZombifiedPiglin/setTarget(LivingEntity)/modifiers", """
            public boolean setTarget(@Nullable LivingEntity livingEntity, org.bukkit.event.entity.EntityTargetEvent.TargetReason reason, boolean fireEvent) { // CraftBukkit - signature
        """);
        source.replace("before ZombifiedPiglin/setTarget(LivingEntity)/use super", "tail ZombifiedPiglin/setTarget(LivingEntity)", """
                return super.setTarget(livingEntity, reason, fireEvent); // CraftBukkit
        """);
        source.replace("head ZombifiedPiglin/startPersistentAngerTimer()/block", "tail ZombifiedPiglin/startPersistentAngerTimer()", """
                // CraftBukkit start
                net.minecraft.world.entity.Entity entity = ((ServerLevel) this.level()).getEntity(this.getPersistentAngerTarget());
                org.bukkit.event.entity.PigZombieAngerEvent event = new org.bukkit.event.entity.PigZombieAngerEvent((org.bukkit.entity.PigZombie) this.getBukkitEntity(), (entity == null) ? null : entity.getBukkitEntity(), ZombifiedPiglin.PERSISTENT_ANGER_TIME.sample(this.random));
                this.level().getCraftServer().getPluginManager().callEvent(event);
                if (event.isCancelled()) {
                    this.setPersistentAngerTarget(null);
                    this.pathfinderGoalHurtByTarget.stop(); // Paper - fix PigZombieAngerEvent cancellation
                    return;
                }
                this.setRemainingPersistentAngerTime(event.getNewAnger());
                // CraftBukkit end
        """);
    }
}
