package io.papermc.paper.transforms.net.minecraft.world.entity.animal.cow;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MushroomCow implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("MushroomCow/mobInteract(Player, InteractionHand)/call shear", """
                        // Paper start - call PlayerShearEntityEvent
                        java.util.List<ItemStack> drops = this.generateDefaultDrops(level, itemStack);
                        org.bukkit.event.player.PlayerShearEntityEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.handlePlayerShearEntityEvent(player, this, itemStack, hand, drops);
                        if (event.isCancelled()) return InteractionResult.PASS;
                        drops = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getDrops());
                        this.shear(level, SoundSource.PLAYERS, itemStack, drops);
                        // Paper end - call PlayerShearEntityEvent
        """);
        source.insert("before MushroomCow/shear(ServerLevel, SoundSource, ItemStack)/call playSound", """
                // Paper start - custom shear drops
                this.shear(level, soundSource, tool, this.generateDefaultDrops(level, tool));
            }

            @Override
            public java.util.List<ItemStack> generateDefaultDrops(final ServerLevel level, final ItemStack tool) {
                final java.util.List<ItemStack> drops = new it.unimi.dsi.fastutil.objects.ObjectArrayList<>();
                this.dropFromShearingLootTable(level, BuiltInLootTables.SHEAR_MOOSHROOM, tool, (ignored, stack) -> {
                    for (int i = 0; i < stack.getCount(); ++i) drops.add(stack.copyWithCount(1));
                });
                return drops;
            }

            @Override
            public void shear(final ServerLevel level, final SoundSource soundSource, final ItemStack tool, java.util.List<ItemStack> drops) {
                // Paper end
        """);
        source.replace("before MushroomCow/shear(ServerLevel, SoundSource, ItemStack)/call dropFromShearingLootTable", "after MushroomCow/shear(ServerLevel, SoundSource, ItemStack)/for_loop", """
                    // Paper start - custom shear drops; moved drop generation to separate method
                    drops.forEach(drop -> {
                        this.spawnAtLocation(level, new ItemEntity(this.level(), this.getX(), this.getY(1.0), this.getZ(), drop));
        """);
        source.replace("after MushroomCow/shear(ServerLevel, SoundSource, ItemStack)/call dropFromShearingLootTable", "after MushroomCow/shear(ServerLevel, SoundSource, ItemStack)/call convertTo", """
                    // Paper end - custom shear drops
                }, org.bukkit.event.entity.EntityTransformEvent.TransformReason.SHEARED, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.SHEARED); // CraftBukkit
        """);
    }
}
