package com.shatteredpixel.shatteredpixeldungeon.items.guns;

public class MagM1a extends Magazine {

	private static final float GAP = 0.24f;

	@Override public String art()         { return "m1a_20"; }

	@Override public int value()         { return 24; }
	@Override public int capacity()      { return 20; }
	@Override public int roundsPerTurn() { return 5; }
	@Override public Class<? extends Ammo> ammo() { return Ammo762x51.class; }
	@Override public float stepDelay()   { return GAP * roundsPerTurn(); }

	@Override
	public void playRounds( int n, boolean in ) {
		Mag9.playRounds( n, in, GAP, 0.88f );
	}
}
