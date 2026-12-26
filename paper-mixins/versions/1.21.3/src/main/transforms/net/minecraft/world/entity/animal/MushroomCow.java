package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MushroomCow implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access EntityDropItemEvent", """
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        """);
        source.replace("before MushroomCow/mobInteract(Player, InteractionHand)/use CraftEventFactory", "tail MushroomCow/mobInteract(Player, InteractionHand)/block [9/16]", """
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
        source.replace("MushroomCow/mobInteract(Player, InteractionHand)/call shear", """
                        this.shear(worldserver, SoundSource.PLAYERS, itemstack, drops); // Paper - custom shear drops
        """);
        source.insert("before MushroomCow/shear(ServerLevel, SoundSource, ItemStack)/use Entity", """
            // Paper start - custom shear drops
                this.shear(world, shearedSoundCategory, shears, this.generateDefaultDrops(world, shears));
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
            public void shear(ServerLevel world, SoundSource shearedSoundCategory, ItemStack shears, java.util.List<ItemStack> drops) {
            // Paper end - custom shear drops
        """);
        source.replace("before MushroomCow/shear(ServerLevel, SoundSource, ItemStack)/itemstack1", "tail MushroomCow/shear(ServerLevel, SoundSource, ItemStack)/block [3/5]", """
                    // Paper start - custom shear drops; moved drop generation to separate method
                    drops.forEach(drop -> {
                        ItemEntity entityitem = new ItemEntity(this.level(), this.getX(), this.getY(1.0D), this.getZ(), drop);
                        this.spawnAtLocation(world, entityitem);
                    // Paper end - custom shear drops; moved drop generation to separate method
        """);
    }
}
