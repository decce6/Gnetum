package me.decce.gnetum.compat.exposure;

//? if exposure {
/*import io.github.mortuusars.exposure.client.camera.CameraClient;
*///? }
import me.decce.gnetum.Gnetum;

public class ExposureCompat {
    //? if exposure {
    /*public static final boolean INSTALLED = Gnetum.platform().isModLoaded("exposure");

    public static boolean shouldMarkHudForCatchup() {
        return INSTALLED && CameraClient.viewfinder() != null && CameraClient.viewfinder().isLookingThrough();
    }
    *///? }
}
