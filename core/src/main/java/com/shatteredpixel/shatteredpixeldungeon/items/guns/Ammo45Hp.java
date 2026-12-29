package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class Ammo45Hp extends Ammo45 {

	{
		image = ItemSpriteSheet.NEW_GUNS+37;
	}

	@Override public int roubles()       { return 170; }
	@Override public float penetration() { return 13; }
	@Override public float armorDamage() { return 0.19f; }
	@Override public int damage()        { return 12; }
	@Override public float bleeds()      { return 0.45f; }
	@Override public ItemGrade rarity()  { return ItemGrade.values()[1]; }

	@Override public char tip()           { return 'H'; }
}
