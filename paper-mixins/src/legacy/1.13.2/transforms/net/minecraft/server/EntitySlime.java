package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySlime implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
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
        source.insert("tail EntitySlime/b(NBTTagCompound)", """
                nbttagcompound.setBoolean("Paper.canWander", this.canWander); // Paper
        """);
        source.insert("tail EntitySlime/a(NBTTagCompound)", """
                // Paper start - check exists before loading or this will be loaded as false
                if (nbttagcompound.hasKey("Paper.canWander")) {
                    this.canWander = nbttagcompound.getBoolean("Paper.canWander");
                }
                // Paper end
        """);
        //? if >= 1.14.4 {
        source.replace("head EntitySlime/getEntityType()/block", "tail EntitySlime/getEntityType()", """
                return (EntityTypes<? extends EntitySlime>) super.getEntityType(); // CraftBukkit - decompile error
        """);
        //?} else {
        /*source.replace("head EntitySlime/P()", "tail EntitySlime/P()", """
                return (EntityTypes<? extends EntitySlime>) super.P(); // CraftBukkit - decompile error
        """);
        *///?}
        source.insert("after EntitySlime/die()/j", """

                    // CraftBukkit start
                    SlimeSplitEvent event = new SlimeSplitEvent((org.bukkit.entity.Slime) this.getBukkitEntity(), j);
                    this.world.getServer().getPluginManager().callEvent(event);

                    if (!event.isCancelled() && event.getCount() > 0) {
                        j = event.getCount();
                    } else {
                        super.die();
                        return;
                    }
                    List<EntityLiving> slimes = new ArrayList<>(j);
                    // CraftBukkit end
        """);
        source.replace(
            //? if >= 1.15.2 {
            "after EntitySlime/die()/call locX", "after EntitySlime/die()/call addEntity",
            //?} else {
            /*"after EntitySlime/die()/double_literal", "after EntitySlime/die()/call addEntity",
            *///?}
            """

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
        //? if >= 1.15.2 {
        source.replace("EntitySlime/c(EntityTypes<EntitySlime>, GeneratorAccess, EnumMobSpawn, BlockPosition, Random)/flag", """
                        boolean flag = generatoraccess.getMinecraftWorld().paperConfig.allChunksAreSlimeChunks || SeededRandom.a(chunkcoordintpair.x, chunkcoordintpair.z, generatoraccess.getSeed(), generatoraccess.getMinecraftWorld().spigotConfig.slimeSeed).nextInt(10) == 0; // Spigot // Paper
        """);
        source.replace("head EntitySlime/PathfinderGoalSlimeIdle/a()/block", "tail EntitySlime/PathfinderGoalSlimeIdle/a()", """
                    return !this.a.isPassenger() && this.a.canWander && new SlimeWanderEvent((Slime) this.a.getBukkitEntity()).callEvent(); // Paper
        """);
        source.replace("head EntitySlime/PathfinderGoalSlimeRandomJump/a()/block", "tail EntitySlime/PathfinderGoalSlimeRandomJump/a()", """
                    return (this.a.isInWater() || this.a.aH()) && this.a.getControllerMove() instanceof EntitySlime.ControllerMoveSlime && this.a.canWander && new SlimeSwimEvent((Slime) this.a.getBukkitEntity()).callEvent(); // Paper
        """);
        source.replace("head EntitySlime/PathfinderGoalSlimeRandomDirection/a()/block", "tail EntitySlime/PathfinderGoalSlimeRandomDirection/a()", """
                    return this.a.canWander && this.a.getGoalTarget() == null && (this.a.onGround || this.a.isInWater() || this.a.aH() || this.a.hasEffect(MobEffects.LEVITATION)) && this.a.getControllerMove() instanceof EntitySlime.ControllerMoveSlime;
        """);
        //?} else if >= 1.14.4 {
        /*source.replace("EntitySlime/c(EntityTypes<EntitySlime>, GeneratorAccess, EnumMobSpawn, BlockPosition, Random)/flag", """
                        boolean flag = generatoraccess.getMinecraftWorld().paperConfig.allChunksAreSlimeChunks || SeededRandom.a(chunkcoordintpair.x, chunkcoordintpair.z, generatoraccess.getSeed(), generatoraccess.getMinecraftWorld().spigotConfig.slimeSeed).nextInt(10) == 0; // Spigot // Paper
        """);
        source.replace("head EntitySlime/PathfinderGoalSlimeIdle/a()/block", "tail EntitySlime/PathfinderGoalSlimeIdle/a()", """
                    return !this.a.isPassenger() && this.a.canWander && new SlimeWanderEvent((Slime) this.a.getBukkitEntity()).callEvent(); // Paper
        """);
        source.replace("head EntitySlime/PathfinderGoalSlimeRandomJump/a()/block", "tail EntitySlime/PathfinderGoalSlimeRandomJump/a()", """
                    return (this.a.isInWater() || this.a.aD()) && this.a.getControllerMove() instanceof EntitySlime.ControllerMoveSlime && this.a.canWander && new SlimeSwimEvent((Slime) this.a.getBukkitEntity()).callEvent(); // Paper
        """);
        source.replace("head EntitySlime/PathfinderGoalSlimeRandomDirection/a()/block", "tail EntitySlime/PathfinderGoalSlimeRandomDirection/a()", """
                    return this.a.canWander && this.a.getGoalTarget() == null && (this.a.onGround || this.a.isInWater() || this.a.aD() || this.a.hasEffect(MobEffects.LEVITATION)) && this.a.getControllerMove() instanceof EntitySlime.ControllerMoveSlime;
        """);
        *///?} else {
        /*source.replace("EntitySlime/a(GeneratorAccess, boolean)/flag1", """
                        boolean flag1 = world.paperConfig.allChunksAreSlimeChunks || SeededRandom.a(chunkcoordintpair.x, chunkcoordintpair.z, generatoraccess.getSeed(), world.spigotConfig.slimeSeed).nextInt(10) == 0; // Spigot // Paper - add allChunksAreSlime
        """);
        source.replace("head EntitySlime/PathfinderGoalSlimeIdle/a()", "tail EntitySlime/PathfinderGoalSlimeIdle/a()", """
                    return this.a.canWander && new SlimeWanderEvent((Slime) this.a.getBukkitEntity()).callEvent(); // Paper
        """);
        source.replace("head EntitySlime/PathfinderGoalSlimeRandomJump/a()", "tail EntitySlime/PathfinderGoalSlimeRandomJump/a()", """
                    return (this.a.isInWater() || this.a.ax()) && this.a.canWander && new SlimeSwimEvent((Slime) this.a.getBukkitEntity()).callEvent(); // Paper
        """);
        source.replace("head EntitySlime/PathfinderGoalSlimeRandomDirection/a()", "tail EntitySlime/PathfinderGoalSlimeRandomDirection/a()", """
                    return this.a.canWander && this.a.getGoalTarget() == null && (this.a.onGround || this.a.isInWater() || this.a.ax() || this.a.hasEffect(MobEffects.LEVITATION)); // Paper
        """);
        *///?}
        source.replace("after EntitySlime/PathfinderGoalSlimeRandomDirection/e()/plus", "tail EntitySlime/PathfinderGoalSlimeRandomDirection/e()/block [2/2]", """
                        // Paper start
                        SlimeChangeDirectionEvent event = new SlimeChangeDirectionEvent((Slime) this.a.getBukkitEntity(), (float) this.a.getRandom().nextInt(360));
                        if (!this.a.canWander || !event.callEvent()) return;
                        this.b = event.getNewYaw();
                        // Paper end
        """);
        source.replace("before EntitySlime/PathfinderGoalSlimeNearestPlayer/a()/return", "tail EntitySlime/PathfinderGoalSlimeNearestPlayer/a()",
        //? if >= 1.14.4 {
            """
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
        //?} else {
        /*    """
                    // Paper start
                    if (entityliving == null || !entityliving.isAlive()) {
                        return false;
                    }
                    if (entityliving instanceof EntityHuman && ((EntityHuman) entityliving).abilities.isInvulnerable) {
                        return false;
                    }
                    return this.a.canWander && new SlimeTargetLivingEntityEvent((Slime) this.a.getBukkitEntity(), (LivingEntity) entityliving.getBukkitEntity()).callEvent();
                    // Paper end
        """);
        *///?}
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
