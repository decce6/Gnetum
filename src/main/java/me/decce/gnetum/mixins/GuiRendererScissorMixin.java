package me.decce.gnetum.mixins;

import org.spongepowered.asm.mixin.Mixin;

//? >=1.21.10 {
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

//? >=26.4 {
/*@Mixin(GuiRenderer.class)
public class GuiRendererScissorMixin {
	@Inject(method = "tryEnableScissor", at = @At("HEAD"), cancellable = true)
	private void gnetum$tryScissorInGuiSpace(ScreenRectangle rectangle, RenderPass renderPass, CallbackInfoReturnable<Boolean> cir) {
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
		int rWidth = Math.max(0, (int)(right - left));
		int rHeight = Math.max(0, (int)(bottom - top));
		if (rWidth != 0 && rHeight != 0) {
		renderPass.enableScissor(left, height - bottom, rWidth, rHeight);
				cir.setReturnValue(true);
				cir.cancel();
		} else {
				cir.setReturnValue(false);
			cir.cancel();
		}
	}
}
*///? } else if >=1.21.10 {
@Mixin(GuiRenderer.class)
public class GuiRendererScissorMixin {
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
}
//? } else {
/*@Mixin(targets = {})
public class GuiRendererScissorMixin {}
*///? }
