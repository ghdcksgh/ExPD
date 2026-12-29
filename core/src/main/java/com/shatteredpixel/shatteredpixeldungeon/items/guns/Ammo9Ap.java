package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class Ammo9Ap extends Ammo9 {

	{
		image = ItemSpriteSheet.AMMO_9_AP;
	}

	@Override
	public int roubles() { return 610; }

	@Override
	public float penetration() { return 30; }

	@Override
	public float armorDamage() { return 0.48f; }

	@Override
	public com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade rarity() { return com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade.JANYEONG; }

	@Override public char tip()           { return 'A'; }
}
