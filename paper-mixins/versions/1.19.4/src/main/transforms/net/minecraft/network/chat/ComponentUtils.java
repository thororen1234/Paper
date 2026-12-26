package io.papermc.paper.transforms.net.minecraft.network.chat;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ComponentUtils implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ComponentUtils/updateForEntity(CommandSourceStack, Component, Entity, int)/call resolve", """
                    // Paper start
                    if (text instanceof io.papermc.paper.adventure.AdventureComponent adventureComponent) {
                        text = adventureComponent.deepConverted();
                    }
                    // Paper end
        """);
        source.replace("after ComponentUtils/isTranslationResolvable(Component)/type_cast", "before ComponentUtils/isTranslationResolvable(Component)/string2", "");
        source.replace("after ComponentUtils/isTranslationResolvable(Component)/string2", "after ComponentUtils/isTranslationResolvable(Component)/call has", """
                        return string2 != null || Language.getInstance().has(translatableContents.getKey()); // Paper - decompile fix
        """);
    }
}
