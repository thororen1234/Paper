package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FireworkRocketItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after FireworkRocketItem/useOn(UseOnContext)/fireworkRocketEntity", "after FireworkRocketItem/useOn(UseOnContext)/call shrink", """
                    fireworkRocketEntity.spawningEntity = context.getPlayer() == null ? null : context.getPlayer().getUUID(); // Paper
                    // Paper start - PlayerLaunchProjectileEvent
                    com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent event = new com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent((org.bukkit.entity.Player) context.getPlayer().getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemStack), (org.bukkit.entity.Firework) fireworkRocketEntity.getBukkitEntity());
                    if (!event.callEvent() || !level.addFreshEntity(fireworkRocketEntity)) return InteractionResult.PASS;
                    if (event.shouldConsume() && !context.getPlayer().getAbilities().instabuild) itemStack.shrink(1);
                    else if (context.getPlayer() instanceof net.minecraft.server.level.ServerPlayer) ((net.minecraft.server.level.ServerPlayer) context.getPlayer()).getBukkitEntity().updateInventory();
                    // Paper end - PlayerLaunchProjectileEvent
        """);
        source.replace("after FireworkRocketItem/use(Level, Player, InteractionHand)/fireworkRocketEntity", "before FireworkRocketItem/use(Level, Player, InteractionHand)/call shrink", """
                        fireworkRocketEntity.spawningEntity = user.getUUID(); // Paper
                        // Paper start - PlayerElytraBoostEvent
                        com.destroystokyo.paper.event.player.PlayerElytraBoostEvent event = new com.destroystokyo.paper.event.player.PlayerElytraBoostEvent((org.bukkit.entity.Player) user.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemStack), (org.bukkit.entity.Firework) fireworkRocketEntity.getBukkitEntity(), org.bukkit.craftbukkit.CraftEquipmentSlot.getHand(hand));
                        if (event.callEvent() && world.addFreshEntity(fireworkRocketEntity)) {
                            user.awardStat(Stats.ITEM_USED.get(this));
                            if (event.shouldConsume() && !user.getAbilities().instabuild) {
        """);
        source.insert("after FireworkRocketItem/use(Level, Player, InteractionHand)/call shrink", """
                            } else ((net.minecraft.server.level.ServerPlayer) user).getBukkitEntity().updateInventory();
                        } else if (user instanceof net.minecraft.server.level.ServerPlayer) {
                            ((net.minecraft.server.level.ServerPlayer) user).getBukkitEntity().updateInventory();
                            // Paper end - PlayerElytraBoostEvent
        """);
        source.replace("FireworkRocketItem/use(Level, Player, InteractionHand)/call get", """
                        // user.awardStat(Stats.ITEM_USED.get(this)); // Paper - PlayerElytraBoostEvent; move up
        """);
    }
}
