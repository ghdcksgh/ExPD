package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class ClipMosin extends Magazine {

	{
		image = ItemSpriteSheet.NEW_GUNS+27;
	}

	@Override public int value()         { return 5; }
	@Override public int capacity()      { return 5; }
	@Override public Class<? extends Ammo> ammo() { return Ammo762x54.class; }
	@Override public float stepDelay()   { return 0.7f; }
	@Override public int image()         { return ItemSpriteSheet.NEW_GUNS+27 + (rounds >= 4 ? 0 : rounds >= 2 ? 1 : rounds == 1 ? 2 : 3); }

	@Override
	public void playRounds( int n, boolean in ) {
		Mag9.playRounds( n, in, 0.13f, 0.85f );
	}
}
