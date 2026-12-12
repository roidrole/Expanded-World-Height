package roidrole.expandedheight.mixins.cavegenerator;

import com.personthecat.cavegenerator.world.generator.MapGenerator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import roidrole.expandedheight.config.ConfigManager;

@Mixin(MapGenerator.class)
public abstract class MixinMapGenerator {
	@ModifyConstant(
		method = "limitY",
		constant = @Constant(intValue = 248),
		remap = false
	)
	private static int usePrimerHeightMinusEight(int constant){
		return ConfigManager.primerHeight() - 8;
	}
}
