package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Sheep implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before Sheep/mobInteract(Player, InteractionHand)/logical_complement", "after Sheep/mobInteract(Player, InteractionHand)/access PASS", """
                            // Paper start - custom shear drops
                            java.util.List<ItemStack> drops = this.generateDefaultDrops(worldserver, itemstack);
                            org.bukkit.event.player.PlayerShearEntityEvent event = CraftEventFactory.handlePlayerShearEntityEvent(player, this, itemstack, hand, drops);
                            if (event != null) {
                                if (event.isCancelled()) {
                                    return InteractionResult.PASS;
                                }
                                drops = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getDrops());
                            // Paper end - custom shear drops
        """);
        source.replace("Sheep/mobInteract(Player, InteractionHand)/call shear", """
                            this.shear(worldserver, SoundSource.PLAYERS, itemstack, drops); // Paper - custom shear drops
        """);
        source.insert("before Sheep/shear(ServerLevel, SoundSource, ItemStack)/use Entity", """
                // Paper start - custom shear drops
                this.shear(world, shearedSoundCategory, shears, this.generateDefaultDrops(world, shears));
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
            public void shear(ServerLevel world, SoundSource shearedSoundCategory, ItemStack shears, java.util.List<ItemStack> drops) {
                final ServerLevel worldserver1 = world; // Named for lambda consumption
                // Paper end - custom shear drops
        """);
        source.replace("before Sheep/shear(ServerLevel, SoundSource, ItemStack)/itemstack1", "after Sheep/shear(ServerLevel, SoundSource, ItemStack)/i", """
                drops.forEach(itemstack1 -> { // Paper - custom drops - loop in generated default drops
                    if (true) { // Paper - custom drops - loop in generated default drops
        """);
        source.replace("Sheep/shear(ServerLevel, SoundSource, ItemStack)/entityitem", """
                        ItemEntity entityitem = this.spawnAtLocation(worldserver1, itemstack1, 1.0F); // Paper - custom drops - copy already done above
        """);
    }
}
