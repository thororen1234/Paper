package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Bucketable implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Bucketable/bucketMobPickup(Player, InteractionHand, T)/float_literal", """
                    // CraftBukkit start
                    // entity.playSound(entity.getPickupSound(), 1.0F, 1.0F); // CraftBukkit - moved down
        """);
        source.insert("before Bucketable/bucketMobPickup(Player, InteractionHand, T)/itemStack", """
                    org.bukkit.event.player.PlayerBucketEntityEvent playerBucketFishEvent = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerFishBucketEvent(entity, player, itemInHand, bucketItemStack, hand);
                    bucketItemStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(playerBucketFishEvent.getEntityBucket());
                    if (playerBucketFishEvent.isCancelled()) {
                        player.containerMenu.sendAllDataToRemote(); // We need to update inventory to resync client's bucket
                        entity.resendPossiblyDesyncedEntityData((ServerPlayer) player); // Paper
                        return Optional.of(InteractionResult.FAIL);
                    }
                    entity.playSound(entity.getPickupSound(), 1.0F, 1.0F);
                    // CraftBukkit end
        """);
        source.replace("Bucketable/bucketMobPickup(Player, InteractionHand, T)/call discard", """
                    entity.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.PICKUP); // CraftBukkit - add Bukkit remove cause
        """);
    }
}
