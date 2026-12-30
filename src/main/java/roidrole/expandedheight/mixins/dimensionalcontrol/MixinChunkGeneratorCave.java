package roidrole.expandedheight.mixins.dimensionalcontrol;

import com.bloodnbonesgaming.dimensionalcontrol.world.chunkgenerator.ChunkGeneratorCave;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import roidrole.expandedheight.config.ConfigManager;

@Mixin(ChunkGeneratorCave.class)
public abstract class MixinChunkGeneratorCave {
	@ModifyConstant(
		method = "buildSurfaces",
		constant = @Constant(intValue = 255),
		remap = false
	)
	private int usePrimerHeight(int constant){
		return ConfigManager.primerHeight();
	}
}
