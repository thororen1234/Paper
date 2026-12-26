package io.papermc.paper.transforms.net.minecraft.server.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClientDebugInfo implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ClientDebugInfo/setBrand(String)", """
            // Paper start - Add Getters
            public @Nullable String getBrand() {
                return this.brand;
            }

            public @Nullable Map<ClientDebugInfo.PropertyKey, String> getModProperties() {
                return this.modProperties;
            }
            // Paper end - Add Getters

        """);
        source.replace("ClientDebugInfo/appendModInfo(Map<Identifier, PropertyMap>)/call size", """
                        if (this.modProperties.size() >= 16384) { // Paper - lower limit
        """);
        source.replace("ClientDebugInfo/PropertyKey/mod", """
            public record PropertyKey(Identifier mod, Identifier property) implements Comparable<ClientDebugInfo.PropertyKey> { // Paper
                // Paper start
                @Override
                public int compareTo(final ClientDebugInfo.PropertyKey other) {
                    final int result = this.mod.compareTo(other.mod);
                    return result != 0 ? result : this.property.compareTo(other.property);
                }
                // Paper end
        """);
    }
}
