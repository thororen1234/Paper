package io.papermc.paper.transforms.net.minecraft.util.datafix.fixes;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkToProtochunkFix implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after ChunkToProtochunkFix/makeRule()/typedx", "tail ChunkToProtochunkFix/makeRule()/block [4/15]", """
                        Optional<? extends Stream<? extends Dynamic<?>>> optional = typedx.getOptionalTyped(opticFinder2).flatMap((it) -> { // Paper - remap fix
                            return it.write().result(); // Paper - remap fix
        """);
        source.replace("before ChunkToProtochunkFix/makeRule()/bl", "after ChunkToProtochunkFix/makeRule()/call createString", """
                        // Paper start - fix incorrect status conversion
                        // Vanilla is setting chunks to incorrect status here, they should be using at minimum carved.
                        // for populated chunks, it should be at minimum decorated
                        // and for lit and populated, mobs_spawned is correct (technically mobs_spawned should be for populated,
                        // but if it's not lit then it can't be set above lit)
                        final boolean terrainPopulated = dynamic.get("TerrainPopulated").asBoolean(false);
                        final boolean lightPopulated = dynamic.get("LightPopulated").asBoolean(false) || dynamic.get("LightPopulated").asNumber().result().isPresent();
                        final String newStatus = !terrainPopulated ? "carved" : (lightPopulated ? "mobs_spawned" : "decorated");

                        dynamic = dynamic.set("Status", dynamic.createString(newStatus));
                        // Paper end - fix incorrect status conversion
        """);
        source.replace("after ChunkToProtochunkFix/makeRule()/dynamic3", "before ChunkToProtochunkFix/makeRule()/optional2", """
                        if (true) { // Paper - fix incorrect status conversion
        """);
    }
}
