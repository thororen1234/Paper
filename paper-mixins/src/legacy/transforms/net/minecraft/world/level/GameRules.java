package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GameRules implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after GameRules/rules", """
            private final GameRules.Value<?>[] gameruleArray; // Paper - Perf: Use array for gamerule storage
        """);
        source.replace("head GameRules/<init>()", "after GameRules/<init>()/entry", """
                // Paper start - Perf: Use array for gamerule storage
                this((Map) GameRules.GAME_RULE_TYPES.entrySet().stream().collect(ImmutableMap.toImmutableMap(Entry::getKey, (entry) -> {
        """);
        source.replace("after GameRules/<init>()/return", "tail GameRules/<init>()", """
                })));
                // Paper end - Perf: Use array for gamerule storage
        """);
        source.insert("tail GameRules/<init>(Map<GameRules.Key<?>, GameRules.Value<?>>)", """

                // Paper start - Perf: Use array for gamerule storage
                int arraySize = rules.keySet().stream().mapToInt(key -> key.gameRuleIndex).max().orElse(-1) + 1;
                GameRules.Value<?>[] values = new GameRules.Value[arraySize];

                for (Entry<GameRules.Key<?>, GameRules.Value<?>> entry : rules.entrySet()) {
                    values[entry.getKey().gameRuleIndex] = entry.getValue();
                }

                this.gameruleArray = values;
                // Paper end - Perf: Use array for gamerule storage
        """);
        source.replace("head GameRules/getRule(GameRules.Key<T>)", "tail GameRules/getRule(GameRules.Key<T>)", """
                return key == null ? null : (T) this.gameruleArray[key.gameRuleIndex]; // Paper - Perf: Use array for gamerule storage
        """);
        source.insert("head GameRules/Key", """
                // Paper start - Perf: Use array for gamerule storage
                private static int lastGameRuleIndex = 0;
                public final int gameRuleIndex = lastGameRuleIndex++;
                // Paper end - Perf: Use array for gamerule storage
        """);
        source.replace("tail GameRules/Value/updateFromArgument(CommandContext<CommandSourceStack>, String)", "head GameRules/Value/updateFromArgument(CommandContext<CommandSourceStack>, String)", """
                protected abstract void updateFromArgument(CommandContext<CommandSourceStack> context, String name, GameRules.Key<T> gameRuleKey); // Paper - Add WorldGameRuleChangeEvent
        """);
        source.replace("before GameRules/Value/setFromArgument(CommandContext<CommandSourceStack>, String)", "before GameRules/Value/setFromArgument(CommandContext<CommandSourceStack>, String)/type_cast", """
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
