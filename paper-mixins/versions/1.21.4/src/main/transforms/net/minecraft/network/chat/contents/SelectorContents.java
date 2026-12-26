package io.papermc.paper.transforms.net.minecraft.network.chat.contents;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SelectorContents implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("SelectorContents/resolve(CommandSourceStack, Entity, int)/optional", """
                    Optional<? extends Component> optional = ComponentUtils.updateSeparatorForEntity(nbtPathPattern, this.separator, entity, recursionDepth); // Paper - validate separator
        """);
    }
}
