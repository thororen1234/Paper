package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SignBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before SignBlockEntity/isFacingFrontText(Player)", "after SignBlockEntity/isFacingFrontText(Player)/player", """
            public boolean isFacingFrontText(net.minecraft.world.entity.player.Player player) {
                // Paper start - More Sign Block API
                return this.isFacingFrontText(player.getX(), player.getZ());
            }
            public boolean isFacingFrontText(double x, double z) {
                // Paper end - More Sign Block API
        """);
        source.replace("before SignBlockEntity/isFacingFrontText(Player)/d", "after SignBlockEntity/isFacingFrontText(Player)/d1", """
                    double d = x - ((double) this.getBlockPos().getX() + signHitboxCenterPosition.x); // Paper - More Sign Block API
                    double d1 = z - ((double) this.getBlockPos().getZ() + signHitboxCenterPosition.z); // Paper - More Sign Block AP
        """);
        source.replace("SignBlockEntity/updateSignText(Player, boolean, List<FilteredText>)/signText", """
                    this.updateText(signText -> this.setMessages(player, filteredText, signText, isFrontText), isFrontText); // CraftBukkit
        """);
        source.insert("after SignBlockEntity/updateSignText(Player, boolean, List<FilteredText>)/call warn", """
                    if (player.distanceToSqr(this.getBlockPos().getX(), this.getBlockPos().getY(), this.getBlockPos().getZ()) < Mth.square(32)) // Paper - Don't send far away sign update
                    ((net.minecraft.server.level.ServerPlayer) player).connection.send(this.getUpdatePacket()); // CraftBukkit
        """);
        source.replace("before SignBlockEntity/setMessages(Player, List<FilteredText>, SignText)", "after SignBlockEntity/setMessages(Player, List<FilteredText>, SignText)/text", """
            private SignText setMessages(Player player, List<FilteredText> filteredText, SignText text, boolean front) { // CraftBukkit
                SignText originalText = text; // CraftBukkit
        """);
        source.replace("after SignBlockEntity/setMessages(Player, List<FilteredText>, SignText)/parenthesized", "tail SignBlockEntity/setMessages(Player, List<FilteredText>, SignText)/block [3/4]", """
                        text = text.setMessage(i, Component.literal(net.minecraft.util.StringUtil.filterText(filteredText1.filteredOrEmpty())).setStyle(style)); // Paper - filter sign text to chat only
        """);
        source.replace("SignBlockEntity/setMessages(Player, List<FilteredText>, SignText)/call raw", """
                            i, Component.literal(filteredText1.raw()).setStyle(style), Component.literal(net.minecraft.util.StringUtil.filterText(filteredText1.filteredOrEmpty())).setStyle(style) // Paper - filter sign text to chat only
        """);
        source.insert("before SignBlockEntity/setMessages(Player, List<FilteredText>, SignText)/return", """
                // CraftBukkit start
                org.bukkit.entity.Player apiPlayer = ((net.minecraft.server.level.ServerPlayer) player).getBukkitEntity();
                List<net.kyori.adventure.text.Component> lines = new java.util.ArrayList<>(); // Paper - adventure

                for (int i = 0; i < filteredText.size(); ++i) {
                    lines.add(io.papermc.paper.adventure.PaperAdventure.asAdventure(text.getMessage(i, player.isTextFilteringEnabled()))); // Paper - Adventure
                }

                org.bukkit.event.block.SignChangeEvent event = new org.bukkit.event.block.SignChangeEvent(org.bukkit.craftbukkit.block.CraftBlock.at(this.level, this.worldPosition), apiPlayer, new java.util.ArrayList<>(lines), (front) ? org.bukkit.block.sign.Side.FRONT : org.bukkit.block.sign.Side.BACK); // Paper - Adventure
                if (!event.callEvent()) {
                    return originalText;
                }

                Component[] components = org.bukkit.craftbukkit.block.CraftSign.sanitizeLines(event.lines()); // Paper - Adventure
                for (int i = 0; i < components.length; i++) {
                    if (!java.util.Objects.equals(lines.get(i), event.line(i))) { // Paper - Adventure
                        text = text.setMessage(i, components[i]);
                    }
                }
                // CraftBukkit end

        """);
        source.replace("SignBlockEntity/executeClickCommandsIfPresent(Player, Level, BlockPos, boolean)/use pos", """
                        // Paper start - Fix commands from signs not firing command events
                        String command = clickEvent.getValue().startsWith("/") ? clickEvent.getValue() : "/" + clickEvent.getValue();
                        if (org.spigotmc.SpigotConfig.logCommands)  {
                            LOGGER.info("{} issued server command: {}", player.getScoreboardName(), command);
                        }
                        io.papermc.paper.event.player.PlayerSignCommandPreprocessEvent event = new io.papermc.paper.event.player.PlayerSignCommandPreprocessEvent(
                            (org.bukkit.entity.Player) player.getBukkitEntity(),
                            command,
                            new org.bukkit.craftbukkit.util.LazyPlayerSet(player.getServer()),
                            (org.bukkit.block.Sign) org.bukkit.craftbukkit.block.CraftBlock.at(this.level, this.worldPosition).getState(),
                            frontText ? org.bukkit.block.sign.Side.FRONT : org.bukkit.block.sign.Side.BACK
                        );
                        if (!event.callEvent()) {
                            return false;
                        }
                        player.getServer().getCommands().performPrefixedCommand(this.createCommandSourceStack(((org.bukkit.craftbukkit.entity.CraftPlayer) event.getPlayer()).getHandle(), level, pos), event.getMessage());
                        // Paper end - Fix commands from signs not firing command events
        """);
        source.replace("before SignBlockEntity/createCommandSourceStack(Player, Level, BlockPos)", "after SignBlockEntity/createCommandSourceStack(Player, Level, BlockPos)/pos", """
            // CraftBukkit start
            private final CommandSource commandSource = new CommandSource() {

                @Override
                public void sendSystemMessage(Component message) {}

                @Override
                public org.bukkit.command.CommandSender getBukkitSender(CommandSourceStack commandSourceStack) {
                    return commandSourceStack.getEntity() != null ? commandSourceStack.getEntity().getBukkitEntity() : new org.bukkit.craftbukkit.command.CraftBlockCommandSender(commandSourceStack, SignBlockEntity.this);
                }

                @Override
                public boolean acceptsSuccess() {
                    return false;
                }

                @Override
                public boolean acceptsFailure() {
                    return false;
                }

                @Override
                public boolean shouldInformAdmins() {
                    return false;
                }
            };

            private CommandSourceStack createCommandSourceStack(@Nullable Player player, Level world, BlockPos pos) {
                // CraftBukkit end
        """);
        source.replace("before SignBlockEntity/createCommandSourceStack(Player, Level, BlockPos)/return", "tail SignBlockEntity/createCommandSourceStack(Player, Level, BlockPos)", """

                // Paper start - Fix commands from signs not firing command events
                CommandSource commandSource = world.paperConfig().misc.showSignClickCommandFailureMsgsToPlayer ? new io.papermc.paper.commands.DelegatingCommandSource(this.commandSource) {
                    @Override
                    public void sendSystemMessage(Component message) {
                        if (player instanceof final net.minecraft.server.level.ServerPlayer serverPlayer) {
                            serverPlayer.sendSystemMessage(message);
                        }
                    }

                    @Override
                    public boolean acceptsFailure() {
                        return true;
                    }
                } : this.commandSource;
                // Paper end - Fix commands from signs not firing command events
                // CraftBukkit - this
                return new CommandSourceStack(commandSource, Vec3.atCenterOf(pos), Vec2.ZERO, (ServerLevel) world, 2, string, component, world.getServer(), player); // Paper - Fix commands from signs not firing command events
        """);
        source.insert("head SignBlockEntity/getPlayerWhoMayEdit()/block", """
                // CraftBukkit start - unnecessary sign ticking removed, so do this lazily
                if (this.level != null && this.playerWhoMayEdit != null) {
                    this.clearInvalidPlayerWhoMayEdit(this, this.level, this.playerWhoMayEdit);
                }
                // CraftBukkit end
        """);
        source.replace("before SignBlockEntity/markUpdated()/int_literal", "tail SignBlockEntity/markUpdated()", """
                if (this.level != null) this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3); // CraftBukkit - skip notify if world is null (SPIGOT-5122)
        """);
    }
}
