package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Bootstrap implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Bootstrap/bootStrap()/name", """
                    /*String name = Bootstrap.class.getSimpleName(); // Paper
        """);
        source.replace("after Bootstrap/bootStrap()/case [3/3]", "after Bootstrap/bootStrap()/switch", """
                    }*/ // Paper
        """);
        //? if >= 1.20.4 {
        source.replace("after Bootstrap/bootStrap()/use CauldronInteraction", "before Bootstrap/bootStrap()/call validate", """
                            // Paper start
                            BuiltInRegistries.bootStrap(() -> {
                                io.papermc.paper.world.worldgen.OptionallyFlatBedrockConditionSource.bootstrap(); // Paper - Flat bedrock generator settings
                                io.papermc.paper.plugin.entrypoint.LaunchEntryPointHandler.enterBootstrappers(); // Paper - Entrypoint for bootstrapping
                            });
                            // Paper end
        """);
        //?} else {
        /*source.replace("after Bootstrap/bootStrap()/use CauldronInteraction", "before Bootstrap/bootStrap()/call wrapStreams", """
                            // Paper start
                            BuiltInRegistries.bootStrap(() -> {
                                net.minecraft.core.Registry.register(net.minecraft.core.registries.BuiltInRegistries.MATERIAL_CONDITION, new net.minecraft.resources.ResourceLocation("paper", "bedrock_condition_source"), net.minecraft.data.worldgen.SurfaceRuleData.PaperBedrockConditionSource.CODEC.codec());
                                io.papermc.paper.plugin.entrypoint.LaunchEntryPointHandler.enterBootstrappers(); // Paper - Entrypoint for bootstrapping
                            });
                            // Paper end
        """);
        *///?}
    }
}
