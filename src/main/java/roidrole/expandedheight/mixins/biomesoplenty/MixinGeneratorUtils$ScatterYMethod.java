package roidrole.expandedheight.mixins.biomesoplenty;

import biomesoplenty.common.util.biome.GeneratorUtils;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(GeneratorUtils.ScatterYMethod.class)
public abstract class MixinGeneratorUtils$ScatterYMethod {
	@ModifyConstant(
		method = "getBlockPos",
		constant = @Constant(intValue = 255),
		remap = false
	)
	private int useWorldgenHeightMinusOne(int constant, World world){
		return world.getActualHeight() - 1;
	}
}
