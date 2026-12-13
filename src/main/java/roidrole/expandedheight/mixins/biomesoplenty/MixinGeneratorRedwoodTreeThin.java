package roidrole.expandedheight.mixins.biomesoplenty;

import biomesoplenty.common.world.generator.tree.GeneratorRedwoodTreeThin;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(GeneratorRedwoodTreeThin.class)
public abstract class MixinGeneratorRedwoodTreeThin {
	@ModifyConstant(
		method = {"canPlaceHere", "generate"},
		constant = @Constant(intValue = 255),
		remap = false
	)
	private int useWorlgenHeight(int constant, World world){
		return world.getActualHeight() - 1;
	}
}
