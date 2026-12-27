plugins {
    id("dev.kikugie.stonecutter")
}

stonecutter active "1.21.11-fabric"

stonecutter parameters {
    constants.match(node.metadata.project.substringAfterLast('-'), "fabric", "neoforge", "forge")
    constants["sodium"] = node.project.hasProperty("deps.sodium")
    constants["sodium_legacy"] = node.project.hasProperty("deps.sodium_legacy")
    constants["jade"] = node.project.hasProperty("deps.jade")
    constants["xaerominimap"] = node.project.hasProperty("deps.xaerominimap")
    constants["journeymap"] = node.project.hasProperty("deps.journeymap")
    constants["immediatelyfast"] = node.project.hasProperty("deps.immediatelyfast")
    constants["exposure"] = node.project.hasProperty("deps.exposure")
    swaps["mod_version_short"] = "\"" + property("mod_version") + "\";"
    swaps["import_blend_factors"] = when {
        eval(current.version, ">=26.3") -> "import com.mojang.renderpearl.api.pipeline.BlendFactor;"
        eval(current.version, ">=26.2") -> "import com.mojang.blaze3d.platform.BlendFactor;"
        else -> "import com.mojang.blaze3d.platform.DestFactor; import com.mojang.blaze3d.platform.SourceFactor;"
    }
    swaps["import_delta_tracker"] = when {
        eval(current.version, ">=1.21.1") -> "import net.minecraft.client.DeltaTracker;"
        else -> "// No delta tracker in this version"
    }
    swaps["src_factor"] = when {
        eval(current.version, ">=26.2") -> "BlendFactor.$1"
        else -> "SourceFactor.$1"
    }
    swaps["dest_factor"] = when {
        eval(current.version, ">=26.2") -> "BlendFactor.$1"
        else -> "DestFactor.$1"
    }
    replacements.string(current.parsed >= "26.2") {
        replace("sourceAlpha()", "alpha().sourceFactor()")
        replace("destAlpha()", "alpha().destFactor()")
        replace("sourceColor()", "color().sourceFactor()")
        replace("destColor()", "color().destFactor()")
    }
    replacements.string(current.parsed >= "1.21.11") {
        replace("ResourceLocation", "Identifier")
        replace("location()", "identifier()")
        replace("com.mojang.blaze3d.platform.GlStateManager", "com.mojang.blaze3d.opengl.GlStateManager")
    }
    replacements.string(current.parsed >= "1.21.1") {
        replace("new ResourceLocation", "ResourceLocation.fromNamespaceAndPath")
        replace("float deltaTracker", "DeltaTracker deltaTracker")
    }
    replacements.string(current.parsed >= "26.1") {
        replace("GuiGraphics", "GuiGraphicsExtractor")
        replace("net.minecraft.client.gui.render.state", "net.minecraft.client.renderer.state.gui")
        replace("net/minecraft/client/gui/render/state", "net/minecraft/client/renderer/state/gui")
        replace("submitText", "addText")
        replace("submitPicturesInPictureState", "addPicturesInPictureState")
        replace("submitItem", "addItem")
        replace("submitGuiElement", "addGuiElement")
    }
    replacements.string(current.parsed eq "26.3") {
        replace("com.mojang.blaze3d.pipeline.RenderPipeline", "com.mojang.renderpearl.api.pipeline.RenderPipeline")
        replace("com.mojang.blaze3d.vertex.VertexFormat", "com.mojang.renderpearl.api.vertex.VertexFormat")
    }
    replacements.string(current.parsed >= "26.3") {
        replace("com.mojang.blaze3d.pipeline.BlendFunction", "com.mojang.renderpearl.api.pipeline.BlendFunction")
        replace("com.mojang.blaze3d.textures", "com.mojang.renderpearl.api.textures")
        replace("com.mojang.blaze3d.GpuFormat", "com.mojang.renderpearl.api.GpuFormat")
        replace("com.mojang.blaze3d.PrimitiveTopology", "com.mojang.renderpearl.api.pipeline.PrimitiveTopology")
        replace("com.mojang.blaze3d.platform.CompareOp", "com.mojang.renderpearl.api.pipeline.CompareOp")
        replace("com.mojang.blaze3d.systems.RenderPass", "com.mojang.renderpearl.api.commands.RenderPass")
        replace("com.mojang.blaze3d.pipeline.ColorTargetState", "com.mojang.renderpearl.api.pipeline.ColorTargetState")
        replace("com.mojang.blaze3d.pipeline.DepthStencilState", "com.mojang.renderpearl.api.pipeline.DepthStencilState")
    }
    replacements.string(current.parsed >= "26.4") {
        replace("net.neoforged.neoforge.client.gui.GuiLayerManager", "net.neoforged.neoforge.client.gui.HudLayerManager")
        replace("GuiLayerManager", "HudLayerManager")
        replace("net.neoforged.neoforge.client.event.RenderGuiLayerEvent", "net.neoforged.neoforge.client.event.RenderHudLayerEvent")
        replace("RenderGuiLayerEvent", "RenderHudLayerEvent")
        replace("net.neoforged.neoforge.client.event.RenderGuiEvent", "net.neoforged.neoforge.client.event.RenderHudEvent")
        replace("RenderGuiEvent", "RenderHudEvent")
    }
    replacements.string(
        node.project.hasProperty("deps.sodium_legacy.old_namespace")
            && node.project.property("deps.sodium_legacy.old_namespace") == "true") {
        replace("net.caffeinemc.mods", "me.jellysquid.mods")
    }
}

tasks.register("publishAll") {
    group = "publishing"
    dependsOn(stonecutter.tasks.named("publishMods"))
}

tasks.register("publishAllModrinth") {
    group = "publishing"
    dependsOn(stonecutter.tasks.named("publishModrinth"))
}

tasks.register("publishAllCurseForge") {
    group = "publishing"
    dependsOn(stonecutter.tasks.named("publishCurseforge"))
}

stonecutter.tasks {
    order("publishMods")
    order("publishModrinth")
    order("publishCurseforge")
}

