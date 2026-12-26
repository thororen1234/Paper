package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BehaviorUtils implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head BehaviorUtils/throwItem(LivingEntity, ItemStack, Vec3, Vec3, float)", """
                if (stack.isEmpty()) return; // CraftBukkit - SPIGOT-4940: no empty loot
        """);
        source.insert("before BehaviorUtils/throwItem(LivingEntity, ItemStack, Vec3, Vec3, float)/call addFreshEntity", """
                // CraftBukkit start
                org.bukkit.event.entity.EntityDropItemEvent event = new org.bukkit.event.entity.EntityDropItemEvent(entity.getBukkitEntity(), (org.bukkit.entity.Item) itemEntity.getBukkitEntity());
                itemEntity.level().getCraftServer().getPluginManager().callEvent(event);
                if (event.isCancelled()) {
                    return;
                }
                // CraftBukkit end
        """);
    }
}
