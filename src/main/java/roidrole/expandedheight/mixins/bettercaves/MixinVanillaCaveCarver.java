package roidrole.expandedheight.mixins.bettercaves;

import com.yungnickyoung.minecraft.bettercaves.world.carver.vanilla.VanillaCaveCarver;
import net.minecraft.world.gen.MapGenCaves;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(VanillaCaveCarver.class)
public abstract class MixinVanillaCaveCarver extends MapGenCaves {
	@ModifyConstant(
		method = "addTunnel",
		constant = @Constant(intValue = 248),
		remap = false
	)
	private int useWorldHeightMinusEight(int constant){
		return this.world.getActualHeight() - 8;
	}
}
