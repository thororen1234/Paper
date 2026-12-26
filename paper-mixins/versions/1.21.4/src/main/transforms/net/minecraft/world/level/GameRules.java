package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GameRules implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head GameRules", """
            // Paper start - allow disabling gamerule limits
            private static final boolean DISABLE_LIMITS = Boolean.getBoolean("paper.disableGameRuleLimits");

            private static int limit(final int limit, final int unlimited) {
                return DISABLE_LIMITS ? unlimited : limit;
            }
            // Paper end - allow disabling gamerule limits

        """);
        source.replace("before GameRules/block [1/8]", "before GameRules/b", """
                "reducedDebugInfo", GameRules.Category.MISC, GameRules.BooleanValue.create(false, (level, value) -> { // Paper - rename param to match changes
        """);
        source.replace("before GameRules/block [2/8]", "before GameRules/use b", """
                    for (ServerPlayer serverPlayer : level.players()) {
        """);
        source.replace("before GameRules/block [3/8]", "before GameRules/access LIMITED_CRAFTING", """
                "doLimitedCrafting", GameRules.Category.PLAYER, GameRules.BooleanValue.create(false, (level, value) -> { // Paper - rename param to match changes
                    for (ServerPlayer serverPlayer : level.players()) {
        """);
        source.replace("before GameRules/block [5/8]", "before GameRules/access IMMEDIATE_RESPAWN", """
                "doImmediateRespawn", GameRules.Category.PLAYER, GameRules.BooleanValue.create(false, (level, value) -> { // Paper - rename param to match changes
                    for (ServerPlayer serverPlayer : level.players()) {
        """);
        source.replace("GameRules/use FeatureFlags", """
                GameRules.IntegerValue.create(8, 1, limit(1000, Integer.MAX_VALUE), FeatureFlagSet.of(FeatureFlags.MINECART_IMPROVEMENTS), (server, value) -> {}) // Paper - allow disabling gamerule limits
        """);
        source.replace("before GameRules/block [8/8]", "after GameRules/serverLevel", """
                "spawnChunkRadius", GameRules.Category.MISC, GameRules.IntegerValue.create(2, 0, limit(32, Integer.MAX_VALUE), FeatureFlagSet.of(), (level, value) -> { // Paper - allow disabling gamerule limits - also, rename param
                    ServerLevel serverLevel = level; // CraftBukkit - per-world
        """);
        source.insert("after GameRules/enabledFeatures", """
            private final GameRules.Value<?>[] gameruleArray; // Paper - Perf: Use array for gamerule storage
        """);
        source.insert("tail GameRules/<init>(Map<GameRules.Key<?>, GameRules.Value<?>>, FeatureFlagSet)", """

                // Paper start - Perf: Use array for gamerule storage
                int arraySize = GameRules.Key.lastGameRuleIndex + 1;
                GameRules.Value<?>[] values = new GameRules.Value[arraySize];

                for (Entry<GameRules.Key<?>, GameRules.Value<?>> entry : rules.entrySet()) {
                    values[entry.getKey().gameRuleIndex] = entry.getValue();
                }

                this.gameruleArray = values;
                // Paper end - Perf: Use array for gamerule storage
        """);
        source.replace("head GameRules/getRule(GameRules.Key<T>)", "after GameRules/getRule(GameRules.Key<T>)/value", """
                T value = key == null ? null : (T) this.gameruleArray[key.gameRuleIndex]; // Paper - Perf: Use array for gamerule storage
        """);
        source.replace("before GameRules/assignFrom(GameRules, MinecraftServer)", "tail GameRules/assignFrom(GameRules, MinecraftServer)", """
            public void assignFrom(GameRules rules, @Nullable ServerLevel level) { // CraftBukkit - per-world
                rules.rules.keySet().forEach(key -> this.assignCap((GameRules.Key<?>)key, rules, level)); // CraftBukkit - per-world
        """);
        source.replace("before GameRules/assignCap(GameRules.Key<T>, GameRules, MinecraftServer)", "after GameRules/assignCap(GameRules.Key<T>, GameRules, MinecraftServer)/key", """
            private <T extends GameRules.Value<T>> void assignCap(GameRules.Key<T> key, GameRules rules, @Nullable ServerLevel level) { // CraftBukkit - per-world
        """);
        source.replace("before GameRules/assignCap(GameRules.Key<T>, GameRules, MinecraftServer)/use rule", "tail GameRules/assignCap(GameRules.Key<T>, GameRules, MinecraftServer)", """
                this.<T>getRule(key).setFrom(rule, level); // CraftBukkit - per-world
        """);
        source.replace("before GameRules/BooleanValue/create(boolean, BiConsumer<MinecraftServer, GameRules.BooleanValue>)", "after GameRules/BooleanValue/create(boolean, BiConsumer<MinecraftServer, GameRules.BooleanValue>)/modifiers", """
                static GameRules.Type<GameRules.BooleanValue> create(boolean defaultValue, BiConsumer<ServerLevel, GameRules.BooleanValue> changeListener) { // CraftBukkit - per-world
        """);
        source.replace("head GameRules/BooleanValue/updateFromArgument(CommandContext<CommandSourceStack>, String)", "tail GameRules/BooleanValue/updateFromArgument(CommandContext<CommandSourceStack>, String)", """
                // Paper start - Add WorldGameRuleChangeEvent
                protected void updateFromArgument(CommandContext<CommandSourceStack> context, String paramName, GameRules.Key<BooleanValue> gameRuleKey) {
                        io.papermc.paper.event.world.WorldGameRuleChangeEvent event = new io.papermc.paper.event.world.WorldGameRuleChangeEvent(context.getSource().getBukkitWorld(), context.getSource().getBukkitSender(), (org.bukkit.GameRule<Boolean>) org.bukkit.GameRule.getByName(gameRuleKey.toString()), String.valueOf(BoolArgumentType.getBool(context, paramName)));
                        if (!event.callEvent()) return;
                        this.value = Boolean.parseBoolean(event.getValue());
                // Paper end - Add WorldGameRuleChangeEvent
        """);
        source.replace("before GameRules/BooleanValue/set(boolean, MinecraftServer)", "after GameRules/BooleanValue/set(boolean, MinecraftServer)/value", """
                public void set(boolean value, @Nullable ServerLevel level) { // CraftBukkit - per-world
        """);
        source.replace("before GameRules/BooleanValue/set(boolean, MinecraftServer)/use server", "tail GameRules/BooleanValue/set(boolean, MinecraftServer)", """
                    this.onChanged(level); // CraftBukkit - per-world
        """);
        source.replace("head GameRules/BooleanValue/deserialize(String)", "after GameRules/BooleanValue/deserialize(String)/value", """
                public void deserialize(String value) { // PAIL - protected->public
        """);
        source.replace("head GameRules/BooleanValue/setFrom(GameRules.BooleanValue, MinecraftServer)", "after GameRules/BooleanValue/setFrom(GameRules.BooleanValue, MinecraftServer)/value", """
                public void setFrom(GameRules.BooleanValue value, @Nullable ServerLevel level) { // CraftBukkit - per-world
        """);
        source.replace("before GameRules/BooleanValue/setFrom(GameRules.BooleanValue, MinecraftServer)/use server", "tail GameRules/BooleanValue/setFrom(GameRules.BooleanValue, MinecraftServer)", """
                    this.onChanged(level); // CraftBukkit - per-world
        """);
        source.replace("before GameRules/IntegerValue/create(int, BiConsumer<MinecraftServer, GameRules.IntegerValue>)", "after GameRules/IntegerValue/create(int, BiConsumer<MinecraftServer, GameRules.IntegerValue>)/modifiers", """
                private static GameRules.Type<GameRules.IntegerValue> create(int defaultValue, BiConsumer<ServerLevel, GameRules.IntegerValue> changeListener) { // CraftBukkit - per-world
        """);
        source.replace("head GameRules/IntegerValue/create(int, int, int, FeatureFlagSet, BiConsumer<MinecraftServer, GameRules.IntegerValue>)", "after GameRules/IntegerValue/create(int, int, int, FeatureFlagSet, BiConsumer<MinecraftServer, GameRules.IntegerValue>)/max", """
                    int defaultValue, int min, int max, FeatureFlagSet requiredFeatures, BiConsumer<ServerLevel, GameRules.IntegerValue> changeListener // CraftBukkit - per-world
        """);
        source.replace("head GameRules/IntegerValue/updateFromArgument(CommandContext<CommandSourceStack>, String)", "tail GameRules/IntegerValue/updateFromArgument(CommandContext<CommandSourceStack>, String)", """
                // Paper start - Add WorldGameRuleChangeEvent
                protected void updateFromArgument(CommandContext<CommandSourceStack> context, String paramName, GameRules.Key<IntegerValue> gameRuleKey) {
                    io.papermc.paper.event.world.WorldGameRuleChangeEvent event = new io.papermc.paper.event.world.WorldGameRuleChangeEvent(context.getSource().getBukkitWorld(), context.getSource().getBukkitSender(), (org.bukkit.GameRule<Integer>) org.bukkit.GameRule.getByName(gameRuleKey.toString()), String.valueOf(IntegerArgumentType.getInteger(context, paramName)));
                    if (!event.callEvent()) return;
                    this.value = Integer.parseInt(event.getValue());
                    // Paper end - Add WorldGameRuleChangeEvent
        """);
        source.replace("before GameRules/IntegerValue/set(int, MinecraftServer)", "after GameRules/IntegerValue/set(int, MinecraftServer)/value", """
                public void set(int value, @Nullable ServerLevel level) { // CraftBukkit - per-world
        """);
        source.replace("before GameRules/IntegerValue/set(int, MinecraftServer)/use server", "tail GameRules/IntegerValue/set(int, MinecraftServer)", """
                    this.onChanged(level); // CraftBukkit - per-world
        """);
        source.replace("head GameRules/IntegerValue/deserialize(String)", "after GameRules/IntegerValue/deserialize(String)/value", """
                public void deserialize(String value) { // PAIL - protected->public
        """);
        source.replace("head GameRules/IntegerValue/setFrom(GameRules.IntegerValue, MinecraftServer)", "after GameRules/IntegerValue/setFrom(GameRules.IntegerValue, MinecraftServer)/value", """
                public void setFrom(GameRules.IntegerValue value, @Nullable ServerLevel level) { // CraftBukkit - per-world
        """);
        source.replace("before GameRules/IntegerValue/setFrom(GameRules.IntegerValue, MinecraftServer)/use server", "tail GameRules/IntegerValue/setFrom(GameRules.IntegerValue, MinecraftServer)", """
                    this.onChanged(level); // CraftBukkit - per-world
        """);
        source.insert("head GameRules/Key", """
                // Paper start - Perf: Use array for gamerule storage
                public static int lastGameRuleIndex = 0;
                public final int gameRuleIndex = lastGameRuleIndex++;
                // Paper end - Perf: Use array for gamerule storage
        """);
        source.replace("GameRules/Type/callback", """
                final BiConsumer<ServerLevel, T> callback; // CraftBukkit - per-world
        """);
        source.replace("GameRules/Type/<init>(Supplier<ArgumentType<?>>, Function<GameRules.Type<T>, T>, BiConsumer<MinecraftServer, T>, GameRules.VisitorCaller<T>, FeatureFlagSet)/callback", """
                    BiConsumer<ServerLevel, T> callback, // CraftBukkit - per-world
        """);
        source.replace("tail GameRules/Value/updateFromArgument(CommandContext<CommandSourceStack>, String)", "after GameRules/Value/updateFromArgument(CommandContext<CommandSourceStack>, String)", """
                protected abstract void updateFromArgument(CommandContext<CommandSourceStack> context, String paramName, GameRules.Key<T> gameRuleKey); // Paper - Add WorldGameRuleChangeEvent
        """);
        source.replace("before GameRules/Value/setFromArgument(CommandContext<CommandSourceStack>, String)", "tail GameRules/Value/setFromArgument(CommandContext<CommandSourceStack>, String)", """
                public void setFromArgument(CommandContext<CommandSourceStack> context, String paramName, GameRules.Key<T> gameRuleKey) { // Paper - Add WorldGameRuleChangeEvent
                    this.updateFromArgument(context, paramName, gameRuleKey); // Paper - Add WorldGameRuleChangeEvent
                    this.onChanged(context.getSource().getLevel()); // CraftBukkit - per-world
        """);
        source.replace("before GameRules/Value/onChanged(MinecraftServer)", "after GameRules/Value/onChanged(MinecraftServer)/use this", """
                public void onChanged(@Nullable ServerLevel level) { // CraftBukkit - per-world
                    if (level != null) { // CraftBukkit - per-world
                        this.type.callback.accept(level, this.getSelf()); // CraftBukkit - per-world
        """);
        source.replace("tail GameRules/Value/deserialize(String)", "after GameRules/Value/deserialize(String)", """
                public abstract void deserialize(String value); // PAIL - private->public
        """);
        source.replace("tail GameRules/Value/setFrom(T, MinecraftServer)", "tail GameRules/Value", """
                public abstract void setFrom(T value, @Nullable ServerLevel level); // CraftBukkit - per-world
        """);
    }
}
