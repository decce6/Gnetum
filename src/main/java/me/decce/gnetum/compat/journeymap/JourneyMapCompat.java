package me.decce.gnetum.compat.journeymap;

import com.mojang.blaze3d.vertex.PoseStack;
import journeymap.client.event.handlers.HudOverlayHandler;
import net.minecraftforge.fml.ModList;

public class JourneyMapCompat {
	public static final boolean INSTALLED = ModList.get().isLoaded("journeymap");

	public static void invokeRenderWaypointDecos(PoseStack poseStack) {
		if (INSTALLED) {
//			HudOverlayHandler.renderWaypointDecos(poseStack);
		}
	}
}
