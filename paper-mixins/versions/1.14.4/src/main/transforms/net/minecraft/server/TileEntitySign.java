package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntitySign implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before TileEntitySign", "head TileEntitySign", """
        public class TileEntitySign extends TileEntity implements ICommandListener { // CraftBukkit - implements
        """);
        source.insert("after TileEntitySign/color", """

            // Paper start - Strip invalid unicode from signs on load
            private static final boolean keepInvalidUnicode = Boolean.getBoolean("Paper.keepInvalidUnicode"); // Allow people to keep their bad unicode if they really want it
            private boolean privateUnicodeRemoved = false;
            public java.util.UUID signEditor;
            private static final boolean CONVERT_LEGACY_SIGNS = Boolean.getBoolean("convertLegacySigns");
            // Paper end
        """);
        source.insert("before TileEntitySign/save(NBTTagCompound)/call b", """
                // CraftBukkit start
                if (CONVERT_LEGACY_SIGNS) { // Paper
                    nbttagcompound.setBoolean("Bukkit.isConverted", true);
                }
                // CraftBukkit end

        """);
        source.insert("after TileEntitySign/save(NBTTagCompound)/call b", """
                // Paper start - Only remove private area unicode once // TODO - this doesn't need to run for every sign, check data ver
                if (this.privateUnicodeRemoved) {
                    nbttagcompound.setBoolean("Paper.RemovedPrivateUnicode", true);
                }
                // Paper end

        """);
        source.insert("before TileEntitySign/load(NBTTagCompound)/i", """
                // Paper start - Keep track, only do it once per sign
                this.privateUnicodeRemoved = nbttagcompound.getBoolean("Paper.RemovedPrivateUnicode");
                boolean ranUnicodeRemoval = false;
                // Paper end

                // CraftBukkit start - Add an option to convert signs correctly
                // This is done with a flag instead of all the time because
                // we have no way to tell whether a sign is from 1.7.10 or 1.8

                boolean oldSign = Boolean.getBoolean("convertLegacySigns") && !nbttagcompound.getBoolean("Bukkit.isConverted");

        """);
        source.replace("after TileEntitySign/load(NBTTagCompound)/s", "after TileEntitySign/load(NBTTagCompound)/call isEmpty", """
                    if (s != null && s.length() > 2048) {
                        s = "\\"\\"";
                    }
        """);
        source.replace("before TileEntitySign/load(NBTTagCompound)/if", "after TileEntitySign/load(NBTTagCompound)/commandsyntaxexception", """
                    // Paper start - Strip private use area unicode from signs
                    if (s != null && !keepInvalidUnicode && !this.privateUnicodeRemoved) {
                        StringBuilder builder = new StringBuilder();
                        for (char character : s.toCharArray()) {
                            if (Character.UnicodeBlock.of(character) != Character.UnicodeBlock.PRIVATE_USE_AREA) {
                                builder.append(character);
                            }
                        }
                        s = builder.toString();
                        ranUnicodeRemoval = true;
                    }
                    // Paper end

                    try {
                        //IChatBaseComponent ichatbasecomponent = IChatBaseComponent.ChatSerializer.a(s.isEmpty() ? "\\"\\"" : s); // Paper - move down - the old format might throw a json error

                        if (oldSign && !isLoadingStructure) { // Paper - saved structures will be in the new format, but will not have isConverted
                            lines[i] = org.bukkit.craftbukkit.util.CraftChatMessage.fromString(s)[0];
                            continue;
                        }
                        // CraftBukkit end
                        IChatBaseComponent ichatbasecomponent = IChatBaseComponent.ChatSerializer.a(s.isEmpty() ? "\\"\\"" : s); // Paper - after old sign

                        if (this.world instanceof WorldServer) {
                            try {
                                this.lines[i] = ChatComponentUtils.filterForDisplay(this.a((EntityPlayer) null), ichatbasecomponent, (Entity) null, 0);
                            } catch (CommandSyntaxException commandsyntaxexception) {
                                this.lines[i] = ichatbasecomponent;
                            }
                        } else {
        """);
        source.replace("after TileEntitySign/load(NBTTagCompound)/try", "tail TileEntitySign/load(NBTTagCompound)/block [6/6]", """
                    } catch (com.google.gson.JsonParseException jsonparseexception) {
                        this.lines[i] = new ChatComponentText(s);
        """);
        source.insert("tail TileEntitySign/load(NBTTagCompound)", """
                if (ranUnicodeRemoval) this.privateUnicodeRemoved = true; // Paper - Flag to write NBT
        """);
        source.replace("head TileEntitySign/a(EntityHuman)", "tail TileEntitySign/a(EntityHuman)", """
                // Paper start
                //this.g = entityhuman;
                signEditor = entityhuman != null ? entityhuman.getUniqueID() : null;
                // Paper end
        """);
        source.insert("before TileEntitySign/a(EntityPlayer)", """
            // CraftBukkit start
            @Override
            public void sendMessage(IChatBaseComponent ichatbasecomponent) {}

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

        """);
        source.replace("before TileEntitySign/a(EntityPlayer)/plus", "tail TileEntitySign/a(EntityPlayer)", """
                // CraftBukkit - this
                return new CommandListenerWrapper(this, new Vec3D((double) this.position.getX() + 0.5D, (double) this.position.getY() + 0.5D, (double) this.position.getZ() + 0.5D), Vec2F.a, (WorldServer) this.world, 2, s, (IChatBaseComponent) object, this.world.getMinecraftServer(), entityplayer);
        """);
        source.replace("after TileEntitySign/setColor(EnumColor)/call update", "after TileEntitySign/setColor(EnumColor)/call notify", """
                    if (this.world != null) this.world.notify(this.getPosition(), this.getBlock(), this.getBlock(), 3); // CraftBukkit - skip notify if world is null (SPIGOT-5122)
        """);
    }
}
