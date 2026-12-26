package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SnowGolem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before SnowGolem/mobInteract(Player, InteractionHand)/logical_complement", "tail SnowGolem/mobInteract(Player, InteractionHand)/block [4/5]", """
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
        source.replace("SnowGolem/mobInteract(Player, InteractionHand)/call shear", """
                        this.shear(worldserver, SoundSource.PLAYERS, itemstack, drops); // Paper - custom shear drops
        """);
        source.insert("before SnowGolem/shear(ServerLevel, SoundSource, ItemStack)/type_cast", """
            // Paper start - custom shear drops
                this.shear(world, shearedSoundCategory, shears, this.generateDefaultDrops(world, shears));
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
            public void shear(ServerLevel world, SoundSource shearedSoundCategory, ItemStack shears, java.util.List<ItemStack> drops) {
                final ServerLevel worldserver1 = world; // Named for lambda consumption
            // Paper end - custom shear drops
        """);
        source.replace("SnowGolem/shear(ServerLevel, SoundSource, ItemStack)/itemstack1", """
                drops.forEach(itemstack1 -> { // Paper - custom shear drops
        """);
    }
}
