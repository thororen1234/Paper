package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityOcelot implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after EntityOcelot/bD", """
            public boolean spawnBonus = true; // Spigot
        """);
        source.replace("head EntityOcelot/isTypeNotPersistent()", "tail EntityOcelot/isTypeNotPersistent()", """
                return !this.isTamed() /*&& this.ticksLived > 2400*/; // CraftBukkit
        """);
        source.insert("before EntityOcelot/damageEntity(DamageSource, float)", """
            /* CraftBukkit start
            // Function disabled as it has no special function anymore after
            //   setSitting is disabled.
        """);
        source.insert("after EntityOcelot/damageEntity(DamageSource, float)", """
            // CraftBukkit end */
        """);
        source.replace("before EntityOcelot/a(EntityHuman, EnumHand, ItemStack)/if [6/6]", "before EntityOcelot/a(EntityHuman, EnumHand, ItemStack)/call setTamed", """
                        // CraftBukkit - added event call and isCancelled check
                        if (this.random.nextInt(3) == 0 && !org.bukkit.craftbukkit.event.CraftEventFactory.callEntityTameEvent(this, entityhuman).isCancelled()) {
        """);
        source.replace("before EntityOcelot/prepare(DifficultyDamageScaler, GroupDataEntity)/if", "before EntityOcelot/prepare(DifficultyDamageScaler, GroupDataEntity)/i", """
                if (spawnBonus && this.getCatType() == 0 && this.world.random.nextInt(7) == 0) { // Spigot
        """);
        source.replace("after EntityOcelot/prepare(DifficultyDamageScaler, GroupDataEntity)/call setAgeRaw", "after EntityOcelot/prepare(DifficultyDamageScaler, GroupDataEntity)/call addEntity", """
                        this.world.addEntity(entityocelot, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.OCELOT_BABY); // CraftBukkit - add SpawnReason
        """);
    }
}
