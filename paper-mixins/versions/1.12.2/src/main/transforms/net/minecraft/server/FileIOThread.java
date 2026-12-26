package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FileIOThread implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before FileIOThread/c()/try [1/2]", "after FileIOThread/c()/use interruptedexception", """
                    // Paper start - Add toggle
                    if (com.destroystokyo.paper.PaperConfig.enableFileIOThreadSleep) {
                        try {
                            Thread.sleep(this.e ? 0L : 2L);
                        } catch (InterruptedException interruptedexception) {
                            interruptedexception.printStackTrace();
                        }
        """);
        source.insert("after FileIOThread/c()/try [1/2]", """
                    // Paper end
        """);
    }
}
