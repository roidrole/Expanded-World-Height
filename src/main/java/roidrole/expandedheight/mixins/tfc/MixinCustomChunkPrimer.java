package roidrole.expandedheight.mixins.tfc;

import net.dries007.tfc.world.classic.CustomChunkPrimer;
import net.minecraft.block.state.IBlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import roidrole.expandedheight.config.ConfigManager;

@Mixin(CustomChunkPrimer.class)
public abstract class MixinCustomChunkPrimer {
	@ModifyConstant(
		method = "<init>",
		constant = @Constant(
			intValue = 65536
		),
		remap = false
	)
	private int useActualSize(int original){
		return ConfigManager.primerVolume();
	}

	@ModifyConstant(
		method = {
			"findGroundBlockIdx",
			"getBlockState",
			"setBlockState"
		},
		constant = {
			@Constant(intValue = 8),
			@Constant(intValue = 12)
		}
	)
	private static int yOffset(int original){
		return original + ConfigManager.primerYBits() - 8;
	}

	@ModifyConstant(
		method = "isEmpty",
		constant = {
			@Constant(intValue = 8),
			@Constant(intValue = 12)
		},
		remap = false
	)
	private static int yOffsetNoRemap(int original){
		return original + ConfigManager.primerYBits() - 8;
	}

	@ModifyConstant(
		method = "findGroundBlockIdx",
		constant = @Constant(intValue = 256)
	)
	private int useActualHeight(int constant){
		return ConfigManager.primerHeight();
	}

	@ModifyConstant(
		method = "findGroundBlockIdx",
		constant = @Constant(intValue = 255)
	)
	private int useActualHeight2(int constant){
		return ConfigManager.primerHeight() - 1;
	}


	@Inject(
		method = "setBlockState",
		at = @At("HEAD"),
		cancellable = true,
		remap = false
	)
	private void rejectTooHighYPosSetBState(int x, int y, int z, IBlockState state, CallbackInfo ci){
		if(y > ConfigManager.primerHeight()){
			ci.cancel();
		}
	}
	@Inject(
		method = "isEmpty",
		at = @At("HEAD"),
		cancellable = true,
		remap = false
	)
	private void rejectTooHighYPosIsEmpty(int x, int y, int z, CallbackInfoReturnable<Boolean> cir){
		if(y > ConfigManager.primerHeight()){
			// In TFC, this value is used to determine if worldgen checks should be performed.
			// As such, returning false is a better safe default
			cir.setReturnValue(false);
		}
	}
}
