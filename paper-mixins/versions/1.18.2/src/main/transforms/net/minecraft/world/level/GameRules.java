package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GameRules implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after GameRules/i", "after GameRules/iterator [1/2]", """
                Iterator iterator = minecraftserver.players().iterator(); // Paper
        """);
        source.replace("head GameRules/block [4/5]", "after GameRules/iterator [2/2]", """
                Iterator iterator = minecraftserver.players().iterator(); // Paper
        """);
        source.replace("before GameRules/assignFrom(GameRules, MinecraftServer)", "head GameRules/assignFrom(GameRules, MinecraftServer)", """
            public void assignFrom(GameRules rules, @Nullable net.minecraft.server.level.ServerLevel server) { // Paper
        """);
        source.replace("before GameRules/assignCap(GameRules.Key<T>, GameRules, MinecraftServer)", "head GameRules/assignCap(GameRules.Key<T>, GameRules, MinecraftServer)", """
            private <T extends GameRules.Value<T>> void assignCap(GameRules.Key<T> key, GameRules rules, @Nullable net.minecraft.server.level.ServerLevel server) { // Paper
        """);
        source.replace("GameRules/Type/callback", """
                final BiConsumer<net.minecraft.server.level.ServerLevel, T> callback; // Paper
        """);
        source.replace("before GameRules/Type/<init>(Supplier<ArgumentType<?>>, Function<GameRules.Type<T>, T>, BiConsumer<MinecraftServer, T>, GameRules.VisitorCaller<T>)", "head GameRules/Type/<init>(Supplier<ArgumentType<?>>, Function<GameRules.Type<T>, T>, BiConsumer<MinecraftServer, T>, GameRules.VisitorCaller<T>)", """
                Type(Supplier<ArgumentType<?>> argumentType, Function<GameRules.Type<T>, T> ruleFactory, BiConsumer<net.minecraft.server.level.ServerLevel, T> changeCallback, GameRules.VisitorCaller<T> ruleAcceptor) { // Paper
        """);
        source.replace("tail GameRules/Value/updateFromArgument(CommandContext<CommandSourceStack>, String)", "head GameRules/Value/updateFromArgument(CommandContext<CommandSourceStack>, String)", """
                protected abstract void updateFromArgument(CommandContext<CommandSourceStack> context, String name, GameRules.Key<T> gameRuleKey); // Paper
        """);
        source.replace("before GameRules/Value/setFromArgument(CommandContext<CommandSourceStack>, String)", "tail GameRules/Value/setFromArgument(CommandContext<CommandSourceStack>, String)", """
                public void setFromArgument(CommandContext<CommandSourceStack> context, String name, GameRules.Key<T> gameRuleKey) { // Paper
                    this.updateFromArgument(context, name, gameRuleKey); // Paper
                    this.onChanged(((CommandSourceStack) context.getSource()).getLevel()); // Paper
        """);
        source.replace("before GameRules/Value/onChanged(MinecraftServer)", "head GameRules/Value/onChanged(MinecraftServer)", """
                public void onChanged(@Nullable net.minecraft.server.level.ServerLevel server) { // Paper
        """);
        source.replace("tail GameRules/Value/setFrom(T, MinecraftServer)", "tail GameRules/Value", """
                public abstract void setFrom(T rule, @Nullable net.minecraft.server.level.ServerLevel level); // Paper
        """);
        source.replace("before GameRules/BooleanValue/create(boolean, BiConsumer<MinecraftServer, GameRules.BooleanValue>)", "head GameRules/BooleanValue/create(boolean, BiConsumer<MinecraftServer, GameRules.BooleanValue>)", """
                static GameRules.Type<GameRules.BooleanValue> create(boolean initialValue, BiConsumer<net.minecraft.server.level.ServerLevel, GameRules.BooleanValue> changeCallback) { // Paper
        """);
        source.replace("head GameRules/BooleanValue/updateFromArgument(CommandContext<CommandSourceStack>, String)", "tail GameRules/BooleanValue/updateFromArgument(CommandContext<CommandSourceStack>, String)", """
                protected void updateFromArgument(CommandContext<CommandSourceStack> context, String name, GameRules.Key<BooleanValue> gameRuleKey) { // Paper start
                    io.papermc.paper.event.world.WorldGameRuleChangeEvent event = new io.papermc.paper.event.world.WorldGameRuleChangeEvent(context.getSource().getBukkitWorld(), context.getSource().getBukkitSender(), (org.bukkit.GameRule<Boolean>) org.bukkit.GameRule.getByName(gameRuleKey.toString()), String.valueOf(BoolArgumentType.getBool(context, name)));
                    if (!event.callEvent()) return;
                    this.value = Boolean.parseBoolean(event.getValue());
                    // Paper end
        """);
        source.replace("before GameRules/BooleanValue/set(boolean, MinecraftServer)", "head GameRules/BooleanValue/set(boolean, MinecraftServer)", """
                public void set(boolean value, @Nullable net.minecraft.server.level.ServerLevel server) { // Paper
        """);
        source.replace("before GameRules/BooleanValue/setFrom(GameRules.BooleanValue, MinecraftServer)", "head GameRules/BooleanValue/setFrom(GameRules.BooleanValue, MinecraftServer)", """
                public void setFrom(GameRules.BooleanValue rule, @Nullable net.minecraft.server.level.ServerLevel server) { // Paper
        """);
        source.replace("before GameRules/IntegerValue/create(int, BiConsumer<MinecraftServer, GameRules.IntegerValue>)", "head GameRules/IntegerValue/create(int, BiConsumer<MinecraftServer, GameRules.IntegerValue>)", """
                private static GameRules.Type<GameRules.IntegerValue> create(int initialValue, BiConsumer<net.minecraft.server.level.ServerLevel, GameRules.IntegerValue> changeCallback) { // Paper
        """);
        source.replace("head GameRules/IntegerValue/updateFromArgument(CommandContext<CommandSourceStack>, String)", "tail GameRules/IntegerValue/updateFromArgument(CommandContext<CommandSourceStack>, String)", """
                protected void updateFromArgument(CommandContext<CommandSourceStack> context, String name, GameRules.Key<IntegerValue> gameRuleKey) { // Paper start
                    io.papermc.paper.event.world.WorldGameRuleChangeEvent event = new io.papermc.paper.event.world.WorldGameRuleChangeEvent(context.getSource().getBukkitWorld(), context.getSource().getBukkitSender(), (org.bukkit.GameRule<Integer>) org.bukkit.GameRule.getByName(gameRuleKey.toString()), String.valueOf(IntegerArgumentType.getInteger(context, name)));
                    if (!event.callEvent()) return;
                    this.value = Integer.parseInt(event.getValue());
                    // Paper end
        """);
        source.replace("before GameRules/IntegerValue/set(int, MinecraftServer)", "head GameRules/IntegerValue/set(int, MinecraftServer)", """
                public void set(int value, @Nullable net.minecraft.server.level.ServerLevel server) { // Paper
        """);
        source.replace("before GameRules/IntegerValue/setFrom(GameRules.IntegerValue, MinecraftServer)", "head GameRules/IntegerValue/setFrom(GameRules.IntegerValue, MinecraftServer)", """
                public void setFrom(GameRules.IntegerValue rule, @Nullable net.minecraft.server.level.ServerLevel server) { // Paper
        """);
    }
}
