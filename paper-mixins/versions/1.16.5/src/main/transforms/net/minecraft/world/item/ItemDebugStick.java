package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemDebugStick implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before package", """
        // mc-dev import
        """);
        source.replace("head ItemDebugStick/a(EntityHuman, IBlockData, GeneratorAccess, BlockPosition, boolean, ItemStack)", "before ItemDebugStick/a(EntityHuman, IBlockData, GeneratorAccess, BlockPosition, boolean, ItemStack)/call getBlock", """
                if (entityhuman.isCreativeAndOp() || (entityhuman.abilities.canInstantlyBuild && entityhuman.getBukkitEntity().hasPermission("minecraft.debugstick")) || entityhuman.getBukkitEntity().hasPermission("minecraft.debugstick.always")) { // Spigot
        """);
        source.replace("head ItemDebugStick/a(IBlockData, IBlockState<T>, boolean)", "tail ItemDebugStick/a(IBlockData, IBlockState<T>, boolean)", """
                return (IBlockData) iblockdata.set(iblockstate, a(iblockstate.getValues(), iblockdata.get(iblockstate), flag)); // CraftBukkit - decompile error
        """);
    }
}
