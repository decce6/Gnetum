package me.decce.gnetum;

import org.joml.Vector4f;
import org.joml.Vector4fc;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
//? >=26.2 {
/*import com.mojang.blaze3d.GpuFormat;
*///? }
//? <1.21.10 {
/*import com.mojang.blaze3d.vertex.VertexSorting;
import com.mojang.blaze3d.platform.GlConst;
import org.joml.Matrix4f;
*///?}
//? 1.21.4
//import com.mojang.blaze3d.ProjectionType;

public class Framebuffers {
	private final Minecraft mc = Minecraft.getInstance();
	private RenderTarget back;
	private RenderTarget front;
	private RenderTarget hand;
	private RenderTarget backupMainRenderTarget;
	private boolean handDrawn;
	private boolean handVisible;
	private boolean dropCurrentFrame;
	private int catchUpSerialNumber;
	private int serialNumber;
	private int width;
	private int height;
	//? >=1.21.10 {
	private int guiScale;
	//? } else {
	/*private double guiScale;
	*///? }
	private boolean downscale;
	//? >=26.2
	//private final Vector4fc clearColor = new Vector4f(0);

	public Framebuffers() {
		back = createTarget("gnetum_back");
		front = createTarget("gnetum_front");
		hand = createTarget("gnetum_hand");
		resize();
	}

	private static RenderTarget createTarget(String name) {
		//? >=26.3 {
		/*return new TextureTarget(name, 1, 1, GpuFormat.RGBA8_UNORM, GpuFormat.D32_FLOAT);
		*///? } >=26.2 {
		/*return new TextureTarget(name, 1, 1, true, GpuFormat.RGBA8_UNORM);
		*///? } else >=1.21.10 {
		return new TextureTarget(name, 1, 1, true);
		//?} else {
		/*//? >=1.21.4 {
		RenderTarget target = new TextureTarget(1, 1, true);
		//? } else {
		/^RenderTarget target = new TextureTarget(1, 1, true, Minecraft.ON_OSX);
		^///? }
		target.setClearColor(0, 0, 0, 0);
		target.setFilterMode(GlConst.GL_NEAREST);
		return target;
		*///?}
	}

	private static void resize(RenderTarget target, int width, int height) {
		//? >=1.21.4 {
		target.resize(width, height);
		//?} else {
		/*target.resize(width, height, Minecraft.ON_OSX);
		*///?}
	}

	public void blit(GuiGraphics guiGraphics) {
		blit(front, guiGraphics, downscale);
	}

	public void blitHand(GuiGraphics guiGraphics) {
		if (handVisible) {
			blit(hand, guiGraphics, false);
		}
	}

	private void blit(RenderTarget source, GuiGraphics guiGraphics, boolean downscaled) {
		//? >=1.21.10 {
		FramebufferBlitter.blit(source, guiGraphics, downscaled);
		//?} else {
		/*AutoDisable.begin(AutoDisable.BLIT);
		RenderSystem.enableBlend();
		RenderSystem.disableDepthTest();
		RenderSystem.blendFuncSeparate(GlConst.GL_ONE, GlConst.GL_ONE_MINUS_SRC_ALPHA, GlConst.GL_ONE, GlConst.GL_ONE_MINUS_SRC_ALPHA);
		//? >=1.21.4 {
		source.blitAndBlendToScreen(width, height);
		//? } else {
		/^source.blitToScreen(width, height, false);
		^///? }
		RenderSystem.defaultBlendFunc();
		RenderSystem.disableBlend();
		RenderSystem.setShaderColor(1, 1, 1, 1);
		AutoDisable.end(AutoDisable.BLIT);
		*///?}

		fixMatrix();
	}

	private void fixMatrix() {
		//? <1.21.10 {
		/*var window = mc.getWindow();
		//? neoforge {
		//var far = ClientHooks.getGuiFarPlane();
		//? } else {
		var far = 21000.0F;
		//? }
		Matrix4f matrix4f = (new Matrix4f()).setOrtho(0.0F, (float)(window.getWidth() / window.getGuiScale()), (float)(window.getHeight() / window.getGuiScale()), 0.0F, 1000.0F, far);
		//? >=1.21.4 {
		RenderSystem.setProjectionMatrix(matrix4f, ProjectionType.ORTHOGRAPHIC);
		//? } else {
		/^RenderSystem.setProjectionMatrix(matrix4f, VertexSorting.ORTHOGRAPHIC_Z);
		^///? }
		*///?}
	}

	public void resize() {
		var window = mc.getWindow();

		if (window.getWidth() != width ||
				window.getHeight() != height ||
				window.getGuiScale() != guiScale ||
				Gnetum.config.downscale.get() != downscale)
		{
			this.width = window.getWidth();
			this.height = window.getHeight();
			this.guiScale = mc.getWindow().getGuiScale();
			this.downscale = Gnetum.config.downscale.get();
			var fboWidth = downscale ? window.getGuiScaledWidth() : window.getWidth();
			var fboHeight = downscale ? window.getGuiScaledHeight() : window.getHeight();

			resize(back, fboWidth, fboHeight);
			resize(front, fboWidth, fboHeight);
			markForCatchUp();
		}
	}

	public void swapFramebuffers() {
		if (!this.dropCurrentFrame) {
			var temp = back;
			this.back = this.front;
			this.front = temp;
			this.serialNumber++;
			Gnetum.FPS_COUNTER.tick();
			AutoDisable.onCycle();
		}
		this.clear(back);
		this.dropCurrentFrame = false;
		this.handVisible = this.handDrawn;
		this.handDrawn = false;
	}

	public void dropCurrentFrame() {
		this.dropCurrentFrame = true;
	}

	public void bind() {
		bind(back);
	}

	public void bindHand() {
		if (hand.width != width || hand.height != height) {
			resize(hand, width, height);
		}
		clear(hand);
		bind(hand);
		handDrawn = true;
		handVisible = true;
	}

	private void bind(RenderTarget target) {
		AutoDisable.begin(AutoDisable.PASS);
		backupMainRenderTarget = VersionCompatUtil.getRawMainRenderTarget();
		VersionCompatUtil.setMainRenderTarget(target);
		//? <=1.21.4 {
		/*target.bindWrite(true);
		*///?}
	}

	public void unbind() {
		AutoDisable.end(AutoDisable.PASS);
		VersionCompatUtil.setMainRenderTarget(backupMainRenderTarget);
		//?	<=1.21.4 {
		/*Minecraft.getInstance().getMainRenderTarget().bindWrite(true);
		*///?}
	}

	private void clear(RenderTarget target) {
		//? >=26.2 {
		/*RenderSystem.getDevice().createCommandEncoder().clearColorAndDepthTextures(target.getColorTexture(), clearColor,
				target.getDepthTexture(), 1.0);
		*///? } >=1.21.10 {
		RenderSystem.getDevice().createCommandEncoder().clearColorAndDepthTextures(target.getColorTexture(), 0,
				target.getDepthTexture(), 1.0);
		//?} else >=1.21.4 {
		/*target.clear();
		*///?} else {
		/*target.clear(Minecraft.ON_OSX);
		*///?}
	}

	public void markForCatchUp() {
		this.catchUpSerialNumber = this.serialNumber;
	}

	public boolean needsCatchUp() {
		return this.serialNumber - this.catchUpSerialNumber <= 1;
	}

	public RenderTarget back() {
		return back;
	}
}
