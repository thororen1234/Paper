package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BeaconBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BeaconBlockEntity/anonymous", """
            // CraftBukkit start - add fields and methods
            public org.bukkit.potion.@Nullable PotionEffect getPrimaryEffect() {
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

            public org.bukkit.potion.@Nullable PotionEffect getSecondaryEffect() {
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
        source.replace("BeaconBlockEntity/tick(Level, BlockPos, BlockState, BeaconBlockEntity)/call applyEffects", """
                        applyEffects(level, pos, entity.levels, entity.primaryPower, entity.secondaryPower, entity); // Paper - Custom beacon ranges
        """);
        source.insert("after BeaconBlockEntity/tick(Level, BlockPos, BlockState, BeaconBlockEntity)/if [6/11]", """
                // Paper start - beacon activation/deactivation events
                if (previousLevels <= 0 && entity.levels > 0) {
                    org.bukkit.block.Block block = org.bukkit.craftbukkit.block.CraftBlock.at(level, pos);
                    new io.papermc.paper.event.block.BeaconActivatedEvent(block).callEvent();
                } else if (previousLevels > 0 && entity.levels <= 0) {
                    org.bukkit.block.Block block = org.bukkit.craftbukkit.block.CraftBlock.at(level, pos);
                    new io.papermc.paper.event.block.BeaconDeactivatedEvent(block).callEvent();
                }
                // Paper end - beacon activation/deactivation events
        """);
        source.insert("before BeaconBlockEntity/setRemoved()/call playSound", """
                // Paper start - beacon activation/deactivation events
                org.bukkit.block.Block block = org.bukkit.craftbukkit.block.CraftBlock.at(level, worldPosition);
                new io.papermc.paper.event.block.BeaconDeactivatedEvent(block).callEvent();
                // Paper end - beacon activation/deactivation events
                // Paper start - fix MC-153086
                if (this.levels > 0 && !this.beamSections.isEmpty()) {
        """);
        source.insert("before BeaconBlockEntity/setRemoved()/call setRemoved", """
                }
                // Paper end
        """);
        source.insert("after BeaconBlockEntity/applyEffects(Level, BlockPos, int, Holder<MobEffect>, Holder<MobEffect>)/secondaryPower", """
                , final BeaconBlockEntity entity // Paper - pass beacon block entity
        """);
        source.replace("before BeaconBlockEntity/applyEffects(Level, BlockPos, int, Holder<MobEffect>, Holder<MobEffect>)/range", "after BeaconBlockEntity/applyEffects(Level, BlockPos, int, Holder<MobEffect>, Holder<MobEffect>)/if [2/3]", """
                    double range = computeBeaconRange(levels); // Paper - diff out applyEffects logic components - see below
                    int baseAmp = computeEffectAmplifier(levels, primaryPower, secondaryPower); // Paper - diff out applyEffects logic components - see below

                    int durationTicks = computeEffectDuration(levels); // Paper - diff out applyEffects logic components - see below
                    List<Player> players = getHumansInRange(level, worldPosition, levels, entity); // Paper - diff out applyEffects logic components - see below
        """);
        source.replace("before BeaconBlockEntity/applyEffects(Level, BlockPos, int, Holder<MobEffect>, Holder<MobEffect>)/durationTicks", "after BeaconBlockEntity/applyEffects(Level, BlockPos, int, Holder<MobEffect>, Holder<MobEffect>)/call getEntitiesOfClass", """
                    applyEffectsAndCallEvent(level, worldPosition, players, new MobEffectInstance(primaryPower, durationTicks, baseAmp, true, true), true); // Paper - BeaconEffectEvent
        """);
        source.replace("before BeaconBlockEntity/applyEffects(Level, BlockPos, int, Holder<MobEffect>, Holder<MobEffect>)/player [1/2]", "after BeaconBlockEntity/applyEffects(Level, BlockPos, int, Holder<MobEffect>, Holder<MobEffect>)/call addEffect [1/2]", """
                    if (hasSecondaryEffect(levels, primaryPower, secondaryPower)) { // Paper - diff out applyEffects logic components - see below
                        applyEffectsAndCallEvent(level, worldPosition, players, new MobEffectInstance(secondaryPower, durationTicks, 0, true, true), false); // Paper - BeaconEffectEvent
        """);
        source.insert("after BeaconBlockEntity/applyEffects(Level, BlockPos, int, Holder<MobEffect>, Holder<MobEffect>)/enhanced_for_loop [1/2]", """
                }
            }

            // Paper start - diff out applyEffects logic components
            // Generally smarter than spigot trying to split the logic up, as that diff is giant.
            private static int computeEffectDuration(final int beaconLevel) {
                return (9 + beaconLevel * 2) * 20; // Diff from applyEffects
            }

            private static int computeEffectAmplifier(final int beaconLevel, @Nullable Holder<MobEffect> primaryEffect, @Nullable Holder<MobEffect> secondaryEffect) {
                int baseAmp = 0;
                if (beaconLevel >= 4 && Objects.equals(primaryEffect, secondaryEffect)) {
                    baseAmp = 1;
                }
                return baseAmp;
            }
        """);
        source.replace("before BeaconBlockEntity/applyEffects(Level, BlockPos, int, Holder<MobEffect>, Holder<MobEffect>)/call equals [2/2]", "after BeaconBlockEntity/applyEffects(Level, BlockPos, int, Holder<MobEffect>, Holder<MobEffect>)/call addEffect [2/2]", """
            private static double computeBeaconRange(final int beaconLevel) {
                return beaconLevel * 10 + 10; // Diff from applyEffects
            }

            public static List<Player> getHumansInRange(final Level level, final BlockPos pos, final int beaconLevel, final @Nullable BeaconBlockEntity blockEntity) {
                final double range = blockEntity != null ? blockEntity.getEffectRange() : computeBeaconRange(beaconLevel);
                AABB aabb = new AABB(pos).inflate(range).expandTowards(0.0, level.getHeight(), 0.0); // Diff from applyEffects
                // Improve performance of human lookup by switching to a global player iteration when searching over 128 blocks
                List<Player> list;
                if (range <= 128.0) {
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
        source.insert("after BeaconBlockEntity/applyEffects(Level, BlockPos, int, Holder<MobEffect>, Holder<MobEffect>)", "    // Paper end - BeaconEffectEvent\n");
        source.replace("BeaconBlockEntity/loadEffect(ValueInput, String)/call read", """
                return input.read(field, BuiltInRegistries.MOB_EFFECT.holderByNameCodec()).orElse(null); // CraftBukkit - persist manually set non-default beacon effects (SPIGOT-3598)
        """);
        source.insert("before BeaconBlockEntity/loadAdditional(ValueInput)/call parseCustomNameSafe", """
                this.levels = input.getIntOr("Levels", 0); // CraftBukkit - SPIGOT-5053, use where available
        """);
        source.insert("after BeaconBlockEntity/loadAdditional(ValueInput)/call fromTag", """
                this.effectRange = input.getDoubleOr(PAPER_RANGE_TAG, -1); // Paper - Custom beacon ranges
        """);
        source.insert("after BeaconBlockEntity/saveAdditional(ValueOutput)/call addToTag", """
                output.putDouble(PAPER_RANGE_TAG, this.effectRange); // Paper - Custom beacon ranges
        """);
        source.replace("BeaconBlockEntity/createMenu(int, Inventory, Player)/call canUnlock", """
                if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockLockCheckEvent(this, this.lockKey, this.getDisplayName(), player)) { // Paper - Call BlockLockCheckEvent
        """);
    }
}
