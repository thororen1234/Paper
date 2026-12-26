package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SignBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head SignBlockEntity", """
            private static final boolean CONVERT_LEGACY_SIGNS = Boolean.getBoolean("convertLegacySigns"); // Paper
        """);
        source.insert("after SignBlockEntity/hasGlowingText", """
            private static final org.apache.logging.log4j.Logger LOGGER = org.apache.logging.log4j.LogManager.getLogger();
        """);
        source.replace("SignBlockEntity/saveAdditional(CompoundTag)/call getBoolean", """
                if (CONVERT_LEGACY_SIGNS) { // Paper
        """);
        source.insert("before SignBlockEntity/saveAdditional(CompoundTag)/call getName", """
                nbt.putBoolean("Paper.cleanedFiltered", true); // Paper
        """);
        source.insert("before SignBlockEntity/load(CompoundTag)/i", """
                boolean cleanedFiltered = nbt.getBoolean("Paper.cleanedFiltered"); // Paper
        """);
        source.replace("before SignBlockEntity/load(CompoundTag)/use oldSign", "before SignBlockEntity/load(CompoundTag)/call fromString", """
                    if (oldSign && !this.isLoadingStructure) { // Paper - saved structures will be in the new format, but will not have isConverted
        """);
        source.replace("SignBlockEntity/load(CompoundTag)/call contains", """
                    if (cleanedFiltered && nbt.contains(s1, 8)) { // Paper
        """);
        source.replace("after SignBlockEntity/executeClickCommands(ServerPlayer)/equal_to", "after SignBlockEntity/executeClickCommands(ServerPlayer)/call getValue", """
                        // Paper start
                        String command = chatclickable.getValue().startsWith("/") ? chatclickable.getValue() : "/" + chatclickable.getValue();
                        if (org.spigotmc.SpigotConfig.logCommands)  {
                            LOGGER.info("{} issued server command: {}", player.getScoreboardName(), command);
                        }
                        io.papermc.paper.event.player.PlayerSignCommandPreprocessEvent event = new io.papermc.paper.event.player.PlayerSignCommandPreprocessEvent(player.getBukkitEntity(), command, new org.bukkit.craftbukkit.util.LazyPlayerSet(player.getServer()), (org.bukkit.block.Sign) net.minecraft.server.MCUtil.toBukkitBlock(this.level, this.worldPosition).getState());
                        if (!event.callEvent()) {
                            return false;
                        }
                        player.getServer().getCommands().performCommand(this.createCommandSourceStack(((org.bukkit.craftbukkit.entity.CraftPlayer) event.getPlayer()).getHandle()), event.getMessage());
                        // Paper end
        """);
        source.replace("after SignBlockEntity/createCommandSourceStack(ServerPlayer)/object", "before SignBlockEntity/createCommandSourceStack(ServerPlayer)/return", """

                // Paper start - send messages back to the player
                CommandSource commandSource = this.level.paperConfig.showSignClickCommandFailureMessagesToPlayer ? new io.papermc.paper.commands.DelegatingCommandSource(this) {
                    @Override
                    public void sendMessage(Component message, UUID sender) {
                        player.sendMessage(message, sender);
                    }

                    @Override
                    public boolean acceptsFailure() {
                        return true;
                    }
                } : this;
                // Paper end
                // CraftBukkit - this
        """);
        source.replace("before SignBlockEntity/createCommandSourceStack(ServerPlayer)/return", "tail SignBlockEntity/createCommandSourceStack(ServerPlayer)", """
                return new CommandSourceStack(commandSource, Vec3.atCenterOf(this.worldPosition), Vec2.ZERO, (ServerLevel) this.level, 2, s, (Component) object, this.level.getServer(), player); // Paper
        """);
    }
}
