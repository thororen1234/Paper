package io.papermc.paper.transforms.net.minecraft.world.item.enchantment;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemEnchantments implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head ItemEnchantments", "after ItemEnchantments/EMPTY", """
            // Paper start
            private static final java.util.Comparator<Holder<Enchantment>> ENCHANTMENT_ORDER = java.util.Comparator.comparing(Holder::getRegisteredName);
            public static final ItemEnchantments EMPTY = new ItemEnchantments(new it.unimi.dsi.fastutil.objects.Object2IntAVLTreeMap<>(ENCHANTMENT_ORDER), true);
            // Paper end
        """);
        source.replace("ItemEnchantments/call xmap", """
            // Paper start - sort enchantments
            private static final Codec<it.unimi.dsi.fastutil.objects.Object2IntAVLTreeMap<Holder<Enchantment>>> LEVELS_CODEC = Codec.unboundedMap(Enchantment.CODEC, LEVEL_CODEC)
                .xmap(m -> {
                    final it.unimi.dsi.fastutil.objects.Object2IntAVLTreeMap<Holder<Enchantment>> map = new it.unimi.dsi.fastutil.objects.Object2IntAVLTreeMap<>(ENCHANTMENT_ORDER);
                    map.putAll(m);
                    return map;
                }, Function.identity());
            // Paper end - sort enchantments
        """);
        source.replace("ItemEnchantments/call map", """
                ByteBufCodecs.map((v) -> new it.unimi.dsi.fastutil.objects.Object2IntAVLTreeMap<>(ENCHANTMENT_ORDER), Enchantment.STREAM_CODEC, ByteBufCodecs.VAR_INT), // Paper
        """);
        source.replace("ItemEnchantments/enchantments", """
            final it.unimi.dsi.fastutil.objects.Object2IntAVLTreeMap<Holder<Enchantment>> enchantments; // Paper
        """);
        source.replace("before ItemEnchantments/<init>(Object2IntOpenHashMap<Holder<Enchantment>>, boolean)", "after ItemEnchantments/<init>(Object2IntOpenHashMap<Holder<Enchantment>>, boolean)/enchantments", """
            ItemEnchantments(it.unimi.dsi.fastutil.objects.Object2IntAVLTreeMap<Holder<Enchantment>> enchantments, boolean showInTooltip) { // Paper
        """);
        source.replace("head ItemEnchantments/Mutable", "after ItemEnchantments/Mutable/use Holder", """
                private final it.unimi.dsi.fastutil.objects.Object2IntAVLTreeMap<Holder<Enchantment>> enchantments = new it.unimi.dsi.fastutil.objects.Object2IntAVLTreeMap<>(ENCHANTMENT_ORDER); // Paper
        """);
    }
}
