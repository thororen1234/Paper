package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GameRules implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before GameRules/DEFAULT_RANDOM_TICK_SPEED", """
            // Paper start - allow disabling gamerule limits
            private static final boolean DISABLE_LIMITS = Boolean.getBoolean("paper.disableGameRuleLimits");

            private static int limit(final int limit, final int unlimited) {
                return DISABLE_LIMITS ? unlimited : limit;
            }
            // Paper end - allow disabling gamerule limits

        """);
        source.replace("GameRules/use FeatureFlags", """
            public static final GameRules.Key<GameRules.IntegerValue> RULE_MINECART_MAX_SPEED = GameRules.register("minecartMaxSpeed", GameRules.Category.MISC, GameRules.IntegerValue.create(8, 1, limit(1000, Integer.MAX_VALUE), FeatureFlagSet.of(FeatureFlags.MINECART_IMPROVEMENTS), (minecraftserver, gamerules_gameruleint) -> { // Paper - allow disabling gamerule limits
        """);
        source.replace("before GameRules/RULE_SPAWN_CHUNK_RADIUS", "before GameRules/worldserver", """
            public static final GameRules.Key<GameRules.IntegerValue> RULE_SPAWN_CHUNK_RADIUS = GameRules.register("spawnChunkRadius", GameRules.Category.MISC, GameRules.IntegerValue.create(2, 0, limit(32, Integer.MAX_VALUE), FeatureFlagSet.of(), (minecraftserver, gamerules_gameruleint) -> { // Paper - allow disabling gamerule limits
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
        source.replace("head GameRules/getRule(GameRules.Key<T>)", "after GameRules/getRule(GameRules.Key<T>)/t0", """
                T t0 = key == null ? null : (T) this.gameruleArray[key.gameRuleIndex]; // Paper - Perf: Use array for gamerule storage
        """);
        source.insert("head GameRules/Key", """
                // Paper start - Perf: Use array for gamerule storage
                public static int lastGameRuleIndex = 0;
                public final int gameRuleIndex = lastGameRuleIndex++;
                // Paper end - Perf: Use array for gamerule storage
        """);
        source.replace("tail GameRules/Value/updateFromArgument(CommandContext<CommandSourceStack>, String)", "after GameRules/Value/updateFromArgument(CommandContext<CommandSourceStack>, String)", """
                protected abstract void updateFromArgument(CommandContext<CommandSourceStack> context, String name, GameRules.Key<T> gameRuleKey); // Paper - Add WorldGameRuleChangeEvent
        """);
        source.replace("before GameRules/Value/setFromArgument(CommandContext<CommandSourceStack>, String)", "after GameRules/Value/setFromArgument(CommandContext<CommandSourceStack>, String)/use name", """
                public void setFromArgument(CommandContext<CommandSourceStack> context, String name, GameRules.Key<T> gameRuleKey) { // Paper - Add WorldGameRuleChangeEvent
                    this.updateFromArgument(context, name, gameRuleKey); // Paper - Add WorldGameRuleChangeEvent
        """);
        source.replace("head GameRules/BooleanValue/updateFromArgument(CommandContext<CommandSourceStack>, String)", "tail GameRules/BooleanValue/updateFromArgument(CommandContext<CommandSourceStack>, String)", """
                protected void updateFromArgument(CommandContext<CommandSourceStack> context, String name, GameRules.Key<BooleanValue> gameRuleKey) { // Paper start - Add WorldGameRuleChangeEvent
                    io.papermc.paper.event.world.WorldGameRuleChangeEvent event = new io.papermc.paper.event.world.WorldGameRuleChangeEvent(context.getSource().getBukkitWorld(), context.getSource().getBukkitSender(), (org.bukkit.GameRule<Boolean>) org.bukkit.GameRule.getByName(gameRuleKey.toString()), String.valueOf(BoolArgumentType.getBool(context, name)));
                    if (!event.callEvent()) return;
                    this.value = Boolean.parseBoolean(event.getValue());
                    // Paper end - Add WorldGameRuleChangeEvent
        """);
        source.replace("head GameRules/IntegerValue/updateFromArgument(CommandContext<CommandSourceStack>, String)", "tail GameRules/IntegerValue/updateFromArgument(CommandContext<CommandSourceStack>, String)", """
                protected void updateFromArgument(CommandContext<CommandSourceStack> context, String name, GameRules.Key<IntegerValue> gameRuleKey) { // Paper start - Add WorldGameRuleChangeEvent
                    io.papermc.paper.event.world.WorldGameRuleChangeEvent event = new io.papermc.paper.event.world.WorldGameRuleChangeEvent(context.getSource().getBukkitWorld(), context.getSource().getBukkitSender(), (org.bukkit.GameRule<Integer>) org.bukkit.GameRule.getByName(gameRuleKey.toString()), String.valueOf(IntegerArgumentType.getInteger(context, name)));
                    if (!event.callEvent()) return;
                    this.value = Integer.parseInt(event.getValue());
                    // Paper end - Add WorldGameRuleChangeEvent
        """);
    }
}
