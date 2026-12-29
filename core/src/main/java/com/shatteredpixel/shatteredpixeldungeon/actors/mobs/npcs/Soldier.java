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
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SoldierSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;

public class Soldier extends NPC {

	{
		spriteClass = SoldierSprite.class;
		properties.add( Property.IMMOVABLE );
	}

	private static final int LINES = 2;
	private int said = 0;

	//how far off he calls out: far, but still on a phone's screen
	private static final int CALL_DIST = 8;
	private boolean called = false;

	@Override
	public int defenseSkill( Char enemy ) {
		return INFINITE_EVASION;
	}

	@Override
	public void damage( int dmg, Object src ) {
	}

	@Override
	public boolean add( Buff buff ) {
		return false;
	}

	@Override
	public boolean reset() {
		return true;
	}

	@Override
	protected Char chooseEnemy() {
		return null;
	}

	@Override
	protected boolean act() {
		if (!called && canCall( this ) && nearest()) {
			for (Mob m : Dungeon.level.mobs) if (m instanceof Soldier) ((Soldier) m).called = true;
			sprite.turnTo( pos, Dungeon.hero.pos );
			speak( Messages.get( this, "spot" ) );
		}
		return super.act();
	}

	private static boolean canCall( Soldier s ){
		return s.sprite != null && Dungeon.hero != null && Dungeon.hero.isAlive() && Dungeon.level.heroFOV[s.pos]
				&& Dungeon.level.distance( s.pos, Dungeon.hero.pos ) <= CALL_DIST;
	}

	//only the nearer soldier speaks, so that the two do not talk over each other
	private boolean nearest(){
		float mine = Dungeon.level.trueDistance( pos, Dungeon.hero.pos );
		for (Mob m : Dungeon.level.mobs) {
			if (m != this && m instanceof Soldier && canCall( (Soldier) m )
					&& Dungeon.level.trueDistance( m.pos, Dungeon.hero.pos ) < mine) return false;
		}
		return true;
	}

	private void speak( String line ){
		sprite.showStatus( CharSprite.NEUTRAL, line );
		GLog.i( Messages.get( this, "says", line ) );
	}

	@Override
	public boolean interact( Char c ) {
		sprite.turnTo( pos, c.pos );
		if (c != Dungeon.hero) return true;
		String line = Messages.get( this, "line_" + (said % LINES) );
		said++;
		speak( line );
		return true;
	}

	private static final String SAID = "said";
	private static final String CALLED = "called";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( SAID, said );
		bundle.put( CALLED, called );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		said = bundle.getInt( SAID );
		called = bundle.getBoolean( CALLED );
	}
}
