package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityPigZombie implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after EntityPigZombie/bt", """
            private PathfinderGoalHurtByTarget pathfinderGoalHurtByTarget; // Paper
        """);
        source.replace("EntityPigZombie/m()/new_array", """
                this.targetSelector.a(1, pathfinderGoalHurtByTarget = new PathfinderGoalHurtByTarget(this).a(new Class[0])); // CraftBukkit - decompile error // Paper - assign field
        """);
        source.replace("EntityPigZombie/eZ()/call setGoalTarget", """
                    entitypigzombie.setGoalTarget(this.getGoalTarget(), org.bukkit.event.entity.EntityTargetEvent.TargetReason.TARGET_ATTACKED_NEARBY_ENTITY, true); // CraftBukkit
        """);
        source.replace("head EntityPigZombie/setGoalTarget(EntityLiving)", "after EntityPigZombie/setGoalTarget(EntityLiving)/modifiers", """
            public boolean setGoalTarget(@Nullable EntityLiving entityliving, org.bukkit.event.entity.EntityTargetEvent.TargetReason reason, boolean fireEvent) { // CraftBukkit - signature
        """);
        source.replace("before EntityPigZombie/setGoalTarget(EntityLiving)/call setGoalTarget", "tail EntityPigZombie/setGoalTarget(EntityLiving)", """
                return super.setGoalTarget(entityliving, reason, fireEvent); // CraftBukkit
        """);
        source.replace("head EntityPigZombie/anger()/block", "tail EntityPigZombie/anger()", """
                // CraftBukkit start
                Entity entity = ((WorldServer) this.world).getEntity(getAngerTarget());
                org.bukkit.event.entity.PigZombieAngerEvent event = new org.bukkit.event.entity.PigZombieAngerEvent((org.bukkit.entity.PigZombie) this.getBukkitEntity(), (entity == null) ? null : entity.getBukkitEntity(), EntityPigZombie.bp.a(this.random));
                this.world.getServer().getPluginManager().callEvent(event);
                if (event.isCancelled()) {
                    this.setAngerTarget(null);
                    pathfinderGoalHurtByTarget.onTaskResetObfHelper(); // Paper - clear goalTargets to fix cancellation
                    return;
                }
                this.setAnger(event.getNewAnger());
                // CraftBukkit end
        """);
    }
}
