package io.papermc.paper.transforms.net.minecraft.util.valueproviders;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IntProvider implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before IntProvider/CODEC", "after IntProvider/either", """
            public static final Codec<IntProvider> CODEC_REAL = CONSTANT_OR_DISPATCH_CODEC.xmap((either) -> { // Paper - used by CODEC below
        """);
        source.insert("after IntProvider/CODEC", """
            // Paper start
            public static final Codec<IntProvider> CODEC = new Codec<>() {
                @Override
                public <T> DataResult<com.mojang.datafixers.util.Pair<IntProvider, T>> decode(com.mojang.serialization.DynamicOps<T> ops, T input) {
                    /*
                    UniformInt:
                    count -> { (old format)
                        base, spread
                    } -> {UniformInt} { (new format & type)
                        base, base + spread
                    } */


                    if (ops.get(input, "base").result().isPresent() && ops.get(input, "spread").result().isPresent()) {
                        // detected old format
                        int base = ops.getNumberValue(ops.get(input, "base").result().get()).result().get().intValue();
                        int spread = ops.getNumberValue(ops.get(input, "spread").result().get()).result().get().intValue();
                        return DataResult.success(new com.mojang.datafixers.util.Pair<>(UniformInt.of(base, base + spread), input));
                    }

                    // not old format, forward to real codec
                    return CODEC_REAL.decode(ops, input);
                }

                @Override
                public <T> DataResult<T> encode(IntProvider input, com.mojang.serialization.DynamicOps<T> ops, T prefix) {
                    // forward to real codec
                    return CODEC_REAL.encode(input, ops, prefix);
                }
            };
            // Paper end
        """);
    }
}
