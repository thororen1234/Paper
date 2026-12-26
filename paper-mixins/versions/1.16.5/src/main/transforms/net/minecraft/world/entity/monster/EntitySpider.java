package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySpider implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after EntitySpider/prepare(WorldAccess, DifficultyDamageScaler, EnumMobSpawn, GroupDataEntity, NBTTagCompound)/not_equal_to", "after EntitySpider/prepare(WorldAccess, DifficultyDamageScaler, EnumMobSpawn, GroupDataEntity, NBTTagCompound)/new MobEffect", """
                        this.addEffect(new MobEffect(mobeffectlist, Integer.MAX_VALUE), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.SPIDER_SPAWN); // CraftBukkit
        """);
    }
}
