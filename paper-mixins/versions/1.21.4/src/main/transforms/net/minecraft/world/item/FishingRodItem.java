package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FishingRodItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("FishingRodItem/use(Level, Player, InteractionHand)/i", """
                        int i = player.fishing.retrieve(hand, itemInHand); // Paper - Add hand parameter to PlayerFishEvent
        """);
        source.replace("head FishingRodItem/use(Level, Player, InteractionHand)/block [4/5]", "before FishingRodItem/use(Level, Player, InteractionHand)/instance_of", """
                    // CraftBukkit - moved down
        """);
        source.replace("FishingRodItem/use(Level, Player, InteractionHand)/use i1", """
                        // CraftBukkit start
                        FishingHook fishingHook = new FishingHook(player, level, fishingLuckBonus, i1);
                        org.bukkit.event.player.PlayerFishEvent playerFishEvent = new org.bukkit.event.player.PlayerFishEvent((org.bukkit.entity.Player) player.getBukkitEntity(), null, (org.bukkit.entity.FishHook) fishingHook.getBukkitEntity(), org.bukkit.craftbukkit.CraftEquipmentSlot.getHand(hand), org.bukkit.event.player.PlayerFishEvent.State.FISHING);
                        level.getCraftServer().getPluginManager().callEvent(playerFishEvent);

                        if (playerFishEvent.isCancelled()) {
                            player.fishing = null;
                            return InteractionResult.PASS;
                        }
                        level.playSound(
                            null,
                            player.getX(),
                            player.getY(),
                            player.getZ(),
                            SoundEvents.FISHING_BOBBER_THROW,
                            SoundSource.NEUTRAL,
                            0.5F,
                            0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F)
                        );
                        Projectile.spawnProjectile(fishingHook, serverLevel, itemInHand);
                        // CraftBukkit end
        """);
    }
}
