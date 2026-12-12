package roidrole.expandedheight;

import it.unimi.dsi.fastutil.ints.Int2IntMap;

public class Utils {
	/// Specialized method to get the max value of an Int2IntMap, considering the default return value
	public static int getMaxValue(Int2IntMap map){
		int max = map.defaultReturnValue();
		for (int candidate : map.values()){
			if(candidate > max){
				max = candidate;
			}
		}
		return max;
	}
}
