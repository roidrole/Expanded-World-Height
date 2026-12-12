package roidrole.expandedheight.config;

import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import roidrole.expandedheight.ExpandedHeightCoreContainer;

import java.io.*;

//Lazy-loading of all config files. Final for better inlining
public final class ConfigManager {

	// Because of SPacketChunkData and PlayerChunkMapEntry, 512 is the limit
	// Because of Chunk NBT and Distant Horizons, 4096 is the limit
	// Because of BlockPos.toLong, 16384 is the limit
	public static final int absoluteHeightLimit = 4096;

	//Please prefer using world.getHeight() or getPrimerHeight() wherever possible
	public static int globalMaxHeight(){
		return ReaderBuildLimit.buildLimit;
	}
	//Please prefer using world.getHeight() wherever possible.
	public static Int2IntMap getBuildLimitMap(){
		return ReaderBuildLimit.worldHeight;
	}
	public static int primerHeight(){
		return ReaderWorldgenHeight.primerHeight;
	}
	public static int primerYBits(){
		return ReaderWorldgenHeight.primerYBits;
	}
	public static int primerVolume(){
		return ReaderWorldgenHeight.primerVolume;
	}
	//Please prefer using world.getActualHeight() wherever possible.
	public static Int2IntMap getWorldgenHeightMap(){
		return ReaderWorldgenHeight.maxHeight;
	}

	//Assumes height > 1.
	public static int getMask(int height){
		height -= 1;
		height |= (height >> 1);
		height |= (height >> 2);
		height |= (height >> 4);
		height |= (height >> 8);
		height |= (height >> 16);
		return height;
	}

	public static int getOverworldHeight(){
		return ReaderBuildLimit.worldHeight.get(0);
	}

	static void readJson(JsonReader reader, Int2IntMap map) throws IOException {
		reader.setLenient(true);
		reader.beginObject();
		while (reader.peek() != JsonToken.END_OBJECT) {
			int name = Integer.parseInt(reader.nextName());
			int height = reader.nextInt();
			if ((height & 0xF) != 0){
				ExpandedHeightCoreContainer.LOGGER.error("Trying to set an invalid world height of {} for dimension {}! Should be a multiple of 16!", height, name);
				height |= 0xF;
				height += 1;
			}
			if (height > ConfigManager.absoluteHeightLimit) {
				ExpandedHeightCoreContainer.LOGGER.error("Trying to set an invalid world height of {} for dimension {}! Capping it to {}", height, name, ConfigManager.absoluteHeightLimit);
				height = ConfigManager.absoluteHeightLimit;
			}
			map.put(name, height);
		}
		reader.endObject();
	}
	static void writeJson(File outputFile, String[] comments, Int2IntMap heightMap){
		File tempFile;
		try {
			tempFile = File.createTempFile(outputFile.getName()+"temp", "json");
			tempFile.deleteOnExit();
		} catch (IOException e) {
			throw new RuntimeException("Error creating temporary config file", e);
		}
		try (Writer writer = new FileWriter(tempFile)) {
			JsonWriter jsonWriter = new JsonWriter(writer);
			jsonWriter.setIndent("\t");
			jsonWriter.beginObject();
			for(String comment: comments){
				writer.append("\n\t//");
				writer.append(comment);
			}
			for (Int2IntMap.Entry entry : heightMap.int2IntEntrySet()){
				jsonWriter.name(String.valueOf(entry.getIntKey()));
				jsonWriter.value(entry.getIntValue());
			}
			jsonWriter.endObject();
		} catch (IOException e){
			throw new RuntimeException("Error writing default config", e);
		}
		try (
			FileInputStream srcStream = new FileInputStream(tempFile);
			FileOutputStream destStream = new FileOutputStream(outputFile)
		){
			destStream.getChannel().transferFrom(srcStream.getChannel(), 0, srcStream.getChannel().size());
		} catch (IOException e) {
			throw new RuntimeException("Error copying default config", e);
		}
	}
}
