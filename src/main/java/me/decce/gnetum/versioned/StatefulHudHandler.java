package me.decce.gnetum.versioned;

//? >=1.21.10 {
import me.decce.gnetum.Gnetum;
import me.decce.gnetum.mixins.Gui_Graphics_Accessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.render.state.*;
import net.minecraft.client.gui.render.state.pip.PictureInPictureRenderState;

import java.util.ArrayList;
import java.util.List;

public class StatefulHudHandler {
	public static final List<ScreenArea> deferredSubmissions = new ArrayList<>();
	public static final GuiRenderState alternativeGuiRenderState = new GuiRenderState();
	public static final GuiGraphics alternativeGuiGraphics = new GuiGraphics(Minecraft.getInstance(), alternativeGuiRenderState, 0, 0);
	private static int belowCache;

	public static void submitLater(ScreenArea state) {
		deferredSubmissions.add(state);
	}

	public static void reachedCachedElement() {
		if (Gnetum.rendering) {
			belowCache = deferredSubmissions.size();
		}
	}

	public static void dropDeferredSubmission() {
		deferredSubmissions.clear();
		belowCache = 0;
	}

	public static void performDeferredSubmissionBelowCache(GuiGraphics guiGraphics) {
		submit(guiGraphics, 0, Math.min(belowCache, deferredSubmissions.size()));
	}

	public static void performDeferredSubmissionAboveCache(GuiGraphics guiGraphics) {
		submit(guiGraphics, Math.min(belowCache, deferredSubmissions.size()), deferredSubmissions.size());
		dropDeferredSubmission();
	}

	private static void submit(GuiGraphics guiGraphics, int from, int to) {
		var state = ((Gui_Graphics_Accessor)guiGraphics).getGuiRenderState();
		for (int i = from; i < to; i++) {
			var submission = deferredSubmissions.get(i);
			//TODO: optimize ?
			switch (submission) {
				case GuiElementRenderState gui -> state.submitGuiElement(gui);
				case GuiTextRenderState text -> state.submitText(text);
				case PictureInPictureRenderState pip -> state.submitPicturesInPictureState(pip);
				case GuiItemRenderState item -> state.submitItem(item);
				case null ->
						throw new NullPointerException("Submission");
				default ->
						throw new IllegalStateException("Unknown submission type " + submission.getClass().getName());
			}
		}
	}
}
//?}
