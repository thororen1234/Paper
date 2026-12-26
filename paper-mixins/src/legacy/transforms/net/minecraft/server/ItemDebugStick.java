package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemDebugStick implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head ItemDebugStick/a(EntityHuman, IBlockData, GeneratorAccess, BlockPosition, boolean, ItemStack)", "before ItemDebugStick/a(EntityHuman, IBlockData, GeneratorAccess, BlockPosition, boolean, ItemStack)/call getBlock", """
                if (entityhuman.isCreativeAndOp() || (entityhuman.abilities.canInstantlyBuild && entityhuman.getBukkitEntity().hasPermission("minecraft.debugstick"))) {
        """);
        source.replace("head ItemDebugStick/a(IBlockData, IBlockState<T>, boolean)", "tail ItemDebugStick/a(IBlockData, IBlockState<T>, boolean)",
        //? if >= 1.14.4 {
            """
                return (IBlockData) iblockdata.set(iblockstate, a(iblockstate.getValues(), iblockdata.get(iblockstate), flag));
        """);
        //?} else {
        /*    """
                return (IBlockData) iblockdata.set(iblockstate, a(iblockstate.d(), iblockdata.get(iblockstate), flag));
        """);
        *///?}
    }
}
