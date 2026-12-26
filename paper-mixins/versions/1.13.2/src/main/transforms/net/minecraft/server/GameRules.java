package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GameRules implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before GameRules/a", "after GameRules/treemap", """
            // Paper start - Optimize GameRules
            private static final int RULES_SIZE = 256;

            private static <K, V> java.util.LinkedHashMap<K, V> linkedMapOf(final int capacity, final TreeMap<K, V> map) {
                final java.util.LinkedHashMap<K, V> ret = new java.util.LinkedHashMap<>(capacity);
                ret.putAll(map);
                return ret;
            }

            private static final java.util.LinkedHashMap<String, GameRuleDefinition> a = GameRules.linkedMapOf(RULES_SIZE, SystemUtils.a(new TreeMap(), (treemap) -> { // Paper - decompile fix
                // Paper end
        """);
        source.replace("tail GameRules/block [1/3]", "after GameRules/b", """
            })); // Paper - Optimize GameRules
            private final java.util.LinkedHashMap<String, GameRuleValue> b = new java.util.LinkedHashMap<>(RULES_SIZE); // Paper - Optimize GameRules
        """);
        source.replace("before GameRules/getGameRules()", "head GameRules/getGameRules()", """
            public static java.util.LinkedHashMap<String, GameRuleDefinition> getGameRules() { // Paper - Optimize GameRules
        """);
        source.replace("before GameRules/EnumGameRuleType/<init>(Supplier, BiFunction)", "head GameRules/EnumGameRuleType/<init>(Supplier, BiFunction)", """
                private EnumGameRuleType(Supplier supplier, BiFunction<CommandContext<CommandListenerWrapper>, String, String> bifunction) { // Paper - decompile fix
        """);
    }
}
