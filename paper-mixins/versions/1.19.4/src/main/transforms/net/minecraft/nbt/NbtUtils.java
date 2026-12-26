package io.papermc.paper.transforms.net.minecraft.nbt;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NbtUtils implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after NbtUtils/readGameProfile(CompoundTag)/if [1/4]", """
                // Paper start - support string UUID's
                if (nbt.contains("Id", 8)) {
                    uUID = UUID.fromString(nbt.getString("Id"));
                }
                // Paper end
        """);
        source.replace("NbtUtils/readGameProfile(CompoundTag)/i", """
                            if (listTag.size() == 0) continue; // Paper - remove duplicate properties
                            for (int i = listTag.size() - 1; i < listTag.size(); ++i) { // Paper - remove duplicate properties
        """);
    }
}
