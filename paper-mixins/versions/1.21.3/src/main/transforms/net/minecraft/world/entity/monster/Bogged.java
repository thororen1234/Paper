package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Bogged implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access loot", """
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        """);
        source.replace("before Bogged/mobInteract(Player, InteractionHand)/use org", "after Bogged/mobInteract(Player, InteractionHand)/access PASS", """
                        // Paper start - custom shear drops
                        java.util.List<ItemStack> drops = this.generateDefaultDrops(worldserver, itemstack);
                        org.bukkit.event.player.PlayerShearEntityEvent event = CraftEventFactory.handlePlayerShearEntityEvent(player, this, itemstack, hand, drops);
                        if (event != null) {
                            if (event.isCancelled()) {
                                // this.getEntityData().markDirty(Bogged.DATA_SHEARED); // CraftBukkit - mark dirty to restore sheared state to clients // Paper - no longer needed
                                return InteractionResult.PASS;
                            }
                            drops = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getDrops());
                        // Paper end - custom shear drops
        """);
        source.replace("Bogged/mobInteract(Player, InteractionHand)/call shear", """
                        this.shear(worldserver, SoundSource.PLAYERS, itemstack, drops); // Paper - custom shear drops
        """);
        source.insert("head Bogged/shear(ServerLevel, SoundSource, ItemStack)/block", """
            // Paper start - custom shear drops
                this.shear(world, shearedSoundCategory, shears, this.generateDefaultDrops(world, shears));
            }

            @Override
            public java.util.List<ItemStack> generateDefaultDrops(final ServerLevel serverLevel, final ItemStack shears) {
                final java.util.List<ItemStack> drops = new it.unimi.dsi.fastutil.objects.ObjectArrayList<>();
                this.dropFromShearingLootTable(serverLevel, BuiltInLootTables.BOGGED_SHEAR, shears, (ignored, stack) -> {
                    drops.add(stack);
                });
                return drops;
            }

            @Override
            public void shear(ServerLevel world, SoundSource shearedSoundCategory, ItemStack shears, java.util.List<ItemStack> drops) {
            // Paper end - custom shear drops
        """);
        source.replace("Bogged/shear(ServerLevel, SoundSource, ItemStack)/use shears", """
                this.spawnShearedMushrooms(world, shears, drops); // Paper - custom shear drops
        """);
        source.replace("before Bogged/spawnShearedMushrooms(ServerLevel, ItemStack)", "after Bogged/spawnShearedMushrooms(ServerLevel, ItemStack)/use world", """
            // Paper start - custom shear drops
            private void spawnShearedMushrooms(ServerLevel world, ItemStack shears, java.util.List<ItemStack> drops) {
                final ServerLevel worldserver1 = world; // Named for lambda consumption
                this.forceDrops = true; // Paper - Add missing forceDrop toggles
                drops.forEach(itemstack1 -> {
            // Paper end - custom shear drops
        """);
        source.insert("tail Bogged/spawnShearedMushrooms(ServerLevel, ItemStack)", """
                this.forceDrops = false; // Paper - Add missing forceDrop toggles
        """);
    }
}
