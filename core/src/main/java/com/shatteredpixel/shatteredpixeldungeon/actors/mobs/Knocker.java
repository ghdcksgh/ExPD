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
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.WarnedCells;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.KnockerSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class Knocker extends Mob implements WarnedCells.Source {

	//how far it feels footsteps through the rock
	private static final int FEELS = 9;
	//turns in the rock before it knocks again
	private static final int REST = 6;
	//cells of rock it passes per turn
	private static final float IN_ROCK = 2f;

	private boolean inRock = true;
	//the cell it will strike, while it knocks
	private int[] aim = null;
	private int rest = 0;
	//turns left outside
	private int outside = 0;
	//where in the rock it came out
	private int home = -1;
	//a cell it goes to because of a noise, or just so
	private int goal = -1;
	private boolean told = false;

	{
		spriteClass = KnockerSprite.class;

		HP = HT = 16;
		defenseSkill = 12;
		flying = true;

		EXP = 5;
		maxLvl = 12;

		alignment = Alignment.NEUTRAL; //in the rock nobody counts it as an enemy in sight

		properties.add( Property.INORGANIC );

		//whatever it is up to, it does it in its own way
		HUNTING = new Hunting(){
			@Override
			public boolean act( boolean enemyInFOV, boolean justAlerted ) { return turn(); }
		};
		WANDERING = new Wandering(){
			@Override
			public boolean act( boolean enemyInFOV, boolean justAlerted ) { return turn(); }
		};
		INVESTIGATING = new Investigating(){
			@Override
			public boolean act( boolean enemyInFOV, boolean justAlerted ) { return turn(); }
		};
		FLEEING = new Fleeing(){
			@Override
			public boolean act( boolean enemyInFOV, boolean justAlerted ) { return turn(); }
		};
		state = WANDERING;
	}

	@Override
	public boolean hidden() {
		return inRock;
	}

	public boolean knocking(){
		return inRock && aim != null;
	}

	public static boolean isRock( Level level, int cell ){
		int w = level.width(), x = cell % w, y = cell / w;
		return x > 0 && y > 0 && x < w-1 && y < level.height()-1 && level.map[cell] == Terrain.WALL;
	}

	private static boolean[] rock(){
		boolean[] r = new boolean[Dungeon.level.length()];
		for (int c = 0; c < r.length; c++) r[c] = isRock( Dungeon.level, c );
		return r;
	}

	private boolean turn(){
		if (!inRock) return outside();
		if (aim != null) return strike();
		if (rest > 0) rest--;

		Hero h = Dungeon.hero;
		boolean feels = h.isAlive() && h.invisible <= 0 && Dungeon.level.distance( pos, h.pos ) <= FEELS;
		boolean[] rock = rock();
		PathFinder.buildDistanceMap( pos, rock );
		int[] steps = PathFinder.distance.clone();

		if (feels){
			goal = h.pos;
			//the nearest rock right beside the hero that it could leap out of
			int best = -1;
			for (int o : PathFinder.NEIGHBOURS4){
				int c = h.pos + o;
				if (rock[c] && steps[c] != Integer.MAX_VALUE && (best == -1 || steps[c] < steps[best]) && !taken( c ) && wayOut( c, h.pos ) != -1) best = c;
			}
			if (best == pos) return rest > 0 ? stay() : knock( h );
			if (best != -1) return creep( best, rock );
		}

		//as close to its goal as the rock lets it
		if (goal == -1) goal = Random.Int( Dungeon.level.length() );
		int best = pos;
		for (int c = 0; c < rock.length; c++){
			if (steps[c] != Integer.MAX_VALUE && Dungeon.level.trueDistance( c, goal ) < Dungeon.level.trueDistance( best, goal )) best = c;
		}
		if (best != pos) return creep( best, rock );
		goal = -1;
		return stay();
	}

	private boolean stay(){
		spend( TICK );
		return true;
	}

	private boolean creep( int to, boolean[] rock ){
		int step = PathFinder.getStep( pos, to, rock );
		if (step != -1){
			pos = step;
			if (sprite != null) sprite.place( pos );
		}
		spend( TICK / IN_ROCK );
		return true;
	}

	//another one in this rock already?
	private boolean taken( int cell ){
		for (Mob m : Dungeon.level.mobs) if (m != this && m instanceof Knocker && m.pos == cell) return true;
		return false;
	}

	//a free cell beside this rock from which it reaches the other one
	private int wayOut( int from, int cell ){
		ArrayList<Integer> out = new ArrayList<>();
		for (int o : PathFinder.NEIGHBOURS8){
			int c = from + o;
			if (c != cell && Dungeon.level.adjacent( c, cell ) && Dungeon.level.passable[c] && Actor.findChar( c ) == null) out.add( c );
		}
		return out.isEmpty() ? -1 : Random.element( out );
	}

	private boolean knock( Hero h ){
		aim = new int[]{ h.pos };
		if (sprite instanceof KnockerSprite) ((KnockerSprite) sprite).knock();
		Sample.INSTANCE.play( Assets.Sounds.MINE, 0.6f, 1.3f );
		Sample.INSTANCE.playDelayed( Assets.Sounds.MINE, 0.3f, 0.6f, 1.3f );
		if (!told) GLog.w( Messages.get( this, "knock" ) );
		told = true;
		h.interrupt();
		return stay();
	}

	private boolean strike(){
		final int cell = aim[0];
		final int from = pos, to = wayOut( from, cell );
		aim = null;
		rest = REST;
		if (to == -1) return stay(); //no room left to leap into

		inRock = false;
		alignment = Alignment.ENEMY;
		home = from;
		outside = 1;
		pos = to;
		Dungeon.level.occupyCell( this );
		Dungeon.level.updateFieldOfView( this, fieldOfView );
		Dungeon.hero.interrupt();
		spend( attackDelay() );

		if (sprite instanceof KnockerSprite && sprite.parent != null && (Dungeon.level.heroFOV[from] || Dungeon.level.heroFOV[to])){
			((KnockerSprite) sprite).leap( from, to, cell, new Callback() {
				@Override
				public void call() {
					hit( cell );
					next();
				}
			} );
			return false;
		}
		if (sprite != null) sprite.place( to );
		hit( cell );
		return true;
	}

	private void hit( int cell ){
		Char ch = Actor.findChar( cell );
		if (ch != null && ch.alignment == Alignment.ALLY){
			enemy = ch;
			enemySeen = true;
			attack( ch );
			return;
		}
		//into the ground
		enemySeen = false;
		if (Dungeon.level.heroFOV[cell]){
			Sample.INSTANCE.play( Assets.Sounds.MINE );
			CellEmitter.bottom( cell ).burst( Speck.factory( Speck.ROCK ), 3 );
		}
	}

	private boolean outside(){
		if (outside > 0){
			outside--;
			return stay();
		}
		if (rooted) return stay();
		int in = -1;
		for (int o : PathFinder.NEIGHBOURS8){
			int c = pos + o;
			if (isRock( Dungeon.level, c ) && !taken( c ) && (in == -1 || c == home)) in = c;
		}
		if (in == -1) return walkToRock();

		int from = pos;
		pos = in;
		inRock = true;
		alignment = Alignment.NEUTRAL;
		enemy = null;
		rest = REST;
		spend( TICK );
		if (sprite instanceof KnockerSprite && sprite.parent != null && Dungeon.level.heroFOV[from]){
			((KnockerSprite) sprite).dive( from, in, new Callback() {
				@Override
				public void call() {
					next();
				}
			} );
			return false;
		}
		if (sprite != null) sprite.place( in );
		return true;
	}

	//it was pushed away from the walls
	private boolean walkToRock(){
		PathFinder.buildDistanceMap( pos, Dungeon.level.passable );
		int best = -1;
		for (int c = 0; c < Dungeon.level.length(); c++){
			if (PathFinder.distance[c] == Integer.MAX_VALUE || c == pos || (best != -1 && PathFinder.distance[c] >= PathFinder.distance[best])) continue;
			for (int o : PathFinder.NEIGHBOURS8) if (isRock( Dungeon.level, c + o )) { best = c; break; }
		}
		int from = pos;
		if (best != -1 && getCloser( best )){
			spend( 1 / speed() );
			return moveSprite( from, pos );
		}
		return stay();
	}

	@Override
	public void beckon( int cell ) {
		goal = cell;
	}

	@Override
	public int[] warnedCells() {
		return aim;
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
		return Random.NormalIntRange( 4, 8 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 14;
	}

	private static final String IN_ROCK_NOW = "in_rock", AIM = "aim", RESTS = "rests", OUTSIDE = "outside", HOME = "home", GOAL = "goal", TOLD = "told";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( IN_ROCK_NOW, inRock );
		if (aim != null) bundle.put( AIM, aim );
		bundle.put( RESTS, rest );
		bundle.put( OUTSIDE, outside );
		bundle.put( HOME, home );
		bundle.put( GOAL, goal );
		bundle.put( TOLD, told );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		inRock = bundle.getBoolean( IN_ROCK_NOW );
		alignment = inRock ? Alignment.NEUTRAL : Alignment.ENEMY;
		aim = bundle.contains( AIM ) ? bundle.getIntArray( AIM ) : null;
		rest = bundle.getInt( RESTS );
		outside = bundle.getInt( OUTSIDE );
		home = bundle.getInt( HOME );
		goal = bundle.getInt( GOAL );
		told = bundle.getBoolean( TOLD );
	}
}
