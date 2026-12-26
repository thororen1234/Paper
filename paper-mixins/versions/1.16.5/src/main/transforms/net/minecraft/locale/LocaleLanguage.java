package io.papermc.paper.transforms.net.minecraft.locale;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LocaleLanguage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after LocaleLanguage/c()/builder", "after LocaleLanguage/c()/biconsumer", """
                BiConsumer<String, String> biconsumer = builder::put; // Paper - decompile fix
        """);
        source.insert("before LocaleLanguage/a()", """
            public static LocaleLanguage getInstance() { return a(); } // Paper - OBFHELPER
        """);
        source.insert("tail LocaleLanguage/a(String)", """
            public String translateKey(String key) { return a(key); } // Paper - OBFHELPER
        """);
    }
}
