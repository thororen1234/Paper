package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NameTagItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "before NameTagItem/interactLivingEntity(ItemStack, Player, LivingEntity, InteractionHand)/call setCustomName", "after NameTagItem/interactLivingEntity(ItemStack, Player, LivingEntity, InteractionHand)/mob",
            //?} else {
            /*"after NameTagItem/interactLivingEntity(ItemStack, Player, LivingEntity, InteractionHand)/call isAlive", "after NameTagItem/interactLivingEntity(ItemStack, Player, LivingEntity, InteractionHand)/mob",
            *///?}
            """
                        // Paper start - Add PlayerNameEntityEvent
                        io.papermc.paper.event.player.PlayerNameEntityEvent event = new io.papermc.paper.event.player.PlayerNameEntityEvent(((net.minecraft.server.level.ServerPlayer) user).getBukkitEntity(), entity.getBukkitLivingEntity(), io.papermc.paper.adventure.PaperAdventure.asAdventure(stack.getHoverName()), true);
                        if (!event.callEvent()) return InteractionResult.PASS;
                        LivingEntity newEntity = ((org.bukkit.craftbukkit.entity.CraftLivingEntity) event.getEntity()).getHandle();
                        newEntity.setCustomName(event.getName() != null ? io.papermc.paper.adventure.PaperAdventure.asVanilla(event.getName()) : null);
                        if (event.isPersistent() && newEntity instanceof Mob mob) {
                        // Paper end - Add PlayerNameEntityEvent
        """);
    }
}
