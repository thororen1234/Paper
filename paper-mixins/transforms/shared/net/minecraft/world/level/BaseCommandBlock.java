package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BaseCommandBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BaseCommandBlock/customName", """
            // CraftBukkit start
            protected abstract org.bukkit.command.CommandSender getBukkitSender(CommandSourceStack wrapper);
            public abstract ServerLevel getLevel();
            // CraftBukkit end
        """);
        source.replace("BaseCommandBlock/performCommand(ServerLevel)/call getServer", """
                            // Paper start - ServerCommandEvent
                            org.bukkit.event.server.ServerCommandEvent event = new org.bukkit.event.server.ServerCommandEvent(commandSourceStack.getBukkitSender(), net.minecraft.commands.Commands.trimOptionalPrefix(this.command));
                            if (!event.callEvent()) {
                                return true;
                            }
                            level.getServer().getCommands().performPrefixedCommand(commandSourceStack, event.getCommand());
                            // Paper end - ServerCommandEvent
        """);
        source.replace("before BaseCommandBlock/createSource(ServerLevel)", "after BaseCommandBlock/createSource(ServerLevel)/conditional_expression", """
            public BaseCommandBlock.CloseableCommandBlockSource createSource(final ServerLevel level) { // Paper - public, remove nullable
                return new BaseCommandBlock.CloseableCommandBlockSource(level, this.trackOutput); // Paper - add back source when output disabled
        """);
        source.replace("BaseCommandBlock/CloseableCommandBlockSource/use CommandSource", """
            public class CloseableCommandBlockSource implements CommandSource, AutoCloseable { // Paper - public
        """);
        source.replace("BaseCommandBlock/CloseableCommandBlockSource/<init>(ServerLevel)/level", """
                // Paper start - add back source when output disabled
                private final boolean trackOutput;
                public CloseableCommandBlockSource(final ServerLevel level, final boolean trackOutput) {
        """);
        source.insert("after BaseCommandBlock/CloseableCommandBlockSource/<init>(ServerLevel)/use this", """
                    this.trackOutput = trackOutput;
                }
                @io.papermc.paper.annotation.DoNotUse @Deprecated
                public CloseableCommandBlockSource(final ServerLevel level) { // Paper - public
                    this(level, true);
                    // Paper end - add back source when output disabled
        """);
        if (source.version().equals("26.4.1")) {
            source.replace("BaseCommandBlock/CloseableCommandBlockSource/acceptsSuccess()/call get", """
                        return this.trackOutput && !this.closed && this.level.getGameRules().get(GameRules.SEND_COMMAND_FEEDBACK); // Paper - add back source when output disabled
            """);
        }
        source.replace("BaseCommandBlock/CloseableCommandBlockSource/acceptsFailure()/logical_complement", """
                    return this.trackOutput && !this.closed; // Paper - add back source when output disabled
        """);
        if (source.version().equals("26.4.1")) {
            source.replace("BaseCommandBlock/CloseableCommandBlockSource/shouldInformAdmins()/call get", """
                        return this.trackOutput && !this.closed && this.level.getGameRules().get(GameRules.COMMAND_BLOCK_OUTPUT); // Paper - add back source when output disabled
            """);
        }
        source.replace("before BaseCommandBlock/CloseableCommandBlockSource/sendSystemMessage(Component)/logical_complement", "after BaseCommandBlock/CloseableCommandBlockSource/sendSystemMessage(Component)/call now", """
                    if (this.trackOutput && !this.closed) { // Paper - add back source when output disabled
                        org.spigotmc.AsyncCatcher.catchOp("sendSystemMessage to a command block"); // Paper - Don't broadcast messages to command blocks
                        BaseCommandBlock.this.lastOutput = Component.literal("[" + this.level.paperConfig().commandBlocks.timeFormatPattern.or(TIME_FORMAT).format(ZonedDateTime.now()) + "] ").append(message); // Paper - per-world configurable time format
        """);
        source.insert("after BaseCommandBlock/CloseableCommandBlockSource/close()", """

                // CraftBukkit start
                @Override
                public org.bukkit.command.CommandSender getBukkitSender(CommandSourceStack wrapper) {
                    return BaseCommandBlock.this.getBukkitSender(wrapper);
                }
                // CraftBukkit end
        """);
    }
}
