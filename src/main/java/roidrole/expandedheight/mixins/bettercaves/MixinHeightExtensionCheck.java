package roidrole.expandedheight.mixins.bettercaves;

import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = "com.yungnickyoung.minecraft.bettercaves.util.HeightExtensionCheck")
public abstract class MixinHeightExtensionCheck {
	/**
	 * @author roidrole
	 * @reason Use world.getHeight()
	 */
	@Overwrite(remap = false)
	public static int getMaxY(World world) {
		return world.getActualHeight();
	}
}
