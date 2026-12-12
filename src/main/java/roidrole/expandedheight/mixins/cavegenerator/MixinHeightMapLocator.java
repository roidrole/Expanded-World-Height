package roidrole.expandedheight.mixins.cavegenerator;

import com.personthecat.cavegenerator.world.HeightMapLocator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import roidrole.expandedheight.config.ConfigManager;

@Mixin(HeightMapLocator.class)
public abstract class MixinHeightMapLocator {
	@ModifyConstant(
		method = "getHeightFromBottom",
		constant = @Constant(intValue = 256),
		remap = false
	)
	private static int useWorldHeight(int constant){
		return ConfigManager.primerHeight();
	}

	@ModifyConstant(
		method = "getFauxMap",
		constant = @Constant(intValue = 255),
		remap = false
	)
	private static int usePrimerHeightMinusOne(int constant){
		return ConfigManager.primerHeight() - 1;
	}

	//TODO: Sea level if within scope
}
