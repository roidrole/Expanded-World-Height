package roidrole.expandedheight.mixins.cavegenerator;

import com.personthecat.cavegenerator.noise.CachedNoiseHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import roidrole.expandedheight.config.ConfigManager;

@Mixin(CachedNoiseHelper.Cache.class)
public abstract class MixinCachedNoiseHelper$Cache {
	@ModifyConstant(
		method = "<init>",
		constant = @Constant(intValue = 16 * 16 * 256),
		remap = false
	)
	private int usePrimerVolume(int constant){
		return ConfigManager.primerVolume();
	}

	@ModifyConstant(
		method = {"getNoise(III)F", "writeNoise(IIIF)V"},
		constant = {@Constant(intValue = 8), @Constant(intValue = 12)},
		remap = false
	)
	private int shiftByMore(int constant){
		return constant - 8 + ConfigManager.primerYBits();
	}
}
