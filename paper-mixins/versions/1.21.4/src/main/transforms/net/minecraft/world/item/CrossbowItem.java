package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CrossbowItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before CrossbowItem/releaseUsing(ItemStack, Level, LivingEntity, int)/if", "after CrossbowItem/releaseUsing(ItemStack, Level, LivingEntity, int)/use isCharged", """
                // Paper start - Add EntityLoadCrossbowEvent
                if (powerForTime >= 1.0F && !isCharged(stack)) {
                    final io.papermc.paper.event.entity.EntityLoadCrossbowEvent event = new io.papermc.paper.event.entity.EntityLoadCrossbowEvent(entity.getBukkitLivingEntity(), stack.asBukkitMirror(), org.bukkit.craftbukkit.CraftEquipmentSlot.getHand(entity.getUsedItemHand()));
                    if (!event.callEvent() || !tryLoadProjectiles(entity, stack, event.shouldConsumeItem()) || !event.shouldConsumeItem()) {
                        if (entity instanceof ServerPlayer player) player.containerMenu.sendAllDataToRemote();
                        return false;
                    }
                    // Paper end - Add EntityLoadCrossbowEvent
        """);
        source.insert("before CrossbowItem/tryLoadProjectiles(LivingEntity, ItemStack)", """
            @io.papermc.paper.annotation.DoNotUse // Paper - Add EntityLoadCrossbowEvent
        """);
        source.replace("head CrossbowItem/tryLoadProjectiles(LivingEntity, ItemStack)", "after CrossbowItem/tryLoadProjectiles(LivingEntity, ItemStack)/list", """
                // Paper start - Add EntityLoadCrossbowEvent
                return CrossbowItem.tryLoadProjectiles(shooter, crossbowStack, true);
            }
            private static boolean tryLoadProjectiles(LivingEntity shooter, ItemStack crossbowStack, boolean consume) {
                List<ItemStack> list = draw(crossbowStack, shooter.getProjectile(crossbowStack), shooter, consume);
                // Paper end - Add EntityLoadCrossbowEvent
        """);
        source.replace("CrossbowItem/createProjectile(Level, LivingEntity, ItemStack, ItemStack, boolean)/minus", """
                    // Paper start
                    FireworkRocketEntity entity =  new FireworkRocketEntity(level, ammo, shooter, shooter.getX(), shooter.getEyeY() - 0.15F, shooter.getZ(), true);
                    entity.spawningEntity = shooter.getUUID(); // Paper
                    return entity;
                    // Paper end
        """);
    }
}
