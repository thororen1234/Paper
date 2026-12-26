package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySlime implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access phys", """

        // Paper start
        import com.destroystokyo.paper.event.entity.SlimeChangeDirectionEvent;
        import com.destroystokyo.paper.event.entity.SlimeSwimEvent;
        import com.destroystokyo.paper.event.entity.SlimeTargetLivingEntityEvent;
        import com.destroystokyo.paper.event.entity.SlimeWanderEvent;
        import org.bukkit.entity.LivingEntity;
        import org.bukkit.entity.Slime;
        // Paper end
        // CraftBukkit start
        import java.util.ArrayList;
        import java.util.List;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.entity.EntityTransformEvent;
        import org.bukkit.event.entity.SlimeSplitEvent;
        // CraftBukkit end
        """);
        source.insert("before EntitySlime/saveData(NBTTagCompound)/minus", """
                nbttagcompound.setBoolean("Paper.canWander", this.canWander); // Paper
        """);
        source.insert("after EntitySlime/loadData(NBTTagCompound)/call loadData", """
                // Paper start - check exists before loading or this will be loaded as false
                if (nbttagcompound.hasKey("Paper.canWander")) {
                    this.canWander = nbttagcompound.getBoolean("Paper.canWander");
                }
                // Paper end
        """);
        source.replace("head EntitySlime/getEntityType()/block", "tail EntitySlime/getEntityType()", """
                return (EntityTypes<? extends EntitySlime>) super.getEntityType(); // CraftBukkit - decompile error
        """);
        source.insert("before EntitySlime/die()/l", """
                    // CraftBukkit start
                    SlimeSplitEvent event = new SlimeSplitEvent((org.bukkit.entity.Slime) this.getBukkitEntity(), k);
                    this.world.getServer().getPluginManager().callEvent(event);

                    if (!event.isCancelled() && event.getCount() > 0) {
                        k = event.getCount();
                    } else {
                        super.die();
                        return;
                    }
                    List<EntityLiving> slimes = new ArrayList<>(j);
                    // CraftBukkit end

        """);
        source.insert("before EntitySlime/die()/call setCustomName", """
                        entityslime.aware = this.aware; // Paper
        """);
        source.replace("after EntitySlime/die()/call locX", "after EntitySlime/die()/call addEntity", """
                        slimes.add(entityslime); // CraftBukkit
        """);
        source.insert("after EntitySlime/die()/for_loop", """

                    // CraftBukkit start
                    if (CraftEventFactory.callEntityTransformEvent(this, slimes, EntityTransformEvent.TransformReason.SPLIT).isCancelled()) {
                        return;
                    }
                    for (EntityLiving living : slimes) {
                        this.world.addEntity(living, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.SLIME_SPLIT); // CraftBukkit - SpawnReason
                    }
                    // CraftBukkit end
        """);
        source.replace("EntitySlime/c(EntityTypes<EntitySlime>, GeneratorAccess, EnumMobSpawn, BlockPosition, Random)/flag", """
                    boolean flag = generatoraccess.getMinecraftWorld().paperConfig.allChunksAreSlimeChunks || SeededRandom.a(chunkcoordintpair.x, chunkcoordintpair.z, ((GeneratorAccessSeed) generatoraccess).getSeed(), generatoraccess.getMinecraftWorld().spigotConfig.slimeSeed).nextInt(10) == 0; // Spigot // Paper
        """);
        source.replace("head EntitySlime/PathfinderGoalSlimeIdle/a()/block", "tail EntitySlime/PathfinderGoalSlimeIdle/a()", """
                    return !this.a.isPassenger() && this.a.canWander && new SlimeWanderEvent((Slime) this.a.getBukkitEntity()).callEvent(); // Paper
        """);
        source.replace("head EntitySlime/PathfinderGoalSlimeRandomJump/a()/block", "tail EntitySlime/PathfinderGoalSlimeRandomJump/a()", """
                    return (this.a.isInWater() || this.a.aQ()) && this.a.getControllerMove() instanceof EntitySlime.ControllerMoveSlime && this.a.canWander && new SlimeSwimEvent((Slime) this.a.getBukkitEntity()).callEvent(); // Paper
        """);
        source.replace("head EntitySlime/PathfinderGoalSlimeRandomDirection/a()/block", "tail EntitySlime/PathfinderGoalSlimeRandomDirection/a()", """
                    return this.a.getGoalTarget() == null && (this.a.onGround || this.a.isInWater() || this.a.aQ() || this.a.hasEffect(MobEffects.LEVITATION)) && this.a.getControllerMove() instanceof EntitySlime.ControllerMoveSlime && this.a.canWander; // Paper - add canWander
        """);
        source.replace("after EntitySlime/PathfinderGoalSlimeRandomDirection/e()/plus", "tail EntitySlime/PathfinderGoalSlimeRandomDirection/e()/block [2/2]", """
                        // Paper start
                        SlimeChangeDirectionEvent event = new SlimeChangeDirectionEvent((Slime) this.a.getBukkitEntity(), (float) this.a.getRandom().nextInt(360));
                        if (!this.a.canWander || !event.callEvent()) return;
                        this.b = event.getNewYaw();
                        // Paper end
        """);
        source.replace("before EntitySlime/PathfinderGoalSlimeNearestPlayer/a()/return", "tail EntitySlime/PathfinderGoalSlimeNearestPlayer/a()", """
                    // Paper start
                    if (entityliving == null || !entityliving.isAlive()) {
                        return false;
                    }
                    if (entityliving instanceof EntityHuman && ((EntityHuman) entityliving).abilities.isInvulnerable) {
                        return false;
                    }
                    return this.a.getControllerMove() instanceof EntitySlime.ControllerMoveSlime && this.a.canWander && new SlimeTargetLivingEntityEvent((Slime) this.a.getBukkitEntity(), (LivingEntity) entityliving.getBukkitEntity()).callEvent();
                    // Paper end
        """);
        source.replace("before EntitySlime/PathfinderGoalSlimeNearestPlayer/b()/return", "tail EntitySlime/PathfinderGoalSlimeNearestPlayer/b()", """
                    // Paper start
                    if (entityliving == null || !entityliving.isAlive()) {
                        return false;
                    }
                    if (entityliving instanceof EntityHuman && ((EntityHuman) entityliving).abilities.isInvulnerable) {
                        return false;
                    }
                    return --this.b > 0 && this.a.canWander && new SlimeTargetLivingEntityEvent((Slime) this.a.getBukkitEntity(), (LivingEntity) entityliving.getBukkitEntity()).callEvent();
                    // Paper end
        """);
        source.insert("tail EntitySlime/PathfinderGoalSlimeNearestPlayer", """

                // Paper start - clear timer and target when goal resets
                public void d() {
                    this.b = 0;
                    this.a.setGoalTarget(null);
                }
                // Paper end
        """);
        source.insert("tail EntitySlime", """

            // Paper start
            private boolean canWander = true;
            public boolean canWander() {
                return canWander;
            }

            public void setWander(boolean canWander) {
                this.canWander = canWander;
            }
            // Paper end
        """);
    }
}
