package io.papermc.paper.transforms.net.minecraft.world.entity.animal.golem;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SnowGolem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("SnowGolem/aiStep()/call onFire", """
                        this.hurtServer(serverLevel, this.damageSources().onFire().knownCause(org.bukkit.event.entity.EntityDamageEvent.DamageCause.MELTING), 1.0F); // CraftBukkit
        """);
        source.replace("SnowGolem/aiStep()/call setBlockAndUpdate", """
                            if (!org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFormEvent(this.level(), snowPos, snow, net.minecraft.world.level.block.Block.UPDATE_ALL, this)) continue; // CraftBukkit
        """);
        source.replace("SnowGolem/mobInteract(Player, InteractionHand)/call shear", """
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
        source.insert("before SnowGolem/shear(ServerLevel, SoundSource, ItemStack)/call playSound", """
                // Paper start - custom shear drops
                this.shear(level, soundSource, tool, this.generateDefaultDrops(level, tool));
            }

            @Override
            public java.util.List<ItemStack> generateDefaultDrops(final ServerLevel level, final ItemStack tool) {
                final java.util.List<ItemStack> drops = new it.unimi.dsi.fastutil.objects.ObjectArrayList<>();
                this.dropFromShearingLootTable(level, BuiltInLootTables.SHEAR_SNOW_GOLEM, tool, (ignored, stack) -> {
                    drops.add(stack);
                });
                return drops;
            }

            @Override
            public void shear(final ServerLevel level, final SoundSource soundSource, final ItemStack tool, final java.util.List<ItemStack> drops) {
                // Paper end - custom shear drops
        """);
        source.replace("SnowGolem/shear(ServerLevel, SoundSource, ItemStack)/call getEyeHeight", """
                // Paper start - custom shear drops
                drops.forEach(drop -> {
                    this.spawnAtLocation(level, drop, this.getEyeHeight());
                });
                // Paper end - custom shear drops
        """);
    }
}
