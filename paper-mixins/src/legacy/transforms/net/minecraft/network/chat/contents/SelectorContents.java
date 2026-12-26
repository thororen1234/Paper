package io.papermc.paper.transforms.net.minecraft.network.chat.contents;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SelectorContents implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if < 1.21.3 {
        /*source.replace("after SelectorContents/parseSelector(String)/var3", "after SelectorContents/parseSelector(String)/call warn", """
                    return null; // Paper
        """);
        *///?}
        source.replace("SelectorContents/resolve(CommandSourceStack, Entity, int)/optional", """
                    Optional<? extends Component> optional = ComponentUtils.updateSeparatorForEntity(source, this.separator, sender, depth); // Paper - validate separator
        """);
    }
}
