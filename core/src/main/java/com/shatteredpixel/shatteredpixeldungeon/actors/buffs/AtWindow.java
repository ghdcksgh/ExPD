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
package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.Tactics;
import com.shatteredpixel.shatteredpixeldungeon.levels.BayLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;

public class AtWindow extends Buff {

	//metres: from one floor to the next, his eye above his floor, the sill, how far before his eye its outer edge is; someone standing in the street, low cover, a garden wall
	public static final float STOREY = 3f, EYE = 1.6f, SILL = 1f, EDGE = 0.5f, TALL = 1.7f, LOW = 1f, GARDEN = 2f;
	//how much of someone has to show for him to be seen (a third: head and shoulders)
	private static final float SHOWS = 1f / 3;
	//the highest that what is hidden of him may reach
	private static final float HIDDEN = TALL * (1f - SHOWS);

	//which floor it is on
	private int no = 2;

	private float up(){ return STOREY * (no - 1); }
	private float eye(){ return up() + EYE; }

	//the lowest he sees `d` cells off, over an edge `h` high that is `e` cells off
	private float lowest( float d, float h, float e ){
		float y = eye();
		return e >= d ? 0 : Math.max( 0, y - (y - h) * d / e );
	}

	//cells before the house in which nobody is seen from a window on that floor
	public static int blind( int no ){
		return no <= 2 ? 1 : no <= 5 ? 2 : 3;
	}

	//how fast the line over the sill comes down (metres a cell)
	private float fall(){
		return (eye() - HIDDEN) / (blind( no ) + 1);
	}

	public static int higher( Char ch ){
		AtWindow w = of( ch );
		return w == null ? 0 : Math.min( 4, Math.round( (w.no - 1) * 4 / 27f ) );
	}

	//cells before the house (0: in the line of its wall)
	public int ahead( int cell ){
		int w = Dungeon.level.width(), dx = cell % w - at % w, dy = cell / w - at / w;
		return out == 1 ? dx : out == -1 ? -dx : out == w ? dy : -dy;
	}

	public static float flat( int a, int b ){
		int w = Dungeon.level.width();
		return (float) Math.hypot( a % w - b % w, a / w - b / w );
	}

	//leaning out he looks along the wall of the house: so far beside the window it is not in his way
	private static final int ALONG = 6;

	private boolean along( int c ){
		return ahead( c ) == 0 && flat( at, c ) <= ALONG;
	}

	//what stands out there higher than a man but lower than a house, and is looked over from up here like a garden wall: barriers, vehicles, tents (metres). 0: it is none
	private static final java.util.HashMap<String, Float> LOOKED_OVER = new java.util.HashMap<>();
	static {
		for (String s : new String[]{ "wire_barrier", "barbed_wire", "blast_wall", "wire_fence" }) LOOKED_OVER.put( s, GARDEN );
		for (String s : new String[]{ "ambulance", "army_truck", "med_tent", "truck", "container", "bus", "coach", "tram", "wagon", "loco", "tank_truck", "open_container", "reach_stacker", "container_truck" }) LOOKED_OVER.put( s, 3f );
	}

	public static float high( int c ){
		Level l = Dungeon.level;
		if (l.headWall( c )) return GARDEN;
		if (!l.losBlocking[c] || !(l instanceof BayLevel) || under( c )) return 0;
		Float f = LOOKED_OVER.get( l.thingAt( c ) );
		return f == null ? 0 : f;
	}

	public static boolean clears( int a, int b, int c ){
		if (ALL.isEmpty()) return false;
		AtWindow w = at( a ), v = at( b );
		if (w != null && w.along( c ) || v != null && v.along( c )) return true;
		if (w == null) w = v;
		float high = w == null ? 0 : high( c );
		if (high == 0) return false;
		int other = w.at == a ? b : a;
		//(past the one aimed at the round is down already)
		if (high >= w.eye() || flat( w.at, c ) >= flat( w.at, other )) return false;
		AtWindow o = at( other );
		if (o != null){
			float k = flat( w.at, c ) / flat( w.at, other );
			return w.eye() + (o.eye() - w.eye()) * k > high;
		}
		return w.lowest( flat( w.at, other ), high, flat( w.at, c ) ) <= HIDDEN;
	}

	public static boolean roof( int a, int b, int c ){
		if (!under( c )) return false;
		AtWindow w = at( a ), v = at( b );
		return !(w != null && w.along( c ) || v != null && v.along( c ));
	}

	//how much of someone in `target` (metres, from the ground up) is hidden from him, and by what (hiddenBy): his own sill, low cover right before him, a garden wall on the way
	public static int hiddenBy = -1;

	public float hidden( int target, int cover ){
		hiddenBy = -1;
		Level l = Dungeon.level;
		float d = flat( at, target ), most = 0.1f;
		int ahead = ahead( target );
		float sill = ahead <= 0 ? TALL : Math.max( 0, eye() - fall() * d );
		if (sill > most){
			most = sill;
			hiddenBy = at;
		}
		if (cover >= 0){
			float low = lowest( d, LOW, d - EDGE );
			if (low > most){
				most = low;
				hiddenBy = cover;
			}
		}
		int w = l.width();
		for (int s = 1; s < d; s++){
			int c = Math.round( at % w + (target % w - at % w) * s / d ) + w * Math.round( at / w + (target / w - at / w) * s / d );
			float high = c == at || c == target ? 0 : high( c );
			if (high == 0) continue;
			float wall = lowest( d, high, flat( at, c ) );
			if (wall > most){
				most = wall;
				hiddenBy = c;
			}
		}
		return hiddenBy == -1 ? 0 : most;
	}

	//the cell in the room he came from, the one in the wall, one step outward
	private int inside = -1, at = -1, out = 0;

	//those at a window now
	private static final ArrayList<AtWindow> ALL = new ArrayList<>();

	@Override
	public synchronized boolean attachTo( Char ch ) {
		if (!super.attachTo( ch )) return false;
		synchronized (ALL){
			ALL.removeIf( w -> w == this || !w.stands() );
			ALL.add( this );
		}
		return true;
	}

	@Override
	public void detach() {
		synchronized (ALL){
			ALL.remove( this );
		}
		super.detach();
	}

	private boolean stands(){
		return target != null && target.isAlive() && target.pos == at && (target == Dungeon.hero || Dungeon.level != null && Dungeon.level.mobs.contains( target ));
	}

	//(put somewhere else meanwhile: no longer at it)
	@Override
	public boolean act() {
		if (target.pos != at) detach();
		else spend( TICK );
		return true;
	}

	public static AtWindow of( Char ch ){
		if (ch == null || ALL.isEmpty()) return null;
		synchronized (ALL){
			for (AtWindow w : ALL) if (w.target == ch) return w.stands() ? w : null;
		}
		return null;
	}

	//whoever stands at the window over this cell
	public static AtWindow at( int cell ){
		if (ALL.isEmpty()) return null;
		synchronized (ALL){
			for (AtWindow w : ALL) if (w.at == cell && w.stands()) return w;
		}
		return null;
	}

	public int inside(){ return inside; }
	public int out(){ return out; }

	//can the two not see each other because of the window itself
	public static boolean blocks( int a, int b ){
		if (ALL.isEmpty()) return false;
		AtWindow wa = at( a ), wb = at( b );
		return wa != null && !wa.sees( b ) || wb != null && !wb.sees( a );
	}

	//on the room's side of it
	public boolean behind( int cell ){
		int w = Dungeon.level.width();
		int dx = cell % w - at % w, dy = cell / w - at / w;
		return (out == 1 ? dx : out == -1 ? -dx : out == w ? dy : -dy) < 0;
	}

	private boolean sees( int cell ){
		return ahead( cell ) > 0 && flat( at, cell ) > blind( no ) + 0.5f && !(under( cell ) && at( cell ) == null);
	}

	private static boolean under( int cell ){
		return Dungeon.level instanceof BayLevel && ((BayLevel) Dungeon.level).roofed( cell );
	}

	//the ground right below him that he can see nobody on is no unknown to him: dim, not black
	public void known(){
		Level l = Dungeon.level;
		int w = l.width(), r = blind( no ) + 1;
		for (int y = -r; y <= r; y++) for (int x = -r; x <= r; x++){
			int c = at + x + y * w;
			if (at % w + x < 0 || at % w + x >= w || c < 0 || c >= l.length() || ahead( c ) <= 0 || under( c )) continue;
			l.visited[c] = true;
		}
	}

	//how far it is from one to the other for a round: falling it loses little, so of the height only a quarter counts
	public static float far( int a, int b ){
		float flat = flat( a, b );
		if (ALL.isEmpty()) return flat;
		AtWindow wa = at( a ), wb = at( b );
		return (float) Math.hypot( flat, ((wa == null ? 0 : wa.up()) - (wb == null ? 0 : wb.up())) / 4 );
	}

	//---- stepping up to it and back

	//the window beside ch he could step up to: { the cell in the outer wall, the step outward }, the one he faces first. null: none
	public static int[] beside( int pos, int facing ){
		if (!(Dungeon.level instanceof BayLevel) || pos < 0) return null;
		BayLevel l = (BayLevel) Dungeon.level;
		BayLevel.Floor f = BayLevel.floorAt( pos );
		if (f == null || f.no < 2) return null;
		int[] best = null;
		for (int n : PathFinder.NEIGHBOURS4){
			if (!l.glass( pos + n )) continue;
			int wall = l.groundOf( pos + n );
			//(what is below must be wall there too, and the street right before it)
			if (l.passable[wall] || l.groundOf( pos + 2 * n ) != wall + n || l.roofed( wall + n ) || l.losBlocking[wall + n] || l.losBlocking[wall + 2 * n] || Actor.findChar( wall ) != null) continue;
			if (best == null || n == facing) best = new int[]{ wall, n };
		}
		return best;
	}

	private static final int OVER = 5, WAY = 120;

	public static int[] spot( int glass, int pos ){
		if (!(Dungeon.level instanceof BayLevel) || glass < 0 || glass >= Dungeon.level.length() || !Dungeon.level.glass( glass )) return null;
		BayLevel l = (BayLevel) Dungeon.level;
		BayLevel.Floor f = BayLevel.floorAt( pos );
		if (f == null || f.no < 2 || BayLevel.floorAt( glass ) != f || !l.visited[glass] && !l.mapped[glass]) return null;
		ArrayList<Integer> panes = new ArrayList<>();
		panes.add( glass );
		for (int i = 0; i < panes.size(); i++) for (int n : PathFinder.NEIGHBOURS4){
			int c = panes.get( i ) + n;
			if (l.glass( c ) && BayLevel.floorAt( c ) == f && !panes.contains( c )) panes.add( c );
		}
		boolean[] open = l.passable.clone();
		open[pos] = true;
		PathFinder.buildDistanceMap( pos, open, WAY );
		int[] best = null;
		float least = Float.MAX_VALUE;
		for (int g : panes) for (int n : PathFinder.NEIGHBOURS4){
			int wall = l.groundOf( g ), street = wall + n;
			if (BayLevel.floorAt( g + n ) == f && (l.passable[g + n] || l.glass( g + n )) || l.groundOf( g + n ) != street || l.roofed( street ) || l.losBlocking[street] && high( street ) == 0 || Actor.findChar( wall ) != null) continue;
			for (int deep = 1; deep <= OVER; deep++){
				int c = g - deep * n;
				if (c < 0 || c >= l.length() || BayLevel.floorAt( c ) != f || l.losBlocking[c] || l.glass( c )) break;
				if (!l.passable[c]) continue;
				if (PathFinder.distance[c] == Integer.MAX_VALUE || c != pos && Actor.findChar( c ) != null) break;
				float costs = l.distance( g, glass ) + (l.passable[wall] ? 20 : 0) + (deep - 1) * 40 + PathFinder.distance[c] * 0.001f;
				if (costs < least){
					least = costs;
					best = new int[]{ c, wall, n };
				}
				break;
			}
		}
		//(a bed right under it, walls round that: from beside the bed)
		if (best == null) for (int g : panes) for (int n : PathFinder.NEIGHBOURS4){
			int wall = l.groundOf( g ), street = wall + n, side = Math.abs( n ) == 1 ? l.width() : 1;
			if (l.groundOf( g + n ) != street || l.roofed( street ) || l.losBlocking[street] || Actor.findChar( wall ) != null || BayLevel.floorAt( g - n ) != f || l.losBlocking[g - n]) continue;
			for (int deep = 1; deep <= OVER; deep++) for (int s = -2; s <= 2; s++){
				int c = g - deep * n + s * side;
				if (c < 0 || c >= l.length() || BayLevel.floorAt( c ) != f || !l.passable[c] || PathFinder.distance[c] == Integer.MAX_VALUE || c != pos && Actor.findChar( c ) != null
						|| !com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun.lineClear( c, g - n )) continue;
				float costs = l.distance( g, glass ) + deep + Math.abs( s ) + PathFinder.distance[c] * 0.001f;
				if (costs < least){
					least = costs;
					best = new int[]{ c, wall, n };
				}
			}
		}
		return best;
	}

	//(where he is put, and all that goes with it, is for whoever calls it)
	public static AtWindow step( Char ch, int[] spot ){
		AtWindow old = ch.buff( AtWindow.class );
		if (old != null) old.detach();
		AtWindow w = new AtWindow();
		w.inside = ch.pos;
		BayLevel.Floor f = BayLevel.floorAt( ch.pos );
		if (f != null) w.no = f.no;
		w.at = spot[0];
		w.out = spot[1];
		//(over a door of the ground floor: that one does not open below him)
		if (Dungeon.level.passable[w.at]){
			int left = ch.pos;
			ch.pos = w.at;
			if (Dungeon.level.map[left] == com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.OPEN_DOOR) com.shatteredpixel.shatteredpixeldungeon.levels.features.Door.leave( left );
			Dungeon.level.leftCell( ch, left );
			Tactics.moved( ch );
		} else ch.move( w.at, false );
		w.attachTo( ch );
		return w;
	}

	//back into the room: the cell he goes to, or -1 (somebody stands there and all about)
	public int back(){
		return ((BayLevel) Dungeon.level).free( inside );
	}

	private static final String INSIDE = "inside", AT = "at", OUT = "out", NO = "no";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( INSIDE, inside );
		bundle.put( AT, at );
		bundle.put( OUT, out );
		bundle.put( NO, no );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		inside = bundle.getInt( INSIDE );
		at = bundle.getInt( AT );
		out = bundle.getInt( OUT );
		no = bundle.contains( NO ) ? bundle.getInt( NO ) : 2;
	}
}
