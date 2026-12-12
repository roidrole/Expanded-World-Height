package roidrole.expandedheight.mixins.biometweaker;

import me.superckl.biometweaker.common.world.gen.BlockReplacer;
import me.superckl.biometweaker.common.world.gen.PlacementStage;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(BlockReplacer.class)
public abstract class MixinBlockReplacer {
	@ModifyConstant(
		method = "runReplacement",
		constant = @Constant(intValue = 256),
		remap = false
	)
	private static int usePrimerHeight(int constant, PlacementStage stage, World world){
		return world.getActualHeight();
	}
}
