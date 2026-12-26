package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BeaconBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after access PotionEffect", "before BeaconBlockEntity", """
        // CraftBukkit end
        // Paper start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import com.destroystokyo.paper.event.block.BeaconEffectEvent;
        // Paper end

        """);
        source.replace("after BeaconBlockEntity/getSecondaryEffect()", "before BeaconBlockEntity/<init>(BlockPos, BlockState)", """
            // CraftBukkit end
            // Paper start - add field/methods for custom range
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
            // Paper end

        """);
        source.replace("BeaconBlockEntity/tick(Level, BlockPos, BlockState, BeaconBlockEntity)/call applyEffects", """
                        BeaconBlockEntity.applyEffects(world, pos, blockEntity.levels, blockEntity.primaryPower, blockEntity.secondaryPower, blockEntity); // Paper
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
                // Paper end
        """);
        source.insert("head BeaconBlockEntity/setRemoved()/block", """
                // Paper start - BeaconDeactivatedEvent
                org.bukkit.block.Block block = org.bukkit.craftbukkit.block.CraftBlock.at(level, worldPosition);
                new io.papermc.paper.event.block.BeaconDeactivatedEvent(block).callEvent();
                // Paper end
        """);
        source.insert("head BeaconBlockEntity/getHumansInRange(Level, BlockPos, int)", """
                // Paper start
                return BeaconBlockEntity.getHumansInRange(world, blockposition, i, null);
            }
            public static List getHumansInRange(Level world, BlockPos blockposition, int i, @Nullable BeaconBlockEntity blockEntity) {
                // Paper end
        """);
        source.replace("BeaconBlockEntity/getHumansInRange(Level, BlockPos, int)/d0", """
                    double d0 = blockEntity != null ? blockEntity.getEffectRange() : (i * 10 + 10);// Paper - custom beacon ranges
        """);
        source.replace("before BeaconBlockEntity/applyEffect(List, MobEffect, int, int)", "before BeaconBlockEntity/applyEffect(List, MobEffect, int, int)/iterator", """
            private static void applyEffect(List list, MobEffect effects, int i, int b0, boolean isPrimary, BlockPos worldPosition) { // Paper - BeaconEffectEvent
                if (!list.isEmpty()) { // Paper - BeaconEffectEvent
        """);
        source.insert("after BeaconBlockEntity/applyEffect(List, MobEffect, int, int)/entityhuman", """
                    // Paper start - BeaconEffectEvent
                    org.bukkit.block.Block block = ((Player) list.get(0)).level.getWorld().getBlockAt(worldPosition.getX(), worldPosition.getY(), worldPosition.getZ());
                    PotionEffect effect = CraftPotionUtil.toBukkit(new MobEffectInstance(effects, i, b0, true, true));
                    // Paper end
        """);
        source.replace("before BeaconBlockEntity/applyEffect(List, MobEffect, int, int)/type_cast", "after BeaconBlockEntity/applyEffect(List, MobEffect, int, int)/call addEffect", """
                        // Paper start - BeaconEffectEvent
                        entityhuman = (ServerPlayer) iterator.next();
                        BeaconEffectEvent event = new BeaconEffectEvent(block, effect, (org.bukkit.entity.Player) entityhuman.getBukkitEntity(), isPrimary);
                        if (CraftEventFactory.callEvent(event).isCancelled()) continue;
                        entityhuman.addEffect(new MobEffectInstance(CraftPotionUtil.fromBukkit(event.getEffect())), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.BEACON);
                        // Paper end
        """);
        source.insert("head BeaconBlockEntity/applyEffects(Level, BlockPos, int, MobEffect, MobEffect)", """
                // Paper start
                BeaconBlockEntity.applyEffects(world, pos, beaconLevel, primaryEffect, secondaryEffect, null);
            }
            private static void applyEffects(Level world, BlockPos pos, int beaconLevel, @Nullable MobEffect primaryEffect, @Nullable MobEffect secondaryEffect, @Nullable BeaconBlockEntity blockEntity) {
                // Paper end
        """);
        source.replace("after BeaconBlockEntity/applyEffects(Level, BlockPos, int, MobEffect, MobEffect)/j", "after BeaconBlockEntity/applyEffects(Level, BlockPos, int, MobEffect, MobEffect)/list", """
                    List list = BeaconBlockEntity.getHumansInRange(world, pos, beaconLevel, blockEntity); // Paper
        """);
        source.replace("BeaconBlockEntity/applyEffects(Level, BlockPos, int, MobEffect, MobEffect)/use b0", """
                    BeaconBlockEntity.applyEffect(list, primaryEffect, j, b0, true, pos); // Paper - BeaconEffectEvent
        """);
        source.replace("after BeaconBlockEntity/applyEffects(Level, BlockPos, int, MobEffect, MobEffect)/call hasSecondaryEffect", "tail BeaconBlockEntity/applyEffects(Level, BlockPos, int, MobEffect, MobEffect)/block [3/3]", """
                        BeaconBlockEntity.applyEffect(list, secondaryEffect, j, 0, false, pos); // Paper - BeaconEffectEvent
        """);
        source.replace("after BeaconBlockEntity/load(CompoundTag)/int_literal", "after BeaconBlockEntity/load(CompoundTag)/call fromJson", """
                    this.name = io.papermc.paper.util.MCUtil.getBaseComponentFromNbt("CustomName", nbt); // Paper - Catch ParseException
        """);
        source.insert("tail BeaconBlockEntity/load(CompoundTag)", """
                this.effectRange = nbt.contains(PAPER_RANGE_TAG, 6) ? nbt.getDouble(PAPER_RANGE_TAG) : -1; // Paper
        """);
        source.insert("tail BeaconBlockEntity/saveAdditional(CompoundTag)", """
                nbt.putDouble(PAPER_RANGE_TAG, this.effectRange); // Paper
        """);
        source.replace("head BeaconBlockEntity/createMenu(int, Inventory, Player)/block", "tail BeaconBlockEntity/createMenu(int, Inventory, Player)", """
                return BaseContainerBlockEntity.canUnlock(player, this.lockKey, this.getDisplayName(), this) ? new BeaconMenu(syncId, playerInventory, this.dataAccess, ContainerLevelAccess.create(this.level, this.getBlockPos())) : null;
        """);
    }
}
