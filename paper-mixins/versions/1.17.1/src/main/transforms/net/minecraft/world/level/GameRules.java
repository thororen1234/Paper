package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GameRules implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("tail GameRules/Value/updateFromArgument(CommandContext<CommandSourceStack>, String)", "head GameRules/Value/updateFromArgument(CommandContext<CommandSourceStack>, String)", """
                protected abstract void updateFromArgument(CommandContext<CommandSourceStack> context, String name, GameRules.Key<T> gameRuleKey); // Paper
        """);
        source.replace("before GameRules/Value/setFromArgument(CommandContext<CommandSourceStack>, String)", "before GameRules/Value/setFromArgument(CommandContext<CommandSourceStack>, String)/type_cast", """
                public void setFromArgument(CommandContext<CommandSourceStack> context, String name, GameRules.Key<T> gameRuleKey) { // Paper
                    this.updateFromArgument(context, name, gameRuleKey); // Paper
        """);
        source.replace("head GameRules/BooleanValue/updateFromArgument(CommandContext<CommandSourceStack>, String)", "tail GameRules/BooleanValue/updateFromArgument(CommandContext<CommandSourceStack>, String)", """
                protected void updateFromArgument(CommandContext<CommandSourceStack> context, String name, GameRules.Key<BooleanValue> gameRuleKey) { // Paper start
                    io.papermc.paper.event.world.WorldGameRuleChangeEvent event = new io.papermc.paper.event.world.WorldGameRuleChangeEvent(context.getSource().getBukkitWorld(), context.getSource().getBukkitSender(), (org.bukkit.GameRule<Boolean>) org.bukkit.GameRule.getByName(gameRuleKey.toString()), String.valueOf(BoolArgumentType.getBool(context, name)));
                    if (!event.callEvent()) return;
                    this.value = Boolean.parseBoolean(event.getValue());
                    // Paper end
        """);
        source.replace("head GameRules/IntegerValue/updateFromArgument(CommandContext<CommandSourceStack>, String)", "tail GameRules/IntegerValue/updateFromArgument(CommandContext<CommandSourceStack>, String)", """
                protected void updateFromArgument(CommandContext<CommandSourceStack> context, String name, GameRules.Key<IntegerValue> gameRuleKey) { // Paper start
                    io.papermc.paper.event.world.WorldGameRuleChangeEvent event = new io.papermc.paper.event.world.WorldGameRuleChangeEvent(context.getSource().getBukkitWorld(), context.getSource().getBukkitSender(), (org.bukkit.GameRule<Integer>) org.bukkit.GameRule.getByName(gameRuleKey.toString()), String.valueOf(IntegerArgumentType.getInteger(context, name)));
                    if (!event.callEvent()) return;
                    this.value = Integer.parseInt(event.getValue());
                    // Paper end
        """);
    }
}
