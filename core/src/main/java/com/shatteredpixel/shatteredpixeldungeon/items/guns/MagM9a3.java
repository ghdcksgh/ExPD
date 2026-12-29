package com.shatteredpixel.shatteredpixeldungeon.items.guns;

public class MagM9a3 extends Magazine {

	private static final float GAP = 0.24f;

	@Override public String art()         { return "m9a3_17"; }

	@Override public int value()         { return 9; }
	@Override public int capacity()      { return 17; }
	@Override public int roundsPerTurn() { return 5; }
	@Override public Class<? extends Ammo> ammo() { return Ammo9.class; }
	@Override public float stepDelay()   { return GAP * roundsPerTurn(); }

	@Override
	public void playRounds( int n, boolean in ) {
		Mag9.playRounds( n, in, GAP, 1f );
	}
}
