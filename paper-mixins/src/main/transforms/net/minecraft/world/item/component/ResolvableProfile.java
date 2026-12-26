package io.papermc.paper.transforms.net.minecraft.world.item.component;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ResolvableProfile implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ResolvableProfile/create(Either<GameProfile, ResolvableProfile.Partial>, PlayerSkin.Patch)/call isEmpty", """
                    partial -> partial.properties.isEmpty() && partial.id.isPresent() != partial.name.isPresent() // Paper - diff on change - heuristic for dynamic vs static resolvable profile - used in CraftPlayerProfile#buildResolvable
        """);
        source.insert("before ResolvableProfile/Partial/access PROPERTY_MAP", """
                            UUIDUtil.STRING_CODEC.lenientOptionalFieldOf("Id").forGetter(_ -> Optional.empty()), // Paper
        """);
        source.replace("ResolvableProfile/Partial/member_reference [4/10]", """
                        .apply(i, (name, uuid, uuid2, propertyMap) -> new ResolvableProfile.Partial(name, uuid2.or(() -> uuid), propertyMap)) // Paper
        """);
    }
}
