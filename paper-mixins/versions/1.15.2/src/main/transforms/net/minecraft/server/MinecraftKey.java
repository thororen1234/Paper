package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MinecraftKey implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head MinecraftKey/c(String)", "tail MinecraftKey/c(String)", """
                // Paper start - remove streams
                for (int index = 0, len = s.length(); index < len; ++index) {
                    int i = (int)s.charAt(index);
                    boolean condition = i == 95 || i == 45 || i >= 97 && i <= 122 || i >= 48 && i <= 57 || i == 47 || i == 46; // this is copied from the replaced code.
                    if (!condition) {
                        return false;
                    }
                }
                return true;
                // Paper end - remove streams
        """);
        source.replace("head MinecraftKey/d(String)", "tail MinecraftKey/d(String)", """
                // Paper start - remove streams
                for (int index = 0, len = s.length(); index < len; ++index) {
                    int i = (int)s.charAt(index);
                    boolean condition = i == 95 || i == 45 || i >= 97 && i <= 122 || i >= 48 && i <= 57 || i == 46; // this is copied from the replaced code.
                    if (!condition) {
                        return false;
                    }
                }
                return true;
                // Paper end - remove streams
        """);
    }
}
