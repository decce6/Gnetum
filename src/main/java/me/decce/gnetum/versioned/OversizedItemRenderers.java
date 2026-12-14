package me.decce.gnetum.versioned;

//? >=1.21.10 {
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.client.gui.render.pip.OversizedItemRenderer;

import java.util.Iterator;
import java.util.Map;

public class OversizedItemRenderers {
	public static final Map<Object, OversizedItemRenderer> RENDERERS = new Object2ObjectOpenHashMap<>();

	public static void clearUnused() {
		Iterator<OversizedItemRenderer> iterator = RENDERERS.values().iterator();
		while (iterator.hasNext()) {
			OversizedItemRenderer renderer = iterator.next();
			if (renderer.usedOnThisFrame()) {
				renderer.resetUsedOnThisFrame();
			} else {
				renderer.close();
				iterator.remove();
			}
		}
	}

	public static void closeAll() {
		if (RENDERERS.isEmpty()) {
			return;
		}
		RENDERERS.values().forEach(OversizedItemRenderer::close);
		RENDERERS.clear();
	}
}
//?}
