package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class Ammo12Flechette extends Ammo12 {

	{
		image = ItemSpriteSheet.NEW_GUNS+52;
	}

	@Override public int roubles()       { return 620; }
	@Override public float penetration() { return 31; }
	@Override public float armorDamage() { return 0.26f; }
	@Override public int damage()        { return 3; }
	@Override public int pellets()       { return 8; }
	@Override public float circle()      { return 1.1f; }
	@Override public float bleeds()      { return 0.45f; }
	@Override public ItemGrade rarity()  { return ItemGrade.values()[2]; }

	@Override public char tip()           { return 'F'; }
}
