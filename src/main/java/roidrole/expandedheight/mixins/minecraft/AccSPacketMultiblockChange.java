package roidrole.expandedheight.mixins.minecraft;

import net.minecraft.network.play.server.SPacketMultiBlockChange;
import net.minecraft.util.math.ChunkPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(SPacketMultiBlockChange.class)
public interface AccSPacketMultiblockChange {
	@Accessor
	void setChangedBlocks(SPacketMultiBlockChange.BlockUpdateData[] changedBlocks);

	@Accessor
	void setChunkPos(ChunkPos chunkPos);
}
