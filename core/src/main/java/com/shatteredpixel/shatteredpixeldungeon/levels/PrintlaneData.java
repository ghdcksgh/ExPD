package com.shatteredpixel.shatteredpixeldungeon.levels;

//Extract Pixel Dungeon: GENERATED from art/printlane/printlane_preview.html?export (with printlane_ground.png and printlane_over.png).
// Do not edit by hand: change the preview and export again.
public class PrintlaneData {

	//per cell: # wall, o a thing in the way (seen past), ~ seen but not to be walked on, . open
	public static final String[] LAYOUT = {
			"############################",
			"############################",
			"############################",
			"############################",
			"############################",
			"############################",
			"############################",
			"############################",
			"############################",
			"############################",
			"############################",
			"############################",
			"####o..........o......o#####",
			"####......o............#####",
			"######..####################",
			"######..####################",
			"######..####################",
			"######..####################",
			"######..####################",
			"######..####################",
			"######..####################",
			"######~~####################"
	};

	//what each cell is when looked at: a letter of CODES, the index into KEYS (space: nothing)
	public static final String CODES = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
	public static final String[] KEYS = { "villa", "print_shop", "cellar_door", "pots", "lane", "papers", "crates", "pole", "house" };
	public static final String[] INFO = {
			"aaaaaaaaaaaabbbbbbbbbbbaaaaa",
			"aaaaaaaaaaaabbbbbbbbbbbaaaaa",
			"aaaaaaaaaaaabbbbbbbbbbbaaaaa",
			"aaaaaaaaaaaabbbbbbbbbbbaaaaa",
			"aaaaaaaaaaaabbbbbbbbbbbaaaaa",
			"aaaaaaaaaaaabbbbbbbbbbbaaaaa",
			"aaaaaaaaaaaabbbbbbbbbbbaaaaa",
			"aaaaaaaaaaaabbbbbbbbbbbaaaaa",
			"aaaaaaaaaaaabbbbbbbbbbbaaaaa",
			"aaaaaaaaaaaabbbbbbbbbbbaaaaa",
			"aaaaaaaaaaaabbbbbbbbbbbaaaaa",
			"aaaaaaaaaaaabbbbccbbbbbaaaaa",
			"aaaadeeeeeeeeeefeeeeeegaaaaa",
			"aaaaeeeeeeheeeeeeeeeeeeaaaaa",
			"iiiiiieeaaaaaaaaaaaaaaaaaaaa",
			"iiiiiieeaaaaaaaaaaaaaaaaaaaa",
			"iiiiiieeaaaaaaaaaaaaaaaaaaaa",
			"iiiiiieeaaaaaaaaaaaaaaaaaaaa",
			"iiiiiieeaaaaaaaaaaaaaaaaaaaa",
			"iiiiiieeaaaaaaaaaaaaaaaaaaaa",
			"iiiiiieeaaaaaaaaaaaaaaaaaaaa",
			"iiiiiieeaaaaaaaaaaaaaaaaaaaa"
	};

	//the pieces drawn over characters: x, y, width, height on the map (pixels), x, y in backlane_over.png, the first and last column and the row of the cells it stands on
	public static final int[][] OVER = {
			{ 66, 191, 15, 1, 47, 0, 4, 4, 12 },
			{ 352, 186, 15, 6, 31, 0, 22, 22, 12 },
			{ 149, 146, 30, 62, 0, 0, 10, 10, 13 }
	};
}
