package io.papermc.paper.transforms.net.minecraft.world.item.component;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ResolvableProfile implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ResolvableProfile/access PROPERTY_MAP", """
                        UUIDUtil.STRING_CODEC.lenientOptionalFieldOf("Id").forGetter($ -> Optional.empty()), // Paper
        """);
        source.replace("after ResolvableProfile/call group", "after ResolvableProfile/call apply [1/3]", """
                    .apply(instance, (name, uuid, uuid2, propertyMap) -> new ResolvableProfile(name, uuid2.or(() -> uuid), propertyMap)) // Paper
        """);
        source.replace("ResolvableProfile/resolve()/call isPresent", """
                    return this.id.isPresent() ? SkullBlockEntity.fetchGameProfile(this.id.get(), this.name.orElse(null)).thenApply(optional -> { // Paper - player profile events
        """);
    }
}
