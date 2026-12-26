package io.papermc.paper.transforms.net.minecraft.world.entity.animal.goat;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Goat implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Goat/mobInteract(Player, InteractionHand)/call playSound", """
                    // CraftBukkit start - Got milk?
                    org.bukkit.event.player.PlayerBucketFillEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerBucketFillEvent(player.level(), player, this.blockPosition(), this.blockPosition(), null, heldItem, Items.MILK_BUCKET, hand);

                    if (event.isCancelled()) {
                        player.containerMenu.sendAllDataToRemote(); // Paper - Fix inventory desync
                        return InteractionResult.PASS;
                    }
                    // CraftBukkit end
        """);
        source.replace("Goat/mobInteract(Player, InteractionHand)/call createFilledResult", """
                    ItemStack bucketOrMilkBucket = ItemUtils.createFilledResult(heldItem, player, org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getItemStack())); // CraftBukkit
        """);
        source.replace("before Goat/dropHorn()/call addFreshEntity", "tail Goat/dropHorn()", """
                return this.spawnAtLocation((ServerLevel) this.level(), itemEntity) != null; // Paper - Call EntityDropItemEvent
        """);
        source.insert("after Goat/checkGoatSpawnRules(EntityType<? extends Animal>, LevelAccessor, EntitySpawnReason, BlockPos, RandomSource)", """

            // Paper start - Goat ram API
            public void ram(net.minecraft.world.entity.LivingEntity entity) {
                Brain<Goat> brain = this.getBrain();
                brain.setMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.RAM_TARGET, entity.position());
                brain.eraseMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.RAM_COOLDOWN_TICKS);
                brain.eraseMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.BREED_TARGET);
                brain.eraseMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.TEMPTING_PLAYER);
                brain.setActiveActivityIfPossible(net.minecraft.world.entity.schedule.Activity.RAM);
            }
            // Paper end - Goat ram API
        """);
    }
}
