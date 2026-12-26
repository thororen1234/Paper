package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SnowGolem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("SnowGolem/aiStep()/call onFire", """
                        this.hurtServer(serverLevel, this.damageSources().melting(), 1.0F); // CraftBukkit - DamageSources.ON_FIRE -> CraftEventFactory.MELTING
        """);
        source.replace("SnowGolem/aiStep()/call setBlockAndUpdate", """
                            if (!org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFormEvent(this.level(), blockPos, blockState, this)) continue; // CraftBukkit
        """);
        source.replace("SnowGolem/mobInteract(Player, InteractionHand)/call shear", """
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
        source.insert("head SnowGolem/shear(ServerLevel, SoundSource, ItemStack)/block", """
                // Paper start - custom shear drops
                this.shear(level, soundSource, shears, this.generateDefaultDrops(level, shears));
            }

            @Override
            public java.util.List<ItemStack> generateDefaultDrops(final ServerLevel serverLevel, final ItemStack shears) {
                final java.util.List<ItemStack> drops = new it.unimi.dsi.fastutil.objects.ObjectArrayList<>();
                this.dropFromShearingLootTable(serverLevel, BuiltInLootTables.SHEAR_SNOW_GOLEM, shears, (ignored, stack) -> {
                    drops.add(stack);
                });
                return drops;
            }

            @Override
            public void shear(ServerLevel level, SoundSource soundSource, ItemStack shears, java.util.List<ItemStack> drops) {
                // Paper end - custom shear drops
        """);
        source.replace("before SnowGolem/shear(ServerLevel, SoundSource, ItemStack)/call dropFromShearingLootTable", "tail SnowGolem/shear(ServerLevel, SoundSource, ItemStack)", """
                drops.forEach(itemStack -> { // Paper - custom shear drops
                    this.forceDrops = true; // CraftBukkit
                    this.spawnAtLocation(level, itemStack, this.getEyeHeight());
                    this.forceDrops = false; // CraftBukkit
                });
        """);
    }
}
