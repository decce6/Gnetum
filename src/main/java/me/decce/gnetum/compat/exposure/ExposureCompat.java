
package me.decce.gnetum.compat.exposure;

import io.github.mortuusars.exposure.client.camera.CameraClient;
import net.neoforged.fml.ModList;

public class ExposureCompat {
    public static final boolean INSTALLED = ModList.get().isLoaded("exposure");

    public static boolean shouldMarkHudForCatchup() {
        return INSTALLED && CameraClient.viewfinder() != null && CameraClient.viewfinder().isLookingThrough();
    }
}