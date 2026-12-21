package armoredroar.mixin;

import armoredroar.client.RoarClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

/** GeckoLib calls setCustomAnimations after it applied the animation files: the right place to open the jaw. */
@Mixin(value = GeoModel.class, remap = false)
public abstract class GeoModelMixin<T extends GeoAnimatable> {
    @Inject(method = "setCustomAnimations", at = @At("TAIL"), remap = false)
    private void armoredroar$jaw(T animatable, long instanceId, AnimationState<T> animationState, CallbackInfo ci) {
        RoarClient.applyJaw((GeoModel<?>) (Object) this, animatable);
    }
}
