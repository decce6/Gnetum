package me.decce.gnetum;

//? >=1.21.10 {
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
//? if >=26.3 {
/*import com.mojang.renderpearl.api.pipeline.ShaderType;
*///? }

import java.util.HashMap;
import java.util.Map;

public class PackVertexShaders {
	private static final Identifier[] INCLUDES = {
			Identifier.parse("minecraft:shaders/include/projection.glsl"),
			Identifier.parse("minecraft:shaders/include/dynamictransforms.glsl")
	};

	private static final Map<Identifier, Boolean> REPLACED = new HashMap<>();

	public static boolean isReplaced(RenderPipeline pipeline) {
		//? if >=26.3 {
		/*Identifier shader = pipeline.getShaders().get(ShaderType.VERTEX);
		*///? } else {
		Identifier shader = pipeline.getVertexShader();
		//? }
		if (shader == null || !shader.getNamespace().equals("minecraft")) {
			return false;
		}
		Boolean replaced = REPLACED.get(shader);
		if (replaced == null) {
			replaced = isFromPack(shader.withPath(path -> "shaders/" + path + ".vsh"));
			for (Identifier include : INCLUDES) {
				replaced |= isFromPack(include);
			}
			REPLACED.put(shader, replaced);
		}
		return replaced;
	}

	public static void clear() {
		REPLACED.clear();
	}

	private static boolean isFromPack(Identifier file) {
		return Minecraft.getInstance().getResourceManager().getResource(file)
				.map(resource -> !resource.sourcePackId().equals("vanilla"))
				.orElse(false);
	}
}
//? }
