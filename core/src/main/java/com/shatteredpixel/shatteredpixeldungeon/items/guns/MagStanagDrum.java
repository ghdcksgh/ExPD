package com.shatteredpixel.shatteredpixeldungeon.items.guns;

public class MagStanagDrum extends MagStanag {

	@Override public String art()         { return "stanag_60"; }
	@Override public int onGun()          { return 2; }
	@Override public int value()          { return 64; }
	@Override public int capacity()       { return 60; }
	@Override public int ergo()           { return -10; }
}
