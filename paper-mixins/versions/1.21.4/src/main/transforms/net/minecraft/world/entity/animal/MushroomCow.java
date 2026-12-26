package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MushroomCow implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("MushroomCow/mobInteract(Player, InteractionHand)/call shear", """
                        // CraftBukkit start
                        // Paper start - custom shear drops
                        java.util.List<ItemStack> drops = this.generateDefaultDrops(serverLevel, itemInHand);
                        org.bukkit.event.player.PlayerShearEntityEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.handlePlayerShearEntityEvent(player, this, itemInHand, hand, drops);
                        if (event != null) {
                            if (event.isCancelled()) return InteractionResult.PASS;
                            drops = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getDrops());
                            // Paper end - custom shear drops
                        }
                        // CraftBukkit end
                        this.shear(serverLevel, SoundSource.PLAYERS, itemInHand, drops); // Paper - custom shear drops
        """);
        source.insert("before MushroomCow/shear(ServerLevel, SoundSource, ItemStack)/null_literal", """
                // Paper start - custom shear drops
                this.shear(level, soundSource, shears, this.generateDefaultDrops(level, shears));
            }

            @Override
            public java.util.List<ItemStack> generateDefaultDrops(final ServerLevel serverLevel, final ItemStack shears) {
                final java.util.List<ItemStack> drops = new it.unimi.dsi.fastutil.objects.ObjectArrayList<>();
                this.dropFromShearingLootTable(serverLevel, BuiltInLootTables.SHEAR_MOOSHROOM, shears, (ignored, stack) -> {
                    for (int i = 0; i < stack.getCount(); ++i) drops.add(stack.copyWithCount(1));
                });
                return drops;
            }

            @Override
            public void shear(ServerLevel level, SoundSource soundSource, ItemStack shears, java.util.List<ItemStack> drops) {
                // Paper end
        """);
        source.replace("before MushroomCow/shear(ServerLevel, SoundSource, ItemStack)/itemStack", "after MushroomCow/shear(ServerLevel, SoundSource, ItemStack)/for_loop", """
                    // Paper start - custom shear drops; moved drop generation to separate method
                    drops.forEach(drop -> {
                        this.spawnAtLocation(level, new ItemEntity(this.level(), this.getX(), this.getY(1.0), this.getZ(), drop));
        """);
        source.replace("after MushroomCow/shear(ServerLevel, SoundSource, ItemStack)/call dropFromShearingLootTable", "tail MushroomCow/shear(ServerLevel, SoundSource, ItemStack)", """
                    // Paper end - custom shear drops
                }, org.bukkit.event.entity.EntityTransformEvent.TransformReason.SHEARED, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.SHEARED); // CraftBukkit
        """);
    }
}
