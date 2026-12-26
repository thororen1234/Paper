package io.papermc.paper.transforms.net.minecraft.commands.arguments.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemInput implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ItemInput/components", """
            @javax.annotation.Nullable private final net.minecraft.core.component.DataComponentPatch patch; // Paper
        """);
        source.insert("head ItemInput/<init>(Holder<Item>, DataComponentMap)", """
                // Paper start
                this(item, components, null);
            }
            public ItemInput(Holder<Item> item, DataComponentMap components, @javax.annotation.Nullable final net.minecraft.core.component.DataComponentPatch patch) {
                this.patch = patch;
                // Paper end
        """);
        source.replace("after ItemInput/createItemStack(int, boolean)/itemStack", "before ItemInput/createItemStack(int, boolean)/if", """
                // Paper start - support component removals
                if (this.patch != null) {
                    itemStack.applyComponents(this.patch);
                } else {
                    itemStack.applyComponents(this.components);
                }
                // Paper end - support component removals
        """);
        source.replace("head ItemInput/getItemName()", "tail ItemInput/getItemName()", """
                return this.item.unwrapKey().<Object>map(ResourceKey::location).orElseGet(() -> "unknown[" + this.item + "]").toString(); // Paper - decompile fix
        """);
    }
}
