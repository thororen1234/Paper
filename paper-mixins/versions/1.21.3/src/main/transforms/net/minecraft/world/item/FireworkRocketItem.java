package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FireworkRocketItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("FireworkRocketItem/useOn(UseOnContext)/use Projectile", """
                    final Projectile.Delayed<FireworkRocketEntity> fireworkRocketEntity = Projectile.spawnProjectileDelayed( // Paper - PlayerLaunchProjectileEvent
        """);
        source.replace("after FireworkRocketItem/useOn(UseOnContext)/use serverLevel", "after FireworkRocketItem/useOn(UseOnContext)/use itemStack [2/3]", """
                        itemStack, f -> f.spawningEntity = context.getPlayer() == null ? null : context.getPlayer().getUUID()  // Paper - firework api - assign spawning entity uuid
        """);
        source.replace("FireworkRocketItem/useOn(UseOnContext)/call shrink", """
                    // Paper start - PlayerLaunchProjectileEvent
                    com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent event = new com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent((org.bukkit.entity.Player) context.getPlayer().getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemStack), (org.bukkit.entity.Firework) fireworkRocketEntity.projectile().getBukkitEntity());
                    if (!event.callEvent() || !fireworkRocketEntity.attemptSpawn()) return InteractionResult.PASS;
                    if (event.shouldConsume() && !context.getPlayer().hasInfiniteMaterials()) itemStack.shrink(1);
                    else if (context.getPlayer() instanceof net.minecraft.server.level.ServerPlayer) ((net.minecraft.server.level.ServerPlayer) context.getPlayer()).getBukkitEntity().updateInventory();
                    // Paper end - PlayerLaunchProjectileEvent
        """);
        source.replace("before FireworkRocketItem/use(Level, Player, InteractionHand)/use Projectile", "after FireworkRocketItem/use(Level, Player, InteractionHand)/call get", """
                        // Paper start - PlayerElytraBoostEvent
                        final Projectile.Delayed<FireworkRocketEntity> delayed = Projectile.spawnProjectileDelayed(new FireworkRocketEntity(world, itemStack, user), serverLevel, itemStack, f -> f.spawningEntity = user.getUUID());  // Paper - firework api - assign spawning entity uuid
                        com.destroystokyo.paper.event.player.PlayerElytraBoostEvent event = new com.destroystokyo.paper.event.player.PlayerElytraBoostEvent((org.bukkit.entity.Player) user.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemStack), (org.bukkit.entity.Firework) delayed.projectile().getBukkitEntity(), org.bukkit.craftbukkit.CraftEquipmentSlot.getHand(hand));
                        if (event.callEvent() && delayed.attemptSpawn()) {
                            user.awardStat(Stats.ITEM_USED.get(this)); // Moved up from below
                            if (event.shouldConsume() && !user.hasInfiniteMaterials()) {
                                itemStack.shrink(1); // Moved up from below
                            } else ((net.minecraft.server.level.ServerPlayer) user).getBukkitEntity().updateInventory();
                        } else {
                            ((net.minecraft.server.level.ServerPlayer) user).getBukkitEntity().updateInventory();
                        }
                        // Moved up consume/stat
                        // Paper end - PlayerElytraBoostEvent
        """);
    }
}
