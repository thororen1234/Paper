package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntitySign implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before TileEntitySign", "head TileEntitySign", """
        public class TileEntitySign extends TileEntity implements ICommandListener { // CraftBukkit - implements
        """);
        source.insert("after TileEntitySign/color", """
            public java.util.UUID signEditor; // Paper
            private static final boolean CONVERT_LEGACY_SIGNS = Boolean.getBoolean("convertLegacySigns"); // Paper
            private static final org.apache.logging.log4j.Logger LOGGER = org.apache.logging.log4j.LogManager.getLogger(); // Paper
        """);
        source.insert("before TileEntitySign/save(NBTTagCompound)/call c", """
                // CraftBukkit start
                if (CONVERT_LEGACY_SIGNS) { // Paper
                    nbttagcompound.setBoolean("Bukkit.isConverted", true);
                }
                // CraftBukkit end

        """);
        source.insert("before TileEntitySign/load(IBlockData, NBTTagCompound)/i", """
                // CraftBukkit start - Add an option to convert signs correctly
                // This is done with a flag instead of all the time because
                // we have no way to tell whether a sign is from 1.7.10 or 1.8

                boolean oldSign = Boolean.getBoolean("convertLegacySigns") && !nbttagcompound.getBoolean("Bukkit.isConverted");

        """);
        source.replace("after TileEntitySign/load(IBlockData, NBTTagCompound)/s", "after TileEntitySign/load(IBlockData, NBTTagCompound)/call isEmpty", """
                    if (s != null && s.length() > 2048) {
                        s = "\\"\\"";
                    }
        """);
        source.replace("before TileEntitySign/load(IBlockData, NBTTagCompound)/if", "after TileEntitySign/load(IBlockData, NBTTagCompound)/commandsyntaxexception", """
                    try {
                        //IChatMutableComponent ichatmutablecomponent = IChatBaseComponent.ChatSerializer.a(s.isEmpty() ? "\\"\\"" : s); // Paper - move down - the old format might throw a json error

                        if (oldSign && !isLoadingStructure) { // Paper - saved structures will be in the new format, but will not have isConverted
                            lines[i] = org.bukkit.craftbukkit.util.CraftChatMessage.fromString(s)[0];
                            continue;
                        }
                        // CraftBukkit end
                        IChatMutableComponent ichatmutablecomponent = IChatBaseComponent.ChatSerializer.a(s.isEmpty() ? "\\"\\"" : s); // Paper - after old sign

                        if (this.world instanceof WorldServer) {
                            try {
                                this.lines[i] = ChatComponentUtils.filterForDisplay(this.a((EntityPlayer) null), ichatmutablecomponent, (Entity) null, 0);
                            } catch (CommandSyntaxException commandsyntaxexception) {
                                this.lines[i] = ichatmutablecomponent;
                            }
                        } else {
        """);
        source.replace("after TileEntitySign/load(IBlockData, NBTTagCompound)/try", "tail TileEntitySign/load(IBlockData, NBTTagCompound)/block [6/6]", """
                    } catch (com.google.gson.JsonParseException jsonparseexception) {
                        this.lines[i] = new ChatComponentText(s);
        """);
        source.replace("head TileEntitySign/a(EntityHuman)", "tail TileEntitySign/a(EntityHuman)", """
                // Paper start
                //this.c = entityhuman;
                signEditor = entityhuman != null ? entityhuman.getUniqueID() : null;
                // Paper end
        """);
        source.replace("TileEntitySign/b(EntityHuman)/call b", """
                            // Paper start
                            EntityPlayer player = (EntityPlayer) entityhuman;
                            String command = chatclickable.b().startsWith("/") ? chatclickable.b() : "/" + chatclickable.b();
                            if (org.spigotmc.SpigotConfig.logCommands)  {
                                LOGGER.info("{} issued server command: {}", entityhuman.getName(), command);
                            }
                            io.papermc.paper.event.player.PlayerSignCommandPreprocessEvent event = new io.papermc.paper.event.player.PlayerSignCommandPreprocessEvent(player.getBukkitEntity(), command, new org.bukkit.craftbukkit.util.LazyPlayerSet(player.server), (org.bukkit.block.Sign) net.minecraft.server.MCUtil.toBukkitBlock(this.world, this.position).getState());
                            if (!event.callEvent()) {
                                return false;
                            }
                            player.server.getCommandDispatcher().performCommand(this.createCommandSourceStack(((org.bukkit.craftbukkit.entity.CraftPlayer) event.getPlayer()).getHandle()), event.getMessage());
                            // Paper end
        """);
        source.insert("before TileEntitySign/a(EntityPlayer)", """
            // CraftBukkit start
            @Override
            public void sendMessage(IChatBaseComponent ichatbasecomponent, java.util.UUID uuid) {}

            @Override
            public org.bukkit.command.CommandSender getBukkitSender(CommandListenerWrapper wrapper) {
                return wrapper.getEntity() != null ? wrapper.getEntity().getBukkitSender(wrapper) : new org.bukkit.craftbukkit.command.CraftBlockCommandSender(wrapper, this);
            }

            @Override
            public boolean shouldSendSuccess() {
                return false;
            }

            @Override
            public boolean shouldSendFailure() {
                return false;
            }

            @Override
            public boolean shouldBroadcastCommands() {
                return false;
            }
            // CraftBukkit end

            public CommandListenerWrapper createCommandSourceStack(@Nullable EntityPlayer entityplayer) { return this.a(entityplayer); } // Paper - OBFHELPER
        """);
        source.replace("before TileEntitySign/a(EntityPlayer)/return", "tail TileEntitySign/a(EntityPlayer)", """
                // Paper start - send messages back to the player
                ICommandListener commandSource = this.world.paperConfig.showSignClickCommandFailureMessagesToPlayer ? new io.papermc.paper.commands.DelegatingCommandSource(this) {
                    @Override
                    public void sendMessage(net.minecraft.network.chat.IChatBaseComponent message, java.util.UUID sender) {
                        entityplayer.sendMessage(message, sender);
                    }

                    @Override
                    public boolean shouldSendFailure() {
                        return true;
                    }
                } : this;
                // Paper end
                // CraftBukkit - this
                return new CommandListenerWrapper(commandSource, Vec3D.a((BaseBlockPosition) this.position), Vec2F.a, (WorldServer) this.world, 2, s, (IChatBaseComponent) object, this.world.getMinecraftServer(), entityplayer); // Paper
        """);
        source.replace("after TileEntitySign/setColor(EnumColor)/call update", "after TileEntitySign/setColor(EnumColor)/call notify", """
                    if (this.world != null) this.world.notify(this.getPosition(), this.getBlock(), this.getBlock(), 3); // CraftBukkit - skip notify if world is null (SPIGOT-5122)
        """);
    }
}
