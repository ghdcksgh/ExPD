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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.effects.WarnedCells;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.StoneToadSprite;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

import java.util.Arrays;

public class StoneToad extends Mob implements WarnedCells.Source {

	private static final float DEFENSE = 0.40f;
	private static final int TONGUE = 3;
	private static final float REST = 6f;

	//the cells the tongue will hit, nearest first; null while its mouth is shut
	private int[] line = null;
	private boolean tongue = false;

	{
		spriteClass = StoneToadSprite.class;

		HP = HT = 18;
		defenseSkill = 0;
		baseSpeed = 0.5f;

		EXP = 4;
		maxLvl = 10;

		HUNTING = new Hunting(){
			@Override
			public boolean act( boolean enemyInFOV, boolean justAlerted ) {
				if (line != null) return lash();
				if (enemyInFOV && buff( Rest.class ) == null && !isCharmedBy( enemy )
						&& !Dungeon.level.adjacent( pos, enemy.pos )){
					int[] cells = line( enemy.pos );
					if (cells != null){
						enemySeen = true;
						target = enemy.pos;
						line = cells;
						sprite.turnTo( pos, enemy.pos );
						sprite.idle();
						if (sprite.visible || enemy == Dungeon.hero) Dungeon.hero.interrupt();
						spend( TICK );
						return true;
					}
				}
				return super.act( enemyInFOV, justAlerted );
			}
		};
		state = SLEEPING;
	}

	public static class Rest extends FlavourBuff {}

	public boolean mouthOpen(){
		return line != null;
	}

	//the cells in the direction of this one, if it lies straight ahead with nothing in between
	private int[] line( int to ){
		int w = Dungeon.level.width();
		int dx = to % w - pos % w, dy = to / w - pos / w;
		int n = Math.max( Math.abs( dx ), Math.abs( dy ) );
		if (n > TONGUE || dx != 0 && dy != 0 && Math.abs( dx ) != Math.abs( dy )) return null;
		int step = Integer.signum( dx ) + w*Integer.signum( dy );
		int[] cells = new int[TONGUE];
		int k = 0;
		for (int c = pos + step; k < TONGUE && !Dungeon.level.solid[c]; c += step){
			if (k < n-1 && Actor.findChar( c ) != null) return null;
			cells[k++] = c;
		}
		return k < n ? null : Arrays.copyOf( cells, k );
	}

	private boolean lash(){
		int[] cells = line;
		line = null;
		Buff.affect( this, Rest.class, REST + 1 );
		spend( TICK );

		//it stops at the first one in its way
		int end = cells.length - 1;
		for (int i = 0; i < cells.length; i++) if (Actor.findChar( cells[i] ) != null) { end = i; break; }
		final Char hit = Actor.findChar( cells[end] );
		boolean seen = Dungeon.level.heroFOV[pos] || Dungeon.level.heroFOV[cells[end]];
		if (seen) Sample.INSTANCE.play( Assets.Sounds.MISS, 1f, 0.7f );
		if (sprite instanceof StoneToadSprite && sprite.parent != null && seen){
			((StoneToadSprite) sprite).lash( cells[end], new Callback() {
				@Override
				public void call() {
					pull( hit, cells );
					next();
				}
			} );
			return false;
		}
		pull( hit, cells );
		return true;
	}

	private void pull( Char ch, int[] cells ){
		if (ch == null || !ch.isAlive() || ch.alignment == alignment) return;
		tongue = true;
		boolean hit = attack( ch, 1, 0, INFINITE_ACCURACY );
		tongue = false;
		if (!hit || !ch.isAlive() || ch.properties().contains( Property.IMMOVABLE )) return;
		for (int to : cells){
			if (to == ch.pos) break;
			if (!Dungeon.level.passable[to] || Actor.findChar( to ) != null) continue;
			Actor.add( new Pushing( ch, ch.pos, to ) );
			ch.move( to, false );
			break;
		}
		if (ch == Dungeon.hero){
			Dungeon.hero.interrupt();
			Dungeon.observe();
			GameScene.updateFog();
		}
	}

	@Override
	protected boolean act() {
		if (line != null && state != HUNTING){
			line = null;
			sprite.idle();
		}
		return super.act();
	}

	@Override
	public int[] warnedCells() {
		return line;
	}

	@Override
	public boolean strongWarning() {
		return false;
	}

	@Override
	public boolean hitsNext() {
		return true;
	}

	@Override
	public int damageRoll() {
		return tongue ? Random.NormalIntRange( 2, 4 ) : Random.NormalIntRange( 3, 7 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 10;
	}

	@Override
	public int defenseProc( Char enemy, int damage ) {
		return EmptyClothes.lowered( super.defenseProc( enemy, damage ), DEFENSE );
	}

	private static final String LINE = "tongue_line";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		if (line != null) bundle.put( LINE, line );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		line = bundle.contains( LINE ) ? bundle.getIntArray( LINE ) : null;
	}
}
