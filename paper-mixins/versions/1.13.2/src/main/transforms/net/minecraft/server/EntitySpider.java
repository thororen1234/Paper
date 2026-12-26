package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySpider implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after EntitySpider/prepare(DifficultyDamageScaler, GroupDataEntity, NBTTagCompound)/int_literal", "after EntitySpider/prepare(DifficultyDamageScaler, GroupDataEntity, NBTTagCompound)/entityskeleton", """
                    EntitySkeleton entityskeleton = EntityTypes.SKELETON.create(world); // Paper
        """);
        source.replace("EntitySpider/prepare(DifficultyDamageScaler, GroupDataEntity, NBTTagCompound)/call addEntity", """
                    this.world.addEntity(entityskeleton, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.JOCKEY); // CraftBukkit - add SpawnReason
        """);
        source.replace("after EntitySpider/prepare(DifficultyDamageScaler, GroupDataEntity, NBTTagCompound)/not_equal_to", "after EntitySpider/prepare(DifficultyDamageScaler, GroupDataEntity, NBTTagCompound)/new MobEffect", """
                        this.addEffect(new MobEffect(mobeffectlist, Integer.MAX_VALUE), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.SPIDER_SPAWN); // CraftBukkit
        """);
    }
}
