package io.papermc.paper.transforms.net.minecraft.util.datafix.fixes;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DataConverterMap implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("DataConverterMap/makeRule()/assignment", """
                        if (!dynamic1.getElement("map").result().isPresent()) dynamic1 = dynamic1.set("map", dynamic1.createInt(dynamic.get("Damage").asInt(0))); // CraftBukkit
        """);
    }
}
