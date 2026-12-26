package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CrossbowItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.21.3 {
        source.replace("before CrossbowItem/releaseUsing(ItemStack, Level, LivingEntity, int)/if", "after CrossbowItem/releaseUsing(ItemStack, Level, LivingEntity, int)/use f", """
                // Paper start - Add EntityLoadCrossbowEvent
                if (f >= 1.0F && !isCharged(stack)) {
                    final io.papermc.paper.event.entity.EntityLoadCrossbowEvent event = new io.papermc.paper.event.entity.EntityLoadCrossbowEvent(user.getBukkitLivingEntity(), stack.asBukkitMirror(), org.bukkit.craftbukkit.CraftEquipmentSlot.getHand(user.getUsedItemHand()));
                    if (!event.callEvent() || !tryLoadProjectiles(user, stack, event.shouldConsumeItem()) || !event.shouldConsumeItem()) {
                        if (user instanceof ServerPlayer player) player.containerMenu.sendAllDataToRemote();
                        return false;
                    }
                    // Paper end - Add EntityLoadCrossbowEvent
        """);
        source.replace("before CrossbowItem/tryLoadProjectiles(LivingEntity, ItemStack)", "after CrossbowItem/tryLoadProjectiles(LivingEntity, ItemStack)/list",
        //?} else {
        /*source.replace("after CrossbowItem/releaseUsing(ItemStack, Level, LivingEntity, int)/f", "after CrossbowItem/releaseUsing(ItemStack, Level, LivingEntity, int)/call isCharged", """
                // Paper start
                if (f >= 1.0F && !isCharged(stack)) {
                    final io.papermc.paper.event.entity.EntityLoadCrossbowEvent event = new io.papermc.paper.event.entity.EntityLoadCrossbowEvent(user.getBukkitLivingEntity(), stack.asBukkitMirror(), org.bukkit.craftbukkit.CraftEquipmentSlot.getHand(user.getUsedItemHand()));
                    if (!event.callEvent() || !tryLoadProjectiles(user, stack, event.shouldConsumeItem()) || !event.shouldConsumeItem()) {
                        if (user instanceof ServerPlayer player) player.containerMenu.sendAllDataToRemote();
                        return;
                    }
                // Paper end - Add EntityLoadCrossbowEvent
        """);
        source.replace("before CrossbowItem/tryLoadProjectiles(LivingEntity, ItemStack)", "before CrossbowItem/tryLoadProjectiles(LivingEntity, ItemStack)/if",
        *///?}
            """
            @io.papermc.paper.annotation.DoNotUse // Paper - Add EntityLoadCrossbowEvent
            private static boolean tryLoadProjectiles(LivingEntity shooter, ItemStack crossbow)  {
                // Paper start - Add EntityLoadCrossbowEvent
                return CrossbowItem.tryLoadProjectiles(shooter, crossbow, true);
            }
            private static boolean tryLoadProjectiles(LivingEntity shooter, ItemStack crossbow, boolean consume) {
                List<ItemStack> list = draw(crossbow, shooter.getProjectile(crossbow), shooter, consume);
                // Paper end - Add EntityLoadCrossbowEvent
        """);
        source.replace("CrossbowItem/createProjectile(Level, LivingEntity, ItemStack, ItemStack, boolean)/minus", """
                    // Paper start
                    FireworkRocketEntity entity =  new FireworkRocketEntity(world, projectileStack, shooter, shooter.getX(), shooter.getEyeY() - 0.15F, shooter.getZ(), true);
                    entity.spawningEntity = shooter.getUUID(); // Paper
                    return entity;
                    // Paper end
        """);
    }
}
