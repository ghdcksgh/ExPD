/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.EchoSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class Echo extends Mob {

	private static final float DEFENSE = 0.10f;
	private static final int HOLDS = 15;

	private int held = 0;
	//whose outline it has: the sheet and the row in it; null while it is hazy
	private String sheet = null;
	private int row = 0;

	{
		spriteClass = EchoSprite.class;

		HP = HT = 28;
		defenseSkill = 6;

		EXP = 6;
		maxLvl = 12;

		properties.add( Property.INORGANIC );
	}

	public int held(){
		return held;
	}

	public String sheet(){
		return sheet;
	}

	public int row(){
		return row;
	}

	@Override
	public void damage( int dmg, Object src ) {
		int before = HP + shielding();
		super.damage( dmg, src );
		int lost = before - HP - shielding();
		if (!isAlive() || lost <= 0) return;

		//a blow, a shot or a spell; not what burns or poisons it
		boolean hero = src == Dungeon.hero || !(src instanceof Actor) && !(src instanceof Trap);
		if (!hero && !(src instanceof Char)) return;
		held = Math.min( HOLDS, lost );
		if (hero){
			row = Dungeon.hero.tier();
			sheet = Dungeon.hero.heroClass.spritesheet();
		}
	}

	@Override
	public boolean attack( Char enemy, float dmgMulti, float dmgBonus, float accMulti ) {
		boolean hit = super.attack( enemy, dmgMulti, dmgBonus, accMulti );
		if (hit) held = 0;
		return hit;
	}

	@Override
	public int defenseProc( Char enemy, int damage ) {
		return EmptyClothes.lowered( super.defenseProc( enemy, damage ), DEFENSE );
	}

	@Override
	public int damageRoll() {
		return held > 0 ? held : Random.NormalIntRange( 3, 6 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 13;
	}

	@Override
	public String description() {
		return held > 0 ? super.description() + "\n\n" + Messages.get( this, "holds", held ) : super.description();
	}

	private static final String HELD = "held", SHEET = "sheet", ROW = "row";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( HELD, held );
		bundle.put( ROW, row );
		if (sheet != null) bundle.put( SHEET, sheet );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		held = bundle.getInt( HELD );
		row = bundle.getInt( ROW );
		sheet = bundle.contains( SHEET ) ? bundle.getString( SHEET ) : null;
	}
}
