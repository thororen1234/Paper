package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DataConverterMap implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("DataConverterMap/makeRule()/assignment",
        //? if >= 1.14.4 {
            """
                        if (!dynamic1.getElement("map").isPresent()) dynamic1 = dynamic1.set("map", dynamic1.createInt(dynamic.get("Damage").asInt(0))); // CraftBukkit
        """);
        //?} else {
        /*    """
                        if (!dynamic1.get("map").isPresent()) dynamic1 = dynamic1.set("map", dynamic1.createInt(dynamic.getInt("Damage"))); // CraftBukkit
        """);
        *///?}
    }
}
