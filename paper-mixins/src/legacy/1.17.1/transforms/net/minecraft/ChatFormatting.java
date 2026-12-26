package io.papermc.paper.transforms.net.minecraft;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChatFormatting implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ChatFormatting/getById(int)", """
            // Paper start
            @Nullable public static ChatFormatting getByHexValue(int i) {
                for (ChatFormatting value : values()) {
                    if (value.getColor() != null && value.getColor() == i) {
                        return value;
                    }
                }

                return null;
            }
            // Paper end

        """);
    }
}
