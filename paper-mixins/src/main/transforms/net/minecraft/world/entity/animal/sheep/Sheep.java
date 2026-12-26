package io.papermc.paper.transforms.net.minecraft.world.entity.animal.sheep;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Sheep implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Sheep/mobInteract(Player, InteractionHand)/call shear", """
                        // Paper start - call PlayerShearEntityEvent
                        java.util.List<ItemStack> drops = this.generateDefaultDrops(level, itemStack);
                        org.bukkit.event.player.PlayerShearEntityEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.handlePlayerShearEntityEvent(player, this, itemStack, hand, drops);
                        if (event.isCancelled()) {
                            return InteractionResult.PASS;
                        }
                        drops = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getDrops());
                        this.shear(level, SoundSource.PLAYERS, itemStack, drops);
                        // Paper end - call PlayerShearEntityEvent
        """);
        if (source.version().equals("26.4.1")) {
            source.replace("Sheep/mobInteract(Player, InteractionHand)/call setColor", """
                                // CraftBukkit start
                                byte bColor = (byte) dyeColor.getId();
                                org.bukkit.event.entity.SheepDyeWoolEvent event = new org.bukkit.event.entity.SheepDyeWoolEvent((org.bukkit.entity.Sheep) getBukkitEntity(), org.bukkit.DyeColor.getByWoolData(bColor), (org.bukkit.entity.Player) player.getBukkitEntity());
                                level().getCraftServer().getPluginManager().callEvent(event);

                                if (event.isCancelled()) {
                                    return InteractionResult.PASS;
                                }

                                setColor(DyeColor.byId((byte) event.getColor().getWoolData()));
                                // CraftBukkit end
            """);
        }
        source.insert("before Sheep/shear(ServerLevel, SoundSource, ItemStack)/call playSound", """
                // Paper start - custom shear drops
                this.shear(level, soundSource, tool, this.generateDefaultDrops(level, tool));
            }

            @Override
            public java.util.List<ItemStack> generateDefaultDrops(final ServerLevel level, final ItemStack tool) {
                final java.util.List<ItemStack> drops = new it.unimi.dsi.fastutil.objects.ObjectArrayList<>();
                this.dropFromShearingLootTable(level, BuiltInLootTables.SHEAR_SHEEP, tool, (ignored, stack) -> {
                    for (int i = 0; i < stack.getCount(); ++i) drops.add(stack.copyWithCount(1));
                });
                return drops;
            }

            @Override
            public void shear(final ServerLevel level, final SoundSource soundSource, final ItemStack tool, final java.util.List<ItemStack> drops) {
                // Paper end - custom shear drops
        """);
        source.replace("before Sheep/shear(ServerLevel, SoundSource, ItemStack)/call dropFromShearingLootTable", "after Sheep/shear(ServerLevel, SoundSource, ItemStack)/call copyWithCount", """
                drops.forEach(itemStack -> { // Paper - custom drops - loop in generated default drops
                    { // Paper - custom drops - loop in generated default drops
                        ItemEntity entity = this.spawnAtLocation(level, itemStack, 1.0F); // Paper - custom drops - copy already done above
        """);
        source.insert("before Sheep/ate()/call ate", """
                if (!new org.bukkit.event.entity.SheepRegrowWoolEvent((org.bukkit.entity.Sheep) this.getBukkitEntity()).callEvent()) return; // CraftBukkit
        """);
    }
}
