package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DataBits implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head DataBits/<init>(int, int, long[])", "after DataBits/<init>(int, int, long[])/type_cast", """
                //Validate.inclusiveBetween(1L, 32L, (long) i); // Paper
        """);
        source.replace("head DataBits/a(int, int)", "before DataBits/a(int, int)/k", """
                //Validate.inclusiveBetween(0L, (long) (this.d - 1), (long) i); // Paper
                //Validate.inclusiveBetween(0L, this.c, (long) j); // Paper
        """);
        //? if >= 1.14.4 {
        source.replace("head DataBits/b(int, int)", "before DataBits/b(int, int)/k", """
                //Validate.inclusiveBetween(0L, (long) (this.d - 1), (long) i); // Paper
                //Validate.inclusiveBetween(0L, this.c, (long) j); // Paper
        """);
        //?}
        source.replace("head DataBits/a(int)", "before DataBits/a(int)/j", """
                //Validate.inclusiveBetween(0L, (long) (this.d - 1), (long) i); // Paper
        """);
        source.insert("before DataBits/a()", """
            public long[] getDataBits() { return this.a(); } // Paper - OBFHELPER
        """);
    }
}
