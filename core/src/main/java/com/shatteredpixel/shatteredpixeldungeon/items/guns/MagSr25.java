package com.shatteredpixel.shatteredpixeldungeon.items.guns;

public class MagSr25 extends Magazine {

	private static final float GAP = 0.24f;

	@Override public String art()         { return "sr25_20"; }

	@Override public int value()         { return 32; }
	@Override public int capacity()      { return 20; }
	@Override public int roundsPerTurn() { return 5; }
	@Override public Class<? extends Ammo> ammo() { return Ammo762x51.class; }
	@Override public float stepDelay()   { return GAP * roundsPerTurn(); }

	@Override
	public void playRounds( int n, boolean in ) {
		Mag9.playRounds( n, in, GAP, 0.88f );
	}
}
