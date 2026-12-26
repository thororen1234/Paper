package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BaseCommandBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("BaseCommandBlock/load(CompoundTag)/call setName", """
                    this.setName(io.papermc.paper.util.MCUtil.getBaseComponentFromNbt("CustomName", nbt)); // Paper - Catch ParseException
        """);
        source.insert("after BaseCommandBlock/sendSystemMessage(Component)/parenthesized",
        //? if >= 1.20.4 {
            """
                    org.spigotmc.AsyncCatcher.catchOp("sendSystemMessage to a command block"); // Paper - Don't broadcast messages to command blocks
        """);
        //?} else {
        /*    """
                    org.spigotmc.AsyncCatcher.catchOp("sendSystemMessage to a command block"); // Paper
        """);
        *///?}
        source.replace("head BaseCommandBlock/usedBy(Player)", "after BaseCommandBlock/usedBy(Player)/logical_complement", """
                if (!player.canUseGameMasterBlocks() && (!player.isCreative() || !player.getBukkitEntity().hasPermission("minecraft.commandblock"))) { // Paper - command block permission
        """);
    }
}
