package io.papermc.paper.transforms.net.minecraft.world.entity.animal.goat;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Goat implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Goat/mobInteract(Player, InteractionHand)/access PASS", """
                        player.containerMenu.sendAllDataToRemote(); // Paper - Fix inventory desync
        """);
        source.insert("before Goat/mobInteract(Player, InteractionHand)/use super", """
                    boolean isFood = this.isFood(itemstack); // Paper - track before stack is possibly decreased to 0 (Fixes MC-244739)
        """);
        source.replace("Goat/mobInteract(Player, InteractionHand)/call isFood", """
                    if (enuminteractionresult.consumesAction() && isFood) { // Paper
        """);
        source.replace("before Goat/dropHorn()/use entityitem", "tail Goat/dropHorn()/block [3/6]", """
                    return this.spawnAtLocation((net.minecraft.server.level.ServerLevel) this.level(), entityitem) != null; // Paper - Call EntityDropItemEvent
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
            // Paper end - Goat ram API
        """);
    }
}
