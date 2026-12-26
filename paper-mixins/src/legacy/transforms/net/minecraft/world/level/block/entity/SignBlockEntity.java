package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SignBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head SignBlockEntity/isFacingFrontText(net.minecraft.world.entity.player.Player)",
        //? if >= 1.21.1 {
            """
                // Paper start - More Sign Block API
                return this.isFacingFrontText(player.getX(), player.getZ());
            }
            public boolean isFacingFrontText(double x, double z) {
                // Paper end - More Sign Block API
        """);
        //?} else {
        /*    """
                // Paper start - Add Sign#getInteractableSideFor
                return this.isFacingFrontText(player.getX(), player.getZ());
            }
            public boolean isFacingFrontText(double x, double z) {
                // Paper end - Add Sign#getInteractableSideFor
        """);
        *///?}
        source.replace("before SignBlockEntity/isFacingFrontText(net.minecraft.world.entity.player.Player)/d0", "after SignBlockEntity/isFacingFrontText(net.minecraft.world.entity.player.Player)/d1",
        //? if >= 1.21.1 {
            """
                    double d0 = x - ((double) this.getBlockPos().getX() + vec3d.x); // Paper - More Sign Block API
                    double d1 = z - ((double) this.getBlockPos().getZ() + vec3d.z); // Paper - More Sign Block API
        """);
        //?} else {
        /*    """
                    double d0 = x - ((double) this.getBlockPos().getX() + vec3d.x); // Paper - Add Sign#getInteractableSideFor
                    double d1 = z - ((double) this.getBlockPos().getZ() + vec3d.z); // Paper - Add Sign#getInteractableSideFor
        """);
        *///?}
        source.insert("after SignBlockEntity/updateSignText(net.minecraft.world.entity.player.Player, boolean, List<FilteredText>)/call warn", """
                    if (player.distanceToSqr(this.getBlockPos().getX(), this.getBlockPos().getY(), this.getBlockPos().getZ()) < 32 * 32) // Paper - Dont send far away sign update
        """);
        source.replace("head SignBlockEntity/setMessages(net.minecraft.world.entity.player.Player, List<FilteredText>, SignText, boolean)/block [3/8]", "tail SignBlockEntity/setMessages(net.minecraft.world.entity.player.Player, List<FilteredText>, SignText, boolean)/block [3/8]",
        //? if >= 1.20.6 {
            """
                        signtext = signtext.setMessage(i, Component.literal(net.minecraft.util.StringUtil.filterText(filteredtext.filteredOrEmpty())).setStyle(chatmodifier)); // Paper - filter sign text to chat only
        """);
        //?} else {
        /*    """
                        signtext = signtext.setMessage(i, Component.literal(net.minecraft.SharedConstants.filterText(filteredtext.filteredOrEmpty())).setStyle(chatmodifier)); // Paper - filter sign text to chat only
        """);
        *///?}
        source.replace("SignBlockEntity/setMessages(net.minecraft.world.entity.player.Player, List<FilteredText>, SignText, boolean)/call raw",
        //? if >= 1.20.6 {
            """
                        signtext = signtext.setMessage(i, Component.literal(net.minecraft.util.StringUtil.filterText(filteredtext.raw())).setStyle(chatmodifier), Component.literal(net.minecraft.util.StringUtil.filterText(filteredtext.filteredOrEmpty())).setStyle(chatmodifier)); // Paper - filter sign text to chat only
        """);
        //?} else {
        /*    """
                        signtext = signtext.setMessage(i, Component.literal(net.minecraft.SharedConstants.filterText(filteredtext.raw())).setStyle(chatmodifier), Component.literal(net.minecraft.SharedConstants.filterText(filteredtext.filteredOrEmpty())).setStyle(chatmodifier)); // Paper - filter sign text to chat only
        """);
        *///?}
        source.replace("after SignBlockEntity/setMessages(net.minecraft.world.entity.player.Player, List<FilteredText>, SignText, boolean)/player", "after SignBlockEntity/setMessages(net.minecraft.world.entity.player.Player, List<FilteredText>, SignText, boolean)/lines", """
                List<net.kyori.adventure.text.Component> lines = new java.util.ArrayList<>(); // Paper - adventure
        """);
        source.replace("SignBlockEntity/setMessages(net.minecraft.world.entity.player.Player, List<FilteredText>, SignText, boolean)/call fromComponent", """
                    lines.add(io.papermc.paper.adventure.PaperAdventure.asAdventure(signtext.getMessage(i, entityhuman.isTextFilteringEnabled()))); // Paper - Adventure
        """);
        source.replace("SignBlockEntity/setMessages(net.minecraft.world.entity.player.Player, List<FilteredText>, SignText, boolean)/event", """
                SignChangeEvent event = new SignChangeEvent(CraftBlock.at(this.level, this.worldPosition), player, new java.util.ArrayList<>(lines), (front) ? Side.FRONT : Side.BACK); // Paper - Adventure
        """);
        source.replace("SignBlockEntity/setMessages(net.minecraft.world.entity.player.Player, List<FilteredText>, SignText, boolean)/components", """
                Component[] components = org.bukkit.craftbukkit.block.CraftSign.sanitizeLines(event.lines()); // Paper - Adventure
        """);
        source.replace("SignBlockEntity/setMessages(net.minecraft.world.entity.player.Player, List<FilteredText>, SignText, boolean)/call equals", """
                    if (!Objects.equals(lines.get(i), event.line(i))) { // Paper - Adventure
        """);
        source.replace("after SignBlockEntity/executeClickCommandsIfPresent(net.minecraft.world.entity.player.Player, Level, BlockPos, boolean)/equal_to", "before SignBlockEntity/executeClickCommandsIfPresent(net.minecraft.world.entity.player.Player, Level, BlockPos, boolean)/assignment", """
                        // Paper start - Fix commands from signs not firing command events
                        String command = chatclickable.getValue().startsWith("/") ? chatclickable.getValue() : "/" + chatclickable.getValue();
                        if (org.spigotmc.SpigotConfig.logCommands)  {
                            LOGGER.info("{} issued server command: {}", player.getScoreboardName(), command);
                        }
                        io.papermc.paper.event.player.PlayerSignCommandPreprocessEvent event = new io.papermc.paper.event.player.PlayerSignCommandPreprocessEvent((org.bukkit.entity.Player) player.getBukkitEntity(), command, new org.bukkit.craftbukkit.util.LazyPlayerSet(player.getServer()), (org.bukkit.block.Sign) CraftBlock.at(this.level, this.worldPosition).getState(), front ? Side.FRONT : Side.BACK);
                        if (!event.callEvent()) {
                            return false;
                        }
                        player.getServer().getCommands().performPrefixedCommand(this.createCommandSourceStack(((org.bukkit.craftbukkit.entity.CraftPlayer) event.getPlayer()).getHandle(), world, pos), event.getMessage());
                        // Paper end - Fix commands from signs not firing command events
        """);
        source.replace("after SignBlockEntity/createCommandSourceStack(net.minecraft.world.entity.player.Player, Level, BlockPos)/object", "before SignBlockEntity/createCommandSourceStack(net.minecraft.world.entity.player.Player, Level, BlockPos)/return", """

                // Paper start - Fix commands from signs not firing command events
                CommandSource commandSource = this.level.paperConfig().misc.showSignClickCommandFailureMsgsToPlayer ? new io.papermc.paper.commands.DelegatingCommandSource(this) {
                    @Override
                    public void sendSystemMessage(Component message) {
                        if (player != null) {
                            player.sendSystemMessage(message);
                        }
                    }

                    @Override
                    public boolean acceptsFailure() {
                        return true;
                    }
                } : this;
                // Paper end - Fix commands from signs not firing command events
                // CraftBukkit - this
        """);
        source.replace("before SignBlockEntity/createCommandSourceStack(net.minecraft.world.entity.player.Player, Level, BlockPos)/return", "tail SignBlockEntity/createCommandSourceStack(net.minecraft.world.entity.player.Player, Level, BlockPos)", """
                return new CommandSourceStack(commandSource, Vec3.atCenterOf(pos), Vec2.ZERO, (ServerLevel) world, 2, s, (Component) object, world.getServer(), player); // Paper - Fix commands from signs not firing command events
        """);
    }
}
