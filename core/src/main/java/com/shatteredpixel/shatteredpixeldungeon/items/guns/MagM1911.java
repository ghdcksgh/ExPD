package com.shatteredpixel.shatteredpixeldungeon.items.guns;

public class MagM1911 extends Magazine {

	private static final float GAP = 0.24f;

	@Override public String art()         { return "m1911_7"; }

	@Override public int value()         { return 7; }
	@Override public int capacity()      { return 7; }
	@Override public int roundsPerTurn() { return 3; }
	@Override public Class<? extends Ammo> ammo() { return Ammo45.class; }
	@Override public float stepDelay()   { return GAP * roundsPerTurn(); }

	@Override
	public void playRounds( int n, boolean in ) {
		Mag9.playRounds( n, in, GAP, 1f );
	}
}
