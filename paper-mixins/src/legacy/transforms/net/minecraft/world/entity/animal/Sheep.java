package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Sheep implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before Sheep/mobInteract(Player, InteractionHand)/call handlePlayerShearEntityEvent", "after Sheep/mobInteract(Player, InteractionHand)/access PASS", """
                        // Paper start - custom shear drops
                        java.util.List<ItemStack> drops = this.generateDefaultDrops();
                        org.bukkit.event.player.PlayerShearEntityEvent event = CraftEventFactory.handlePlayerShearEntityEvent(player, this, itemstack, hand, drops);
                        if (event != null) {
                            if (event.isCancelled()) {
                                return InteractionResult.PASS;
                            }
                            drops = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getDrops());
        """);
        source.insert("after Sheep/mobInteract(Player, InteractionHand)/if [3/3]", """
                        // Paper end - custom shear drops
        """);
        source.replace("Sheep/mobInteract(Player, InteractionHand)/call shear", """
                        this.shear(SoundSource.PLAYERS, drops); // Paper
        """);
        source.insert("after Sheep/shear(SoundSource)/modifiers", """
                // Paper start - custom shear drops
                this.shear(shearedSoundCategory, this.generateDefaultDrops());
            }

            @Override
            public java.util.List<ItemStack> generateDefaultDrops() {
                int count = 1 + this.random.nextInt(3);
                java.util.List<ItemStack> dropEntities = new java.util.ArrayList<>(count);
                for (int j = 0; j < count; ++j) {
                    dropEntities.add(new ItemStack(Sheep.ITEM_BY_DYE.get(this.getColor())));
                }
                return dropEntities;
            }

            @Override
            public void shear(SoundSource shearedSoundCategory, java.util.List<ItemStack> drops) {
                // Paper end - custom shear drops
        """);
        source.replace("Sheep/shear(SoundSource)/j", """
                for (final ItemStack drop : drops) { // Paper - custom shear drops (moved drop generation to separate method)
        """);
        source.replace("Sheep/shear(SoundSource)/call get", """
                    ItemEntity entityitem = this.spawnAtLocation(drop, 1); // Paper - custom shear drops
        """);
    }
}
