package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DyeItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("DyeItem/interactLivingEntity(ItemStack, Player, LivingEntity, InteractionHand)/call setColor", """
                            // CraftBukkit start
                            byte bColor = (byte) dyeColor.getId();
                            org.bukkit.event.entity.SheepDyeWoolEvent event = new org.bukkit.event.entity.SheepDyeWoolEvent((org.bukkit.entity.Sheep) sheep.getBukkitEntity(), org.bukkit.DyeColor.getByWoolData(bColor), (org.bukkit.entity.Player) player.getBukkitEntity());
                            sheep.level().getCraftServer().getPluginManager().callEvent(event);

                            if (event.isCancelled()) {
                                return InteractionResult.PASS;
                            }

                            sheep.setColor(DyeColor.byId((byte) event.getColor().getWoolData()));
                            // CraftBukkit end
        """);
    }
}
