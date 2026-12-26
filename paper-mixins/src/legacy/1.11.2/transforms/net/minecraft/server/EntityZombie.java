package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityZombie implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityZombie", """
        //CraftBukkit start
        import org.bukkit.event.entity.CreatureSpawnEvent;
        import org.bukkit.event.entity.EntityCombustByEntityEvent;
        import org.bukkit.event.entity.EntityCombustEvent;
        import org.bukkit.event.entity.EntityTargetEvent;
        //CraftBukkit end

        """);
        source.replace("after EntityZombie/b", "after EntityZombie/c", """
            private final AttributeModifier c = new AttributeModifier(EntityZombie.b, "Baby speed boost", world.paperConfig.babyZombieMovementSpeed, 1); // Paper - Remove static - Make baby speed configurable
        """);
        source.replace(
            //? if >= 1.12.2 {
            "after EntityZombie/do_()/use EntityHuman", "after EntityZombie/do_()/use EntityVillager",
            //?} else {
            /*"after EntityZombie/dk()/use EntityHuman", "after EntityZombie/dk()/use EntityVillager",
            *///?}
            """
                if ( world.spigotConfig.zombieAggressiveTowardsVillager ) this.targetSelector.a(3, new PathfinderGoalNearestAttackableTarget(this, EntityVillager.class, false)); // Spigot
        """);
        source.replace("EntityZombie/setBaby(boolean)/call c", """
                    attributeinstance.c(this.c);
        """);
        source.replace("EntityZombie/setBaby(boolean)/call b", """
                        attributeinstance.b(this.c);
        """);
        source.replace("EntityZombie/n()/call setOnFire", """
                            // CraftBukkit start
                            EntityCombustEvent event = new EntityCombustEvent(this.getBukkitEntity(), 8);
                            this.world.getServer().getPluginManager().callEvent(event);

                            if (!event.isCancelled()) {
                                this.setOnFire(event.getDuration());
                            }
                            // CraftBukkit end
        """);
        source.replace("EntityZombie/damageEntity(DamageSource, float)/minus",
        //? if >= 1.12.2 {
            """
                            if (this.world.getType(new BlockPosition(i1, j1 - 1, k1)).q() && !this.world.isLightLevel(new BlockPosition(i1, j1, k1), 10)) { // Paper
        """);
        //?} else {
        /*    """
                            if (this.world.getType(new BlockPosition(i1, j1 - 1, k1)).r() && !this.world.isLightLevel(new BlockPosition(i1, j1, k1), 10)) { // Paper
        """);
        *///?}
        source.replace("after EntityZombie/damageEntity(DamageSource, float)/call a", "before EntityZombie/damageEntity(DamageSource, float)/call D", """
                                    this.world.addEntity(entityzombie, CreatureSpawnEvent.SpawnReason.REINFORCEMENTS); // CraftBukkit
                                    entityzombie.setGoalTarget(entityliving, EntityTargetEvent.TargetReason.REINFORCEMENT_TARGET, true);
        """);
        source.replace("after EntityZombie/B(Entity)/less_than", "after EntityZombie/B(Entity)/type_cast", """
                        // CraftBukkit start
                        EntityCombustByEntityEvent event = new EntityCombustByEntityEvent(this.getBukkitEntity(), entity.getBukkitEntity(), 2 * (int) f); // PAIL: fixme
                        this.world.getServer().getPluginManager().callEvent(event);

                        if (!event.isCancelled()) {
                            entity.setOnFire(event.getDuration());
                        }
                        // CraftBukkit end
        """);
        source.replace("before EntityZombie/b(EntityLiving)/call addEntity", "before EntityZombie/b(EntityLiving)/call a", """
                    this.world.addEntity(entityzombievillager, CreatureSpawnEvent.SpawnReason.INFECTION); // CraftBukkit - add SpawnReason
        """);
        source.replace("EntityZombie/prepare(DifficultyDamageScaler, GroupDataEntity)/call addEntity", """
                            this.world.addEntity(entitychicken1, CreatureSpawnEvent.SpawnReason.MOUNT); // CraftBukkit
        """);
        source.replace("head EntityZombie/die(DamageSource)", "after EntityZombie/die(DamageSource)/call die", """
                // super.die(damagesource); // CraftBukkit
        """);
        source.insert("after EntityZombie/die(DamageSource)/if [1/3]", """
                super.die(damagesource); // CraftBukkit - moved from above
        """);
    }
}
