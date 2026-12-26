package io.papermc.paper.transforms.net.minecraft.util.datafix.fixes;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DataConverterProtoChunk implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("DataConverterProtoChunk/makeRule()/flag", """
                        // Paper start - fix incorrect status conversion
                        // Vanilla is setting chunks to incorrect status here, they should be using at minimum carved.
                        // for populated chunks, it should be at minimum decorated
                        // and for lit and populated, mobs_spawned is correct (technically mobs_spawned should be for populated,
                        // but if it's not lit then it can't be set above lit)
                        final boolean terrainPopulated = dynamic.get("TerrainPopulated").asBoolean(false);
                        final boolean lightPopulated = dynamic.get("LightPopulated").asBoolean(false) || dynamic.get("LightPopulated").asNumber().result().isPresent();
                        final String newStatus = !terrainPopulated ? "carved" : (lightPopulated ? "mobs_spawned" : "decorated");
        """);
        source.replace("DataConverterProtoChunk/makeRule()/call createString", """
                        dynamic = dynamic.set("Status", dynamic.createString(newStatus));
        """);
        source.replace("DataConverterProtoChunk/makeRule()/dynamic1", """
                        // Paper end - fix incorrect status conversion
                        Dynamic<?> dynamic1; // Paper - decompile fix
        """);
        source.replace("before DataConverterProtoChunk/makeRule()/if [1/4]", "before DataConverterProtoChunk/makeRule()/optional1", """
                        if (true) { // Paper - fix incorrect status conversion
        """);
        source.replace("DataConverterProtoChunk/makeRule()/dynamic2", """
                                optional.get().forEach((dynamic2) -> { // Paper - decompile fix
        """);
        source.insert("before DataConverterProtoChunk/makeRule()/shortlist", """
                                Dynamic<?> finalDynamic = dynamic; // Paper - decompile fix
        """);
        source.replace("DataConverterProtoChunk/makeRule()/stream", """
                                    Stream<Short> stream = shortlist.stream(); // Paper - decompile fix
        """);
        source.replace("before DataConverterProtoChunk/makeRule()/call getClass", "after DataConverterProtoChunk/makeRule()/member_reference", """
                                    return finalDynamic.createList(stream.map(finalDynamic::createShort));
        """);
    }
}
