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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Dread;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.sprites.BlindMoleSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class BlindMole extends Mob {

	//a step is heard from this far
	public static final int HEARS = 8;
	//turns it listens where the last sound was
	private static final int LISTENS = 3;
	private static final float ALARM = 4f;

	{
		spriteClass = BlindMoleSprite.class;

		HP = HT = 24;
		defenseSkill = 3;

		EXP = 4;
		maxLvl = 10;

		WANDERING = new Wandering(){
			@Override
			public boolean act( boolean enemyInFOV, boolean justAlerted ) {
				if (enemy != null && enemy != Dungeon.hero) return super.act( enemyInFOV, justAlerted );
				if (!knows()) return continueWandering();
				//it turns to the sound: one turn to stop in
				enemySeen = true;
				notice();
				alerted = true;
				state = HUNTING;
				target = Dungeon.hero.pos;
				spend( TICK );
				return true;
			}

			//far enough that it really leaves
			@Override
			protected int randomDestination() {
				int best = -1;
				for (int i = 0; i < 10; i++){
					int c = super.randomDestination();
					if (c != -1 && (best == -1 || Dungeon.level.distance( pos, c ) > Dungeon.level.distance( pos, best ))) best = c;
				}
				return best;
			}
		};

		HUNTING = new Hunting(){
			@Override
			public boolean act( boolean enemyInFOV, boolean justAlerted ) {
				if (enemy != null && enemy != Dungeon.hero) return super.act( enemyInFOV, justAlerted );
				recentlyAttackedBy.clear();
				enemySeen = enemy != null && knows();
				if (enemySeen){
					target = enemy.pos;
					listened = 0;
					if (canAttack( enemy ) && !isCharmedBy( enemy )) return doAttack( enemy );
				}

				int oldPos = pos;
				boolean there = target == -1 || target == pos
						|| Dungeon.level.adjacent( pos, target ) && Actor.findChar( target ) != null;
				if (!there && getCloser( target )){
					spend( 1 / speed() );
					return moveSprite( oldPos, pos );
				}

				listened++;
				if (listened > LISTENS){
					listened = 0;
					sprite.showLost();
					state = WANDERING;
					target = ((Mob.Wandering)WANDERING).randomDestination();
				} else {
					sprite.showInvestigate();
				}
				spend( TICK );
				return true;
			}
		};
		state = WANDERING;
	}

	private int listened = 0;
	//where the hero was on its last turn
	private int heroWas = -1;
	private boolean heard = false;

	public static class Alarm extends FlavourBuff {}

	//does it know this turn where the hero is?
	private boolean knows(){
		return heard || buff( Alarm.class ) != null && Dungeon.hero.isAlive() && Dungeon.level.adjacent( pos, Dungeon.hero.pos );
	}

	@Override
	protected boolean act() {
		Hero h = Dungeon.hero;
		heard = h.isAlive() && !h.flying && heroWas != -1 && heroWas != h.pos && Dungeon.level.distance( pos, h.pos ) <= HEARS;
		heroWas = h.pos;
		return super.act();
	}

	@Override
	protected Char chooseEnemy() {
		Char c = super.chooseEnemy();
		if (buff( Terror.class ) != null || buff( Dread.class ) != null || buff( Amok.class ) != null || alignment != Alignment.ENEMY) return c;
		if (c == Dungeon.hero && !knows()) return null;
		return c == null && knows() ? Dungeon.hero : c;
	}

	@Override
	public void beckon( int cell ) {
		notice();
		if (state == FLEEING || state == PASSIVE) return;
		state = HUNTING;
		target = cell;
		listened = 0;
	}

	//it hears steps in its own way, from much further
	@Override
	public void hearStep( int cell ) { }

	//something landed here
	public static void sound( int cell ){
		for (Mob m : Dungeon.level.mobs.toArray( new Mob[0] )){
			if (m instanceof BlindMole && m.isAlive() && m.state != m.SLEEPING && m.buff( Alarm.class ) == null
					&& Dungeon.level.distance( m.pos, cell ) <= HEARS) m.beckon( cell );
		}
	}

	@Override
	public int defenseProc( Char enemy, int damage ) {
		damage = super.defenseProc( enemy, damage );
		if (enemy != null){
			Buff.prolong( this, Alarm.class, ALARM );
			target = enemy.pos;
			listened = 0;
		}
		return damage;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 4, 9 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 12;
	}

	private static final String LISTENED = "listened", HERO_WAS = "hero_was";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( LISTENED, listened );
		bundle.put( HERO_WAS, heroWas );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		listened = bundle.getInt( LISTENED );
		heroWas = bundle.getInt( HERO_WAS );
	}
}
