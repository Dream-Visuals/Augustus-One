package fr.augustusfabric.mixin.hook;

import net.augustus.events.listeners.GuiScaleListener;
import net.minecraft.client.gui.screen.menu.options.VideoOptionsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Options vidéo : changement d'échelle d'interface signalé à Augustus (GuiVideoSettings.actionPerformed patché). */
@Mixin(VideoOptionsScreen.class)
public abstract class VideoOptionsHookMixin {
	@Inject(method = "buttonClicked", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screen/menu/options/VideoOptionsScreen;init(Lnet/minecraft/client/Minecraft;II)V", shift = At.Shift.AFTER), require = 0)
	private void augustus$guiScale(ButtonWidget button, CallbackInfo ci) {
		GuiScaleListener.postGuiScale();
	}
}
