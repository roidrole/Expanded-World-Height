package roidrole.expandedheight.mixins.fluidlogged_api;

import git.jbredwards.fluidlogged_api.api.util.FluidState;
import git.jbredwards.fluidlogged_api.api.world.IFluidStatePrimer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import roidrole.expandedheight.config.ConfigManager;

@Mixin(IFluidStatePrimer.class)
public abstract class MixinIFluidStatePrimer {
	@ModifyConstant(
		method = "<init>",
		constant = @Constant(intValue = 65536),
		remap = false
	)
	private int fixPrimerSize(int constant){
		return ConfigManager.primerVolume();
	}

	@Inject(
		method = "setFluidState",
		at = @At("HEAD"),
		cancellable = true,
		remap = false
	)
	private void rejectTooHighYPos(int x, int y, int z, FluidState fluidState, CallbackInfo ci){
		if(y > ConfigManager.primerHeight()){
			ci.cancel();
		}
	}
}
