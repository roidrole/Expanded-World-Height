package roidrole.expandedheight.mixins.minecraft;

import net.minecraft.network.play.server.SPacketMultiBlockChange;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import roidrole.expandedheight.injected.AddSPacketMultiBlockChange;

@Mixin(SPacketMultiBlockChange.BlockUpdateData.class)
public abstract class MixinSPacketMultiblockChange$BlockUpdateData {
	@Shadow(remap = false, aliases = "field_180093_a")
	@Final
	SPacketMultiBlockChange this$0;

	@ModifyArg(
		method = "getPos",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/util/math/ChunkPos;getBlock(III)Lnet/minecraft/util/math/BlockPos;"
		),
		index = 1
	)
	private int higherYValue(int y){
		y |= ((AddSPacketMultiBlockChange)this$0).getExpandedheight_verticalIndex() * 256;
		return y;
	}
}
