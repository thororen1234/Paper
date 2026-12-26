package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityOcelot implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after EntityOcelot/bK", """
            public boolean spawnBonus = true; // Spigot
        """);
        source.replace("head EntityOcelot/isTypeNotPersistent()", "tail EntityOcelot/isTypeNotPersistent()", """
                return !this.isTamed() && !this.hasCustomName() && !this.isLeashed() /*&& this.ticksLived > 2400*/; // CraftBukkit - Paper (honor name and leash)
        """);
        source.replace("after EntityOcelot/damageEntity(DamageSource, float)/not_equal_to", "after EntityOcelot/damageEntity(DamageSource, float)/call setSitting", """
                        // CraftBukkit - moved into EntityLiving.d(DamageSource, float)
                        // this.goalSit.setSitting(false);
        """);
        source.replace("before EntityOcelot/a(EntityHuman, EnumHand)/if [6/6]", "before EntityOcelot/a(EntityHuman, EnumHand)/call c", """
                        // CraftBukkit - added event call and isCancelled check
                        if (this.random.nextInt(3) == 0 && !org.bukkit.craftbukkit.event.CraftEventFactory.callEntityTameEvent(this, entityhuman).isCancelled()) {
        """);
        source.replace("head EntityOcelot/createChild(EntityAgeable)", "after EntityOcelot/createChild(EntityAgeable)/entityocelot", """
                EntityOcelot entityocelot = EntityTypes.OCELOT.create(world); // Paper
        """);
        source.replace("before EntityOcelot/prepare(DifficultyDamageScaler, GroupDataEntity, NBTTagCompound)/if", "before EntityOcelot/prepare(DifficultyDamageScaler, GroupDataEntity, NBTTagCompound)/i", """
                if (spawnBonus && this.getCatType() == 0 && this.world.random.nextInt(7) == 0) { // Spigot
        """);
        source.replace("after EntityOcelot/prepare(DifficultyDamageScaler, GroupDataEntity, NBTTagCompound)/i", "after EntityOcelot/prepare(DifficultyDamageScaler, GroupDataEntity, NBTTagCompound)/entityocelot", """
                        EntityOcelot entityocelot = EntityTypes.OCELOT.create(world); // Paper
        """);
        source.replace("after EntityOcelot/prepare(DifficultyDamageScaler, GroupDataEntity, NBTTagCompound)/call setAgeRaw", "after EntityOcelot/prepare(DifficultyDamageScaler, GroupDataEntity, NBTTagCompound)/call addEntity", """
                        this.world.addEntity(entityocelot, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.OCELOT_BABY); // CraftBukkit - add SpawnReason
        """);
    }
}
