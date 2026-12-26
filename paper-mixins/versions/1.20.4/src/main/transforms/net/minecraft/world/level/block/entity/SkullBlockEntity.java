package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SkullBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after SkullBlockEntity/loadProfile(String, Services, BooleanSupplier)/uuid", "after SkullBlockEntity/loadProfile(String, Services, BooleanSupplier)/profileresult", """
                        ProfileResult profileresult = apiServices.sessionService() instanceof com.destroystokyo.paper.profile.PaperMinecraftSessionService paperMinecraftSessionService ? paperMinecraftSessionService.fetchProfile(optional.get(), true) : apiServices.sessionService().fetchProfile(uuid, true); // Paper - FillProfileEvent
        """);
        source.replace("after SkullBlockEntity/loadProfile(String, Services, BooleanSupplier)/if", "tail SkullBlockEntity/loadProfile(String, Services, BooleanSupplier)", """
                }, Util.PROFILE_EXECUTOR); // Paper - don't submit BLOCKING PROFILE LOOKUPS to the world gen thread
        """);
    }
}
