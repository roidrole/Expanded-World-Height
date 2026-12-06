package roidrole.expandedheight.mixins.bettercaves;

import com.yungnickyoung.minecraft.bettercaves.world.carver.cave.CaveCarver;
import com.yungnickyoung.minecraft.bettercaves.world.carver.cavern.CavernCarver;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin({CaveCarver.class, CavernCarver.class})
public abstract class MixinCarvers {
	@Shadow(remap = false)
	private World world;

	@ModifyConstant(
		method = "carveColumn",
		constant = @Constant(intValue = 255),
		remap = false
	)
	private int useWorldHeightMinusOne(int constant){
		return this.world.getHeight() - 1;
	}
}
