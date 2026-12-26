package io.papermc.paper.transforms.net.minecraft.world.entity.monster.skeleton;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Bogged implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Bogged/mobInteract(Player, InteractionHand)/call shear", """
                        // Paper start - call PlayerShearEntityEvent
                        java.util.List<ItemStack> drops = this.generateDefaultDrops(level, itemStack);
                        org.bukkit.event.player.PlayerShearEntityEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.handlePlayerShearEntityEvent(player, this, itemStack, hand, drops);
                        if (event.isCancelled()) {
                            return InteractionResult.PASS;
                        }
                        drops = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getDrops());
                        this.shear(level, SoundSource.PLAYERS, itemStack, drops);
                        // Paper end - call PlayerShearEntityEvent
        """);
        source.insert("before Bogged/shear(ServerLevel, SoundSource, ItemStack)/call playSound", """
                // Paper start - custom shear drops
                this.shear(level, soundSource, tool, this.generateDefaultDrops(level, tool));
            }

            @Override
            public java.util.List<ItemStack> generateDefaultDrops(final ServerLevel level, final ItemStack tool) {
                final java.util.List<ItemStack> drops = new it.unimi.dsi.fastutil.objects.ObjectArrayList<>();
                this.dropFromShearingLootTable(level, BuiltInLootTables.BOGGED_SHEAR, tool, (ignored, stack) -> {
                    drops.add(stack);
                });
                return drops;
            }

            @Override
            public void shear(final ServerLevel level, final SoundSource soundSource, final ItemStack tool, final java.util.List<ItemStack> drops) {
                // Paper end - custom shear drops
        """);
        source.replace("Bogged/shear(ServerLevel, SoundSource, ItemStack)/call spawnShearedMushrooms", """
                this.spawnShearedMushrooms(level, tool, drops); // Paper - custom shear drops
        """);
        source.replace("before Bogged/spawnShearedMushrooms(ServerLevel, ItemStack)", "after Bogged/spawnShearedMushrooms(ServerLevel, ItemStack)/call getBbHeight", """
            // Paper start - custom shear drops
            private void spawnShearedMushrooms(final ServerLevel level, final ItemStack tool, java.util.List<ItemStack> drops) {
                drops.forEach(drop -> this.spawnAtLocation(level, drop, this.getBbHeight()));
                // Paper end - custom shear drops
        """);
    }
}
