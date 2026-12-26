package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Bucketable implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Bucketable/bucketMobPickup(Player, InteractionHand, T)/call playSound", """
                    // CraftBukkit start
                    // pickupEntity.playSound(pickupEntity.getPickupSound(), 1.0F, 1.0F); // CraftBukkit - moved down
        """);
        source.insert("before Bucketable/bucketMobPickup(Player, InteractionHand, T)/call createFilledResult", """
                    org.bukkit.event.player.PlayerBucketEntityEvent playerBucketFishEvent = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerFishBucketEvent(pickupEntity, player, itemStack, bucket, hand);
                    bucket = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(playerBucketFishEvent.getEntityBucket());
                    if (playerBucketFishEvent.isCancelled()) {
                        // Paper start - Fix inventory desync
                        if (player.hasInfiniteMaterials() || itemStack.getCount() > 1) {
                            player.containerMenu.sendAllDataToRemote();
                        } else {
                            player.containerMenu.forceHeldSlot(hand);
                        }
                        // Paper end - Fix inventory desync
                        pickupEntity.resendPossiblyDesyncedEntityData((ServerPlayer) player); // Paper
                        return Optional.of(InteractionResult.FAIL);
                    }
                    pickupEntity.playSound(pickupEntity.getPickupSound(), 1.0F, 1.0F);
                    // CraftBukkit end
        """);
        source.replace("Bucketable/bucketMobPickup(Player, InteractionHand, T)/call discard", """
                    pickupEntity.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.PICKUP); // CraftBukkit - add Bukkit remove cause
        """);
    }
}
