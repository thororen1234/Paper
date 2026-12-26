package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MobBucketItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("MobBucketItem/spawn(ServerLevel, ItemStack, BlockPos)/call addFreshEntityWithPassengers", """
                    level.addFreshEntityWithPassengers(mob, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.BUCKET); // Paper - Add SpawnReason
        """);
        source.replace("MobBucketItem/emptyContents(LivingEntity, Level, BlockPos, BlockHitResult)/pos", """
            public boolean emptyContents(final @Nullable LivingEntity user, final Level level, final BlockPos pos, final @Nullable BlockHitResult hitResult, final net.minecraft.core.Direction direction, final BlockPos clicked, final ItemStack itemStack, final net.minecraft.world.InteractionHand hand) { // Paper
        """);
        source.insert("before MobBucketItem/emptyContents(LivingEntity, Level, BlockPos, BlockHitResult)/call playEmptySound", """
                    // Paper start - call PlayerBucketEmptyEvent for mobs in buckets without fluids
                    if (user instanceof net.minecraft.world.entity.player.Player player) {
                        org.bukkit.event.player.PlayerBucketEmptyEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerBucketEmptyEvent(level, player, pos, clicked, direction, itemStack, hand);
                        if (event.isCancelled()) {
                            player.containerMenu.sendAllDataToRemote(); // SPIGOT-4541
                            return false;
                        }
                        BucketItem.itemLeftInHandAfterPlayerBucketEmptyEvent = event.getItemStack() != null ? event.getItemStack().equals(org.bukkit.inventory.ItemStack.of(org.bukkit.Material.BUCKET)) ? null : org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItemStack()) : ItemStack.EMPTY; // Paper - Fix PlayerBucketEmptyEvent result itemstack
                    }
                    // Paper end
        """);
        source.replace("MobBucketItem/emptyContents(LivingEntity, Level, BlockPos, BlockHitResult)/call emptyContents", """
                    return super.emptyContents(user, level, pos, hitResult, direction, clicked, itemStack, hand); // Paper
        """);
    }
}
