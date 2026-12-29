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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.WarnedCells;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Chasm;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.LightDropSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.Arrays;

public class LightDrop extends Mob implements WarnedCells.Source {

	//the cells the burst will reach; null until it swells
	private int[] around = null;
	private boolean burst = false;

	{
		spriteClass = LightDropSprite.class;

		HP = HT = 6;
		defenseSkill = 5;
		baseSpeed = 0.5f;
		flying = true;

		EXP = 2;
		maxLvl = 12;

		properties.add( Property.INORGANIC );

		HUNTING = new Hunting(){
			@Override
			public boolean act( boolean enemyInFOV, boolean justAlerted ) {
				if (around != null) return burst();
				if (enemyInFOV && !isCharmedBy( enemy ) && canAttack( enemy )){
					enemySeen = true;
					target = enemy.pos;
					around = cells();
					sprite.idle();
					if (sprite.visible || enemy == Dungeon.hero) Dungeon.hero.interrupt();
					spend( TICK );
					return true;
				}
				return super.act( enemyInFOV, justAlerted );
			}
		};
	}

	public boolean bursting(){
		return burst;
	}

	public boolean swollen(){
		return around != null;
	}

	private int[] cells(){
		int[] c = new int[9];
		int n = 0;
		for (int o : PathFinder.NEIGHBOURS9) if (!Dungeon.level.solid[pos + o]) c[n++] = pos + o;
		return Arrays.copyOf( c, n );
	}

	@Override
	protected boolean act() {
		//once it has swollen nothing but being held still keeps it from bursting
		if (around != null && state != HUNTING) state = HUNTING;
		return super.act();
	}

	private boolean burst(){
		spend( TICK );
		EXP = 0; //nobody killed it
		burst = true;
		die( this );
		int[] cells = cells();
		if (Dungeon.level.heroFOV[pos]) Sample.INSTANCE.play( Assets.Sounds.BLAST, 0.5f, 1.6f );
		for (int c : cells){
			Char ch = Actor.findChar( c );
			if (ch == null || ch == this || !ch.isAlive()) continue;
			ch.damage( Math.max( 0, Random.NormalIntRange( 5, 9 ) - ch.drRoll() ), this );
			if (ch == Dungeon.hero){
				Dungeon.hero.interrupt();
				if (!ch.isAlive()){
					Dungeon.fail( this );
					GLog.n( Messages.capitalize( Messages.get( Char.class, "kill", name() ) ) );
				}
			}
		}
		return true;
	}

	@Override
	public int[] warnedCells() {
		return around;
	}

	@Override
	public boolean strongWarning() {
		return false;
	}

	@Override
	public boolean hitsNext() {
		return true;
	}

	private static final String AROUND = "around";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		if (around != null) bundle.put( AROUND, around );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		around = bundle.contains( AROUND ) ? bundle.getIntArray( AROUND ) : null;
	}
}
