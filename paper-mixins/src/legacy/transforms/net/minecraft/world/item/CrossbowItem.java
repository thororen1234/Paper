package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CrossbowItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before CrossbowItem/releaseUsing(ItemStack, Level, LivingEntity, int)/if", "after CrossbowItem/releaseUsing(ItemStack, Level, LivingEntity, int)/call isCharged", """
                // Paper start - EntityLoadCrossbowEvent
                if (f >= 1.0F && !CrossbowItem.isCharged(stack) /*&& CrossbowItem.tryLoadProjectiles(entityliving, itemstack)*/) {
                    final io.papermc.paper.event.entity.EntityLoadCrossbowEvent event = new io.papermc.paper.event.entity.EntityLoadCrossbowEvent(user.getBukkitLivingEntity(), stack.asBukkitMirror(), user.getUsedItemHand() == InteractionHand.MAIN_HAND ? org.bukkit.inventory.EquipmentSlot.HAND : org.bukkit.inventory.EquipmentSlot.OFF_HAND);
                    if (!event.callEvent() || !tryLoadProjectiles(user, stack, event.shouldConsumeItem())) {
                        if (user instanceof ServerPlayer player) player.containerMenu.sendAllDataToRemote();
                        return;
                    }
                    // Paper end
        """);
        source.insert("head CrossbowItem/tryLoadProjectiles(LivingEntity, ItemStack)", """
                // Paper start
                return CrossbowItem.tryLoadProjectiles(shooter, projectile, true);
            }
            private static boolean tryLoadProjectiles(LivingEntity shooter, ItemStack projectile, boolean consume) {
                // Paper end
        """);
        source.replace("after CrossbowItem/tryLoadProjectiles(LivingEntity, ItemStack)/j", "after CrossbowItem/tryLoadProjectiles(LivingEntity, ItemStack)/flag", """
                boolean flag = !consume || shooter instanceof Player && ((Player) shooter).getAbilities().instabuild; // Paper - add consume
        """);
        source.insert("after CrossbowItem/shootProjectile(Level, LivingEntity, InteractionHand, ItemStack, ItemStack, float, boolean, float, float, float)/minus", """
                        ((FireworkRocketEntity) object).spawningEntity = shooter.getUUID(); // Paper
        """);
    }
}
