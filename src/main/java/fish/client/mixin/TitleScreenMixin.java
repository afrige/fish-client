package fish.client.mixin;

import fish.client.gui.screens.FishMainMenuScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {
	protected TitleScreenMixin(net.minecraft.network.chat.Component title) { super(title); }

	@Inject(method = "init", at = @At("HEAD"), cancellable = true)
	private void fishclient$replace(CallbackInfo ci) {
		if ((Object) this.getClass() == TitleScreen.class) {
			if (this.minecraft != null) {
				this.minecraft.setScreen(new FishMainMenuScreen());
			}
			ci.cancel();
		}
	}
}
