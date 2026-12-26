package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TridentItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("TridentItem/releaseUsing(ItemStack, Level, LivingEntity, int)/call addFreshEntity", """
                                    // Paper start
                                    com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent event = new com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent((org.bukkit.entity.Player) entityhuman.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(stack), (org.bukkit.entity.Projectile) entitythrowntrident.getBukkitEntity());
                                    if (!event.callEvent() || !world.addFreshEntity(entitythrowntrident)) {
                                        // Paper end
        """);
        source.replace("after TridentItem/releaseUsing(ItemStack, Level, LivingEntity, int)/if [7/12]", "before TridentItem/releaseUsing(ItemStack, Level, LivingEntity, int)/block [10/18]", """
                                    if (event.shouldConsume()) { // Paper
        """);
        source.insert("before TridentItem/releaseUsing(ItemStack, Level, LivingEntity, int)/call copy", """
                                    } // Paper
        """);
        source.replace("after TridentItem/releaseUsing(ItemStack, Level, LivingEntity, int)/access TRIDENT_THROW", "before TridentItem/releaseUsing(ItemStack, Level, LivingEntity, int)/call removeItem", """
                                    if (event.shouldConsume() && !entityhuman.getAbilities().instabuild) { // Paper
        """);
    }
}
