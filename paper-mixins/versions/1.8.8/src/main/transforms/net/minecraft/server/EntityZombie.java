package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityZombie implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityZombie", """
        //CraftBukkit start
        import org.bukkit.craftbukkit.entity.CraftLivingEntity;
        import org.bukkit.event.entity.CreatureSpawnEvent;
        import org.bukkit.event.entity.EntityCombustByEntityEvent;
        import org.bukkit.event.entity.EntityCombustEvent;
        import org.bukkit.event.entity.EntityTargetEvent;
        //CraftBukkit end

        """);
        source.replace("after EntityZombie/b", "after EntityZombie/c", """
            private static final AttributeModifier c = new AttributeModifier(EntityZombie.b, "Baby speed boost", org.github.paperspigot.PaperSpigotConfig.babyZombieMovementSpeed, 1); // PaperSpigot - Configurable baby zombie movement speed
        """);
        source.insert("after EntityZombie/bq", """
            private int lastTick = MinecraftServer.currentTick; // CraftBukkit - add field
        """);
        source.replace("head EntityZombie/n()", "after EntityZombie/n()/call a [1/7]", """
                if ( world.spigotConfig.zombieAggressiveTowardsVillager ) this.goalSelector.a(4, new PathfinderGoalMeleeAttack(this, EntityVillager.class, 1.0D, true)); // Spigot
        """);
        source.replace("after EntityZombie/n()/use EntityHuman", "after EntityZombie/n()/call a [6/7]", """
                if ( world.spigotConfig.zombieAggressiveTowardsVillager ) this.targetSelector.a(2, new PathfinderGoalNearestAttackableTarget(this, EntityVillager.class, false)); // Spigot
        """);
        source.replace("EntityZombie/m()/call setOnFire", """
                            // CraftBukkit start
                            EntityCombustEvent event = new EntityCombustEvent(this.getBukkitEntity(), 8);
                            this.world.getServer().getPluginManager().callEvent(event);

                            if (!event.isCancelled()) {
                                this.setOnFire(event.getDuration());
                            }
                            // CraftBukkit end
        """);
        source.replace("after EntityZombie/damageEntity(DamageSource, float)/call isEmpty", "before EntityZombie/damageEntity(DamageSource, float)/call E", """
                                    this.world.addEntity(entityzombie, CreatureSpawnEvent.SpawnReason.REINFORCEMENTS); // CraftBukkit
                                    entityzombie.setGoalTarget(entityliving, EntityTargetEvent.TargetReason.REINFORCEMENT_TARGET, true);
        """);
        source.insert("before EntityZombie/t_()/minus_assignment", """
                    // CraftBukkit start - Use wall time instead of ticks for villager conversion
                    int elapsedTicks = MinecraftServer.currentTick - this.lastTick;
                    this.lastTick = MinecraftServer.currentTick;
                    i *= elapsedTicks;
                    // CraftBukkit end

        """);
        source.replace("after EntityZombie/r(Entity)/call bA", "after EntityZombie/r(Entity)/int_literal", """
                        // CraftBukkit start
                        EntityCombustByEntityEvent event = new EntityCombustByEntityEvent(this.getBukkitEntity(), entity.getBukkitEntity(), 2 * i);
                        this.world.getServer().getPluginManager().callEvent(event);

                        if (!event.isCancelled()) {
                            entity.setOnFire(event.getDuration());
                        }
                        // CraftBukkit end
        """);
        source.replace("before EntityZombie/a(EntityLiving)/call addEntity", "before EntityZombie/a(EntityLiving)/int_literal", """
                    this.world.addEntity(entityzombie, CreatureSpawnEvent.SpawnReason.INFECTION); // CraftBukkit - add SpawnReason
        """);
        source.replace("EntityZombie/prepare(DifficultyDamageScaler, GroupDataEntity)/call addEntity", """
                            this.world.addEntity(entitychicken1, CreatureSpawnEvent.SpawnReason.MOUNT);
        """);
        source.replace("EntityZombie/cq()/call addEntity", """
                this.world.addEntity(entityvillager, CreatureSpawnEvent.SpawnReason.CURED); // CraftBukkit - add SpawnReason
        """);
        source.replace("before EntityZombie/setSize(float, float)", "head EntityZombie/setSize(float, float)", """
            public final void setSize(float f, float f1) { // CraftBukkit - public
        """);
        source.replace("head EntityZombie/die(DamageSource)", "before EntityZombie/die(DamageSource)/if", """
                // super.die(damagesource); // CraftBukkit
        """);
        source.replace("after EntityZombie/die(DamageSource)/call cq", "after EntityZombie/die(DamageSource)/call a", """
                    // CraftBukkit start
                    // this.a(new ItemStack(Items.SKULL, 1, 2), 0.0F);
                    headDrop = new ItemStack(Items.SKULL, 1, 2);
                    // CraftBukkit end
        """);
        source.insert("tail EntityZombie/die(DamageSource)", """
                super.die(damagesource); // CraftBukkit - moved from above
        """);
    }
}
