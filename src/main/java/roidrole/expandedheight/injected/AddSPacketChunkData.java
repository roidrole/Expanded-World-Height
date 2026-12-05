package roidrole.expandedheight.injected;

import net.minecraft.world.chunk.Chunk;

public interface AddSPacketChunkData {
	void expandedheight_createPacket(Chunk chunk, boolean fullChunk, int[] changedSectionFilter);
}
