package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityDragonFireball implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityDragonFireball/a(MovingObjectPosition)/call isSilent", """
                        if (new com.destroystokyo.paper.event.entity.EnderDragonFireballHitEvent((org.bukkit.entity.DragonFireball) this.getBukkitEntity(), list.stream().map(EntityLiving::getBukkitLivingEntity).collect(java.util.stream.Collectors.toList()), (org.bukkit.entity.AreaEffectCloud) entityareaeffectcloud.getBukkitEntity()).callEvent()) { // Paper
        """);
        source.insert("before EntityDragonFireball/a(MovingObjectPosition)/call die", """
                        } else entityareaeffectcloud.die(); // Paper
        """);
    }
}
