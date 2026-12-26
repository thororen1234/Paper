package io.papermc.paper.transforms.net.minecraft.world.item.enchantment;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemEnchantments implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access component", """
        // Paper start
        import it.unimi.dsi.fastutil.objects.Object2IntAVLTreeMap;
        // Paper end
        """);
        source.replace("head ItemEnchantments", "after ItemEnchantments/EMPTY", """
            // Paper start
            private static final java.util.Comparator<Holder<Enchantment>> ENCHANTMENT_ORDER = java.util.Comparator.comparing(Holder::getRegisteredName);
            public static final ItemEnchantments EMPTY = new ItemEnchantments(new Object2IntAVLTreeMap<>(ENCHANTMENT_ORDER), true);
            // Paper end
        """);
        source.replace("ItemEnchantments/call xmap", """
            private static final Codec<Object2IntAVLTreeMap<Holder<Enchantment>>> LEVELS_CODEC = Codec.unboundedMap(
                    Enchantment.CODEC, LEVEL_CODEC
                )// Paper start - sort enchantments
                .xmap(m -> {
                    final Object2IntAVLTreeMap<Holder<Enchantment>> map = new Object2IntAVLTreeMap<>(ENCHANTMENT_ORDER);
                    map.putAll(m);
                    return map;
                }, Function.identity());
            // Paper end - sort enchantments
        """);
        source.replace("ItemEnchantments/call map", """
                ByteBufCodecs.map((v) -> new Object2IntAVLTreeMap<>(ENCHANTMENT_ORDER), Enchantment.STREAM_CODEC, ByteBufCodecs.VAR_INT),
        """);
        source.replace(
            //? if >= 1.21.3 {
            "ItemEnchantments/enchantments",
            //?} else {
            /*"after ItemEnchantments/STREAM_CODEC", "after ItemEnchantments/enchantments",
            *///?}
            """
            final Object2IntAVLTreeMap<Holder<Enchantment>> enchantments; // Paper
        """);
        source.replace(
            //? if >= 1.21.3 {
            "before ItemEnchantments/<init>(Object2IntOpenHashMap<Holder<Enchantment>>, boolean)", "after ItemEnchantments/<init>(Object2IntOpenHashMap<Holder<Enchantment>>, boolean)/enchantments",
            //?} else {
            /*"before ItemEnchantments/<init>(Object2IntOpenHashMap<Holder<Enchantment>>, boolean)", "head ItemEnchantments/<init>(Object2IntOpenHashMap<Holder<Enchantment>>, boolean)",
            *///?}
            """
            ItemEnchantments(Object2IntAVLTreeMap<Holder<Enchantment>> enchantments, boolean showInTooltip) { // Paper
        """);
        source.replace(
            //? if >= 1.21.3 {
            "head ItemEnchantments/Mutable", "after ItemEnchantments/Mutable/use Holder",
            //?} else {
            /*"head ItemEnchantments/Mutable", "after ItemEnchantments/Mutable/enchantments",
            *///?}
            """
                private final Object2IntAVLTreeMap<Holder<Enchantment>> enchantments = new Object2IntAVLTreeMap<>(ENCHANTMENT_ORDER); // Paper
        """);
    }
}
