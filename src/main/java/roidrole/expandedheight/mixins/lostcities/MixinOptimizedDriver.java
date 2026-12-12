package roidrole.expandedheight.mixins.lostcities;

import mcjty.lostcities.dimensions.world.driver.OptimizedDriver;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import roidrole.expandedheight.config.ConfigManager;

@Mixin(OptimizedDriver.class)
public abstract class MixinOptimizedDriver {
	@ModifyConstant(
		method = {
			"incX",
			"getBlockEast",
			"getBlockWest"
		},
		constant = @Constant(intValue = 4096),
		remap = false
	)
	private int incXOffset(int constant){
		return 1 << (ConfigManager.primerYBits() + 4);
	}

	@ModifyConstant(
		method = {
			"incZ",
			"getBlockSouth",
			"getBlockNorth"
		},
		constant = @Constant(intValue = 256),
		remap = false
	)
	private int incZOffset(int constant){
		return 1 << ConfigManager.primerYBits();
	}

	@ModifyConstant(
		method = {"getX", "getBlockIndex"},
		constant = @Constant(intValue = 12),
		remap = false
	)
	private static int correctXShift(int constant){
		return ConfigManager.primerYBits() + 4;
	}

	@ModifyConstant(
		method = "getY",
		constant = @Constant(intValue = 255),
		remap = false
	)
	private int useYMask(int constant){
		return ConfigManager.getMask(ConfigManager.primerHeight());
	}

	@ModifyConstant(
		method = {"getZ", "getBlockIndex"},
		constant = @Constant(intValue = 8),
		remap = false
	)
	private static int correctShift(int constant){
		return ConfigManager.primerYBits();
	}
}
