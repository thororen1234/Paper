package io.papermc.paper.transforms.net.minecraft.nbt;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NbtUtils implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head NbtUtils", "after NbtUtils/access comparingInt", """
            private static final Comparator<ListTag> YXZ_LISTTAG_INT_COMPARATOR = Comparator.<ListTag>comparingInt((listTag) -> { // Paper - decompile fix
        """);
        source.replace("before NbtUtils/call comparingDouble", "after NbtUtils/access comparingDouble", """
            private static final Comparator<ListTag> YXZ_LISTTAG_DOUBLE_COMPARATOR = Comparator.<ListTag>comparingDouble((listTag) -> { // Paper - decompile fix
        """);
        source.insert("before NbtUtils/readGameProfile(CompoundTag)/call hasUUID", """
                // Paper start - support string UUID's
                if (compound.contains("Id", 8)) {
                    uUID = UUID.fromString(compound.getString("Id"));
                }
                // Paper end
        """);
        source.replace("NbtUtils/readGameProfile(CompoundTag)/i", """
                            if (listTag.size() == 0) continue; // Paper - remove duplicate properties
                            for (int i = listTag.size() - 1; i < listTag.size(); ++i) { // Paper - remove duplicate properties
        """);
        source.replace("head NbtUtils/update(DataFixer, DataFixTypes, CompoundTag, int, int)", "tail NbtUtils/update(DataFixer, DataFixTypes, CompoundTag, int, int)", """
                return (CompoundTag) fixer.update(fixTypes.getType(), new com.mojang.serialization.Dynamic<>(NbtOps.INSTANCE, compound), oldVersion, targetVersion).getValue(); // Paper - decompile fix
        """);
        source.replace("after NbtUtils/unpackBlockState(String)/string3", "after NbtUtils/unpackBlockState(String)/list", """
                        COMMA_SPLITTER.split(string3).forEach(it -> { // Paper - decompile fix
                            List<String> list = COLON_SPLITTER.splitToList(it); // Paper - decompile fix
        """);
    }
}
