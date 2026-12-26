package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Bootstrap implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Bootstrap/bootStrap()/name", """
                    /*String name = Bootstrap.class.getSimpleName(); // Paper - actually, I don't think this class should ever have been called DispenserRegistry, that's a stupid name, bootstrap is waaay better
        """);
        source.replace("after Bootstrap/bootStrap()/case [3/3]", "after Bootstrap/bootStrap()/switch", """
                    }*/ // Paper
        """);
        //? if >= 1.18.2 {
        source.insert("before Bootstrap/bootStrap()/call freezeBuiltins", """
                            Registry.register(net.minecraft.core.Registry.CONDITION, new net.minecraft.resources.ResourceLocation("paper", "bedrock_condition_source"), net.minecraft.data.worldgen.SurfaceRuleData.PaperBedrockConditionSource.CODEC); // Paper - register custom flat bedrock thing. TODO is this the best place to do this?
        """);
        //?}
    }
}
