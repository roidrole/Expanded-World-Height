package roidrole.expandedheight.config;

import com.google.gson.JsonParseException;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import roidrole.expandedheight.ExpandedHeightCoreContainer;

import java.io.*;

public class ConfigManager {
	// The max volume of a chunk primer. Should be 16×16×max_height
	public static final int primerVolume;
	public static final int primerYBits;
	public static final int primerHeight;

	// This is common to all worlds. Use only in NetServerPlayHandler
	public static final int buildLimit;

	// Because of SPacketChunkData and PlayerChunkMapEntry, 512 is the limit
	// Because of Chunk NBT and Distant Horizons, 4096 is the limit
	// Because of BlockPos.toLong, 16384 is the limit
	public static final int absoluteHeightLimit = 512;

	public static final Int2IntMap worldHeight;

	public static int getHeightSectionMask(int height){
		if(height == 512){
			return 0xFFFFFFFF;
		}
		return (1 << (height/16)) - 1;
	}

	public static int getMask(int height){
		height |= (height >> 1);
		height |= (height >> 2);
		height |= (height >> 4);
		height |= (height >> 8);
		height |= (height >> 16);
		return height;
	}

	public static int getOverworldHeight(){
		return worldHeight.get(0);
	}

	static {
		ExpandedHeightCoreContainer.LOGGER.info("Reading height configurations...");
		worldHeight = new Int2IntOpenHashMap();
		worldHeight.defaultReturnValue(ExpandedHeightConfig.defaultWorldHeight);
		int globalMaxHeight = ExpandedHeightConfig.defaultWorldHeight;
		File heightFile = new File("config/expandedheight/heights.json");
		if(!heightFile.exists()){
			File tempFile;
			try {
				tempFile = File.createTempFile("heights", "json");
				tempFile.deleteOnExit();
			} catch (IOException e) {
				throw new RuntimeException("Error creating temporary config file", e);
			}
			try (Writer writer = new FileWriter(tempFile)) {
				JsonWriter jsonWriter = new JsonWriter(writer);
				jsonWriter.setIndent("\t");
				jsonWriter.beginObject();
				writer.append("\n\t//This file allows comments. These will not be regenerated if deleted, but won't harm the read if left");
				writer.append("\n\t//Here are overrides for per-dimension height.");
				writer.append("\n\t//Keys correspond to the dimension id, values to the maximal height");
				jsonWriter.name("0");
				jsonWriter.value(512);
				jsonWriter.endObject();
			} catch (IOException e){
				throw new RuntimeException("Error writing default config", e);
			}
			try (
				FileInputStream srcStream = new FileInputStream(tempFile);
				FileOutputStream destStream = new FileOutputStream(heightFile)
			){
				destStream.getChannel().transferFrom(srcStream.getChannel(), 0, srcStream.getChannel().size());
			} catch (IOException e) {
				throw new RuntimeException("Error copying default config", e);
			}


			globalMaxHeight = 512;
		} else {
			try (Reader reader = new FileReader(heightFile)) {
				JsonReader jsonReader = new JsonReader(reader);
				jsonReader.setLenient(true);
				jsonReader.beginObject();
				while (jsonReader.peek() != JsonToken.END_OBJECT) {
					int name = Integer.parseInt(jsonReader.nextName());
					int height = jsonReader.nextInt();
					if ((height & 0xF) != 0){
						ExpandedHeightCoreContainer.LOGGER.error("Trying to set an invalid world height of {} for dimension {}! Should be a multiple of 16!", height, name);
						height |= 0xF;
						height += 1;
					}
					if (height > absoluteHeightLimit) {
						ExpandedHeightCoreContainer.LOGGER.error("Trying to set an invalid world height of {} for dimension {}! Capping it to {}", height, name, absoluteHeightLimit);
						height = absoluteHeightLimit;
					}
					if (height > globalMaxHeight) {
						globalMaxHeight = height;
					}
					worldHeight.put(name, height);
				}
				jsonReader.endObject();
			} catch (JsonParseException|NumberFormatException|IllegalStateException e) {
				throw new RuntimeException("Malformed config file!", e);
			} catch (IOException e) {
				throw new RuntimeException("Error reading config, it is likely malformed", e);
			}
		}
		primerHeight = globalMaxHeight;
		primerVolume = 256 * primerHeight;
		primerYBits = 32 - Integer.numberOfLeadingZeros(primerHeight - 1);
		buildLimit = globalMaxHeight;
	}
}
