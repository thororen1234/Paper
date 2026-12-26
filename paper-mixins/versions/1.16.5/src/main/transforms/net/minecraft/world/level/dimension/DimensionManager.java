package io.papermc.paper.transforms.net.minecraft.world.level.dimension;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DimensionManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before DimensionManager/a(IRegistryCustom.Dimension)/access OVERWORLD", "before DimensionManager/a(IRegistryCustom.Dimension)/return", """
                iregistrywritable.a(DimensionManager.OVERWORLD, DimensionManager.OVERWORLD_IMPL, Lifecycle.stable()); // Paper - decompile fix
                iregistrywritable.a(DimensionManager.l, DimensionManager.m, Lifecycle.stable()); // Paper - decompile fix
                iregistrywritable.a(DimensionManager.THE_NETHER, DimensionManager.THE_NETHER_IMPL, Lifecycle.stable()); // Paper - decompile fix
                iregistrywritable.a(DimensionManager.THE_END, DimensionManager.THE_END_IMPL, Lifecycle.stable()); // Paper - decompile fix
        """);
        source.replace("before DimensionManager/a(IRegistry<DimensionManager>, IRegistry<BiomeBase>, IRegistry<GeneratorSettingBase>, long)/block [2/3]", "head DimensionManager/a(IRegistry<DimensionManager>, IRegistry<BiomeBase>, IRegistry<GeneratorSettingBase>, long)/block [2/3]", """
                registrymaterials.a(WorldDimension.THE_NETHER, (new WorldDimension(() -> { // Paper - decompile fix
        """);
        source.replace("after DimensionManager/a(IRegistry<DimensionManager>, IRegistry<BiomeBase>, IRegistry<GeneratorSettingBase>, long)/call b", "head DimensionManager/a(IRegistry<DimensionManager>, IRegistry<BiomeBase>, IRegistry<GeneratorSettingBase>, long)/block [3/3]", """
                registrymaterials.a(WorldDimension.THE_END, (new WorldDimension(() -> { // Paper - decompile fix
        """);
        source.insert("before DimensionManager/o()", """
            public Tag<Block> getInfiniburnTag() { return o(); } // Paper - OBFHELPER
        """);
    }
}
