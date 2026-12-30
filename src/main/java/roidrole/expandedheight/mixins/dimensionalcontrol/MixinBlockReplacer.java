package roidrole.expandedheight.mixins.dimensionalcontrol;

import com.bloodnbonesgaming.dimensionalcontrol.blockreplacement.BlockReplacer;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.WorldServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(BlockReplacer.class)
public abstract class MixinBlockReplacer {
	@ModifyConstant(
		method = {
			"replaceChunkSafe",
			"replaceBlocks(Lcom/bloodnbonesgaming/dimensionalcontrol/blockreplacement/GenerationPoint;Lnet/minecraft/world/WorldServer;Lnet/minecraft/world/chunk/ChunkPrimer;II)V"
		},
		constant = @Constant(intValue = 256),
		remap = false
	)
	private static int useWorldHeight(int constant, @Local(argsOnly = true) WorldServer world){
		return world.getHeight();
	}
}
