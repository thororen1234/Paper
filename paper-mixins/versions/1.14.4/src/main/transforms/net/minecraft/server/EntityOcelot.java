package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityOcelot implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after EntityOcelot/bC", """
            public boolean spawnBonus = true; // Spigot
        """);
        source.replace("after EntityOcelot/isTypeNotPersistent(double)/d0", "tail EntityOcelot/isTypeNotPersistent(double)", """
                return !this.isTrusting() && !this.hasCustomName() && !this.isLeashed() /*&& this.ticksLived > 2400*/; // CraftBukkit // Paper - honor name and leash
        """);
        source.replace("EntityOcelot/a(EntityHuman, EnumHand)/call nextInt", """
                        // CraftBukkit - added event call and isCancelled check
                        if (this.random.nextInt(3) == 0 && !org.bukkit.craftbukkit.event.CraftEventFactory.callEntityTameEvent(this, entityhuman).isCancelled()) {
        """);
        source.replace("after EntityOcelot/dW()/call setAgeRaw", "after EntityOcelot/dW()/call addEntity", """
                    this.world.addEntity(entityocelot, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.OCELOT_BABY); // CraftBukkit - add SpawnReason
        """);
        source.replace("before EntityOcelot/prepare(GeneratorAccess, DifficultyDamageScaler, EnumMobSpawn, GroupDataEntity, NBTTagCompound)/if", "after EntityOcelot/prepare(GeneratorAccess, DifficultyDamageScaler, EnumMobSpawn, GroupDataEntity, NBTTagCompound)/equal_to", """
                if (spawnBonus && generatoraccess.getRandom().nextInt(7) == 0) { // Spigot
        """);
        source.replace("head EntityOcelot/a/<init>(EntityOcelot, Class<T>, float, double, double)", "after EntityOcelot/a/<init>(EntityOcelot, Class<T>, float, double, double)/predicate", """
                    // Predicate predicate = IEntitySelector.e; // CraftBukkit - decompile error
        """);
        source.replace("EntityOcelot/a/<init>(EntityOcelot, Class<T>, float, double, double)/call super", """
                    super(entityocelot, oclass, f, d0, d1, IEntitySelector.e::test); // CraftBukkit - decompile error
        """);
    }
}
