package com.shatteredpixel.shatteredpixeldungeon.levels;

//Extract Pixel Dungeon: GENERATED from art/alley/alley_preview.html?export (with alley_ground.png and alley_over.png).
// Do not edit by hand: change the preview and export again.
public class AlleyData {

	//per cell: # wall, o a thing in the way (seen past), ~ seen but not to be walked on, . open
	public static final String[] LAYOUT = {
			"###########################~~~~~~###",
			"###########################~~~~~~###",
			"###########################~~~~~~###",
			"###########################~~~~~~###",
			"###########################~~~~~~###",
			"###########################~~~~~~###",
			"#...oo......................~~~~~###",
			"#...........................~~~~~###",
			"#.........................o.~~~~~###",
			"###ooo~~~~ooooooooooooooooo~~~~~~###",
			"###~~~~~~~~~~~~~~~~o......o~~~~~~###",
			"###~~~~~~~~~~~~~~~~......oo~~~~~~###",
			"###~~~~~~~~~~~~~~~~......oo~~~~~~###",
			"###~~~~~~~~~~~~~~~~o......o~~~~~~###",
			"###~~~~~~~~~~~~~~~~########~~~~~~###",
			"###~~~~~~~~~~~~~~~~########~~~~~~###",
			"###~~~~~~~~~~~~~~~~########~~~~~~###",
			"###########################~~~~~~###",
			"###########################~~~~~~###",
			"###########################~~~~~~###"
	};

	//what each cell is when looked at: a letter of CODES, the index into KEYS (space: nothing)
	public static final String CODES = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
	public static final String[] KEYS = { "shop_back", "gap", "sidewalk", "road", "building", "end_wall", "lane", "crates", "boxes", "pole", "school", "fence", "gate_open", "brick_wall", "yard", "pots", "court", "jars", "tap", "villa" };
	public static final String[] INFO = {
			"aaaaaaaaaaaaabbaaaaaaaaaaaacddddceee",
			"aaaaaaaaaaaaabbaaaaaaaaaaaacddddceee",
			"aaaaaaaaaaaaabbaaaaaaaaaaaacddddceee",
			"aaaaaaaaaaaaabbaaaaaaaaaaaacddddceee",
			"aaaaaaaaaaaaabbaaaaaaaaaaaacddddceee",
			"aaaaaaaaaaaaabbaaaaaaaaaaaacddddceee",
			"fggghiggggggggggggggggggggggddddceee",
			"fgggggggggggggggggggggggggggddddceee",
			"fgggggggggggggggggggggggggjgddddceee",
			"kkklllmmmmlllllllllnnnnnnnncddddceee",
			"kkkoooooooooooooooopqqqqqqncddddceee",
			"kkkooooooooooooooooqqqqqqrncddddceee",
			"kkkooooooooooooooooqqqqqqrncddddceee",
			"kkkoooooooooooooooosqqqqqqncddddceee",
			"kkkoooooooooooooooottttttttcddddceee",
			"kkkoooooooooooooooottttttttcddddceee",
			"kkkoooooooooooooooottttttttcddddceee",
			"kkkkkkkkkkkkkkkkkkkttttttttcddddceee",
			"kkkkkkkkkkkkkkkkkkkttttttttcddddceee",
			"kkkkkkkkkkkkkkkkkkkttttttttcddddceee"
	};

	//the pieces drawn over characters: x, y, width, height on the map (pixels), x, y in alley_over.png, the first and last column and the row of the cells it stands on
	public static final int[][] OVER = {
			{ 65, 90, 15, 6, 75, 63, 4, 4, 6 },
			{ 82, 94, 12, 2, 103, 74, 5, 5, 6 },
			{ 404, 66, 30, 62, 0, 0, 26, 26, 8 },
			{ 304, 139, 16, 5, 91, 63, 19, 19, 9 },
			{ 320, 139, 16, 5, 108, 63, 20, 20, 9 },
			{ 336, 139, 16, 5, 0, 74, 21, 21, 9 },
			{ 352, 139, 16, 5, 17, 74, 22, 22, 9 },
			{ 368, 139, 16, 5, 34, 74, 23, 23, 9 },
			{ 384, 139, 16, 5, 51, 74, 24, 24, 9 },
			{ 400, 139, 16, 5, 68, 74, 25, 25, 9 },
			{ 306, 159, 15, 1, 0, 80, 19, 19, 10 },
			{ 399, 173, 17, 3, 85, 74, 25, 25, 11 },
			{ 307, 206, 12, 2, 116, 74, 19, 19, 13 },
			{ 48, 134, 44, 10, 31, 0, 3, 5, 9 },
			{ 230, 134, 74, 10, 0, 63, 14, 18, 9 }
	};
}
