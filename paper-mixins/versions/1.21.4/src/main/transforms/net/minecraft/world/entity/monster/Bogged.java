package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Bogged implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Bogged/mobInteract(Player, InteractionHand)/call shear", """
                        // CraftBukkit start
                        // Paper start - custom shear drops
                        java.util.List<ItemStack> drops = this.generateDefaultDrops(serverLevel, itemInHand);
                        org.bukkit.event.player.PlayerShearEntityEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.handlePlayerShearEntityEvent(player, this, itemInHand, hand, drops);
                        if (event != null) {
                            if (event.isCancelled()) {
                                return InteractionResult.PASS;
                            }
                            drops = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getDrops());
                            // Paper end - custom shear drops
                        }
                        // CraftBukkit end
                        this.shear(serverLevel, SoundSource.PLAYERS, itemInHand, drops); // Paper - custom shear drops
        """);
        source.insert("head Bogged/shear(ServerLevel, SoundSource, ItemStack)/block", """
            // Paper start - custom shear drops
                this.shear(level, soundSource, shears, this.generateDefaultDrops(level, shears));
            }

            @Override
            public java.util.List<ItemStack> generateDefaultDrops(final ServerLevel serverLevel, final ItemStack shears) {
                final java.util.List<ItemStack> drops = new it.unimi.dsi.fastutil.objects.ObjectArrayList<>();
                this.dropFromShearingLootTable(serverLevel, BuiltInLootTables.BOGGED_SHEAR, shears, (ignored, stack) -> {
                    drops.add(stack);
                });
                return drops;
            }

            @Override
            public void shear(ServerLevel level, SoundSource soundSource, ItemStack shears, java.util.List<ItemStack> drops) {
            // Paper end - custom shear drops
        """);
        source.replace("Bogged/shear(ServerLevel, SoundSource, ItemStack)/use shears", """
                this.spawnShearedMushrooms(level, shears, drops); // Paper - custom shear drops
        """);
        source.replace("before Bogged/spawnShearedMushrooms(ServerLevel, ItemStack)", "tail Bogged/spawnShearedMushrooms(ServerLevel, ItemStack)", """
            // Paper start - custom shear drops
            private void spawnShearedMushrooms(ServerLevel level, ItemStack stack, java.util.List<ItemStack> drops) {
                this.forceDrops = true; // Paper - Add missing forceDrop toggles
                drops.forEach(drop -> this.spawnAtLocation(level, drop, this.getBbHeight()));
                this.forceDrops = false; // Paper - Add missing forceDrop toggles
                // Paper end - custom shear drops
        """);
    }
}
