package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class Ammo556Hp extends Ammo556 {

	{
		image = ItemSpriteSheet.NEW_GUNS+42;
	}

	@Override public int roubles()       { return 190; }
	@Override public float penetration() { return 7; }
	@Override public float armorDamage() { return 0.3f; }
	@Override public int damage()        { return 15; }
	@Override public float bleeds()      { return 0.45f; }
	@Override public ItemGrade rarity()  { return ItemGrade.values()[1]; }

	@Override public char tip()           { return 'H'; }
}
