package me.decce.gnetum.mixins;

//? >=1.21.10 {
import com.mojang.blaze3d.pipeline.BlendFunction;
//$ import_blend_factors
import com.mojang.blaze3d.platform.DestFactor; import com.mojang.blaze3d.platform.SourceFactor;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import me.decce.gnetum.Gnetum;
import me.decce.gnetum.versioned.StatefulHudHandler;
import net.minecraft.client.gui.render.state.GuiElementRenderState;
import net.minecraft.client.gui.render.state.GuiItemRenderState;
import net.minecraft.client.gui.render.state.GuiRenderState;
import net.minecraft.client.gui.render.state.GuiTextRenderState;
import net.minecraft.client.gui.render.state.ScreenArea;
import net.minecraft.client.gui.render.state.pip.PictureInPictureRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;import java.util.stream.Collectors;
//? >=26.2 {
/*import com.mojang.blaze3d.GpuFormat;
*///? }
//? >26 {
/*import com.mojang.blaze3d.pipeline.ColorTargetState;

import javax.swing.text.html.Option;
*///? }

@Mixin(GuiRenderState.class)
public class GuiRenderStateMixin {
	@Unique
	private void gnetum$submit(ScreenArea state, CallbackInfo ci) {
		if (!Gnetum.rendering) {
			return;
		}
		if (Gnetum.isCurrentElementUncached()) {
			gnetum$submitForUncached(state);
			ci.cancel();
		}
	}

	@Inject(method = "findAppropriateNode", at = @At("RETURN"))
	private void gnetum$markTiles(ScreenArea area, CallbackInfoReturnable<Boolean> cir) {
		if (cir.getReturnValueZ() && Gnetum.isFramebufferBound()) {
			var bounds = area.bounds();
			Gnetum.framebuffers().markTiles(bounds.left(), bounds.top(), bounds.width(), bounds.height());
		}
	}

	@Inject(method = "submitText", at = @At("HEAD"), cancellable = true)
	private void gnetum$submitText(GuiTextRenderState state, CallbackInfo ci) {
		gnetum$submit(state, ci);
	}

	@Inject(method = "submitPicturesInPictureState", at = @At("HEAD"), cancellable = true)
	private void gnetum$submitPIP(PictureInPictureRenderState state, CallbackInfo ci) {
		gnetum$submit(state, ci);
	}

	@Inject(method = "submitItem", at = @At("HEAD"), cancellable = true)
	private void gnetum$submitItem(GuiItemRenderState state, CallbackInfo ci) {
		gnetum$submit(state, ci);
	}

	@Inject(method = "submitGuiElement", at = @At("HEAD"), cancellable = true)
	private void gnetum$submitGuiElement(GuiElementRenderState state, CallbackInfo ci) {
		if (!Gnetum.rendering) {
			return;
		}
		if (Gnetum.isCurrentElementUncached()) {
			gnetum$submitForUncached(state);
			ci.cancel();
			return;
		}
		//? >=26.4 {
		/*var pipeline = state.pipeline().pipeline();
		*///? } else {
		var pipeline = state.pipeline();
		//? }
		//? >= 26.3 {
		/*var colorTargetStates = pipeline.getColorTargetStates();
		for (var colorTargetState : colorTargetStates) {
			if (colorTargetState == null || colorTargetState.blendFunction().isEmpty()) {
				return;
			}
			var blend = colorTargetState.blendFunction().get();
			gnetum$handleBlend(blend, pipeline);
		}
		*///? } else >26 {
		/*var colorTargetState = pipeline.getColorTargetState();
		if (colorTargetState == null || colorTargetState.blendFunction().isEmpty()) {
			return;
		}
		var blend = colorTargetState.blendFunction().get();
		gnetum$handleBlend(blend, pipeline);
		*///? } else {
		var optionalBlend = pipeline.getBlendFunction();
		if (optionalBlend.isEmpty()) {
			return;
		}
		var blend = optionalBlend.get();
		gnetum$handleBlend(blend, pipeline);
		//? }
	}

	@Unique
	private void gnetum$handleBlend(BlendFunction blend, RenderPipeline pipeline) {
		var pipelineAccessor = (RenderPipelineAccessor) pipeline;
		if (blend.sourceAlpha() != /*$src_factor ONE*/ SourceFactor.ONE
				|| blend.destAlpha() != /*$dest_factor ONE_MINUS_SRC_ALPHA*/ DestFactor.ONE_MINUS_SRC_ALPHA
		) {
			// TODO: optimize alloc
			var replacementBlend = new BlendFunction(blend.sourceColor(), blend.destColor(),
					/*$src_factor ONE*/ SourceFactor.ONE
					,/*$dest_factor ONE_MINUS_SRC_ALPHA*/ DestFactor.ONE_MINUS_SRC_ALPHA
			);
			//? if >=26.4 {
			/*pipelineAccessor.setColorTargetStates(pipelineAccessor.getColorTargetStates().stream().map(s -> new ColorTargetState(Optional.of(replacementBlend), s.writeMask())).toList());
			*///? } elif >=26.3 {
			/*pipelineAccessor.setColorTargetStates(pipelineAccessor.getColorTargetStates().stream().map(s -> new ColorTargetState(Optional.of(replacementBlend), s.format(), s.writeMask())).toList());
			*///? } elif >=26.2 {
			/*pipelineAccessor.setColorTargetStates(new ColorTargetState[] { new ColorTargetState(Optional.of(replacementBlend), GpuFormat.RGBA8_UNORM, pipeline.getColorTargetState().writeMask()) } );
			 *///? } elif >26 {
			/*pipelineAccessor.setColorTargetState(new ColorTargetState(Optional.of(replacementBlend), pipeline.getColorTargetState().writeMask()));
			 *///? } else {
			pipelineAccessor.setBlendFunction(Optional.of(replacementBlend));
			//? }
		}
		if (gnetum$isBlendIncompatible(blend) && !Gnetum.isCurrentElementForceCached()) {
			Gnetum.disableCachingForCurrentElement("Blend Func (%s, %s, %s, %s)".formatted(blend.sourceColor(), blend.destColor(), blend.sourceAlpha(), blend.destAlpha()));
		}
	}

	@Unique
	private void gnetum$submitForUncached(ScreenArea state) {
		StatefulHudHandler.submitLater(state);
	}

	@Unique
	private boolean gnetum$isBlendIncompatible(BlendFunction blend) {
		if (gnetum$isUsingDestColor(blend.sourceColor()) || gnetum$isUsingDestColor(blend.destColor())) return true;
		if (blend.destColor() ==
				/*$dest_factor SRC_COLOR*/ DestFactor.SRC_COLOR
				|| blend.destColor() ==
				/*$dest_factor ONE_MINUS_SRC_COLOR*/ DestFactor.ONE_MINUS_SRC_COLOR
		) {
			return true;
		}
		if (blend.sourceColor() ==
				/*$src_factor ONE*/ SourceFactor.ONE
				&& blend.destColor() ==
				/*$dest_factor ONE*/ DestFactor.ONE
		) {
			return true;
		}
		return false;
	}

	//? >=26.2 {
	/*@Unique
	private static boolean gnetum$isUsingDestColor(BlendFactor factor) {
		return factor == BlendFactor.DST_COLOR || factor == BlendFactor.ONE_MINUS_DST_COLOR;
	}
	*///? } else {
	@Unique
	private static boolean gnetum$isUsingDestColor(SourceFactor factor) {
		return factor == SourceFactor.DST_COLOR || factor == SourceFactor.ONE_MINUS_DST_COLOR;
	}

	@Unique
	private static boolean gnetum$isUsingDestColor(DestFactor factor) {
		return factor == DestFactor.DST_COLOR || factor == DestFactor.ONE_MINUS_DST_COLOR;
	}
	//? }
}
//?} else {

/*import org.spongepowered.asm.mixin.Mixin;

@Mixin(targets = {})
public class GuiRenderStateMixin { }
*///?}
