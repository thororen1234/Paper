package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SnowGolem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.20.6 {
            "before SnowGolem/mobInteract(Player, InteractionHand)/call handlePlayerShearEntityEvent", "tail SnowGolem/mobInteract(Player, InteractionHand)/block [3/5]",
            //?} else {
            /*"before SnowGolem/mobInteract(Player, InteractionHand)/call handlePlayerShearEntityEvent", "tail SnowGolem/mobInteract(Player, InteractionHand)/block [3/6]",
            *///?}
            """
                    // Paper start - custom shear drops
                    java.util.List<ItemStack> drops = this.generateDefaultDrops();
                    org.bukkit.event.player.PlayerShearEntityEvent event = CraftEventFactory.handlePlayerShearEntityEvent(player, this, itemstack, hand, drops);
                    if (event != null) {
                        if (event.isCancelled()) {
                            return InteractionResult.PASS;
                        }
                        drops = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getDrops());
        """);
        source.insert("after SnowGolem/mobInteract(Player, InteractionHand)/if [2/3]", """
                    // Paper end - custom shear drops
        """);
        source.replace("SnowGolem/mobInteract(Player, InteractionHand)/call shear", """
                    this.shear(SoundSource.PLAYERS, drops); // Paper
        """);
        source.insert("after SnowGolem/shear(SoundSource)/modifiers", """
                // Paper start - custom shear drops
                this.shear(shearedSoundCategory, this.generateDefaultDrops());
            }

            @Override
            public java.util.List<ItemStack> generateDefaultDrops() {
                return java.util.Collections.singletonList(new ItemStack(Items.CARVED_PUMPKIN));
            }

            @Override
            public void shear(SoundSource shearedSoundCategory, java.util.List<ItemStack> drops) {
                // Paper end - custom shear drops
        """);
        source.replace("after SnowGolem/shear(SoundSource)/call setPumpkin", "tail SnowGolem/shear(SoundSource)/block [2/2]",
        //? if >= 1.20.6 {
            """
                    // Paper start - custom shear drops (moved drop generation to separate method)
                    for (final ItemStack drop : drops) {
                        this.forceDrops = true;
                        this.spawnAtLocation(drop, this.getEyeHeight());
                        this.forceDrops = false;
                    }
                    // Paper end - custom shear drops
        """);
        //?} else {
        /*    """
                    // Paper start - custom shear drops (moved drop generation to separate method)
                    for (final ItemStack drop : drops) {
                        this.forceDrops = true;
                        this.spawnAtLocation(drop, 1.7F);
                        this.forceDrops = false;
                    }
                    // Paper end - custom shear drops
        """);
        *///?}
    }
}
