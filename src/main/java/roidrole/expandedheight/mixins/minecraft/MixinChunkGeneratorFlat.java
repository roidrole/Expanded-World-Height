package roidrole.expandedheight.mixins.minecraft;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.World;
import net.minecraft.world.gen.ChunkGeneratorFlat;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(ChunkGeneratorFlat.class)
public abstract class MixinChunkGeneratorFlat {
	@Shadow
	@Final
	private World world;


	@ModifyConstant(
		method = "<init>",
		constant = @Constant(intValue = 256)
	)
	private int useOverWorldHeightConstructor(int constant, @Local(argsOnly = true) World world){
		//Take the height of the overworld as that is the only superflat world that is actually flat
		return world.getActualHeight();
	}

	@ModifyConstant(
		method = "populate",
		constant = @Constant(intValue = 256)
	)
	private int useOverWorldHeight(int constant){
		//Take the height of the overworld as that is the only superflat world that is actually flat
		return this.world.getActualHeight();
	}

	@ModifyConstant(
		method = "populate",
		constant = @Constant(intValue = 248)
	)
	private int useOverWorldHeightMinusEight(int constant){
		//Take the height of the overworld as that is the only superflat world that is actually flat
		return this.world.getActualHeight() - 8;
	}
}
