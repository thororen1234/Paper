package io.papermc.paper.transforms.net.minecraft;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EnumChatFormat implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EnumChatFormat/e()", """
            @Nullable public Integer getHexValue() { return this.e(); } // Paper - OBFHELPER
        """);
        source.insert("after EnumChatFormat/b(String)", """

            // Paper start
            @Nullable public static EnumChatFormat getByHexValue(int i) {
                for (EnumChatFormat value : values()) {
                    if (value.getHexValue() != null && value.getHexValue() == i) {
                        return value;
                    }
                }

                return null;
            }
            // Paper end
        """);
    }
}
