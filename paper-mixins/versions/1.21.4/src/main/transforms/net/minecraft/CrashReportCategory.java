package io.papermc.paper.transforms.net.minecraft;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CrashReportCategory implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after CrashReportCategory/fillInStackTrace(int)/plus", """
                    this.stackTrace = io.papermc.paper.util.StacktraceDeobfuscator.INSTANCE.deobfuscateStacktrace(this.stackTrace); // Paper
        """);
    }
}
