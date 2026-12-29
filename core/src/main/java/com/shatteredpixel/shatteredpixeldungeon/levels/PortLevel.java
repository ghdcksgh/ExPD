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
package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Sky;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GovSoldier;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mutant;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Raider;
import com.shatteredpixel.shatteredpixeldungeon.items.valuables.CityFind;
import com.shatteredpixel.shatteredpixeldungeon.items.valuables.CityKey;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class PortLevel extends BayLevel {

	//where it is: Dungeon.newLevel. Not a boss's or a shop's depth
	public static final int DEPTH = 17, BRANCH = 2;

	//(its own width: BayLevel.W may still be the other map's while this class is loaded)
	private static int at( int x, int y ){ return x + PortData.W * y; }

	//before the west checkpoint, the road along the shore, the west end of the rail yard
	private static final int GATE_SIDE = at( 4, 73 );
	private static final int[] STARTS = { GATE_SIDE, at( 4, 105 ), at( 6, 15 ) };

	//--- the ways out. Always open: the gap in the fence at the east end of the rails. The sewer in the back wall of the dry dock is full of water by night and while it rains. The taxi at the end of
	// the harbour road wants money; at the gate of the customs house a forged pass is taken, once
	private static final int RAILS = at( 198, 16 ), SEWER = at( 171, 95 ), GATE = at( 122, 62 ), TAXI = at( 173, 70 );

	static {
		CityMap d = CityMap.PORT;
		String car = String.valueOf( d.CODES.charAt( java.util.Arrays.asList( d.KEYS ).indexOf( "abandoned_car" ) ) );
		for (int c : new int[]{ TAXI, TAXI + 1 }){
			int x = c % PortData.W, y = c / PortData.W;
			d.LAYOUT[y] = d.LAYOUT[y].substring( 0, x ) + 'o' + d.LAYOUT[y].substring( x + 1 );
			d.INFO[y] = d.INFO[y].substring( 0, x ) + car + d.INFO[y].substring( x + 1 );
		}
	}

	@Override
	protected CityMap map(){ return CityMap.PORT; }

	@Override
	protected int[] starts(){ return STARTS; }

	@Override
	protected boolean firstTime(){ return false; }

	@Override
	public int limit(){ return 30 * 60; }

	//---- the people

	//(four of the eight may have left by the end, two of them before the last third)
	@Override
	protected int people(){ return 8; }
	@Override
	protected int peopleOnFloors(){ return 3; }
	@Override
	protected int mayBeOut( boolean soon ){ return soon ? 2 : 4; }

	private static final String CUSTOMS = "customs", TERMINAL = "terminal", CHECKPOINT = "checkpoint";
	private static final String[] GUARDED = { CUSTOMS, TERMINAL, CHECKPOINT };

	@Override
	protected String[] guardedPlaces(){ return GUARDED; }
	//(nobody at the checkpoint if that is where he comes in: he would be shot at from his first step)
	@Override
	protected int[] onGround(){ return new int[]{ 4, 3, arrive == GATE_SIDE ? 0 : 2 }; }
	@Override
	protected int[] onFloors(){ return new int[]{ 2, 0, 0 }; }
	private static final int IN_CELLAR = 2;

	//the sandbags on the pavement by the garage: under the sky, but held like a house
	private static final int[][] YARDS = { { 17, 63, 17, 5 } };
	@Override
	protected int[][] yards(){ return YARDS; }

	@Override
	protected int guardedHouse( String name ){
		if (name.equals( TERMINAL )) return house( at( 28, 113 ) );
		if (!name.equals( CHECKPOINT )) return super.guardedHouse( name );
		int[] y = YARDS[0];
		for (int c = at( y[0], y[1] ); ; c++) if (passable[c]) return house( c );
	}

	@Override
	protected boolean betterArmed(){ return true; }
	@Override
	protected boolean fullerLocked(){ return true; }

	@Override
	protected CityKey.Kind keyOf( String place ){
		return !place.equals( CUSTOMS ) ? null : Random.Int( 3 ) == 0 ? CityKey.Kind.ARMOURY : Random.Int( 2 ) == 0 ? CityKey.Kind.SEIZED : CityKey.Kind.CUSTOMS_CONTROL;
	}

	//under the customs house: as much of the cellars as is on its side of the storm drain
	private static final int CELLAR_FROM = 156, CELLAR_STAIRS = at( 176, 166 );
	//where aether has come out of the ground, and what it has made of people is near
	private static final int[] AETHER = { at( 66, 80 ), at( 179, 95 ), at( 91, 40 ) };

	@Override
	protected void others(){
		boolean[] reach = Raider.reach( this, CELLAR_STAIRS );
		int no = 20;
		for (int k = 0; k < IN_CELLAR; k++) for (int tries = 0; tries < 800; tries++){
			int c = at( Random.IntRange( CELLAR_FROM, 180 ), Random.IntRange( 155, 172 ) );
			if (!Raider.standable( this, reach, c ) || findMob( c ) != null || distance( c, CELLAR_STAIRS ) < 4 || tries < 500 && !inRoom( c )) continue;
			mobs.add( GovSoldier.create( ++no, 0, c, keyOf( CUSTOMS ), .7f, true ) );
			break;
		}
		int no2 = 0;
		for (int a : AETHER) no2 += infected( a, 1 + (Random.Int( 3 ) == 0 ? 1 : 0), no2 );
	}

	//---- the ways out

	private boolean sewerShut(){ return wet() || sky() == Sky.NIGHT; }

	@Override
	public int[] outs(){ return sewerShut() ? new int[]{ RAILS } : new int[]{ RAILS, SEWER }; }

	@Override
	protected int[] otherWays(){ return new int[]{ GATE, TAXI }; }

	//(the map is a third of the other)
	@Override
	protected int campAway(){ return 40; }

	@Override
	public boolean taxi( int out ){ return out == TAXI; }

	@Override
	public boolean shut( int out ){ return false; }

	@Override
	public CityFind.Kind pass( int out ){ return out == GATE ? CityFind.Kind.FORGED_PASS : null; }

	@Override
	public String wayName( int out ){ return out == RAILS ? "out_rails" : out == SEWER ? "out_sewer" : out == GATE ? "out_gate" : "out_port_taxi"; }

	@Override
	protected int gimmick( int cell ){
		int x = cell % width(), y = cell / width();
		if (cell == TAXI || cell == TAXI + 1) return cell;
		if ((x == 170 || x == 171) && y >= 92 && y <= 94) return at( 171, 94 );
		return -1;
	}

	@Override
	public String gimmickName( int cell ){
		int g = gimmick( cell );
		return g == -1 ? null : g == TAXI || g == TAXI + 1 ? "taxi" : "sewer_mouth";
	}

	@Override
	protected void useGimmick( Hero hero, int at ){
		if (at == at( 171, 94 ) && sewerShut()) GLog.w( Messages.get( BayLevel.class, "flooded" ) );
		else BayRaid.askAgain();
	}

	@Override
	protected void addExits( Group g ){
		Image taxi = new Image( "environment/bay_exits.png", 32, 0, 58, 20 );
		taxi.x = TAXI % PortData.W * 16;
		taxi.y = TAXI / PortData.W * 16 - 1;
		g.add( taxi );
	}

	@Override
	public String stepSound( int cell ){
		String k = thingAt( cell );
		//(the plates of the shipyard and the planks along the quay)
		if (k.equals( "dock_steps" ) || k.equals( "mooring_post" )) return stepOn( Assets.Sounds.STEP_DOCK );
		return super.stepSound( cell );
	}
}
