package roidrole.expandedheight.mixins.minecraft;

import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.server.SPacketMultiBlockChange;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import roidrole.expandedheight.injected.AddSPacketMultiBlockChange;

@Mixin(SPacketMultiBlockChange.class)
public abstract class MixinSPacketMultiblockChange implements AddSPacketMultiBlockChange {
	@Unique
	private int expandedheight_verticalIndex;

	@Unique
	public int getExpandedheight_verticalIndex(){
		return expandedheight_verticalIndex;
	}

	@Unique
	public void setExpandedheight_verticalIndex(int expandedheight_verticalIndex) {
		this.expandedheight_verticalIndex = expandedheight_verticalIndex;
	}

	@Inject(
		method = "readPacketData",
		at = @At("HEAD")
	)
	private void readVerticalIndex(PacketBuffer buf, CallbackInfo ci){
		this.expandedheight_verticalIndex = buf.readVarInt();
	}

	@Inject(
		method = "writePacketData",
		at = @At("HEAD")
	)
	private void writeVerticalIndex(PacketBuffer buf, CallbackInfo ci){
		buf.writeVarInt(this.expandedheight_verticalIndex);
	}
}
