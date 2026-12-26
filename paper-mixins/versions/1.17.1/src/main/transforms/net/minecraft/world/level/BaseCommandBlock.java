package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BaseCommandBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access TextComponent", """
        import net.minecraft.server.MCUtil;
        """);
        source.replace("BaseCommandBlock/load(CompoundTag)/call setName", """
                    this.setName(MCUtil.getBaseComponentFromNbt("CustomName", nbt)); // Paper - Catch ParseException
        """);
        source.replace("head BaseCommandBlock/usedBy(Player)", "after BaseCommandBlock/usedBy(Player)/logical_complement", """
                if (!player.canUseGameMasterBlocks() && (!player.isCreative() || !player.getBukkitEntity().hasPermission("minecraft.commandblock"))) { // Paper - command block permission
        """);
    }
}
