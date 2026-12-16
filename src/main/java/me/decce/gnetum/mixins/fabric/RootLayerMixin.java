package me.decce.gnetum.mixins.fabric;

import org.spongepowered.asm.mixin.Mixin;

//? if fabric && >=1.21.10 {
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import me.decce.gnetum.Gnetum;
import me.decce.gnetum.VersionCompatUtil;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.impl.client.rendering.hud.HudElementRegistryImpl;
import net.fabricmc.fabric.impl.client.rendering.hud.HudLayer;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;

@SuppressWarnings("UnstableApiUsage")
@Mixin(value = HudElementRegistryImpl.RootLayer.class, remap = false)
public class RootLayerMixin {
	@Shadow
	@Final
	private Identifier id;

	//? if >=26.4 {
	/*@WrapMethod(method = "extractRenderState")
	public void gnetum$wrapRender(GuiGraphics context, HudElement vanillaElement, Operation<Void> original) {
	*///? } elif >=26 {
	/*@WrapMethod(method = "extractRenderState")
	public void gnetum$wrapRender(GuiGraphics context, DeltaTracker tickCounter, HudElement vanillaElement, Operation<Void> original) {
	*///? } else {
	@WrapMethod(method = "render")
	public void gnetum$wrapRender(GuiGraphics context, DeltaTracker tickCounter, HudElement vanillaElement, Operation<Void> original) {
	//? }
		if (!Gnetum.config.isEnabled() || !Gnetum.rendering) {
			//? if >=26.4 {
			/*original.call(context, vanillaElement);
			*///? } else {
			original.call(context, tickCounter, vanillaElement);
			//? }
			return;
		}
		var thisLayer = (HudElementRegistryImpl.RootLayer)(Object)this;
		if (thisLayer == HudElementRegistryImplAccessor.getFirst() || thisLayer == HudElementRegistryImplAccessor.getLast()) {
			for (HudLayer layer : thisLayer.layers()) {
				if (!layer.isRemoved()) {
					var name = VersionCompatUtil.stringValueOf(layer.id());
					var element = Gnetum.getElement(name);
					if (!element.shouldRender()) {
						continue;
					}
					element.begin();
					//? if >=26.4 {
					/*layer.element(vanillaElement).extractRenderState(context);
					*///? } elif >=26 {
					/*layer.element(vanillaElement).extractRenderState(context, tickCounter);
					*///? } else {
					layer.element(vanillaElement).render(context, tickCounter);
					//? }
					element.end();
				}
			}
		}
		else {
			var name = VersionCompatUtil.stringValueOf(id);
			var element = Gnetum.getElement(name);
			if (!element.shouldRender()) {
				return;
			}
			element.begin();
			//? if >=26.4 {
			/*original.call(context, vanillaElement);
			*///? } else {
			original.call(context, tickCounter, vanillaElement);
			//? }
			element.end();
		}
	}
}
//?} else {
/*@Mixin(targets = {})
public class RootLayerMixin {}
*///?}
