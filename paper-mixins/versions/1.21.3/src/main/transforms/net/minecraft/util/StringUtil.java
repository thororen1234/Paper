package io.papermc.paper.transforms.net.minecraft.util;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StringUtil implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before StringUtil/filterText(String)", """
            // Paper start - Username validation
            public static boolean isReasonablePlayerName(final String name) {
                if (name.isEmpty() || name.length() > 16) {
                    return false;
                }

                for (int i = 0, len = name.length(); i < len; ++i) {
                    final char c = name.charAt(i);
                    if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || (c == '_' || c == '.')) {
                        continue;
                    }

                    return false;
                }

                return true;
            }
            // Paper end - Username validation

        """);
    }
}
