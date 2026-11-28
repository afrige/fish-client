package fish.client.mixin;

import fish.client.modules.world.TimeChanger;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientLevel.ClientLevelData.class)
public abstract class ClientLevelDataMixin {
	@Inject(method = "getDayTime", at = @At("HEAD"), cancellable = true)
	private void fishclient$time(CallbackInfoReturnable<Long> cir) {
		if (TimeChanger.active()) {
			cir.setReturnValue(TimeChanger.INSTANCE.time.get().longValue());
		}
	}
}
