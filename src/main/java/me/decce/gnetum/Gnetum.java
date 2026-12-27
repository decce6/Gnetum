package me.decce.gnetum;

import me.decce.gnetum.platform.Platform;

import me.decce.gnetum.time.TimeSource;
import me.decce.gnetum.util.AnyBooleanValue;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

//? >=1.21.10 {
import me.decce.gnetum.versioned.OversizedItemRenderers;
import org.joml.Matrix3x2f;
//? } else {
/*import org.joml.Matrix4f;
*///? }

import java.util.Locale;

//? fabric {
import me.decce.gnetum.platform.fabric.FabricPlatform;
//?} neoforge {
/*import me.decce.gnetum.platform.neoforge.NeoforgePlatform;
*///?}

public class Gnetum {
	public static final Logger LOGGER = LoggerFactory.getLogger(Constants.MOD_ID);
	public static final FpsCounter FPS_COUNTER = new FpsCounter();

	//? >=26.3 {
	/*private static final TimeSource time = new me.decce.gnetum.time.Blaze3DTimeSource();
	*///? } else {
	private static final TimeSource time = new me.decce.gnetum.time.GlfwTimeSource();
	//? }
	private static Framebuffers framebuffers;
	public static int pass = 1;
	public static boolean rendering;
	public static boolean flushing;
	//? <=1.21.4
	//public static boolean renderingGuiInjection;
	public static GnetumConfig config;
	public static CachedElement currentElement;

	//? >=1.21.10 {
	public static final Matrix3x2f lastGuiMatrix = new Matrix3x2f();
	//?} else {
	/*public static final Matrix4f lastGuiMatrix = new Matrix4f();
	 *///?}

	private static final Platform PLATFORM = createPlatformInstance();

	public static void init() {
		GnetumConfig.reload();
		config.save();
	}

	public static void nextPass() {
		if (pass == 0 && FPS_COUNTER.belowMax()) {
			pass++;
			finishAllPasses();
		}
		else if (pass > 0) {
			pass++;
		}
		if (pass > config.getNumberOfPasses()) {
			if (FPS_COUNTER.belowMax()) {
				pass = 1;
				finishAllPasses();
			}
			else {
				pass = 0;
			}
		}
	}

	private static void finishAllPasses() {
		Distributor.resolve();
		framebuffers().swapFramebuffers();
		HudDeltaTracker.reset();
		//? >=1.21.10
		OversizedItemRenderers.clearUnused();
	}

	public static void checkForPoseCatchUp(GuiGraphics guiGraphics) {
		var pose = guiGraphics.pose();
		//? >= 1.21.10 {
		if (!pose.equals(lastGuiMatrix, 0.01F)) {
			lastGuiMatrix.set(pose);
			Gnetum.framebuffers().markForCatchUp();
		}
		//?} else {
		/*if (!pose.last().pose().equals(lastGuiMatrix, 0.01F)) {
			lastGuiMatrix.set(pose.last().pose());
			Gnetum.framebuffers().markForCatchUp();
		}
        *///?}
	}

	public static String getFpsString() {
		if (AutoDisable.suppressed()) {
			return "HUD: Gnetum auto-disabled";
		}
		return String.format(Locale.ROOT, "HUD: %d fps T: %s (%d passes)", Gnetum.FPS_COUNTER.getFps(), Gnetum.config.getMaxFps() == Constants.UNLIMITED_FPS ? "inf" : Gnetum.config.getMaxFps(), Gnetum.config.getNumberOfPasses());
	}

	public static boolean isCurrentElementForceCached() {
		if (currentElement == null) {
			return false;
		}
		return currentElement.enabled.value == AnyBooleanValue.ON;
	}

	public static void disableCachingForCurrentElement(String reason) {
		if (currentElement == null) {
			LOGGER.error("No current element to disable");
			return;
		}
		disableCachingForElement(currentElement, reason);
	}

	public static void disableCachingForElement(CachedElement element, String reason) {
		if (element == null) return;
		if (element.enabled.get() && element.enabled.value == AnyBooleanValue.AUTO) {
			LOGGER.info("Disabling caching for element {}. Reason: {}", element.name, reason);
			element.enabled.defaultValue = false;
			framebuffers().dropCurrentFrame();
		}
	}

	public static CachedElement getElement(Identifier name) {
		return getElement(VersionCompatUtil.stringValueOf(name));
	}

	public static CachedElement getElement(String name) {
		var map = config.map;
		var element = map.get(name);
		if (element == null) {
			return map.get(Constants.UNKNOWN_ELEMENTS);
		}
		return element;
	}

	public static CachedElement getUnknownElement() {
		return getElement(Constants.UNKNOWN_ELEMENTS);
	}

	public static boolean shouldRender(String id) {
		return getElement(id).shouldRender();
	}

	public static boolean isCurrentElementUncached() {
		if (currentElement == null) {
			return getUnknownElement().isUncached();
		}
		return currentElement.isUncached();
	}

	public static void markDrewIntoCache() {
		(currentElement != null ? currentElement : getUnknownElement()).drewIntoCache = true;
	}

	public static TimeSource time() {
		return time;
	}

	public static Framebuffers framebuffers() {
		if (framebuffers == null) {
			framebuffers = new Framebuffers();
		}
		return framebuffers;
	}

	public static boolean isFramebufferBound() {
		return framebuffers != null && framebuffers.isBound();
	}

	public static void onMainRenderTargetAccess() {
		if (!flushing && isFramebufferBound()) {
			framebuffers.markAllTiles();
		}
	}

	public static Platform platform() {
		return PLATFORM;
	}

	private static Platform createPlatformInstance() {
		//? fabric {
		return new FabricPlatform();
		//?} neoforge {
		/*return new NeoforgePlatform();
		 *///?} forge {
		/*return new ForgePlatform();
		*///?}
	}

	public static void reset() {
		FPS_COUNTER.reset();
		AutoDisable.reset();
		//? >=1.21.10
		OversizedItemRenderers.closeAll();
		framebuffers().resize();
		framebuffers().markForCatchUp();
	}
}
