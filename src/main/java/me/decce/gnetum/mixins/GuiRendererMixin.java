package me.decce.gnetum.mixins;

import org.spongepowered.asm.mixin.Mixin;

//? >=1.21.10 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.vertex.VertexConsumer;
import me.decce.gnetum.AutoDisable;
import me.decce.gnetum.FramebufferBlitter;
import me.decce.gnetum.Gnetum;
import me.decce.gnetum.PackVertexShaders;
import me.decce.gnetum.TileTrackingVertexConsumer;
import me.decce.gnetum.versioned.OversizedItemRenderers;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.gui.render.pip.OversizedItemRenderer;
import net.minecraft.client.gui.render.state.GuiElementRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;
//? }

//? >=1.21.10 {
@Mixin(GuiRenderer.class)
public class GuiRendererMixin {
	@Shadow @Final @Mutable
	private Map<Object, OversizedItemRenderer> oversizedItemRenderers;

	@Unique
	private Map<Object, OversizedItemRenderer> gnetum$mainOversizedItemRenderers;

	@Inject(method = "render", at = @At("HEAD"))
	private void gnetum$useCachedOversizedItemRenderers(CallbackInfo ci) {
		if (Gnetum.flushing) {
			gnetum$mainOversizedItemRenderers = oversizedItemRenderers;
			oversizedItemRenderers = OversizedItemRenderers.RENDERERS;
		}
	}

	@Inject(method = "render", at = @At("RETURN"))
	private void gnetum$restoreMainOversizedItemRenderers(CallbackInfo ci) {
		if (gnetum$mainOversizedItemRenderers != null) {
			oversizedItemRenderers = gnetum$mainOversizedItemRenderers;
			gnetum$mainOversizedItemRenderers = null;
		}
	}

	@Inject(method = "clearUnusedOversizedItemRenderers", at = @At("HEAD"), cancellable = true)
	private void gnetum$clearCachedOversizedItemRenderersAfterAllPasses(CallbackInfo ci) {
		if (gnetum$mainOversizedItemRenderers != null) {
			ci.cancel();
		}
	}

	@Inject(method = "getGuiScaleInvalidatingItemAtlasIfChanged", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/render/GuiRenderer;invalidateItemAtlas()V"))
	private void gnetum$invalidateInactiveOversizedItemRenderers(CallbackInfoReturnable<Integer> cir) {
		var inactive = gnetum$mainOversizedItemRenderers != null ? gnetum$mainOversizedItemRenderers : OversizedItemRenderers.RENDERERS;
		inactive.values().forEach(OversizedItemRenderer::invalidateTexture);
	}

	@Inject(method = "close", at = @At("TAIL"))
	private void gnetum$closeCachedOversizedItemRenderers(CallbackInfo ci) {
		OversizedItemRenderers.closeAll();
	}

	@Inject(method = "render", at = @At("HEAD"))
	private void gnetum$beginHud(CallbackInfo ci) {
		if (!Gnetum.flushing) {
			AutoDisable.begin(AutoDisable.HUD);
		}
	}

	@Inject(method = "render", at = @At("RETURN"))
	private void gnetum$endHud(CallbackInfo ci) {
		if (!Gnetum.flushing) {
			AutoDisable.end(AutoDisable.HUD);
		}
	}

	@Unique
	private boolean gnetum$drawingBlit;

	@Unique
	private final TileTrackingVertexConsumer gnetum$tileTracker = new TileTrackingVertexConsumer();

	@WrapOperation(method = "addElementToMesh", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/render/state/GuiElementRenderState;buildVertices(Lcom/mojang/blaze3d/vertex/VertexConsumer;)V"))
	private void gnetum$markTiles(GuiElementRenderState state, VertexConsumer consumer, Operation<Void> original) {
		if (!Gnetum.isFramebufferBound()) {
			original.call(state, consumer);
			return;
		}
		//? >=26.4 {
		/*var pipeline = state.pipeline().pipeline();
		*///? } else {
		var pipeline = state.pipeline();
		//? }
		if (PackVertexShaders.isReplaced(pipeline)) {
			Gnetum.framebuffers().markAllTiles();
			original.call(state, consumer);
			return;
		}
		original.call(state, gnetum$tileTracker.begin(consumer));
		gnetum$tileTracker.end(Gnetum.framebuffers());
	}

	@Inject(method = "draw", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;processBlurEffect()V"))
	private void gnetum$markTilesForBlur(CallbackInfo ci) {
		if (Gnetum.isFramebufferBound()) {
			Gnetum.framebuffers().markAllTiles();
		}
	}

	//? if >=26.4 {
	/*@ModifyArg(method = "executeDraw", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;getCompiledPipeline(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lcom/mojang/renderpearl/api/pipeline/RenderPassLayout$Subpass;)Lcom/mojang/renderpearl/api/pipeline/CompiledRenderPipeline;"))
	*///? } elif >=26.3 {
	/*@ModifyArg(method = "executeDraw", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;getCompiledPipeline(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;)Lcom/mojang/renderpearl/api/pipeline/CompiledRenderPipeline;"))
	*///? } else {
	@ModifyArg(method = "executeDraw", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderPass;setPipeline(Lcom/mojang/blaze3d/pipeline/RenderPipeline;)V"))
	//? }
	private RenderPipeline gnetum$checkBlit(RenderPipeline pipeline) {
		gnetum$drawingBlit = FramebufferBlitter.isBlitPipeline(pipeline);
		return pipeline;
	}

	//? >=26.2 {
	/*//? >=26.3 {
	/^@WrapOperation(method = "executeDraw", at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/api/commands/RenderPass;drawIndexed(IIIII)V"))
	^///? } else {
	@WrapOperation(method = "executeDraw", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderPass;drawIndexed(IIIII)V"))
	//? }
	private void gnetum$timeBlit(RenderPass pass, int indexCount, int instanceCount, int firstIndex, int vertexOffset, int firstInstance, Operation<Void> original) {
		boolean blit = gnetum$drawingBlit;
		if (blit) {
			AutoDisable.begin(AutoDisable.BLIT, pass);
		}
		original.call(pass, indexCount, instanceCount, firstIndex, vertexOffset, firstInstance);
		if (blit) {
			AutoDisable.end(AutoDisable.BLIT, pass);
		}
	}
	*///? } else {
	@WrapOperation(method = "executeDraw", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderPass;drawIndexed(IIII)V"))
	private void gnetum$timeBlit(RenderPass pass, int baseVertex, int firstIndex, int indexCount, int instanceCount, Operation<Void> original) {
		boolean blit = gnetum$drawingBlit;
		if (blit) {
			AutoDisable.begin(AutoDisable.BLIT, pass);
		}
		original.call(pass, baseVertex, firstIndex, indexCount, instanceCount);
		if (blit) {
			AutoDisable.end(AutoDisable.BLIT, pass);
		}
	}
	//? }
}
//? } else {
/*@Mixin(targets = {})
public class GuiRendererMixin {}
*///? }
