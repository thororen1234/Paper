package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockWitherRose implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("BlockWitherRose/a(IBlockData, World, BlockPosition, Entity)/int_literal", """
                            entityliving.addEffect(new MobEffect(MobEffects.WITHER, 40), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.WITHER_ROSE); // CraftBukkit
        """);
    }
}
