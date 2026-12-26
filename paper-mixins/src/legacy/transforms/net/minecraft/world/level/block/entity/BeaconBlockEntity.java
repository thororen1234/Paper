package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BeaconBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access ImmutableList", """
        import com.destroystokyo.paper.event.block.BeaconEffectEvent;
        """);
        source.insert("before access craftbukkit", """
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        """);
        source.replace("after BeaconBlockEntity/getSecondaryEffect()", "before BeaconBlockEntity/filterEffect(Holder<MobEffect>)", """
            // CraftBukkit end
            // Paper start - Custom beacon ranges
            private final String PAPER_RANGE_TAG = "Paper.Range";
            private double effectRange = -1;

            public double getEffectRange() {
                if (this.effectRange < 0) {
                    return this.levels * 10 + 10;
                } else {
                    return effectRange;
                }
            }

            public void setEffectRange(double range) {
                this.effectRange = range;
            }

            public void resetEffectRange() {
                this.effectRange = -1;
            }
            // Paper end - Custom beacon ranges

        """);
        source.replace("BeaconBlockEntity/tick(Level, BlockPos, BlockState, BeaconBlockEntity)/call applyEffects", """
                        BeaconBlockEntity.applyEffects(world, pos, blockEntity.levels, blockEntity.primaryPower, blockEntity.secondaryPower, blockEntity); // Paper - Custom beacon ranges
        """);
        source.insert("after BeaconBlockEntity/tick(Level, BlockPos, BlockState, BeaconBlockEntity)/if [6/11]", """
                // Paper start - beacon activation/deactivation events
                if (i1 <= 0 && blockEntity.levels > 0) {
                    org.bukkit.block.Block block = org.bukkit.craftbukkit.block.CraftBlock.at(world, pos);
                    new io.papermc.paper.event.block.BeaconActivatedEvent(block).callEvent();
                } else if (i1 > 0 && blockEntity.levels <= 0) {
                    org.bukkit.block.Block block = org.bukkit.craftbukkit.block.CraftBlock.at(world, pos);
                    new io.papermc.paper.event.block.BeaconDeactivatedEvent(block).callEvent();
                }
                // Paper end - beacon activation/deactivation events
        """);
        source.insert("head BeaconBlockEntity/setRemoved()/block", """
                // Paper start - beacon activation/deactivation events
                org.bukkit.block.Block block = org.bukkit.craftbukkit.block.CraftBlock.at(level, worldPosition);
                new io.papermc.paper.event.block.BeaconDeactivatedEvent(block).callEvent();
                // Paper end - beacon activation/deactivation events
                // Paper start - fix MC-153086
                if (this.levels > 0 && !this.beamSections.isEmpty()) {
        """);
        source.insert(
            //? if >= 1.21.3 {
            "before BeaconBlockEntity/setRemoved()/use super",
            //?} else {
            /*"after BeaconBlockEntity/setRemoved()/call playSound",
            *///?}
            """
                }
                // Paper end
        """);
        source.insert("head BeaconBlockEntity/getHumansInRange(Level, BlockPos, int)", """
                // Paper start - Custom beacon ranges
                return BeaconBlockEntity.getHumansInRange(world, blockposition, i, null);
            }
            public static List getHumansInRange(Level world, BlockPos blockposition, int i, @Nullable BeaconBlockEntity blockEntity) {
                // Paper end - Custom beacon ranges
        """);
        source.replace("BeaconBlockEntity/getHumansInRange(Level, BlockPos, int)/d0", """
                    double d0 = blockEntity != null ? blockEntity.getEffectRange() : (i * 10 + 10); // Paper - Custom beacon ranges
        """);
        source.replace("BeaconBlockEntity/getHumansInRange(Level, BlockPos, int)/list", """
                    // Paper start - Perf: optimize player lookup for beacons
                    List<Player> list;
                    if (d0 <= 128.0) {
                        list = world.getEntitiesOfClass(Player.class, axisalignedbb);
                    } else {
                        list = new java.util.ArrayList<>();
                        for (Player player : world.players()) {
                            if (player.isSpectator()) {
                                continue;
                            }
                            if (player.getBoundingBox().intersects(axisalignedbb)) {
                                list.add(player);
                            }
                        }
                    }
                    // Paper end - Perf: optimize player lookup for beacons
        """);
        source.replace("before BeaconBlockEntity/applyEffect(List, Holder<MobEffect>, int, int)", "before BeaconBlockEntity/applyEffect(List, Holder<MobEffect>, int, int)/iterator", """
            private static void applyEffect(List list, @Nullable Holder<MobEffect> holder, int j, int b0, boolean isPrimary, BlockPos worldPosition) { // Paper - BeaconEffectEvent
                if (!list.isEmpty()) { // Paper - BeaconEffectEvent
        """);
        source.insert("after BeaconBlockEntity/applyEffect(List, Holder<MobEffect>, int, int)/entityhuman", """
                    // Paper start - BeaconEffectEvent
                    org.bukkit.block.Block block = org.bukkit.craftbukkit.block.CraftBlock.at(((Player) list.get(0)).level(), worldPosition);
                    PotionEffect effect = CraftPotionUtil.toBukkit(new MobEffectInstance(holder, j, b0, true, true));
                    // Paper end - BeaconEffectEvent
        """);
        source.replace(
            //? if >= 1.21.3 {
            "before BeaconBlockEntity/applyEffect(List, Holder<MobEffect>, int, int)/call next", "after BeaconBlockEntity/applyEffect(List, Holder<MobEffect>, int, int)/use j",
            //?} else {
            /*"before BeaconBlockEntity/applyEffect(List, Holder<MobEffect>, int, int)/type_cast", "after BeaconBlockEntity/applyEffect(List, Holder<MobEffect>, int, int)/call addEffect",
            *///?}
            """
                        // Paper start - BeaconEffectEvent
                        entityhuman = (ServerPlayer) iterator.next();
                        BeaconEffectEvent event = new BeaconEffectEvent(block, effect, (org.bukkit.entity.Player) entityhuman.getBukkitEntity(), isPrimary);
                        if (CraftEventFactory.callEvent(event).isCancelled()) continue;
                        entityhuman.addEffect(new MobEffectInstance(CraftPotionUtil.fromBukkit(event.getEffect())), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.BEACON);
                        // Paper end - BeaconEffectEvent
        """);
        source.insert("head BeaconBlockEntity/applyEffects(Level, BlockPos, int, Holder<MobEffect>, Holder<MobEffect>)", """
            // Paper start - Custom beacon ranges
                BeaconBlockEntity.applyEffects(world, pos, beaconLevel, primaryEffect, secondaryEffect, null);
            }
            private static void applyEffects(Level world, BlockPos pos, int beaconLevel, @Nullable Holder<MobEffect> primaryEffect, @Nullable Holder<MobEffect> secondaryEffect, @Nullable BeaconBlockEntity blockEntity) {
                // Paper end - Custom beacon ranges
        """);
        source.replace(
            //? if >= 1.21.3 {
            "BeaconBlockEntity/applyEffects(Level, BlockPos, int, Holder<MobEffect>, Holder<MobEffect>)/list",
            //?} else {
            /*"after BeaconBlockEntity/applyEffects(Level, BlockPos, int, Holder<MobEffect>, Holder<MobEffect>)/j", "after BeaconBlockEntity/applyEffects(Level, BlockPos, int, Holder<MobEffect>, Holder<MobEffect>)/list",
            *///?}
            """
                    List list = BeaconBlockEntity.getHumansInRange(world, pos, beaconLevel, blockEntity); // Paper - Custom beacon ranges
        """);
        source.replace("BeaconBlockEntity/applyEffects(Level, BlockPos, int, Holder<MobEffect>, Holder<MobEffect>)/use b0", """
                    BeaconBlockEntity.applyEffect(list, primaryEffect, j, b0, true, pos); // Paper - BeaconEffectEvent
        """);
        source.replace("after BeaconBlockEntity/applyEffects(Level, BlockPos, int, Holder<MobEffect>, Holder<MobEffect>)/call hasSecondaryEffect", "tail BeaconBlockEntity/applyEffects(Level, BlockPos, int, Holder<MobEffect>, Holder<MobEffect>)/block [3/3]", """
                        BeaconBlockEntity.applyEffect(list, secondaryEffect, j, 0, false, pos); // Paper - BeaconEffectEvent
        """);
        source.insert("tail BeaconBlockEntity/loadAdditional(CompoundTag, HolderLookup.Provider)", """
                this.effectRange = nbt.contains(PAPER_RANGE_TAG, 6) ? nbt.getDouble(PAPER_RANGE_TAG) : -1; // Paper - Custom beacon ranges
        """);
        source.insert("tail BeaconBlockEntity/saveAdditional(CompoundTag, HolderLookup.Provider)", """
                nbt.putDouble(PAPER_RANGE_TAG, this.effectRange); // Paper - Custom beacon ranges
        """);
        source.replace("head BeaconBlockEntity/createMenu(int, Inventory, Player)/block", "tail BeaconBlockEntity/createMenu(int, Inventory, Player)", """
                return BaseContainerBlockEntity.canUnlock(player, this.lockKey, this.getDisplayName(), this) ? new BeaconMenu(syncId, playerInventory, this.dataAccess, ContainerLevelAccess.create(this.level, this.getBlockPos())) : null; // Paper - Add BlockLockCheckEvent
        """);
    }
}
