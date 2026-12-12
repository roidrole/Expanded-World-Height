package roidrole.expandedheight.mixins.minecraft;

import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.gen.ChunkGeneratorOverworld;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(ChunkGeneratorOverworld.class)
public abstract class MixinChunkGeneratorOverworld {
	@Shadow
	@Final
	private World world;

	@ModifyConstant(
		method = "setBlocksInChunk",
		constant = @Constant(intValue = 32)
	)
	private int useWorldHeight(int constant, int x, int z, ChunkPrimer primer){
		return this.world.getActualHeight()/8;
	}

	@ModifyConstant(
		method = {"generateHeightmap", "setBlocksInChunk"},
		constant = @Constant(intValue = 33)
	)
	private int useWorldHeight2(int constant){
		return this.world.getActualHeight()/8 + 1;
	}

	@ModifyConstant(
		method = "<init>",
		constant = @Constant(intValue = 825)
	)
	private int useWorldHeight3(int constant){
		return 25 * (this.world.getActualHeight()/8 + 1);
	}

	//There is a linear fade to air, I assume this to be to avoid a cutoff. Since the height is expanded, we can simply move the cutoff
	@ModifyConstant(
		method = "generateHeightmap",
		constant = @Constant(intValue = 29)
	)
	private int modifyUpperDensityFade(int constant) {
		return this.world.getActualHeight()/8 - 3;
	}
}
