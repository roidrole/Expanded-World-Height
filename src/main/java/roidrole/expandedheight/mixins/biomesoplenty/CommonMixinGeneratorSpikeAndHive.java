package roidrole.expandedheight.mixins.biomesoplenty;

import biomesoplenty.common.world.generator.GeneratorHive;
import biomesoplenty.common.world.generator.GeneratorSpike;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin({
	GeneratorSpike.class,
	GeneratorHive.class
})
public abstract class CommonMixinGeneratorSpikeAndHive {
	@ModifyConstant(
		method = "canPlaceHere",
		constant = @Constant(intValue = 255),
		remap = false
	)
	private int useWorldgenHeight(int constant, World world){
		return world.getActualHeight() - 1;
	}
}
