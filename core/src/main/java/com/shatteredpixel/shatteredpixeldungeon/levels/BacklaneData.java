package com.shatteredpixel.shatteredpixeldungeon.levels;

//Extract Pixel Dungeon: GENERATED from art/backlane/backlane_preview.html?export (with backlane_ground.png and backlane_over.png).
// Do not edit by hand: change the preview and export again.
public class BacklaneData {

	//per cell: # wall, o a thing in the way (seen past), ~ seen but not to be walked on, . open
	public static final String[] LAYOUT = {
			"~~~##############################~~###########",
			"~~~##############################..###########",
			"~~~##############################..###########",
			"~~~##############################..###########",
			"~~~##############################..###########",
			"~~~##############################..###########",
			"~~~##############################..###########",
			"~~~##############################..###########",
			"~~~##############################..###########",
			"~~~##############################..###########",
			"~~~##############################..###########",
			"~~~###########........................o..o...~",
			"~~~###########...o...........................~",
			"~~~###########..######..######################",
			"~~~###########..######..######################",
			"~~~###########..######..######################",
			"~~~###########..######..######################",
			"~~~###########..######..######################",
			"~~~###########..######..######################",
			"~~~###########..######..######################",
			"~~~###########..######..######################",
			"~~~o.......o....######..######################",
			"~~~.............######..######################",
			"~~~###################..######################",
			"~~~###################..######################",
			"~~~###################..######################",
			"~~~###################..######################",
			"~~~###################..######################",
			"~~~###################..######################",
			"~~~###################~~######################"
	};

	//what each cell is when looked at: a letter of CODES, the index into KEYS (space: nothing)
	public static final String CODES = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
	public static final String[] KEYS = { "road", "sidewalk", "villa", "lane", "shops", "crates", "pots", "pole", "warehouse", "house" };
	public static final String[] INFO = {
			"aabccccccccccccccccccccccccccccccddeeeeeeeeeee",
			"aabccccccccccccccccccccccccccccccddeeeeeeeeeee",
			"aabccccccccccccccccccccccccccccccddeeeeeeeeeee",
			"aabccccccccccccccccccccccccccccccddeeeeeeeeeee",
			"aabccccccccccccccccccccccccccccccddeeeeeeeeeee",
			"aabccccccccccccccccccccccccccccccddeeeeeeeeeee",
			"aabccccccccccccccccccccccccccccccddeeeeeeeeeee",
			"aabccccccccccccccccccccccccccccccddeeeeeeeeeee",
			"aabccccccccccccccccccccccccccccccddeeeeeeeeeee",
			"aabccccccccccccccccccccccccccccccddeeeeeeeeeee",
			"aabccccccccccccccccccccccccccccccddeeeeeeeeeee",
			"aabcccccccccccddddddddddddddddddddddddfddgdddd",
			"aabcccccccccccdddhdddddddddddddddddddddddddddd",
			"aabcccccccccccddccccccddiiiiiiiiiiiiiiiiiiiiii",
			"aabcccccccccccddccccccddiiiiiiiiiiiiiiiiiiiiii",
			"aabcccccccccccddccccccddiiiiiiiiiiiiiiiiiiiiii",
			"aabcccccccccccddccccccddiiiiiiiiiiiiiiiiiiiiii",
			"aabcccccccccccddccccccddiiiiiiiiiiiiiiiiiiiiii",
			"aabcccccccccccddccccccddiiiiiiiiiiiiiiiiiiiiii",
			"aabcccccccccccddccccccddiiiiiiiiiiiiiiiiiiiiii",
			"aabcccccccccccddccccccddiiiiiiiiiiiiiiiiiiiiii",
			"aabgdddddddfddddccccccddiiiiiiiiiiiiiiiiiiiiii",
			"aabdddddddddddddccccccddiiiiiiiiiiiiiiiiiiiiii",
			"aabjjjjjjjjjjjjjccccccddiiiiiiiiiiiiiiiiiiiiii",
			"aabjjjjjjjjjjjjjccccccddiiiiiiiiiiiiiiiiiiiiii",
			"aabjjjjjjjjjjjjjccccccddiiiiiiiiiiiiiiiiiiiiii",
			"aabjjjjjjjjjjjjjccccccddiiiiiiiiiiiiiiiiiiiiii",
			"aabjjjjjjjjjjjjjccccccddiiiiiiiiiiiiiiiiiiiiii",
			"aabjjjjjjjjjjjjjccccccddiiiiiiiiiiiiiiiiiiiiii",
			"aabjjjjjjjjjjjjjccccccddiiiiiiiiiiiiiiiiiiiiii"
	};

	//the pieces drawn over characters: x, y, width, height on the map (pixels), x, y in backlane_over.png, the first and last column and the row of the cells it stands on
	public static final int[][] OVER = {
			{ 609, 170, 15, 6, 31, 0, 38, 38, 11 },
			{ 657, 175, 15, 1, 63, 0, 41, 41, 11 },
			{ 261, 130, 30, 62, 0, 0, 17, 17, 12 },
			{ 50, 335, 15, 1, 79, 0, 3, 3, 21 },
			{ 177, 330, 15, 6, 47, 0, 11, 11, 21 }
	};
}
