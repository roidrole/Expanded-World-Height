package roidrole.expandedheight.mixins.cavegenerator;

import com.personthecat.cavegenerator.world.generator.WorldCarver;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import roidrole.expandedheight.config.ConfigManager;

@Mixin(WorldCarver.class)
public abstract class MixinWorldCarver {
	@ModifyConstant(
		method = {
			"decorateAll(Ljava/util/List;Lnet/minecraft/world/chunk/ChunkPrimer;Ljava/util/Random;IIIII)Z",
			"decorateBlock"
		},
		constant = @Constant(intValue = 255),
		remap = false
	)
	private static int userPrimerHeihgt(int constant){
		return ConfigManager.primerHeight() - 1;
	}
}
