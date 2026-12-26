package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TridentItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("TridentItem/releaseUsing(ItemStack, Level, LivingEntity, int)/call hurtWithoutBreaking", """
                            // itemStack.hurtWithoutBreaking(1, player); // CraftBukkit - moved down
        """);
        source.replace("before TridentItem/releaseUsing(ItemStack, Level, LivingEntity, int)/call consumeAndReturn", "after TridentItem/releaseUsing(ItemStack, Level, LivingEntity, int)/use Projectile", """
                                ItemStack thrownItemStack = itemStack.copyWithCount(1); // Paper
                                Projectile.Delayed<ThrownTrident> tridentDelayed = Projectile.spawnProjectileFromRotationDelayed( // Paper - PlayerLaunchProjectileEvent(
        """);
        source.insert("before TridentItem/releaseUsing(ItemStack, Level, LivingEntity, int)/call hasInfiniteMaterials", """
                                // Paper start - PlayerLaunchProjectileEvent
                                com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent event = new com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent((org.bukkit.entity.Player) player.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(itemStack), (org.bukkit.entity.Projectile) tridentDelayed.projectile().getBukkitEntity());
                                if (!event.callEvent() || !tridentDelayed.attemptSpawn()) {
                                    // CraftBukkit start
                                    // Paper end - PlayerLaunchProjectileEvent
                                    return false;
                                }
                                ThrownTrident trident = tridentDelayed.projectile(); // Paper - PlayerLaunchProjectileEvent
                                if (event.shouldConsume()) {
                                    thrownItemStack.hurtWithoutBreaking(1, player); // Paper - PlayerLaunchProjectileEvent - use thrownItemStack; pickup item damage
                                }
                                trident.setPickupItemStack(thrownItemStack.copy()); // SPIGOT-4511 update since damage call moved - use thrownItemStack; count = 1
                                if (event.shouldConsume()) {
                                    itemStack.consume(1, player);
                                }
                                // CraftBukkit end
        """);
        source.insert("after TridentItem/releaseUsing(ItemStack, Level, LivingEntity, int)/return [3/7]", """
                                // CraftBukkit start - SPIGOT-5458 also need in this branch :(
                            } else {
                                itemStack.hurtWithoutBreaking(1, player);
                                // CraftBukkit end
        """);
        source.insert("before TridentItem/releaseUsing(ItemStack, Level, LivingEntity, int)/call push", """
                            if (!org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerRiptideEvent(player, itemStack, xd, yd, zd)) return false; // Paper - Add player riptide event
        """);
    }
}
