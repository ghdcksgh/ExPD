package com.shatteredpixel.shatteredpixeldungeon.items.guns;

public class MagSaiga extends Magazine {

	private static final float GAP = .5f;

	@Override public String art()         { return "saiga_5"; }

	@Override public int value()         { return 14; }
	@Override public int capacity()      { return 5; }
	@Override public int roundsPerTurn() { return 3; }
	@Override public Class<? extends Ammo> ammo() { return Ammo12.class; }
	@Override public float stepDelay()   { return GAP * roundsPerTurn(); }

	@Override
	public void playRounds( int n, boolean in ) {
		for (int i = 0; i < n; i++) GunSounds.hand( "mp133_shell_" + (1 + (rounds + i) % 3), i * GAP );
	}
}
