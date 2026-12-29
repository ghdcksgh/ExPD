/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2025 Evan Debenham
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

package com.shatteredpixel.shatteredpixeldungeon.actors;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Headset;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.utils.PathFinder;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;

public class SoundCloud {

	public static final int STEP = 0, HEAVY = 1, CLICK = 2, RELOAD = 3, STARTLE = 4, SHOT = 5, SURGERY = 6, PIN = 7, GROAN = 8;
	private static final int[] RANGE = { 3, 5, 4, 5, 6, 30, 3, 9, 5 };
	private static final int PIN_LEVEL = 3;
	private static final String[] LEVEL_KEY = { "very_low", "low", "normal", "high", "very_high", "deafening" };
	private static final int[] LEVEL_COLOR = { 0xFFCCCCFF, 0xFFCCBBFF, 0xFFFFCC66, 0xFFFF9955, 0xFFFF5555, 0xFFFF3333 };

	//the noise level of a kind of sound, by how far it carries: very low (2) to very high (6), deafening past that
	public static int level( int kind ){
		if (kind == PIN) return PIN_LEVEL;
		return Math.max( 0, Math.min( LEVEL_KEY.length - 1, RANGE[kind] - 2 ) );
	}
	public static final float LIFE = 6f, GROW = 0.5f;
	//a sound heard again within this many turns is the same sound going on
	private static final float QUIET = 2f;
	//how big a cloud starts: SIZE cells across its radius, plus a cell for every FAR_SPREAD steps the sound came; its
	// centre is anywhere up to OFF_CENTER of that radius from the real cell
	private static final float SIZE = 2.5f, FAR_SPREAD = 4f, OFF_CENTER = 0.75f;

	public static class Cloud {
		public int source, center, kind;
		public float size, born;
		//(marked) only then it is on the floor to be seen
		public boolean shown = true;

		public float age(){
			return Actor.now() - born;
		}

		public float radius(){
			return size + GROW * age();
		}

		public boolean holds( int cell ){
			int w = Dungeon.level.width();
			float dx = cell % w - center % w, dy = cell / w - center / w;
			return dx * dx + dy * dy <= radius() * radius();
		}
	}

	public static final ArrayList<Cloud> clouds = new ArrayList<>();

	public static synchronized void clear(){
		clouds.clear();
	}

	//`ch` made a sound of this kind where it stands
	public static synchronized void heard( Char ch, int kind ){
		Hero hero = Dungeon.hero;
		Level l = Dungeon.level;
		if (hero == null || l == null || !hero.isAlive() || ch == hero) return;
		Cloud old = find( ch.id() );
		if (l.heroFOV[ch.pos]){
			//seen: no guessing needed
			if (old != null){
				clouds.remove( old );
				Tactics.changed();
			}
			return;
		}
		int d = steps( ch.pos, hero.pos, reach( kind, hero ) );
		if (d < 0) return;

		//new: no cloud for it yet, another kind of sound, or it had gone quiet for a while
		boolean fresh = old == null || old.kind != kind || old.age() > QUIET;
		if (fresh && hero.holdOn > 0) hero.interrupt();
		Cloud c = old != null ? old : new Cloud();
		if (old == null) clouds.add( c );
		c.source = ch.id();
		c.kind = kind;
		//a gunshot (its flash, the line of the round) gives itself away better than steps: a tighter cloud
		float size = kind == SHOT ? 1.5f + d / 8f : SIZE + d / FAR_SPREAD;
		//a headset tells better where a quiet sound is
		if (amplified( kind )) size *= tighter( hero );
		c.shown = marked( kind, d, hero );
		if (!fresh && old.holds( ch.pos )){
			//still inside the cloud it made: the cloud stays put (it does not follow the steps), only kept from fading
			int w = l.width();
			float off = (float)Math.hypot( ch.pos % w - c.center % w, ch.pos / w - c.center / w );
			c.size = Math.max( Math.max( c.size, size ), off + 0.5f );
		} else {
			c.size = size;
			c.center = near( ch.pos, size * OFF_CENTER );
		}
		c.born = Actor.now();
		Tactics.changed();

		if (fresh && !c.shown){
			hero.interrupt();
		} else if (fresh){
			hero.interrupt();
			PointF p = DungeonTilemap.tileCenterToWorld( c.center );
			FloatingText.show( p.x, p.y - 6, c.center, Messages.get( SoundCloud.class, LEVEL_KEY[level( kind )] ), LEVEL_COLOR[level( kind )] );
		}
	}

	//the clouds still worth drawing: not too old, their enemy alive and still unseen
	public static synchronized ArrayList<Cloud> live(){
		boolean changed = false;
		for (Cloud c : clouds.toArray( new Cloud[0] )){
			Actor a = Actor.findById( c.source );
			boolean gone = c.age() > LIFE || !(a instanceof Char) || !((Char) a).isAlive()
					|| Dungeon.level.heroFOV[((Char) a).pos]
					|| (a instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GunnerDummy
						&& Tactics.leanSees( (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GunnerDummy) a, Dungeon.hero.pos ));
			if (gone){
				clouds.remove( c );
				changed = true;
			}
		}
		if (changed) Tactics.changed();
		ArrayList<Cloud> seen = new ArrayList<>();
		for (Cloud c : clouds) if (c.shown) seen.add( c );
		return seen;
	}

	public static boolean marked( int kind, int steps, Hero hero ){
		if (Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.StreetAfterLevel || Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.BacklaneLevel || Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.PrintlaneLevel) return true;
		com.shatteredpixel.shatteredpixeldungeon.items.guns.TestHeadset.Kind on = Headset.of( hero );
		return on != null && level( kind ) - (steps * 2 > reach( kind, hero ) ? 1 : 0) >= on.marks;
	}

	//does the hero hear what ch does, whether he sees it or not
	public static boolean audible( Char ch, int kind ){
		Hero hero = Dungeon.hero;
		int r = reach( kind, hero );
		return Dungeon.level.distance( ch.pos, hero.pos ) <= r && !Dungeon.level.apart( ch.pos ) && (Dungeon.level.heroFOV[ch.pos] || steps( ch.pos, hero.pos, r ) >= 0);
	}

	//how far a sound of this kind carries to `listener`, in steps round walls (farther with a headset on)
	public static int reach( int kind, Char listener ){
		//(a grenade went off beside him)
		if (com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Deafened.on( listener )) return RANGE[kind] > 8 ? RANGE[kind] / 2 : 0;
		int tried = com.shatteredpixel.shatteredpixeldungeon.levels.Trial.hears( kind, listener );
		if (tried > 0) return tried;
		//(a stunned head hears less far: Concussion)
		com.shatteredpixel.shatteredpixeldungeon.items.guns.TestHeadset.Kind on = amplified( kind ) ? Headset.of( listener ) : null;
		return (Sky.now() == Sky.RAIN && RANGE[kind] > 2 ? -1 : 0) + (on == null ? RANGE[kind] : Math.max( RANGE[kind] + 1, Math.round( RANGE[kind] * on.reach ) ))
				//(a can of coffee: every sound a cell farther)
				+ (listener != null && listener.buff( com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Caffeine.class ) != null
					? com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Caffeine.HEARS : 0)
				- (com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Concussion.on( listener )
					? com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Concussion.HEAR_LOSS : 0);
	}

	private static final int LOUDEST_AMPLIFIED = 5;

	public static boolean amplified( int kind ){
		return RANGE[kind] <= LOUDEST_AMPLIFIED || kind == PIN;
	}

	private static final float OFF_BY = 5f;

	public static int rough( int at, Char listener ){ return rough( at, listener, OFF_BY ); }

	private static final float BY_NIGHT = 8f, HIDDEN = 4f, MUFFLED = 3f, AGAIN = 0.75f, SAME_PLACE = 40f;
	private static final int MOST_AGAIN = 5;
	private static final float TRACED = 1000f;
	private static int shotAt = -1, again = 0;
	private static float shotTime = 0;

	//he fires, once for each turn of it
	public static void fires( int at ){
		float now = Actor.now();
		if (at != shotAt || now < shotTime || now - shotTime > SAME_PLACE) again = 0;
		else if (now > shotTime) again = Math.min( MOST_AGAIN, again + 1 );
		shotAt = at;
		shotTime = now;
	}

	public static int roughShot( int at, Char listener ){ return rough( at, listener, offBy( com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero.belongings.gunInHand() ) ); }

	//a cell off for so many between them
	public static float offBy( com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun gun ){
		if (gun != null && gun.round() != null && gun.round().traced()) return TRACED;
		com.shatteredpixel.shatteredpixeldungeon.items.guns.GunPart p = gun == null ? null : gun.part( com.shatteredpixel.shatteredpixeldungeon.items.guns.GunPart.MUZZLE );
		float by = p != null && p.kind().suppressor() ? MUFFLED : p != null && p.kind().hider() ? HIDDEN : Sky.now() == Sky.NIGHT ? BY_NIGHT : OFF_BY;
		return shotAt == com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero.pos ? by / (float) Math.pow( AGAIN, again ) : by;
	}

	private static int rough( int at, Char listener, float by ){
		Level l = Dungeon.level;
		int w = l.width();
		float off = Math.max( 1f, l.trueDistance( at, listener.pos ) / by ) * tighter( listener );
		if (off < 1f) off = 1f;
		ArrayList<Integer> options = new ArrayList<>();
		int r = (int)Math.ceil( off );
		for (int dy = -r; dy <= r; dy++) for (int dx = -r; dx <= r; dx++){
			int x = at % w + dx, y = at / w + dy, c = x + w * y;
			if (dx * dx + dy * dy > off * off || x < 0 || y < 0 || x >= w || y >= l.height()) continue;
			if (c == at || l.passable[c] && !Tactics.los( listener.pos, c )) options.add( c );
		}
		return Random.element( options );
	}

	//how much tighter the cloud of a quiet sound is to one wearing a headset of this tier (where it is, better told)
	public static float tighter( Char listener ){
		com.shatteredpixel.shatteredpixeldungeon.items.guns.TestHeadset.Kind on = Headset.of( listener );
		return on == null ? 1f : on.tight;
	}

	//does the hero hear this one now (a cloud for it on the floor)
	public static synchronized boolean hears( Char ch ){
		return find( ch.id() ) != null;
	}

	public static int color( Cloud c ){
		return LEVEL_COLOR[level( c.kind )];
	}

	private static Cloud find( int source ){
		for (Cloud c : clouds) if (c.source == source) return c;
		return null;
	}

	//any open cell within `reach` of the real one, for the cloud's centre: the cloud holds the real cell, but where in
	// the cloud it is cannot be told (not the middle more than the edge)
	private static int near( int cell, float reach ){
		Level l = Dungeon.level;
		int w = l.width();
		ArrayList<Integer> options = new ArrayList<>();
		int r = (int)Math.ceil( reach );
		for (int dy = -r; dy <= r; dy++) for (int dx = -r; dx <= r; dx++){
			if (dx * dx + dy * dy > reach * reach) continue;
			int x = cell % w + dx, y = cell / w + dy;
			if (x < 0 || y < 0 || x >= w || y >= l.height()) continue;
			int c = x + w * y;
			if (!l.losBlocking[c]) options.add( c );
		}
		return options.isEmpty() ? cell : Random.element( options );
	}

	//steps a sound takes from `from` to `to` going round walls, or -1 if farther than `limit`
	public static int steps( int from, int to, int limit ){
		return flood( from, to, limit );
	}

	//used again and again, the cells touched wiped after each use: a map's worth of numbers anew for every sound was too much on a big map
	private static int[] dist = new int[0], queue = new int[0];

	private static void ready( int length ){
		if (dist.length == length) return;
		dist = new int[length];
		Arrays.fill( dist, -1 );
		queue = new int[length];
	}

	//(stops early once it has got to `to`)
	private static synchronized int flood( int from, int to, int limit ){
		Level l = Dungeon.level;
		ready( l.length() );
		int head = 0, tail = 0;
		dist[from] = 0;
		queue[tail++] = from;
		while (head < tail){
			int c = queue[head++];
			if (c == to) break;
			if (dist[c] >= limit) continue;
			for (int n : PathFinder.NEIGHBOURS8){
				int next = c + n;
				if (next < 0 || next >= l.length() || dist[next] != -1 || l.muffles( next )) continue;
				dist[next] = dist[c] + 1;
				queue[tail++] = next;
			}
		}
		int steps = dist[to];
		for (int i = 0; i < tail; i++) dist[queue[i]] = -1;
		return steps;
	}

	public static synchronized boolean[] circle( int from, int limit ){
		Level l = Dungeon.level;
		int most = 2 * limit + 1;
		ready( l.length() );
		dist[from] = 0;
		boolean[] heard = new boolean[l.length()];
		//in half cells, nearest first
		ArrayList<ArrayList<Integer>> at = new ArrayList<>();
		for (int d = 0; d <= most; d++) at.add( new ArrayList<Integer>() );
		at.get( 0 ).add( from );
		int w = l.width();
		for (int d = 0; d <= most; d++){
			for (int k = 0; k < at.get( d ).size(); k++){
				int c = at.get( d ).get( k );
				if (heard[c]) continue;
				heard[c] = true;
				for (int n : PathFinder.NEIGHBOURS8){
					int next = c + n;
					if (next < 0 || next >= l.length() || l.muffles( next ) || Math.abs( next % w - c % w ) > 1) continue;
					int far = d + (next % w != c % w && next / w != c / w ? 3 : 2);
					if (far > most || dist[next] >= 0 && far >= dist[next]) continue;
					dist[next] = far;
					at.get( far ).add( next );
				}
			}
		}
		for (ArrayList<Integer> cells : at) for (int c : cells) dist[c] = -1;
		return heard;
	}
}
