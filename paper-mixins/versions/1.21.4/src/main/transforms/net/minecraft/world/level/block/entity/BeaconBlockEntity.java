package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BeaconBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BeaconBlockEntity/anonymous", """
            // CraftBukkit start - add fields and methods
            @Nullable
            public org.bukkit.potion.PotionEffect getPrimaryEffect() {
                return (this.primaryPower != null)
                    ? org.bukkit.craftbukkit.potion.CraftPotionUtil.toBukkit(new MobEffectInstance(
                        this.primaryPower,
                        BeaconBlockEntity.computeEffectDuration(this.levels),
                        BeaconBlockEntity.computeEffectAmplifier(this.levels, this.primaryPower, this.secondaryPower),
                        true,
                        true
                    ))
                    : null;
            }

            @Nullable
            public org.bukkit.potion.PotionEffect getSecondaryEffect() {
                return (BeaconBlockEntity.hasSecondaryEffect(this.levels, this.primaryPower, this.secondaryPower))
                    ? org.bukkit.craftbukkit.potion.CraftPotionUtil.toBukkit(new MobEffectInstance(
                        this.secondaryPower,
                        BeaconBlockEntity.computeEffectDuration(this.levels),
                        BeaconBlockEntity.computeEffectAmplifier(this.levels, this.primaryPower, this.secondaryPower),
                        true,
                        true
                    ))
                    : null;
            }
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
        source.replace("before BeaconBlockEntity/tick(Level, BlockPos, BlockState, BeaconBlockEntity)/i [2/2]", "before BeaconBlockEntity/tick(Level, BlockPos, BlockState, BeaconBlockEntity)/remainder", """
                int i = blockEntity.levels; final int originalLevels = i; // Paper - OBFHELPER
        """);
        source.replace("BeaconBlockEntity/tick(Level, BlockPos, BlockState, BeaconBlockEntity)/use applyEffects", """
                        applyEffects(level, pos, blockEntity.levels, blockEntity.primaryPower, blockEntity.secondaryPower, blockEntity); // Paper - Custom beacon ranges
        """);
        source.insert("after BeaconBlockEntity/tick(Level, BlockPos, BlockState, BeaconBlockEntity)/if [6/11]", """
                // Paper start - beacon activation/deactivation events
                if (originalLevels <= 0 && blockEntity.levels > 0) {
                    org.bukkit.block.Block block = org.bukkit.craftbukkit.block.CraftBlock.at(level, pos);
                    new io.papermc.paper.event.block.BeaconActivatedEvent(block).callEvent();
                } else if (originalLevels > 0 && blockEntity.levels <= 0) {
                    org.bukkit.block.Block block = org.bukkit.craftbukkit.block.CraftBlock.at(level, pos);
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
        source.insert("before BeaconBlockEntity/setRemoved()/use super", """
                }
                // Paper end
        """);
        source.insert("before BeaconBlockEntity/applyEffects(Level, BlockPos, int, Holder<MobEffect>, Holder<MobEffect>)", """
            @io.papermc.paper.annotation.DoNotUse // Paper - pass beacon block entity
        """);
        source.insert("before BeaconBlockEntity/applyEffects(Level, BlockPos, int, Holder<MobEffect>, Holder<MobEffect>)/access isClientSide", """
            // Paper start - pass beacon block entity
                applyEffects(level, pos, beaconLevel, primaryEffect, secondaryEffect, null);
            }
            private static void applyEffects(
                Level level, BlockPos pos, int beaconLevel, @Nullable Holder<MobEffect> primaryEffect, @Nullable Holder<MobEffect> secondaryEffect, @Nullable BeaconBlockEntity blockEntity
            ) {
            // Paper emd - pass beacon block entity
        """);
        source.replace("before BeaconBlockEntity/applyEffects(Level, BlockPos, int, Holder<MobEffect>, Holder<MobEffect>)/d", "after BeaconBlockEntity/applyEffects(Level, BlockPos, int, Holder<MobEffect>, Holder<MobEffect>)/if [2/3]", """
                    double d = computeBeaconRange(beaconLevel); // Paper - diff out applyEffects logic components - see below
                    int i = computeEffectAmplifier(beaconLevel, primaryEffect, secondaryEffect); // Paper - diff out applyEffects logic components - see below

                    int i1 = computeEffectDuration(beaconLevel); // Paper - diff out applyEffects logic components - see below
                    List<Player> entitiesOfClass = getHumansInRange(level, pos, beaconLevel, blockEntity); // Paper - diff out applyEffects logic components - see below
        """);
        source.replace("before BeaconBlockEntity/applyEffects(Level, BlockPos, int, Holder<MobEffect>, Holder<MobEffect>)/i1", "after BeaconBlockEntity/applyEffects(Level, BlockPos, int, Holder<MobEffect>, Holder<MobEffect>)/use List", """
                    applyEffectsAndCallEvent(level, pos, entitiesOfClass, new MobEffectInstance(primaryEffect, i1, i, true, true), true); // Paper - BeaconEffectEvent
        """);
        source.replace("before BeaconBlockEntity/applyEffects(Level, BlockPos, int, Holder<MobEffect>, Holder<MobEffect>)/block [4/6]", "tail BeaconBlockEntity/applyEffects(Level, BlockPos, int, Holder<MobEffect>, Holder<MobEffect>)/block [4/6]", """
                    if (hasSecondaryEffect(beaconLevel, primaryEffect, secondaryEffect)) { // Paper - diff out applyEffects logic components - see below
                        applyEffectsAndCallEvent(level, pos, entitiesOfClass, new MobEffectInstance(secondaryEffect, i1, 0, true, true), false); // Paper - BeaconEffectEvent
        """);
        source.insert("after BeaconBlockEntity/applyEffects(Level, BlockPos, int, Holder<MobEffect>, Holder<MobEffect>)/block [4/6]", """
                }
            }

            // Paper start - diff out applyEffects logic components
            // Generally smarter than spigot trying to split the logic up, as that diff is giant.
            private static int computeEffectDuration(final int beaconLevel) {
                return (9 + beaconLevel * 2) * 20; // Diff from applyEffects
            }

            private static int computeEffectAmplifier(final int beaconLevel, @Nullable Holder<MobEffect> primaryEffect, @Nullable Holder<MobEffect> secondaryEffect) {
                int i = 0;
                if (beaconLevel >= 4 && Objects.equals(primaryEffect, secondaryEffect)) {
                    i = 1;
                }
                return i;
            }
        """);
        source.replace("before BeaconBlockEntity/applyEffects(Level, BlockPos, int, Holder<MobEffect>, Holder<MobEffect>)/if [3/3]", "tail BeaconBlockEntity/applyEffects(Level, BlockPos, int, Holder<MobEffect>, Holder<MobEffect>)/block [6/6]", """
            private static double computeBeaconRange(final int beaconLevel) {
                return beaconLevel * 10 + 10; // Diff from applyEffects
            }

            public static List<Player> getHumansInRange(final Level level, final BlockPos pos, final int beaconLevel, final @Nullable BeaconBlockEntity blockEntity) {
                final double d = blockEntity != null ? blockEntity.getEffectRange() : computeBeaconRange(beaconLevel);
                AABB aabb = new AABB(pos).inflate(d).expandTowards(0.0, level.getHeight(), 0.0); // Diff from applyEffects
                // Improve performance of human lookup by switching to a global player iteration when searching over 128 blocks
                List<Player> list;
                if (d <= 128.0) {
                    list = level.getEntitiesOfClass(Player.class, aabb); // Diff from applyEffect
                } else {
                    list = new java.util.ArrayList<>();
                    for (final Player player : level.players()) {
                        if (!net.minecraft.world.entity.EntitySelector.NO_SPECTATORS.test(player)) continue;
                        if (player.getBoundingBox().intersects(aabb)) {
                            list.add(player);
        """);
        source.insert("tail BeaconBlockEntity/applyEffects(Level, BlockPos, int, Holder<MobEffect>, Holder<MobEffect>)", """
                return list;
            }

            private static boolean hasSecondaryEffect(final int beaconLevel, final Holder<MobEffect> primaryEffect, final @Nullable Holder<MobEffect> secondaryEffect) {
                return beaconLevel >= 4 && !Objects.equals(primaryEffect, secondaryEffect) && secondaryEffect != null;
            }
            // Paper end - diff out applyEffects logic components

            // Paper start - BeaconEffectEvent
            private static void applyEffectsAndCallEvent(final Level level, final BlockPos position, final List<Player> players, final MobEffectInstance mobEffectInstance, final boolean isPrimary) {
                final org.bukkit.potion.PotionEffect apiEffect = org.bukkit.craftbukkit.potion.CraftPotionUtil.toBukkit(mobEffectInstance);
                final org.bukkit.craftbukkit.block.CraftBlock apiBlock = org.bukkit.craftbukkit.block.CraftBlock.at(level, position);
                for (final Player player : players) {
                    final com.destroystokyo.paper.event.block.BeaconEffectEvent event = new com.destroystokyo.paper.event.block.BeaconEffectEvent(
                        apiBlock, apiEffect, (org.bukkit.entity.Player) player.getBukkitEntity(), isPrimary
                    );
                    if (!event.callEvent()) continue;
                    player.addEffect(org.bukkit.craftbukkit.potion.CraftPotionUtil.fromBukkit(event.getEffect()), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.BEACON);
                }
        """);
        source.insert("after BeaconBlockEntity/applyEffects(Level, BlockPos, int, Holder<MobEffect>, Holder<MobEffect>)", """
            // Paper end - BeaconEffectEvent
        """);
        source.replace("BeaconBlockEntity/loadEffect(CompoundTag, String)/call get", """
                    return resourceLocation == null ? null : BuiltInRegistries.MOB_EFFECT.get(resourceLocation).orElse(null); // CraftBukkit - persist manually set non-default beacon effects (SPIGOT-3598)
        """);
        source.insert("before BeaconBlockEntity/loadAdditional(CompoundTag, HolderLookup.Provider)/if", """
                this.levels = tag.getInt("Levels"); // CraftBukkit - SPIGOT-5053, use where available
        """);
        source.insert("tail BeaconBlockEntity/loadAdditional(CompoundTag, HolderLookup.Provider)", """
                this.effectRange = tag.contains(PAPER_RANGE_TAG, 6) ? tag.getDouble(PAPER_RANGE_TAG) : -1; // Paper - Custom beacon ranges
        """);
        source.insert("tail BeaconBlockEntity/saveAdditional(CompoundTag, HolderLookup.Provider)", """
                tag.putDouble(PAPER_RANGE_TAG, this.effectRange); // Paper - Custom beacon ranges
        """);
        source.replace("head BeaconBlockEntity/createMenu(int, Inventory, Player)/block", "after BeaconBlockEntity/createMenu(int, Inventory, Player)/use player", """
                return BaseContainerBlockEntity.canUnlock(player, this.lockKey, this.getDisplayName(), this) // Paper - Add BlockLockCheckEvent
        """);
    }
}
