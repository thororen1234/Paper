package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MushroomCow implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before MushroomCow/mobInteract(Player, InteractionHand)/call handlePlayerShearEntityEvent", "tail MushroomCow/mobInteract(Player, InteractionHand)/block [8/16]", """
                    // Paper start - custom shear drops
                    java.util.List<ItemStack> drops = this.generateDefaultDrops();
                    org.bukkit.event.player.PlayerShearEntityEvent event = CraftEventFactory.handlePlayerShearEntityEvent(player, this, itemstack, hand, drops);
                    if (event != null) {
                        if (event.isCancelled()) {
                            return InteractionResult.PASS;
                        }
                        drops = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getDrops());
        """);
        source.insert("after MushroomCow/mobInteract(Player, InteractionHand)/if [5/9]", """
                    // Paper end - custom shear drops
        """);
        source.replace("MushroomCow/mobInteract(Player, InteractionHand)/call shear", """
                    this.shear(SoundSource.PLAYERS, drops); // Paper - custom shear drops
        """);
        source.insert("after MushroomCow/shear(SoundSource)/modifiers", """
                // Paper start - custom shear drops
                this.shear(shearedSoundCategory, this.generateDefaultDrops());
            }

            @Override
            public java.util.List<ItemStack> generateDefaultDrops() {
                java.util.List<ItemStack> dropEntities = new java.util.ArrayList<>(5);
                for (int i = 0; i < 5; ++i) {
                    dropEntities.add(new ItemStack(this.getVariant().getBlockState().getBlock()));
                }
                return dropEntities;
            }

            @Override
            public void shear(SoundSource shearedSoundCategory, java.util.List<ItemStack> drops) { // If drops is null, need to generate drops
                // Paper end - custom shear drops
        """);
        source.replace("before MushroomCow/shear(SoundSource)/i", "tail MushroomCow/shear(SoundSource)/block [7/8]", """
                        // Paper start - custom shear drops; moved drop generation to separate method
                        for (final ItemStack drop : drops) {
                            ItemEntity entityitem = new ItemEntity(this.level(), this.getX(), this.getY(1.0D), this.getZ(), drop);
                            this.spawnAtLocation(entityitem);
        """);
        source.insert("after MushroomCow/shear(SoundSource)/for_loop", """
                        // Paper end - custom shear drops
        """);
    }
}
