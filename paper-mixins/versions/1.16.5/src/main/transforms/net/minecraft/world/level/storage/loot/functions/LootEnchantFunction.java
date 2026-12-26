package io.papermc.paper.transforms.net.minecraft.world.level.storage.loot.functions;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LootEnchantFunction implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after LootEnchantFunction/a(ItemStack, LootTableInfo)/i", """
                    // CraftBukkit start - use lootingModifier if set by plugin
                    if (loottableinfo.hasContextParameter(LootContextParameters.LOOTING_MOD)) {
                        i = loottableinfo.getContextParameter(LootContextParameters.LOOTING_MOD);
                    }
                    // CraftBukkit end
        """);
        source.replace("LootEnchantFunction/a(ItemStack, LootTableInfo)/equal_to", """
                    if (i <= 0) { // CraftBukkit - account for possible negative looting values from Bukkit
        """);
        source.replace("head LootEnchantFunction/b/a(JsonObject, LootEnchantFunction, JsonSerializationContext)", "after LootEnchantFunction/b/a(JsonObject, LootEnchantFunction, JsonSerializationContext)/call a", """
                    super.a(jsonobject, lootenchantfunction, jsonserializationcontext); // CraftBukkit - decompile error
        """);
    }
}
