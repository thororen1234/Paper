package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FireworkRocketItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("FireworkRocketItem/useOn(UseOnContext)/use Projectile", """
                    final Projectile.Delayed<FireworkRocketEntity> fireworkRocketEntity = Projectile.spawnProjectileDelayed( // Paper - PlayerLaunchProjectileEvent
        """);
        source.replace("FireworkRocketItem/useOn(UseOnContext)/use itemStack [2/3]", """
                        itemStack, f -> f.spawningEntity = context.getPlayer() == null ? null : context.getPlayer().getUUID() // Paper - firework api - assign spawning entity uuid
        """);
        source.replace("FireworkRocketItem/useOn(UseOnContext)/call shrink", """
                    // Paper start - PlayerLaunchProjectileEvent
                    com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent event = new com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent((org.bukkit.entity.Player) context.getPlayer().getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(itemStack), (org.bukkit.entity.Firework) fireworkRocketEntity.projectile().getBukkitEntity());
                    if (!event.callEvent() || !fireworkRocketEntity.attemptSpawn()) return InteractionResult.PASS;
                    if (event.shouldConsume() && !context.getPlayer().hasInfiniteMaterials()) itemStack.shrink(1);
                    else context.getPlayer().containerMenu.forceHeldSlot(context.getHand());
                    // Paper end - PlayerLaunchProjectileEvent
        """);
        if (source.version().equals("26.3")) {
            source.replace("before FireworkRocketItem/use(Level, Player, InteractionHand)/call dropAllLeashConnections", "after FireworkRocketItem/use(Level, Player, InteractionHand)/call playSound", """
                            // Paper start - PlayerElytraBoostEvent
                            final Projectile.Delayed<FireworkRocketEntity> delayed = Projectile.spawnProjectileDelayed(new FireworkRocketEntity(level, itemStack, player), serverLevel, itemStack, f -> f.spawningEntity = player.getUUID()); // Paper - firework api - assign spawning entity uuid
                            com.destroystokyo.paper.event.player.PlayerElytraBoostEvent event = new com.destroystokyo.paper.event.player.PlayerElytraBoostEvent((org.bukkit.entity.Player) player.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(itemStack), (org.bukkit.entity.Firework) delayed.projectile().getBukkitEntity(), org.bukkit.craftbukkit.CraftEquipmentSlot.getHand(hand));
                            if (event.callEvent() && delayed.attemptSpawn()) {
                                player.awardStat(Stats.ITEM_USED.get(this)); // Moved up from below
                                if (player.dropAllLeashConnections(player, hand)) { // Paper - PlayerUnleashEntityEvent
                                    level.playSound(null, player, SoundEvents.LEAD_BREAK, SoundSource.NEUTRAL, 1.0F, 1.0F);
                                }
                                if (event.shouldConsume() && !player.hasInfiniteMaterials()) {
                                    itemStack.shrink(1); // Moved up from below
                                } else {
                                    player.containerMenu.forceHeldSlot(hand);
                                }
                            } else {
                                player.containerMenu.forceHeldSlot(hand);
            """);
        } else {
            source.replace("before FireworkRocketItem/use(Level, Player, InteractionHand)/call dropAllLeashConnections", "after FireworkRocketItem/use(Level, Player, InteractionHand)/call playSound", """
                            // Paper start - PlayerElytraBoostEvent
                            final Projectile.Delayed<FireworkRocketEntity> delayed = Projectile.spawnProjectileDelayed(new FireworkRocketEntity(level, itemStack, player), serverLevel, itemStack, f -> f.spawningEntity = player.getUUID()); // Paper - firework api - assign spawning entity uuid
                            com.destroystokyo.paper.event.player.PlayerElytraBoostEvent event = new com.destroystokyo.paper.event.player.PlayerElytraBoostEvent((org.bukkit.entity.Player) player.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asBukkitMirror(itemStack), (org.bukkit.entity.Firework) delayed.projectile().getBukkitEntity(), org.bukkit.craftbukkit.CraftEquipmentSlot.getHand(hand));
                            if (event.callEvent() && delayed.attemptSpawn()) {
                                player.awardStat(Stats.ITEM_USED.get(this)); // Moved up from below
                                if (player.dropAllLeashConnections(player, hand)) { // Paper - PlayerUnleashEntityEvent
                                    level.playSound(null, player, SoundEvents.LEAD_BREAK, SoundSource.NEUTRAL);
                                }
                                if (event.shouldConsume() && !player.hasInfiniteMaterials()) {
                                    itemStack.shrink(1); // Moved up from below
                                } else {
                                    player.containerMenu.forceHeldSlot(hand);
                                }
                            } else {
                                player.containerMenu.forceHeldSlot(hand);
            """);
        }
        source.replace("after FireworkRocketItem/use(Level, Player, InteractionHand)/if [3/3]", "after FireworkRocketItem/use(Level, Player, InteractionHand)/call get", """
                        // Moved up consume and changed consume to shrink
                        // Paper end - PlayerElytraBoostEvent
        """);
    }
}
