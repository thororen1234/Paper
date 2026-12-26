package io.papermc.paper.transforms.net.minecraft.world.level.storage.loot;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LootDataType implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head LootDataType/createLootTableValidator()", "tail LootDataType/createLootTableValidator()", """
                // CraftBukkit start
                return (context, key, value) -> {
                    value.validate(
                        context.setContextKeySet(value.getParamSet()).enterElement("{" + key.registry() + "/" + key.location() + "}", key)
                    );
                    value.craftLootTable = new org.bukkit.craftbukkit.CraftLootTable(org.bukkit.craftbukkit.util.CraftNamespacedKey.fromMinecraft(key.location()), value);
                    // CraftBukkit end
                };
        """);
    }
}
