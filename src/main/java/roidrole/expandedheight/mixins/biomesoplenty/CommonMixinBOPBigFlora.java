package roidrole.expandedheight.mixins.biomesoplenty;

import biomesoplenty.common.world.generator.GeneratorBigFlower;
import biomesoplenty.common.world.generator.GeneratorBigMushroom;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin({
	GeneratorBigFlower.class,
	GeneratorBigMushroom.class
})
public abstract class CommonMixinBOPBigFlora {
	@ModifyConstant(
		method = "isEnoughSpace",
		constant = @Constant(intValue = 255),
		remap = false
	)
	private int useWorldgenHeight(int constant, World world){
		return world.getActualHeight() - 1;
	}
}
