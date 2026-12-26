package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CrossbowItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before CrossbowItem/tryLoadProjectiles(LivingEntity, ItemStack)", """
            @Deprecated @io.papermc.paper.annotation.DoNotUse // Paper - Add EntityLoadCrossbowEvent
        """);
        source.replace("CrossbowItem/tryLoadProjectiles(LivingEntity, ItemStack)/call draw", """
                // Paper start - Add EntityLoadCrossbowEvent
                return tryLoadProjectiles(shooter, heldItem, true);
            }

            private static boolean tryLoadProjectiles(final LivingEntity shooter, final ItemStack heldItem, final boolean consume) {
                List<ItemStack> drawn = draw(heldItem, shooter.getProjectile(heldItem), shooter, consume);
                // Paper end - Add EntityLoadCrossbowEvent
        """);
        source.replace("CrossbowItem/createProjectile(Level, LivingEntity, ItemStack, ItemStack, boolean)/call getX", """
                    // Paper start
                    FireworkRocketEntity entity = new FireworkRocketEntity(level, projectile, shooter, shooter.getX(), shooter.getEyeY() - 0.15F, shooter.getZ(), true);
                    entity.spawningEntity = shooter.getUUID(); // Paper
                    return entity;
                    // Paper end
        """);
        source.replace("CrossbowItem/performShooting(Level, LivingEntity, InteractionHand, ItemStack, float, float, LivingEntity)/call shoot", """
                        this.shoot(serverLevel, shooter, hand, weapon, projectiles, power, uncertainty, shooter instanceof Player, targetOverride, 1.0F); // Paper - Pass draw strength
        """);
        source.replace("CrossbowItem/onUseTick(Level, LivingEntity, ItemStack, int)/call isCharged", """
                    if (tickPercent >= 1.0F && !isCharged(itemStack)) {
                        // Paper start - Add EntityLoadCrossbowEvent
                        final io.papermc.paper.event.entity.EntityLoadCrossbowEvent event = new io.papermc.paper.event.entity.EntityLoadCrossbowEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(itemStack), org.bukkit.craftbukkit.CraftEquipmentSlot.getHand(entity.getUsedItemHand()));
                        if (!event.callEvent() || !tryLoadProjectiles(entity, itemStack, event.shouldConsumeItem()) || !event.shouldConsumeItem()) {
                            return;
                        }
                        // Paper end - Add EntityLoadCrossbowEvent
        """);
    }
}
