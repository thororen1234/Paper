package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Bogged implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before Bogged/mobInteract(Player, InteractionHand)/call handlePlayerShearEntityEvent", "after Bogged/mobInteract(Player, InteractionHand)/access PASS", """
                    // Paper start - expose drops in event
                    java.util.List<net.minecraft.world.item.ItemStack> drops = generateDefaultDrops();
                    final org.bukkit.event.player.PlayerShearEntityEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.handlePlayerShearEntityEvent(player, this, itemstack, hand, drops);
                    if (event != null) {
                        if (event.isCancelled()) {
                            if (player instanceof final net.minecraft.server.level.ServerPlayer serverPlayer) this.resendPossiblyDesyncedDataValues(java.util.List.of(Bogged.DATA_SHEARED), serverPlayer);
                            return InteractionResult.PASS;
                        }
                        drops = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getDrops());
                    // Paper end - expose drops in event
        """);
        source.replace("Bogged/mobInteract(Player, InteractionHand)/call shear", """
                    this.shear(SoundSource.PLAYERS, drops); // Paper - expose drops in event
        """);
        source.insert("head Bogged/shear(SoundSource)/block", """
            // Paper start - shear drop API
                this.shear(shearedSoundCategory, generateDefaultDrops());
            }

            @Override
            public void shear(SoundSource shearedSoundCategory, java.util.List<net.minecraft.world.item.ItemStack> drops) {
            // Paper end - shear drop API
        """);
        source.replace("after Bogged/shear(SoundSource)/type_cast", "before Bogged/shear(SoundSource)/call setSheared", """
                this.spawnDrops(drops); // Paper - shear drop API
        """);
        source.insert("head Bogged/spawnShearedMushrooms()", """
            // Paper start - shear drops API
                this.spawnDrops(generateDefaultDrops()); // Only here for people calling spawnSheardMushrooms. Not used otherwise.
            }
            private void spawnDrops(java.util.List<net.minecraft.world.item.ItemStack> drops) {
                drops.forEach(stack -> {
                    this.forceDrops = true;
                    this.spawnAtLocation(stack, this.getBbHeight());
                    this.forceDrops = false;
                });
            }
            private void generateShearedMushrooms(java.util.function.Consumer<ItemStack> stackConsumer) {
            // Paper end - shear drops API
        """);
        source.replace("Bogged/spawnShearedMushrooms()/call getBbHeight", """
                        stackConsumer.accept(itemstack); // Paper
        """);
        source.insert("after Bogged/spawnShearedMushrooms()", """

            // Paper start - shear drops API
            @Override
            public java.util.List<ItemStack> generateDefaultDrops() {
                final java.util.List<ItemStack> drops = new java.util.ArrayList<>();
                this.generateShearedMushrooms(drops::add);
                return drops;
            }
            // Paper end - shear drops API
        """);
    }
}
