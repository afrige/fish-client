package fish.client.mixin;
import fish.client.modules.player.FastPlace;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(Minecraft.class)
public abstract class MinecraftRightClickMixin {
    @Shadow private int rightClickDelay;
    @Inject(method = "tick", at = @At("TAIL"))
    private void fishclient$fastPlace(CallbackInfo ci){ int d = FastPlace.delayTicks(); if(d>=0 && rightClickDelay>d) rightClickDelay=d; }
}
