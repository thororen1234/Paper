package io.papermc.paper.transforms.net.minecraft.world.entity.animal.golem;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CopperGolem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before CopperGolem/IGNORE_WEATHERING_TICK", "after CopperGolem/UNSET_WEATHERING_TICK", """
            public static final long IGNORE_WEATHERING_TICK = -2L; // Paper - public
            public static final long UNSET_WEATHERING_TICK = -1L; // Paper - public
        """);
        if (source.version().equals("26.3")) {
            source.replace("CopperGolem/nextWeatheringTick", "    public long nextWeatheringTick = -1L; // Paper - public\n");
        }
        source.replace("CopperGolem/mobInteract(Player, InteractionHand)/call shear", """
                        // Paper start - call PlayerShearEntityEvent
                        java.util.List<ItemStack> drops = this.generateDefaultDrops(serverLevel, itemStack);
                        org.bukkit.event.player.PlayerShearEntityEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.handlePlayerShearEntityEvent(player, this, itemStack, hand, drops);
                        if (event.isCancelled()) return InteractionResult.PASS;
                        drops = org.bukkit.craftbukkit.inventory.CraftItemStack.asNMSCopy(event.getDrops());
                        this.shear(serverLevel, SoundSource.PLAYERS, itemStack, drops);
                        // Paper end - call PlayerShearEntityEvent
        """);
        source.replace("before CopperGolem/turnToStatue(ServerLevel)/call setBlockAndUpdate", "before CopperGolem/turnToStatue(ServerLevel)/call setValue", """
                // Paper start - call EntityChangeBlockEvent
                // level.setBlockAndUpdate(
                //     pos,
                BlockState newState =
        """);
        source.replace("before CopperGolem/turnToStatue(ServerLevel)/call getYRot", "after CopperGolem/turnToStatue(ServerLevel)/call setBlockAndUpdate", """
                        .setValue(CopperGolemStatueBlock.FACING, Direction.fromYRot(this.getYRot()));
                // );
                if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this, pos, newState)) {
                    return;
                }
                level.setBlockAndUpdate(pos, newState);
                // Paper end - call EntityChangeBlockEvent
        """);
        source.replace("CopperGolem/turnToStatue(ServerLevel)/call discard", "            this.discard(null); // Paper - add Bukkit remove cause\n");
        source.replace("CopperGolem/shear(ServerLevel, SoundSource, ItemStack)/tool", """
            // Paper start
            public void shear(final ServerLevel level, final SoundSource soundSource, final ItemStack tool, final java.util.List<ItemStack> drops) {
        """);
        source.replace("CopperGolem/shear(ServerLevel, SoundSource, ItemStack)/call getItemBySlot", "");
        source.replace("CopperGolem/shear(ServerLevel, SoundSource, ItemStack)/call spawnAtLocation", """
                for (ItemStack drop : drops) {
                    this.spawnAtLocation(level, drop, 1.5F);
                }
            }

            @Override
            public void shear(final ServerLevel level, final SoundSource soundSource, final ItemStack tool) {
                this.shear(level, soundSource, tool, this.generateDefaultDrops(level, tool));
            }

            @Override
            public java.util.List<ItemStack> generateDefaultDrops(final ServerLevel level, final ItemStack tool) {
                if (!this.readyForShearing()) {
                    return java.util.Collections.emptyList();
                }
                final java.util.List<ItemStack> drops = new it.unimi.dsi.fastutil.objects.ObjectArrayList<>(1);
                drops.add(this.getItemBySlot(EQUIPMENT_SLOT_ANTENNA).copy());
                return drops;
        """);
        source.insert("after CopperGolem/shear(ServerLevel, SoundSource, ItemStack)", "    // Paper end\n");
        source.replace("before CopperGolem/actuallyHurt(ServerLevel, DamageSource, float)/dmg", "after CopperGolem/actuallyHurt(ServerLevel, DamageSource, float)/call actuallyHurt", """
            // CraftBukkit start - void -> boolean
            protected boolean actuallyHurt(final ServerLevel level, final DamageSource source, final float dmg, final org.bukkit.event.entity.EntityDamageEvent event) {
                boolean damageResult = super.actuallyHurt(level, source, dmg, event);
                if (!damageResult) return false;
                // CraftBukkit end
        """);
        source.insert("after CopperGolem/actuallyHurt(ServerLevel, DamageSource, float)/call setState", "        return true; // CraftBukkit\n");
    }
}
