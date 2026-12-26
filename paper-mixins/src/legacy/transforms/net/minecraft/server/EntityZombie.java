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
        source.insert(
            //? if >= 1.10.2 {
            "after EntityZombie/bF",
            //?} else {
            /*"after EntityZombie/bE",
            *///?}
            """
            private int lastTick = MinecraftServer.currentTick; // CraftBukkit - add field
        """);
        source.replace("after EntityZombie/o()/use EntityHuman", "after EntityZombie/o()/use EntityVillager", """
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
        source.replace("EntityZombie/damageEntity(DamageSource, float)/minus", """
                            if (this.world.getType(new BlockPosition(i1, j1 - 1, k1)).q() && !this.world.isLightLevel(new BlockPosition(i1, j1, k1), 10)) { // Paper
        """);
        source.replace("before EntityZombie/damageEntity(DamageSource, float)/call a", "before EntityZombie/damageEntity(DamageSource, float)/call D", """
                                if (!this.world.isPlayerNearby((double) i1, (double) j1, (double) k1, 7.0D, EntityHuman.affectsSpawningFilter()) && this.world.a(entityzombie.getBoundingBox(), (Entity) entityzombie) && this.world.getCubes(entityzombie, entityzombie.getBoundingBox()).isEmpty() && !this.world.containsLiquid(entityzombie.getBoundingBox())) { // Paper - affectsSpawning filter
                                    this.world.addEntity(entityzombie, CreatureSpawnEvent.SpawnReason.REINFORCEMENTS); // CraftBukkit
                                    entityzombie.setGoalTarget(entityliving, EntityTargetEvent.TargetReason.REINFORCEMENT_TARGET, true);
        """);
        source.insert("after EntityZombie/m()/i", """
                    // CraftBukkit start - Use wall time instead of ticks for villager conversion
                    int elapsedTicks = MinecraftServer.currentTick - this.lastTick;
                    this.lastTick = MinecraftServer.currentTick;
                    i *= elapsedTicks;
                    // CraftBukkit end
        """);
        //? if >= 1.10.2 {
        source.replace("after EntityZombie/B(Entity)/less_than", "after EntityZombie/B(Entity)/call setOnFire", """
                        // CraftBukkit start
                        EntityCombustByEntityEvent event = new EntityCombustByEntityEvent(this.getBukkitEntity(), entity.getBukkitEntity(), 2 * (int) f); // PAIL: fixme
                        this.world.getServer().getPluginManager().callEvent(event);

                        if (!event.isCancelled()) {
                            entity.setOnFire(event.getDuration());
                        }
                        // CraftBukkit end
        """);
        source.replace("EntityZombie/b(EntityLiving)/call addEntity",
        //?} else {
        /*source.replace("after EntityZombie/B(Entity)/equal_to", "after EntityZombie/B(Entity)/int_literal", """
                        // CraftBukkit start
                        EntityCombustByEntityEvent event = new EntityCombustByEntityEvent(this.getBukkitEntity(), entity.getBukkitEntity(), 2 * i);
                        this.world.getServer().getPluginManager().callEvent(event);

                        if (!event.isCancelled()) {
                            entity.setOnFire(event.getDuration());
                        }
                        // CraftBukkit end
        """);
        source.replace("before EntityZombie/b(EntityLiving)/call addEntity", "before EntityZombie/b(EntityLiving)/call a",
        *///?}
            """
                    this.world.addEntity(entityzombie, CreatureSpawnEvent.SpawnReason.INFECTION); // CraftBukkit - add SpawnReason
        """);
        source.replace("EntityZombie/prepare(DifficultyDamageScaler, GroupDataEntity)/call addEntity", """
                            this.world.addEntity(entitychicken1, CreatureSpawnEvent.SpawnReason.MOUNT); // CraftBukkit
        """);
        source.replace(
            //? if >= 1.10.2 {
            "EntityZombie/dm()/call addEntity",
            //?} else {
            /*"EntityZombie/di()/call addEntity",
            *///?}
            """
                this.world.addEntity(entityvillager, CreatureSpawnEvent.SpawnReason.CURED); // CraftBukkit - add SpawnReason
        """);
        source.replace("head EntityZombie/die(DamageSource)", "before EntityZombie/die(DamageSource)/if", """
                // super.die(damagesource); // CraftBukkit
        """);
        source.insert("after EntityZombie/die(DamageSource)/if", """
                super.die(damagesource); // CraftBukkit - moved from above
        """);
    }
}
