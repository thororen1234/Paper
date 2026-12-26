package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityZombieVillager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityZombieVillager", """
        // CraftBukkit start
        import net.minecraft.server.MinecraftServer;
        import org.bukkit.entity.ZombieVillager;
        import org.bukkit.event.entity.CreatureSpawnEvent;
        import org.bukkit.event.entity.EntityTransformEvent;
        // CraftBukkit end

        """);
        source.insert("after EntityZombieVillager/br", """
            private int lastTick = MinecraftServer.currentTick; // CraftBukkit - add field
        """);
        source.replace("before EntityZombieVillager/saveData(NBTTagCompound)/dataresult", "before EntityZombieVillager/saveData(NBTTagCompound)/logger", """
                DataResult<NBTBase> dataresult = VillagerData.a.encodeStart(DynamicOpsNBT.a, this.getVillagerData()); // CraftBukkit - decompile error
        """);
        source.insert("after EntityZombieVillager/tick()/i", """
                    // CraftBukkit start - Use wall time instead of ticks for villager conversion
                    int elapsedTicks = MinecraftServer.currentTick - this.lastTick;
                    i *= elapsedTicks;
                    // CraftBukkit end
        """);
        source.insert("tail EntityZombieVillager/tick()", """
                this.lastTick = MinecraftServer.currentTick; // CraftBukkit
        """);
        source.replace("after EntityZombieVillager/startConversion(UUID, int)/call set", "after EntityZombieVillager/startConversion(UUID, int)/minus", """
                // CraftBukkit start
                this.persistent = true; // CraftBukkit - SPIGOT-4684 update persistence
                this.removeEffect(MobEffects.WEAKNESS, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.CONVERSION);
                this.addEffect(new MobEffect(MobEffects.INCREASE_DAMAGE, i, Math.min(this.world.getDifficulty().a() - 1, 0)), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.CONVERSION);
                // CraftBukkit end
        """);
        source.replace("head EntityZombieVillager/c(WorldServer)", "before EntityZombieVillager/c(WorldServer)/array_type", """
                // CraftBukkit start
                EntityVillager entityvillager = (EntityVillager) this.a(EntityTypes.VILLAGER, false, EntityTransformEvent.TransformReason.CURED, CreatureSpawnEvent.SpawnReason.CURED);
                if (entityvillager == null) {
                    ((ZombieVillager) getBukkitEntity()).setConversionTime(-1); // SPIGOT-5208: End conversion to stop event spam
                    return;
                }
                // CraftBukkit end
        """);
        source.insert("after EntityZombieVillager/c(WorldServer)/greater_than", """
                                this.forceDrops = true; // CraftBukkit
        """);
        source.insert("tail EntityZombieVillager/c(WorldServer)/block [6/11]", """
                                this.forceDrops = false; // CraftBukkit
        """);
        source.replace("EntityZombieVillager/c(WorldServer)/new MobEffect", """
                entityvillager.addEffect(new MobEffect(MobEffects.CONFUSION, 200, 0), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.CONVERSION); // CraftBukkit
        """);
    }
}
