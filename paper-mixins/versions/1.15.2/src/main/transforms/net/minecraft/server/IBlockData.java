package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IBlockData implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Pair", """
        import org.bukkit.craftbukkit.block.data.CraftBlockData;

        """);
        source.insert("after IBlockData/e", """
            private final boolean isAir; // Paper
            private final boolean isTicking; // Paper
            private final boolean canOcclude; // Paper
        """);
        source.insert("tail IBlockData/<init>(Block, ImmutableMap<IBlockState<?>, Comparable<?>>)", """
                this.isAir = this.getBlock().isAir(this); // Paper
                this.isTicking = this.getBlock().isTicking(this); // Paper
                this.canOcclude = this.getBlock().canOcclude(this); // Paper
        """);
        source.insert("after IBlockData/getBlock()", """

            // Paper start - impl cached craft block data, lazy load to fix issue with loading at the wrong time
            private CraftBlockData cachedCraftBlockData;

            public CraftBlockData createCraftBlockData() {
                if(cachedCraftBlockData == null) cachedCraftBlockData = CraftBlockData.createData(this);
                return (CraftBlockData) cachedCraftBlockData.clone();
            }
            // Paper end
            // Paper start
            public final boolean isDestroyable() {
                return getBlock().isDestroyable();
            }
            // Paper end
        """);
        source.insert("before IBlockData/f()", """
            public final boolean exceedsCube(){ return f();} // Paper - OBFHELPER
        """);
        source.replace("before IBlockData/g()", "head IBlockData/g()", """
            public final boolean g() { // Paper
        """);
        source.replace("before IBlockData/isAir()", "tail IBlockData/isAir()", """
            public final boolean isAir() { // Paper - compile fail if the impl changes
                return this.isAir; // Paper - improve inlining of isAir
        """);
        source.replace("before IBlockData/o()", "tail IBlockData/o()", """
            public final boolean o() { // Paper
                return canOcclude; // Paper
        """);
        source.insert("before IBlockData/b(IBlockAccess, BlockPosition, VoxelShapeCollision)", """
            public final VoxelShape getCollisionShape(IBlockAccess iblockaccess, BlockPosition blockposition, VoxelShapeCollision voxelshapecollision) { return this.b(iblockaccess, blockposition, voxelshapecollision); } // Paper - OBFHELPER
        """);
        source.insert("before IBlockData/getFluid()", """
            private Fluid fluidData; // Paper - cache result
        """);
        source.replace("head IBlockData/getFluid()", "tail IBlockData/getFluid()", """
                // Paper start
                // This can't be done during the constructor, order issues
                if (this.fluidData != null) {
                    return this.fluidData;
                }
                return this.fluidData = this.getBlock().a_(this);
                // Paper end
        """);
        source.replace("head IBlockData/q()", "tail IBlockData/q()", """
                return this.isTicking; // Paper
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
        source.replace("head IBlockData/a/<init>(IBlockData)/block [3/6]", "before IBlockData/a/<init>(IBlockData)/call i", """
                        this.f = new VoxelShape[a.length]; // Paper - decompile fix
        """);
        source.replace("after IBlockData/a/<init>(IBlockData)/call i", "after IBlockData/a/<init>(IBlockData)/aenumdirection", """
                        EnumDirection[] aenumdirection = a; // Paper - decompile fix
        """);
        source.replace("before IBlockData/a/<init>(IBlockData)/aenumdirection1", "before IBlockData/a/<init>(IBlockData)/k", """
                    EnumDirection[] aenumdirection1 = a; // Paper - decompile fix
        """);
    }
}
