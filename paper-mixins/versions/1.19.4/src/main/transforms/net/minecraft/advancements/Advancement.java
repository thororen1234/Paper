package io.papermc.paper.transforms.net.minecraft.advancements;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Advancement implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before Advancement/<init>(ResourceLocation, Advancement, DisplayInfo, AdvancementRewards, Map<String, Criterion>, String[][])/equal_to", "after Advancement/<init>(ResourceLocation, Advancement, DisplayInfo, AdvancementRewards, Map<String, Criterion>, String[][])/call literal", """
                // Paper start - moved to static method
                this.chatComponent = constructDisplayComponent(this.id, this.display);
            }

            public static Component constructDisplayComponent(final @Nullable ResourceLocation id, final @Nullable DisplayInfo display) {
                if (id == null && display == null) {
                    throw new IllegalArgumentException("can't both be null");
                } else if (display == null) {
                    return Component.literal(id.toString());
                // Paper end
        """);
        source.replace("Advancement/<init>(ResourceLocation, Advancement, DisplayInfo, AdvancementRewards, Map<String, Criterion>, String[][])/call wrapInSquareBrackets", """
                    return ComponentUtils.wrapInSquareBrackets(ichatmutablecomponent1).withStyle(enumchatformat); // Paper
        """);
    }
}
