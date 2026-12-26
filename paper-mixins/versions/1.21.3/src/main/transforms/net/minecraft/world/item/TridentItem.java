package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TridentItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before TridentItem/releaseUsing(ItemStack, Level, LivingEntity, int)/use Projectile", "after TridentItem/releaseUsing(ItemStack, Level, LivingEntity, int)/call isRemoved", """
                                    // Paper start - PlayerLaunchProjectileEvent
                                    Projectile.Delayed<ThrownTrident> tridentDelayed = Projectile.spawnProjectileFromRotationDelayed(ThrownTrident::new, worldserver, stack, entityhuman, 0.0F, 2.5F, 1.0F);
                                    // Paper start - PlayerLaunchProjectileEvent
                                    com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent event = new com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent((org.bukkit.entity.Player) entityhuman.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(stack), (org.bukkit.entity.Projectile) tridentDelayed.projectile().getBukkitEntity());
                                    if (!event.callEvent() || !tridentDelayed.attemptSpawn()) {
                                        // CraftBukkit start
                                    // Paper end - PlayerLaunchProjectileEvent
        """);
        source.replace("before TridentItem/releaseUsing(ItemStack, Level, LivingEntity, int)/use stack [6/11]", "before TridentItem/releaseUsing(ItemStack, Level, LivingEntity, int)/call copy", """
                                    ThrownTrident entitythrowntrident = tridentDelayed.projectile(); // Paper - PlayerLaunchProjectileEvent
                                    if (event.shouldConsume()) stack.hurtWithoutBreaking(1, entityhuman); // Paper - PlayerLaunchProjectileEvent
        """);
        source.replace("after TridentItem/releaseUsing(ItemStack, Level, LivingEntity, int)/access Pickup", "before TridentItem/releaseUsing(ItemStack, Level, LivingEntity, int)/call removeItem", """
                                    } else if (event.shouldConsume()) { // Paper - PlayerLaunchProjectileEvent
        """);
    }
}
