package io.papermc.paper.transforms.net.minecraft.nbt;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GameProfileSerializer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before GameProfileSerializer/deserialize(NBTTagCompound)/call b", """
                // Paper start - support string UUID's
                if (nbttagcompound.hasKeyOfType("Id", 8)) {
                    uuid = UUID.fromString(nbttagcompound.getString("Id"));
                }
                // Paper end
        """);
        source.replace("after GameProfileSerializer/deserialize(NBTTagCompound)/nbttaglist", "after GameProfileSerializer/deserialize(NBTTagCompound)/i", """
                            if (nbttaglist.size() == 0) continue; // Paper - remove duplicate properties
                            for (int i = nbttaglist.size() - 1; i < nbttaglist.size(); ++i) { // Paper - remove duplicate properties
        """);
        source.replace("GameProfileSerializer/a(S, IBlockState<T>, String, NBTTagCompound, NBTTagCompound)/call set", """
                    return s0.set(iblockstate, optional.get()); // Paper - decompile error
        """);
        source.replace("before GameProfileSerializer/a(IBlockState<T>, Comparable<?>)", "tail GameProfileSerializer/a(IBlockState<T>, Comparable<?>)", """
            private static <T extends Comparable<T>> String a(IBlockState<T> iblockstate, Comparable<T> comparable) {// Paper - decompile error
                return iblockstate.a((T) comparable);// Paper - decompile error
        """);
    }
}
