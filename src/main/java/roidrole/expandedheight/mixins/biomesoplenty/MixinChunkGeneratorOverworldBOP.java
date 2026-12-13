package roidrole.expandedheight.mixins.biomesoplenty;

import biomesoplenty.common.world.ChunkGeneratorOverworldBOP;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(ChunkGeneratorOverworldBOP.class)
public abstract class MixinChunkGeneratorOverworldBOP {
	@Shadow(remap = false)
	private World world;

	@ModifyConstant(
		method = "<init>",
		constant = @Constant(intValue = 825)
	)
	private int moreYSection1(int constant){
		return 25 * (this.world.getActualHeight()/8 + 1);
	}

	@ModifyConstant(
		method = "setChunkAirStoneWater",
		constant = @Constant(intValue = 32),
		remap = false
	)
	private int moreYSection2(int constant){
		return this.world.getActualHeight()/8;
	}

	@ModifyConstant(
		method = {
			"setChunkAirStoneWater",
			"populateNoiseArray"
		},
		constant = @Constant(intValue = 33),
		remap = false
	)
	private int moreYSection3(int constant){
		return this.world.getActualHeight()/8 + 1;
	}

	@ModifyConstant(
		method = {
			"populateNoiseArray"
		},
		constant = @Constant(intValue = 29),
		remap = false
	)
	private int moreYSection4(int constant){
		return this.world.getActualHeight()/8 - 3;
	}

	@ModifyConstant(
		method = {
			"populate"
		},
		constant = @Constant(intValue = 256)
	)
	private int useWorldgenHeight(int constant){
		return this.world.getActualHeight();
	}

	@ModifyConstant(
		method = {
			"populate"
		},
		constant = @Constant(intValue = 248)
	)
	private int useWorldgenHeightMinusEight(int constant){
		return this.world.getActualHeight() - 8;
	}
}
