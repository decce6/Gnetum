package me.decce.gnetum.mixins.neoforge;

//? neoforge {
/*import net.neoforged.neoforge.client.gui.GuiLayerManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@SuppressWarnings("UnstableApiUsage")
@Mixin(value = GuiLayerManager.class, remap = false)
public interface Gui_Layer_Manager_Accessor { // prevents renaming by stonecutter
	@Accessor
	List<GuiLayerManager.NamedLayer> getLayers();
}
*///?}
