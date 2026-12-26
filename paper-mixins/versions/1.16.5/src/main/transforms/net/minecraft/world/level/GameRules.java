package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GameRules implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Logger", """
        import io.papermc.paper.event.world.WorldGameRuleChangeEvent; // Paper
        """);
        source.replace("head GameRules/get(GameRules.GameRuleKey<T>)", "tail GameRules/get(GameRules.GameRuleKey<T>)", """
                return (T) this.J.get(gamerules_gamerulekey); // CraftBukkit - decompile error
        """);
        source.replace("head GameRules/a(GameRules.GameRuleVisitor, GameRules.GameRuleKey<?>, GameRules.GameRuleDefinition<?>)", "tail GameRules/a(GameRules.GameRuleVisitor, GameRules.GameRuleKey<?>, GameRules.GameRuleDefinition<?>)", """
                gamerules_gamerulevisitor.a((GameRules.GameRuleKey<T>) gamerules_gamerulekey, (GameRules.GameRuleDefinition<T>) gamerules_gameruledefinition); // CraftBukkit - decompile error
                ((GameRules.GameRuleDefinition<T>) gamerules_gameruledefinition).a(gamerules_gamerulevisitor, (GameRules.GameRuleKey<T>) gamerules_gamerulekey); // CraftBukkit - decompile error
        """);
        source.replace("head GameRules/GameRuleBoolean/a(CommandContext<CommandListenerWrapper>, String)", "tail GameRules/GameRuleBoolean/a(CommandContext<CommandListenerWrapper>, String)", """
                protected void a(CommandContext<CommandListenerWrapper> commandcontext, String s, GameRules.GameRuleKey<GameRuleBoolean> gameRuleKey) { // Paper start
                    WorldGameRuleChangeEvent event = new WorldGameRuleChangeEvent(commandcontext.getSource().getBukkitWorld(), commandcontext.getSource().getBukkitSender(), (org.bukkit.GameRule<Boolean>) org.bukkit.GameRule.getByName(gameRuleKey.toString()), String.valueOf(BoolArgumentType.getBool(commandcontext, s)));
                    if (!event.callEvent()) return;
                    this.b = Boolean.parseBoolean(event.getValue());
                    // Paper end
        """);
        source.replace("head GameRules/GameRuleBoolean/setValue(String)", "after GameRules/GameRuleBoolean/setValue(String)/s", """
                public void setValue(String s) { // PAIL - protected->public
        """);
        source.replace("head GameRules/GameRuleInt/a(CommandContext<CommandListenerWrapper>, String)", "tail GameRules/GameRuleInt/a(CommandContext<CommandListenerWrapper>, String)", """
                protected void a(CommandContext<CommandListenerWrapper> commandcontext, String s, GameRules.GameRuleKey<GameRuleInt> gameRuleKey) { // Paper start
                    WorldGameRuleChangeEvent event = new WorldGameRuleChangeEvent(commandcontext.getSource().getBukkitWorld(), commandcontext.getSource().getBukkitSender(), (org.bukkit.GameRule<Integer>) org.bukkit.GameRule.getByName(gameRuleKey.toString()), String.valueOf(IntegerArgumentType.getInteger(commandcontext, s)));
                    if (!event.callEvent()) return;
                    this.b = Integer.parseInt(event.getValue());
                    // Paper end
        """);
        source.replace("head GameRules/GameRuleInt/setValue(String)", "after GameRules/GameRuleInt/setValue(String)/s", """
                public void setValue(String s) { // PAIL - protected->public
        """);
        source.replace("tail GameRules/GameRuleValue/a(CommandContext<CommandListenerWrapper>, String)", "head GameRules/GameRuleValue/a(CommandContext<CommandListenerWrapper>, String)", """
                protected void updateValue(CommandContext<CommandListenerWrapper> commandcontext, String s, GameRules.GameRuleKey<T> gameRuleKey) { this.a(commandcontext, s, gameRuleKey); } // Paper - OBFHELPER
                protected abstract void a(CommandContext<CommandListenerWrapper> commandcontext, String s, GameRules.GameRuleKey<T> gameRuleKey); // Paper
        """);
        source.replace("before GameRules/GameRuleValue/b(CommandContext<CommandListenerWrapper>, String)", "after GameRules/GameRuleValue/b(CommandContext<CommandListenerWrapper>, String)/call a", """
                public void setValue(CommandContext<CommandListenerWrapper> commandcontext, String s, GameRules.GameRuleKey<T> gameRuleKey) { this.b(commandcontext, s, gameRuleKey); } // Paper - OBFHELPER
                public void b(CommandContext<CommandListenerWrapper> commandcontext, String s, GameRules.GameRuleKey<T> gameRuleKey) { // Paper
                    this.updateValue(commandcontext, s, gameRuleKey); // Paper
        """);
        source.replace("tail GameRules/GameRuleValue/setValue(String)", "head GameRules/GameRuleValue/setValue(String)", """
                public abstract void setValue(String s); // PAIL - private->public
        """);
        source.replace("head GameRules/GameRuleDefinition/getValue()", "tail GameRules/GameRuleDefinition/getValue()", """
                    return this.b.apply(this); // CraftBukkit - decompile error
        """);
    }
}
