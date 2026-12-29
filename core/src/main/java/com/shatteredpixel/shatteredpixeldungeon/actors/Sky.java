package com.shatteredpixel.shatteredpixeldungeon.actors;

import com.watabou.utils.Random;

public enum Sky {
	//         near far  inside   heard  colour    how dark: outside, inside
	DAY(       9,  16,  9, 16,   1f,    0x000000, 0f,   0f ),
	OVERCAST(  9,  14,  9, 14,   1f,    0x39434F, .16f, .10f ),
	DAWN(      8,  12,  7, 10,   1f,    0x24304E, .36f, .30f ),
	RAIN(      7,  11,  8, 12,   .75f,  0x2B3440, .30f, .16f ),
	NIGHT(     4,  7,   3, 5,    1f,    0x070C1A, .86f, .88f );

	public static final int GROUND = 8;

	public final int near, far, nearIn, farIn;
	public final float heard, dark, darkIn;
	public final int color;

	Sky( int near, int far, int nearIn, int farIn, float heard, int color, float dark, float darkIn ){
		this.near = near;
		this.far = far;
		this.nearIn = nearIn;
		this.farIn = farIn;
		this.heard = heard;
		this.color = color;
		this.dark = dark;
		this.darkIn = darkIn;
	}

	//(only for the checks, and the readout of the raid's length, which goes on to the next at a tap)
	public static Sky forced = null;

	private static final float[] CHANCES = { 40, 20, 14, 14, 12 };

	//the first raid is by day
	public static Sky next( boolean first ){
		return first ? DAY : values()[Random.chances( CHANCES )];
	}

	public static Sky now(){
		if (forced != null) return forced;
		com.shatteredpixel.shatteredpixeldungeon.levels.Level l = com.shatteredpixel.shatteredpixeldungeon.Dungeon.level;
		return l == null ? DAY : l.sky();
	}
}
