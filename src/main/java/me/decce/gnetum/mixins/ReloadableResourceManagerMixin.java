package me.decce.gnetum.mixins;

import org.spongepowered.asm.mixin.Mixin;

//? >=1.21.10 {
import me.decce.gnetum.PackVertexShaders;
import net.minecraft.server.packs.resources.ReloadInstance;
import net.minecraft.server.packs.resources.ReloadableResourceManager;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ReloadableResourceManager.class)
public class ReloadableResourceManagerMixin {
	@Inject(method = "createReload", at = @At("RETURN"))
	private void gnetum$forgetPackVertexShaders(CallbackInfoReturnable<ReloadInstance> cir) {
		PackVertexShaders.clear();
	}
}
//? } else {
/*@Mixin(targets = {})
public class ReloadableResourceManagerMixin {}
*///? }
