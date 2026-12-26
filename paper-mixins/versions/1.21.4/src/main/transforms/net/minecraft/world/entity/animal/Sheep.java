package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Sheep implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Sheep/mobInteract(Player, InteractionHand)/call shear", """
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
        source.insert("before Sheep/shear(ServerLevel, SoundSource, ItemStack)/call playSound", """
                // Paper start - custom shear drops
                this.shear(level, soundSource, shears, this.generateDefaultDrops(level, shears));
            }

            @Override
            public java.util.List<ItemStack> generateDefaultDrops(final ServerLevel serverLevel, final ItemStack shears) {
                final java.util.List<ItemStack> drops = new it.unimi.dsi.fastutil.objects.ObjectArrayList<>();
                this.dropFromShearingLootTable(serverLevel, BuiltInLootTables.SHEAR_SHEEP, shears, (ignored, stack) -> {
                    for (int i = 0; i < stack.getCount(); ++i) drops.add(stack.copyWithCount(1));
                });
                return drops;
            }

            @Override
            public void shear(ServerLevel level, SoundSource soundSource, ItemStack shears, java.util.List<ItemStack> drops) {
                // Paper end - custom shear drops
        """);
        source.replace("before Sheep/shear(ServerLevel, SoundSource, ItemStack)/call dropFromShearingLootTable", "after Sheep/shear(ServerLevel, SoundSource, ItemStack)/itemEntity", """
                drops.forEach(itemStack -> { // Paper - custom drops - loop in generated default drops
                    if (true) { // Paper - custom drops - loop in generated default drops
                        this.forceDrops = true; // CraftBukkit
                        ItemEntity itemEntity = this.spawnAtLocation(level, itemStack, 1.0F); // Paper - custom drops - copy already done above
                        this.forceDrops = false; // CraftBukkit
        """);
        source.insert("before Sheep/ate()/call ate", """
                if (!new org.bukkit.event.entity.SheepRegrowWoolEvent((org.bukkit.entity.Sheep) this.getBukkitEntity()).callEvent()) return; // CraftBukkit
        """);
    }
}
