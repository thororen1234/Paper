package io.papermc.paper.transforms.net.minecraft.util.datafix.fixes;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemStackTheFlatteningFix implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ItemStackTheFlatteningFix/makeRule()/call createInt", """
                        if (data != 0) tagRest = tagRest.set("Damage", tagRest.createInt(data)); // CraftBukkit
        """);
    }
}
