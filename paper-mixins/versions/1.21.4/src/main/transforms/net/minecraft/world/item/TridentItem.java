package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TridentItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("TridentItem/releaseUsing(ItemStack, Level, LivingEntity, int)/call hurtWithoutBreaking", """
                                // stack.hurtWithoutBreaking(1, player); // CraftBukkit - moved down
        """);
        source.replace("before TridentItem/releaseUsing(ItemStack, Level, LivingEntity, int)/thrownTrident", "after TridentItem/releaseUsing(ItemStack, Level, LivingEntity, int)/use Projectile", """
                                    Projectile.Delayed<ThrownTrident> tridentDelayed = Projectile.spawnProjectileFromRotationDelayed( // Paper - PlayerLaunchProjectileEvent
        """);
        source.insert("before TridentItem/releaseUsing(ItemStack, Level, LivingEntity, int)/call hasInfiniteMaterials", """
                                    // Paper start - PlayerLaunchProjectileEvent
                                    com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent event = new com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent((org.bukkit.entity.Player) player.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(stack), (org.bukkit.entity.Projectile) tridentDelayed.projectile().getBukkitEntity());
                                    if (!event.callEvent() || !tridentDelayed.attemptSpawn()) {
                                        // CraftBukkit start
                                        // Paper end - PlayerLaunchProjectileEvent
                                        player.containerMenu.sendAllDataToRemote();
                                        return false;
                                    }
                                    ThrownTrident thrownTrident = tridentDelayed.projectile(); // Paper - PlayerLaunchProjectileEvent
                                    if (event.shouldConsume()) stack.hurtWithoutBreaking(1, player); // Paper - PlayerLaunchProjectileEvent
                                    thrownTrident.pickupItemStack = stack.copy(); // SPIGOT-4511 update since damage call moved
                                    // CraftBukkit end
        """);
        source.replace("after TridentItem/releaseUsing(ItemStack, Level, LivingEntity, int)/assignment", "before TridentItem/releaseUsing(ItemStack, Level, LivingEntity, int)/call removeItem", """
                                    } else if (event.shouldConsume()) { // Paper - PlayerLaunchProjectileEvent
        """);
        source.insert("tail TridentItem/releaseUsing(ItemStack, Level, LivingEntity, int)/block [9/15]", """
                                    // CraftBukkit start - SPIGOT-5458 also need in this branch :(
                                } else {
                                    stack.hurtWithoutBreaking(1, player);
                                    // CraftBukkit end
        """);
        source.insert("before TridentItem/releaseUsing(ItemStack, Level, LivingEntity, int)/call push", """
                                org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerRiptideEvent(player, stack, f, f1, f2); // CraftBukkit
        """);
    }
}
