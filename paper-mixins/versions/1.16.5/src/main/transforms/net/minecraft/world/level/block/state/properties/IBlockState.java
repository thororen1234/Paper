package io.papermc.paper.transforms.net.minecraft.world.level.block.state.properties;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IBlockState implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head IBlockState/<init>(String, Class<T>)", "after IBlockState/<init>(String, Class<T>)/call xmap", """
                this.d = Codec.STRING.comapFlatMap((s1) -> this.b(s1).map(DataResult::success).orElseGet(() -> { // Paper - decompile error
                    return DataResult.error("Unable to read property: " + this + " with value: " + s1);
                }), this::a);
                this.e = this.d.xmap(this::b, (IBlockState.a<T> param) -> param.b()); // Paper - decompile fix
        """);
        source.replace("head IBlockState/equals(Object)", "tail IBlockState/equals(Object)", """
                return this == object; // Paper - only one instance per configuration
        """);
        source.insert("before IBlockState/hashCode()", """
            private static final java.util.concurrent.atomic.AtomicInteger hashId = new java.util.concurrent.atomic.AtomicInteger(1); // Paper - only one instance per configuration
            private final int hashCode = 92821 * hashId.getAndIncrement(); // Paper - only one instance per configuration
        """);
        source.replace("before IBlockState/hashCode()/return", "tail IBlockState/hashCode()", """
                return this.hashCode; // Paper - only one instance per configuration
        """);
    }
}
