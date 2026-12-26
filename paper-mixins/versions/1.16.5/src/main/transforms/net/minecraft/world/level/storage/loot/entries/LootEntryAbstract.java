package io.papermc.paper.transforms.net.minecraft.world.level.storage.loot.entries;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LootEntryAbstract implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("tail LootEntryAbstract/Serializer/serializeType(JsonObject, T, JsonSerializationContext)/block", "head LootEntryAbstract/Serializer/serializeType(JsonObject, T, JsonSerializationContext)/block", """
                // CraftBukkit start
                @Override
                public void a(JsonObject jsonobject, T t0, JsonSerializationContext jsonserializationcontext) { // Paper - remove final
                    if (!org.apache.commons.lang3.ArrayUtils.isEmpty(t0.d)) {
                        jsonobject.add("conditions", jsonserializationcontext.serialize(t0.d));
                    }

                    this.serializeType(jsonobject, t0, jsonserializationcontext);
                }
                // CraftBukkit end
        """);
    }
}
