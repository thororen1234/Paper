package io.papermc.paper.transforms.net.minecraft.world.entity.animal.goat;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Goat implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Goat/mobInteract(Player, InteractionHand)/event", """
                    org.bukkit.event.player.PlayerBucketFillEvent event = CraftEventFactory.callPlayerBucketFillEvent((ServerLevel) player.level, player, this.blockPosition(), this.blockPosition(), null, itemstack, Items.MILK_BUCKET, hand); // Paper - add enumHand
        """);
        source.insert("tail Goat", """

            // Paper start - Goat ram API
            public void ram(net.minecraft.world.entity.LivingEntity entity) {
                Brain<Goat> brain = this.getBrain();
                brain.setMemory(MemoryModuleType.RAM_TARGET, entity.position());
                brain.eraseMemory(MemoryModuleType.RAM_COOLDOWN_TICKS);
                brain.eraseMemory(MemoryModuleType.BREED_TARGET);
                brain.eraseMemory(MemoryModuleType.TEMPTING_PLAYER);
                brain.setActiveActivityIfPossible(net.minecraft.world.entity.schedule.Activity.RAM);
            }
            // Paper end
        """);
    }
}
