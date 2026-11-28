package fish.client.mixin;

import fish.client.gui.screens.FishMainMenuScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
	@Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
	private void fishclient$replaceTitle(Screen screen, CallbackInfo ci) {
		if (screen instanceof TitleScreen && !(screen instanceof FishMainMenuScreen)) {
			ci.cancel();
			Minecraft.getInstance().setScreen(new FishMainMenuScreen());
		}
	}
}
