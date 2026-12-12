package roidrole.expandedheight.mixins.cavegenerator;

import com.personthecat.cavegenerator.noise.CachedNoiseGenerator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import roidrole.expandedheight.config.ConfigManager;

@Mixin(CachedNoiseGenerator.class)
public abstract class MixinCachedNoiseGenerator {
	@ModifyConstant(
		method = "GetNoise(FFF)F",
		constant = @Constant(intValue = 255),
		remap = false
	)
	private int useCorrectMask(int constant){
		return ConfigManager.getMask(ConfigManager.primerHeight());
	}
}
