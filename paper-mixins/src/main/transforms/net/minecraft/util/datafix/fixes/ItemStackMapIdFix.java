package io.papermc.paper.transforms.net.minecraft.util.datafix.fixes;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemStackMapIdFix implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ItemStackMapIdFix/makeRule()/call asInt", """
                        if (tagRest.getElement("map").result().isEmpty()) tagRest = tagRest.set("map", tagRest.createInt(rest.get("Damage").asInt(0))); // CraftBukkit
        """);
    }
}
