package roidrole.expandedheight.mixins.minecraft;

import net.minecraft.world.gen.MapGenBase;
import net.minecraft.world.gen.MapGenCaves;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import roidrole.expandedheight.config.ExpandedHeightConfig;

@Mixin(MapGenCaves.class)
public abstract class MixinMapGenCaves extends MapGenBase {
	@ModifyConstant(
		method = "addTunnel",
		constant = @Constant(intValue = 256)
	)
	private int useWorldHeight(int constant){
		return this.world.getActualHeight();
	}

	@ModifyConstant(
		method = "addTunnel",
		constant = @Constant(intValue = 248)
	)
	private int useWorldHeightMinusEight(int constant){
		return this.world.getActualHeight() - 8;
	}

	@ModifyConstant(
		method = "recursiveGenerate",
		constant = @Constant(intValue = 120)
	)
	private int configurableMaxCaveHeight(int constant){
		return ExpandedHeightConfig.maxCaveHeight;
	}

	@ModifyConstant(
		method = "recursiveGenerate",
		constant = @Constant(intValue = 7)
	)
	private int configuableDivisor(int constant){
		return ExpandedHeightConfig.caveAttemptDivider;
	}
}
