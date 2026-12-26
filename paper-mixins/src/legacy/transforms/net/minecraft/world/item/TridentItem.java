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
        source.insert(
            //? if >= 1.20.6 {
            "before TridentItem/releaseUsing(ItemStack, Level, LivingEntity, int)/int_literal [4/9]",
            //?} else {
            /*"before TridentItem/releaseUsing(ItemStack, Level, LivingEntity, int)/block [10/18]",
            *///?}
            """
                                    if (event.shouldConsume()) { // Paper - PlayerLaunchProjectileEvent
        """);
        source.insert("before TridentItem/releaseUsing(ItemStack, Level, LivingEntity, int)/call copy", """
                                    } // Paper - PlayerLaunchProjectileEvent
        """);
        source.replace("after TridentItem/releaseUsing(ItemStack, Level, LivingEntity, int)/access TRIDENT_THROW", "before TridentItem/releaseUsing(ItemStack, Level, LivingEntity, int)/call removeItem",
        //? if >= 1.20.6 {
            """
                                    if (event.shouldConsume() && !entityhuman.hasInfiniteMaterials()) {
        """);
        //?} else {
        /*    """
                                    if (event.shouldConsume() && !entityhuman.getAbilities().instabuild) { // Paper - PlayerLaunchProjectileEvent
        """);
        *///?}
    }
}
