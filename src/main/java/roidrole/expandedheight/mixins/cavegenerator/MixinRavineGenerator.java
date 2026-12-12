package roidrole.expandedheight.mixins.cavegenerator;

import com.personthecat.cavegenerator.world.generator.RavineGenerator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import roidrole.expandedheight.config.ConfigManager;

@Mixin(RavineGenerator.class)
public abstract class MixinRavineGenerator {
	@ModifyConstant(
		method = "fillDouble",
		constant = @Constant(intValue = 248),
		remap = false
	)
	private int usePrimerHeightMinusEight(int constant){
		return ConfigManager.primerHeight() - 8;
	}

	@ModifyConstant(
		method = "<init>",
		constant = @Constant(intValue = 256),
		remap = false
	)
	private int usePrimerHeight(int constant){
		return ConfigManager.primerHeight();
	}
}
