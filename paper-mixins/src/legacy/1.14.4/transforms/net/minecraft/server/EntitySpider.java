package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySpider implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("EntitySpider/prepare(GeneratorAccess, DifficultyDamageScaler, EnumMobSpawn, GroupDataEntity, NBTTagCompound)/call addEntity", """
                    generatoraccess.addEntity(entityskeleton, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.JOCKEY); // CraftBukkit - add SpawnReason
        """);
        source.replace("after EntitySpider/prepare(GeneratorAccess, DifficultyDamageScaler, EnumMobSpawn, GroupDataEntity, NBTTagCompound)/not_equal_to", "after EntitySpider/prepare(GeneratorAccess, DifficultyDamageScaler, EnumMobSpawn, GroupDataEntity, NBTTagCompound)/new MobEffect", """
                        this.addEffect(new MobEffect(mobeffectlist, Integer.MAX_VALUE), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.SPIDER_SPAWN); // CraftBukkit
        """);
    }
}
