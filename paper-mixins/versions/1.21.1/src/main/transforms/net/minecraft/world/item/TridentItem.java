package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TridentItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("TridentItem/releaseUsing(ItemStack, Level, LivingEntity, int)/call addFreshEntity", """
                                        // Paper start - PlayerLaunchProjectileEvent
                                        com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent event = new com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent((org.bukkit.entity.Player) entityhuman.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(stack), (org.bukkit.entity.Projectile) entitythrowntrident.getBukkitEntity());
                                        if (!event.callEvent() || !world.addFreshEntity(entitythrowntrident)) {
                                            // Paper end - PlayerLaunchProjectileEvent
        """);
        source.insert("before TridentItem/releaseUsing(ItemStack, Level, LivingEntity, int)/int_literal [2/4]", """
                                        if (event.shouldConsume()) { // Paper - PlayerLaunchProjectileEvent
        """);
        source.insert("before TridentItem/releaseUsing(ItemStack, Level, LivingEntity, int)/call copy", """
                                        } // Paper - PlayerLaunchProjectileEvent
        """);
        source.replace("before TridentItem/releaseUsing(ItemStack, Level, LivingEntity, int)/if [10/12]", "before TridentItem/releaseUsing(ItemStack, Level, LivingEntity, int)/call removeItem", """
                                        if (event.shouldConsume() && !entityhuman.hasInfiniteMaterials()) { // Paper - PlayerLaunchProjectileEvent
        """);
    }
}
