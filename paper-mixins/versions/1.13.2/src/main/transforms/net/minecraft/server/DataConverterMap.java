package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DataConverterMap implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("DataConverterMap/makeRule()/assignment", """
                        if (!dynamic1.get("map").isPresent()) dynamic1 = dynamic1.set("map", dynamic1.createInt(dynamic.getInt("Damage"))); // CraftBukkit
        """);
    }
}
