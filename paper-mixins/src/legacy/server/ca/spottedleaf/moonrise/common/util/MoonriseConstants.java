package ca.spottedleaf.moonrise.common.util;
//? if >= 1.21.3 {
import ca.spottedleaf.moonrise.common.PlatformHooks;
//?}

public final class MoonriseConstants {

    //? if >= 1.21.3 {
    public static final int MAX_VIEW_DISTANCE = Integer.getInteger(PlatformHooks.get().getBrand() + ".MaxViewDistance", 32);
    //?} else {
    /*public static final int MAX_VIEW_DISTANCE = 32;
    *///?}

    private MoonriseConstants() {}

}
