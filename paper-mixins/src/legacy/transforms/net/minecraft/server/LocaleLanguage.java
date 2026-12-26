package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LocaleLanguage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before LocaleLanguage/a()", """
            public static LocaleLanguage getInstance() { return a(); } // Paper - OBFHELPER
        """);
        source.insert("before LocaleLanguage/a(String)", """
            public synchronized String translateKey(String key) { return a(key); } // Paper - OBFHELPER
        """);
    }
}
