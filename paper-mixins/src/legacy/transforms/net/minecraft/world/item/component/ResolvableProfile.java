package io.papermc.paper.transforms.net.minecraft.world.item.component;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ResolvableProfile implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.21.3 {
            "before ResolvableProfile/access PROPERTY_MAP",
            //?} else {
            /*"after ResolvableProfile/access CODEC",
            *///?}
            """
                            UUIDUtil.STRING_CODEC.lenientOptionalFieldOf("Id").forGetter($ -> Optional.empty()), // Paper
        """);
        source.replace("after ResolvableProfile/call group", "after ResolvableProfile/call apply [1/3]", """
                        .apply(instance, (s, uuid, uuid2, propertyMap) -> new ResolvableProfile(s, uuid2.or(() -> uuid), propertyMap)) // Paper
        """);
        source.replace("ResolvableProfile/resolve()/optional", """
                    return this.id.isPresent() ? SkullBlockEntity.fetchGameProfile(this.id.get(), this.name.orElse(null)).thenApply(optional -> { // Paper - player profile events
        """);
    }
}
