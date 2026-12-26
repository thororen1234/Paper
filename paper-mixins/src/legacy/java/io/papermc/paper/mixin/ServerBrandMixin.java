package io.papermc.paper.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(targets = "net.minecraft.server.MinecraftServer")
abstract class ServerBrandMixin {

    @ModifyConstant(method = "getServerModName", constant = @Constant(stringValue = "vanilla"), require = 1, allow = 1)
    private String paperBrand(final String original) {
        //? if =1.8.8 {
        /*return "PaperSpigot";
        *///?} else {
        return "Paper";
        //?}
    }
}
