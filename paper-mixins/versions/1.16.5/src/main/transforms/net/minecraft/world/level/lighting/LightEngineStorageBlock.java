package io.papermc.paper.transforms.net.minecraft.world.level.lighting;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LightEngineStorageBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head LightEngineStorageBlock/<init>(ILightAccess)", "tail LightEngineStorageBlock/<init>(ILightAccess)", """
                super(EnumSkyBlock.BLOCK, ilightaccess, new LightEngineStorageBlock.a(new com.destroystokyo.paper.util.map.QueuedChangesMapLong2Object<>(), false)); // Paper - avoid copying light data
        """);
        source.replace("after LightEngineStorageBlock/d(long)/i", "tail LightEngineStorageBlock/d(long)", """
                // Paper start
                int baseX = (int) (i >> 38);
                int baseY = (int) ((i << 52) >> 52);
                int baseZ = (int) ((i << 26) >> 38);
                long j = (((long) (baseX >> 4) & 4194303L) << 42) | (((long) (baseY >> 4) & 1048575L)) | (((long) (baseZ >> 4) & 4194303L) << 20);
                NibbleArray nibblearray = this.e_visible.lookup.apply(j);
                return nibblearray == null ? 0 : nibblearray.a(baseX & 15, baseY & 15, baseZ & 15);
                // Paper end
        """);
        source.replace("before LightEngineStorageBlock/a/<init>(Long2ObjectOpenHashMap<NibbleArray>)", "tail LightEngineStorageBlock/a/<init>(Long2ObjectOpenHashMap<NibbleArray>)", """
                public a(com.destroystokyo.paper.util.map.QueuedChangesMapLong2Object<NibbleArray> long2objectopenhashmap, boolean isVisible) { // Paper - avoid copying light data
                    super(long2objectopenhashmap, isVisible); // Paper - avoid copying light data
        """);
        source.replace("head LightEngineStorageBlock/a/b()/block", "tail LightEngineStorageBlock/a/b()", """
                    return new a(this.data, true); // Paper - avoid copying light data
        """);
    }
}
