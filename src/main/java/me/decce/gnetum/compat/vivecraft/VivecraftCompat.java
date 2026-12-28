package me.decce.gnetum.compat.vivecraft;

import me.decce.gnetum.Gnetum;
import net.minecraftforge.fml.ModList;
import org.vivecraft.api.client.VRClientAPI;

import java.util.function.BooleanSupplier;

public final class VivecraftCompat {
    private static final BooleanSupplier VR_ACTIVE = getVRCheck();

    private static BooleanSupplier getVRCheck() {
        if (ModList.get().isLoaded("vivecraft")) {
            try {
                // Vivecraft can switch between desktop and VR without restarting.
                return VRClientAPI.instance()::isVRActive;
            } catch (NoClassDefFoundError | NoSuchMethodError e) {
                // The client API was introduced in Vivecraft 1.3.0.
                Gnetum.LOGGER.warn("Vivecraft client API unavailable, skipping VR compatibility", e);
            }
        }
        return () -> false;
    }

    public static boolean isVRActive() {
        return VR_ACTIVE.getAsBoolean();
    }
}
