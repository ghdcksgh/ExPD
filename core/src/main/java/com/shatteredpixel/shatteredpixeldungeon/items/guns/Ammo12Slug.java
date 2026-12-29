package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class Ammo12Slug extends Ammo12 {

	{
		image = ItemSpriteSheet.NEW_GUNS+51;
	}

	@Override public int roubles()       { return 260; }
	@Override public float penetration() { return 15; }
	@Override public float armorDamage() { return 0.55f; }
	@Override public int damage()        { return 21; }
	@Override public int pellets()       { return 1; }
	@Override public float circle()      { return 0.35f; }
	@Override public float bleeds()      { return 0.4f; }
	@Override public ItemGrade rarity()  { return ItemGrade.values()[1]; }

	@Override public char tip()           { return 'S'; }
}
