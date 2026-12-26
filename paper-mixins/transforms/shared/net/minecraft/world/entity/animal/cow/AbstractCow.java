package io.papermc.paper.transforms.net.minecraft.world.entity.animal.cow;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractCow implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before AbstractCow/mobInteract(Player, InteractionHand)/call playSound", """
                    // CraftBukkit start - Got milk?
                    org.bukkit.event.player.PlayerBucketFillEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerBucketFillEvent(player.level(), player, this.blockPosition(), this.blockPosition(), null, itemStack, Items.MILK_BUCKET, hand);
                    if (event.isCancelled()) {
                        player.containerMenu.sendAllDataToRemote(); // Paper - Fix inventory desync
                        return InteractionResult.PASS;
                    }
                    // CraftBukkit end
        """);
        source.replace("AbstractCow/mobInteract(Player, InteractionHand)/call createFilledResult", """
                    ItemStack bucketOrMilkBucket = ItemUtils.createFilledResult(itemStack, player, org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItemStack())); // CraftBukkit
        """);
    }
}
