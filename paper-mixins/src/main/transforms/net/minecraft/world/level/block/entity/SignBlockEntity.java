package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SignBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before SignBlockEntity/getSlotPlayerIsFacing(Player)/call getBlock", """
                // Paper start - More Sign Block API
                return this.getSlotPlayerIsFacing(player.getX(), player.getZ());
            }

            public SignTextSlot getSlotPlayerIsFacing(final double x, final double z) {
                // Paper end - More Sign Block API
        """);
        source.replace("before SignBlockEntity/getSlotPlayerIsFacing(Player)/call getX", "after SignBlockEntity/getSlotPlayerIsFacing(Player)/call getZ", """
                    double xd = x - (this.getBlockPos().getX() + signPositionOffset.x); // Paper - More Sign Block API
                    double zd = z - (this.getBlockPos().getZ() + signPositionOffset.z); // Paper - More Sign Block API
        """);
        source.replace("SignBlockEntity/updateSignText(Player, SignTextSlot, List<FilteredText>)/call updateText", """
                    this.updateText(text -> updateMessages(lines, text, player.isTextFilteringEnabled(), player, this, slot), slot); // Paper - call SignChangeEvent
        """);
        source.insert("after SignBlockEntity/updateSignText(Player, SignTextSlot, List<FilteredText>)/call warn", """
                    if (player.distanceToSqr(this.getBlockPos().getX(), this.getBlockPos().getY(), this.getBlockPos().getZ()) < Mth.square(32)) // Paper - Don't send far away sign update
                    ((net.minecraft.server.level.ServerPlayer) player).connection.send(this.getUpdatePacket()); // CraftBukkit
        """);
        source.replace("SignBlockEntity/updateMessages(List<FilteredText>, SignText, boolean)/newLines", """
            private static SignText updateMessages(final List<FilteredText> newLines, final SignText originalText, final boolean shouldFilter, final Player player, final SignBlockEntity signBlockEntity, final SignTextSlot slot) { // Paper - call SignChangeEvent
        """);
        source.replace("SignBlockEntity/updateMessages(List<FilteredText>, SignText, boolean)/call setLine [1/2]", """
                        result.setLine(i, Component.literal(net.minecraft.util.StringUtil.filterText(line.filteredOrEmpty())).setStyle(currentTextStyle)); // Paper - filter sign text to chat only
        """);
        source.replace("SignBlockEntity/updateMessages(List<FilteredText>, SignText, boolean)/call raw", """
                            i, Component.literal(line.raw()).setStyle(currentTextStyle), Component.literal(net.minecraft.util.StringUtil.filterText(line.filteredOrEmpty())).setStyle(currentTextStyle) // Paper - filter sign text to chat only
        """);
        source.insert("before SignBlockEntity/updateMessages(List<FilteredText>, SignText, boolean)/call asImmutable", """
                // Paper start - call SignChangeEvent
                org.bukkit.entity.Player apiPlayer = ((net.minecraft.server.level.ServerPlayer) player).getBukkitEntity();
                List<net.kyori.adventure.text.Component> componentLines = new java.util.ArrayList<>();

                for (int i = 0; i < newLines.size(); ++i) {
                    componentLines.add(io.papermc.paper.adventure.PaperAdventure.asAdventure(result.getLine(i, shouldFilter)));
                }

                org.bukkit.event.block.SignChangeEvent event = new org.bukkit.event.block.SignChangeEvent(
                    org.bukkit.craftbukkit.block.CraftBlock.at(signBlockEntity.getLevel(), signBlockEntity.getBlockPos()),
                    apiPlayer,
                    new java.util.ArrayList<>(componentLines),
                    org.bukkit.craftbukkit.block.sign.CraftSignSide.fromVanilla(slot)
                );
                if (!event.callEvent()) {
                    return originalText;
                }

                Component[] components = org.bukkit.craftbukkit.block.CraftSign.sanitizeLines(event.lines());
                for (int i = 0; i < components.length; i++) {
                    if (!java.util.Objects.equals(componentLines.get(i), event.line(i))) {
                        result.setLine(i, components[i]);
                    }
                }
                // Paper end - call SignChangeEvent

        """);
        if (source.version().equals("26.3")) {
            source.replace("SignBlockEntity/executeClickCommandsIfPresent(ServerLevel, Player, BlockPos, SignTextSlot)/call command", """
                                    // Paper start - Fix commands from signs not firing command events
                                    String commandLine = command.command().startsWith("/") ? command.command() : "/" + command.command();
                                    if (org.spigotmc.SpigotConfig.logCommands) {
                                        LOGGER.info("{} issued server command: {}", player.getScoreboardName(), commandLine);
                                    }
                                    final io.papermc.paper.event.player.PlayerSignCommandPreprocessEvent bukkitEvent = new io.papermc.paper.event.player.PlayerSignCommandPreprocessEvent(
                                        (org.bukkit.entity.Player) player.getBukkitEntity(),
                                        commandLine,
                                        new org.bukkit.craftbukkit.util.LazyPlayerSet(level.getServer()),
                                        (org.bukkit.block.Sign) org.bukkit.craftbukkit.block.CraftBlock.at(this.level, this.worldPosition).getState(),
                                        org.bukkit.craftbukkit.block.sign.CraftSignSide.fromVanilla(slot)
                                    );
                                    if (!bukkitEvent.callEvent()) {
                                        return false;
                                    }
                                    level.getServer().getCommands().performPrefixedCommand(createCommandSourceStack(((org.bukkit.craftbukkit.entity.CraftPlayer) bukkitEvent.getPlayer()).getHandle(), level, pos), bukkitEvent.getMessage());
                                    // Paper end - Fix commands from signs not firing command events
            """);
        } else {
            source.replace("SignBlockEntity/executeClickCommandsIfPresent(ServerLevel, Player, BlockPos, SignTextSlot)/call command", """
                                    // Paper start - Fix commands from signs not firing command events
                                    String commandLine = command.command().startsWith("/") ? command.command() : "/" + command.command();
                                    if (io.papermc.paper.configuration.GlobalConfiguration.get().logging.commandExecution) {
                                        LOGGER.info("{} issued server command: {}", player.getScoreboardName(), commandLine);
                                    }
                                    final io.papermc.paper.event.player.PlayerSignCommandPreprocessEvent bukkitEvent = new io.papermc.paper.event.player.PlayerSignCommandPreprocessEvent(
                                        (org.bukkit.entity.Player) player.getBukkitEntity(),
                                        commandLine,
                                        new org.bukkit.craftbukkit.util.LazyPlayerSet(level.getServer()),
                                        (org.bukkit.block.Sign) org.bukkit.craftbukkit.block.CraftBlock.at(this.level, this.worldPosition).getState(),
                                        org.bukkit.craftbukkit.block.sign.CraftSignSide.fromVanilla(slot)
                                    );
                                    if (!bukkitEvent.callEvent()) {
                                        return false;
                                    }
                                    level.getServer().getCommands().performPrefixedCommand(createCommandSourceStack(((org.bukkit.craftbukkit.entity.CraftPlayer) bukkitEvent.getPlayer()).getHandle(), level, pos), bukkitEvent.getMessage());
                                    // Paper end - Fix commands from signs not firing command events
            """);
        }
        source.replace("SignBlockEntity/createCommandSourceStack(Player, ServerLevel, BlockPos)/pos", """
            // Paper start - Fix commands from signs not firing command events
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
            private CommandSourceStack createCommandSourceStack(final @Nullable Player player, final ServerLevel level, final BlockPos pos) {
                CommandSource commandSource = level.paperConfig().misc.showSignClickCommandFailureMsgsToPlayer ? new io.papermc.paper.commands.DelegatingCommandSource(this.commandSource) {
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
        """);
        source.replace("SignBlockEntity/createCommandSourceStack(Player, ServerLevel, BlockPos)/call getServer [1/2]", """
                    ? new CommandSourceStack(commandSource, Vec3.atCenterOf(pos), Vec2.ZERO, level, LevelBasedPermissionSet.GAMEMASTER, level.getServer(), player)  // Paper - Fix commands from signs not firing command events
        """);
        source.replace("SignBlockEntity/createCommandSourceStack(Player, ServerLevel, BlockPos)/call literal", """
                        commandSource, Vec3.atCenterOf(pos), Vec2.ZERO, level, LevelBasedPermissionSet.GAMEMASTER, Component.literal("Sign"), level.getServer()  // Paper - Fix commands from signs not firing command events
        """);
        source.insert("before SignBlockEntity/getPlayerWhoMayEdit()/use this", """
                // CraftBukkit start - unnecessary sign ticking removed, so do this lazily
                if (this.level != null && this.playerWhoMayEdit != null) {
                    this.clearInvalidPlayerWhoMayEdit(this, this.level, this.playerWhoMayEdit);
                }
                // CraftBukkit end
        """);
        source.replace("SignBlockEntity/markUpdated()/call getBlockPos", """
                if (this.level != null) this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), Block.UPDATE_ALL); // CraftBukkit - skip notify if world is null (SPIGOT-5122)
        """);
    }
}
