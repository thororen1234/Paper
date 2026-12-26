package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IBlockData implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Pair", """
        import org.bukkit.craftbukkit.block.data.CraftBlockData;

        """);
        source.insert("after IBlockData/getBlock()", """

            // Paper start - impl cached craft block data, lazy load to fix issue with loading at the wrong time
            private CraftBlockData cachedCraftBlockData;

            public CraftBlockData createCraftBlockData() {
                if(cachedCraftBlockData == null) cachedCraftBlockData = CraftBlockData.createData(this);
                return (CraftBlockData) cachedCraftBlockData.clone();
            }
            // Paper end
        """);
        source.insert("before IBlockData/b(IBlockAccess, BlockPosition, VoxelShapeCollision)", """
            public final VoxelShape getCollisionShape(IBlockAccess iblockaccess, BlockPosition blockposition, VoxelShapeCollision voxelshapecollision) { return this.b(iblockaccess, blockposition, voxelshapecollision); } // Paper - OBFHELPER
        """);
        source.insert("before IBlockData/r()", """
            public final SoundEffectType getStepSound() { return this.r(); } // Paper - OBFHELPER
        """);
        source.replace("IBlockData/a(DynamicOps<T>, IBlockData)/object", """
                T object; // Paper - decompile fix
        """);
        source.replace("IBlockData/a(DynamicOps<T>, IBlockData)/entry", """
                    object = dynamicops.createMap(ImmutableMap.of(dynamicops.createString("Name"), dynamicops.createString(IRegistry.BLOCK.getKey(iblockdata.getBlock()).toString()), dynamicops.createString("Properties"), dynamicops.createMap(immutablemap.entrySet().stream().map((entry) -> { // Paper - decompile fix
        """);
        source.replace("head IBlockData/a/<init>(IBlockData)/block [3/6]", "before IBlockData/a/<init>(IBlockData)/call h", """
                        this.f = new VoxelShape[a.length]; // Paper - decompile fix
        """);
        source.replace("after IBlockData/a/<init>(IBlockData)/call h", "after IBlockData/a/<init>(IBlockData)/aenumdirection", """
                        EnumDirection[] aenumdirection = a; // Paper - decompile fix
        """);
        source.replace("before IBlockData/a/<init>(IBlockData)/aenumdirection1", "before IBlockData/a/<init>(IBlockData)/k", """
                    EnumDirection[] aenumdirection1 = a; // Paper - decompile fix
        """);
    }
}
