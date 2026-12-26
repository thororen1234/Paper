package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NameTagItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access InteractionHand", """
        // Paper start
        import io.papermc.paper.adventure.PaperAdventure;
        import io.papermc.paper.event.player.PlayerNameEntityEvent;
        // Paper end
        """);
        source.replace("after NameTagItem/interactLivingEntity(ItemStack, Player, LivingEntity, InteractionHand)/call isAlive", "after NameTagItem/interactLivingEntity(ItemStack, Player, LivingEntity, InteractionHand)/type_cast", """
                        // Paper start
                        PlayerNameEntityEvent event = new PlayerNameEntityEvent(((net.minecraft.server.level.ServerPlayer) user).getBukkitEntity(), entity.getBukkitLivingEntity(), PaperAdventure.asAdventure(stack.getHoverName()), true);
                        if (!event.callEvent()) return InteractionResult.PASS;
                        LivingEntity newEntityLiving = ((org.bukkit.craftbukkit.entity.CraftLivingEntity) event.getEntity()).getHandle();
                        newEntityLiving.setCustomName(event.getName() != null ? PaperAdventure.asVanilla(event.getName()) : null);
                        if (event.isPersistent() && newEntityLiving instanceof Mob) {
                            ((Mob) newEntityLiving).setPersistenceRequired();
                        // Paper end
        """);
    }
}
