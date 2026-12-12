package roidrole.expandedheight.mixins.cavegenerator;

import com.personthecat.cavegenerator.world.generator.CavernGenerator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import roidrole.expandedheight.config.ConfigManager;

@Mixin(CavernGenerator.class)
public abstract class MixinCavernGenerator {
	@ModifyConstant(
		method = "generateColumn",
		constant = @Constant(
			intValue = 255,
			ordinal = 0
		),
		remap = false
	)
	private int usePrimerHeight(int constant){
		return ConfigManager.primerHeight();
	}
}
