package roidrole.expandedheight.mixins.cavegenerator;

import com.personthecat.cavegenerator.util.PositionFlags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import roidrole.expandedheight.config.ConfigManager;

@Mixin(PositionFlags.class)
public abstract class MixinPositionFlags {

	@ModifyConstant(
		method = {"filter", "forEach", "anyMatches", "add"},
		constant = {@Constant(intValue = 8), @Constant(intValue = 12)},
		remap = false
	)
	private int shiftByMore(int constant){
		return constant - 8 + ConfigManager.primerYBits();
	}


	@ModifyConstant(
		method = {"filter", "forEach", "anyMatches"},
		constant = @Constant(intValue = 255),
		remap = false
	)
	private int useBetterMask(int constant){
		return ConfigManager.getMask(ConfigManager.primerHeight());
	}
}
