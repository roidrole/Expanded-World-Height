package roidrole.expandedheight.mixins.minecraft;

import net.minecraft.block.state.IBlockState;
import net.minecraft.world.chunk.ChunkPrimer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import roidrole.expandedheight.config.ConfigManager;

@Mixin(ChunkPrimer.class)
public abstract class MixinChunkPrimer {
	@ModifyConstant(
		method = "<init>",
		constant = @Constant(
			intValue = 65536
		)
	)
	private int useActualSize(int original){
		return ConfigManager.primerVolume();
	}

	@ModifyConstant(
		method = {"getBlockIndex", "findGroundBlockIdx"},
		constant = {
			@Constant(intValue = 8),
			@Constant(intValue = 12)
		}
	)
	private static int yOffset(int original){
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
		cancellable = true
	)
	private void rejectTooHighYPos(int x, int y, int z, IBlockState state, CallbackInfo ci){
		if(y > ConfigManager.primerHeight()){
			ci.cancel();
		}
	}

}
