package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FireworkRocketItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("FireworkRocketItem/useOn(UseOnContext)/use Projectile", """
                    final Projectile.Delayed<FireworkRocketEntity> fireworkRocketEntity = Projectile.spawnProjectileDelayed( // Paper - PlayerLaunchProjectileEvent
        """);
        source.replace("after FireworkRocketItem/useOn(UseOnContext)/use serverLevel", "after FireworkRocketItem/useOn(UseOnContext)/use itemInHand [2/3]", """
                        itemInHand, f -> f.spawningEntity = context.getPlayer() == null ? null : context.getPlayer().getUUID() // Paper - firework api - assign spawning entity uuid
        """);
        source.replace("FireworkRocketItem/useOn(UseOnContext)/call shrink", """
                    // Paper start - PlayerLaunchProjectileEvent
                    com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent event = new com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent((org.bukkit.entity.Player) context.getPlayer().getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemInHand), (org.bukkit.entity.Firework) fireworkRocketEntity.projectile().getBukkitEntity());
                    if (!event.callEvent() || !fireworkRocketEntity.attemptSpawn()) return InteractionResult.PASS;
                    if (event.shouldConsume() && !context.getPlayer().hasInfiniteMaterials()) itemInHand.shrink(1);
                    else context.getPlayer().containerMenu.sendAllDataToRemote();
                    // Paper end - PlayerLaunchProjectileEvent
        """);
        source.replace("before FireworkRocketItem/use(Level, Player, InteractionHand)/use Projectile", "after FireworkRocketItem/use(Level, Player, InteractionHand)/call get", """
                        // Paper start - PlayerElytraBoostEvent
                        final Projectile.Delayed<FireworkRocketEntity> delayed = Projectile.spawnProjectileDelayed(new FireworkRocketEntity(level, itemInHand, player), serverLevel, itemInHand, f -> f.spawningEntity = player.getUUID()); // Paper - firework api - assign spawning entity uuid
                        com.destroystokyo.paper.event.player.PlayerElytraBoostEvent event = new com.destroystokyo.paper.event.player.PlayerElytraBoostEvent((org.bukkit.entity.Player) player.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemInHand), (org.bukkit.entity.Firework) delayed.projectile().getBukkitEntity(), org.bukkit.craftbukkit.CraftEquipmentSlot.getHand(hand));
                        if (event.callEvent() && delayed.attemptSpawn()) {
                            player.awardStat(Stats.ITEM_USED.get(this)); // Moved up from below
                            if (event.shouldConsume() && !player.hasInfiniteMaterials()) {
                                itemInHand.shrink(1); // Moved up from below
                            } else {
                                player.containerMenu.sendAllDataToRemote();
                            }
                        } else {
                            player.containerMenu.sendAllDataToRemote();
                        }
                        // Moved up consume and changed consume to shrink
                        // Paper end - PlayerElytraBoostEvent
        """);
    }
}
