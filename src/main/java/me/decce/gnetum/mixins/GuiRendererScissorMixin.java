package me.decce.gnetum.mixins;

import org.spongepowered.asm.mixin.Mixin;

//? if >=1.21.10 {
import com.mojang.blaze3d.systems.RenderPass;
import me.decce.gnetum.Gnetum;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.GuiRenderer;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//? }

//? if >=1.21.10 {
@Mixin(GuiRenderer.class)
public class GuiRendererScissorMixin {
	//? if >=26.4 {
	/*@Inject(method = "tryEnableScissor", at = @At("HEAD"), cancellable = true)
	private void gnetum$scissorInGuiSpace(ScreenRectangle rectangle, RenderPass renderPass, CallbackInfoReturnable<Boolean> cir) {
		if (!Gnetum.flushing || !Gnetum.config.downscale.get()) {
			return;
		}
		var window = Minecraft.getInstance().getWindow();
		int left = Math.max(0, rectangle.left());
		int top = Math.max(0, rectangle.top());
		int right = Math.min(rectangle.right(), window.getGuiScaledWidth());
		int bottom = Math.min(rectangle.bottom(), window.getGuiScaledHeight());
		int width = Math.max(0, right - left);
		int height = Math.max(0, bottom - top);
		if (width != 0 && height != 0) {
			renderPass.enableScissor(left, window.getGuiScaledHeight() - bottom, width, height);
			cir.setReturnValue(true);
		}
		else {
			cir.setReturnValue(false);
		}
	}
	*///? } else {
	@Inject(method = "enableScissor", at = @At("HEAD"), cancellable = true)
	private void gnetum$scissorInGuiSpace(ScreenRectangle rectangle, RenderPass renderPass, CallbackInfo ci) {
		if (!Gnetum.flushing || !Gnetum.config.downscale.get()) {
			return;
		}
		var window = Minecraft.getInstance().getWindow();
		int width = window.getGuiScaledWidth();
		int height = window.getGuiScaledHeight();
		int left = Math.max(0, rectangle.left());
		int top = Math.max(0, rectangle.top());
		int right = Math.min(rectangle.right(), width);
		int bottom = Math.min(rectangle.bottom(), height);
		renderPass.enableScissor(left, height - bottom, Math.max(0, right - left), Math.max(0, bottom - top));
		ci.cancel();
	}
	//? }
}
//? } else {
/*@Mixin(targets = {})
public class GuiRendererScissorMixin {}
*///? }
