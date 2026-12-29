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

import com.badlogic.gdx.graphics.Pixmap;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SmokeParticle;
import com.shatteredpixel.shatteredpixeldungeon.levels.MineArt.Thing;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

import static com.shatteredpixel.shatteredpixeldungeon.levels.MineLayout.N;

public class MineOil {

	//turns a cell burns
	private static final int OIL_BURNS = 5, WOOD_BURNS = 7;
	//how often the fire takes a second step in the same turn
	private static final float QUICK = 0.6f;

	private static final int WET = 0, BURNT = -1;

	private final MineLevel level;
	private final MineLayout layout;
	//the oil, then the wood
	private final int[] cells;
	private final int oils;
	//for each of them: not yet burning, turns it still burns, or burnt out
	private final int[] state;
	//the drums: 0 stands, above that turns until it blows up, -1 gone
	private final int[] drums;
	//the lanterns: 0 hangs, 1 lies broken
	private final int[] dropped;

	public MineOil( MineLevel level ){
		this.level = level;
		layout = level.layout();
		oils = layout.oil.length;
		cells = new int[oils + layout.piles.length];
		System.arraycopy( layout.oil, 0, cells, 0, oils );
		System.arraycopy( layout.piles, 0, cells, oils, layout.piles.length );
		state = new int[cells.length];
		drums = new int[layout.drums.length];
		dropped = new int[layout.lanterns.length/3];
	}

	private int index( int cell ){
		for (int i = 0; i < cells.length; i++) if (cells[i] == cell) return i;
		return -1;
	}

	private int drum( int cell ){
		for (int i = 0; i < drums.length; i++) if (layout.drums[i] == cell && drums[i] != BURNT) return i;
		return -1;
	}

	//what is on this cell: a key of MineInfo's texts, or null
	String what( int cell ){
		if (lantern( cell ) != -1) return "lantern";
		if (drum( cell ) != -1) return "drum";
		int i = index( cell );
		if (i == -1) return null;
		if (i >= oils) return state[i] == BURNT ? "burnt" : "pile";
		return state[i] == WET ? "spilled" : "burnt";
	}

	void block(){
		for (int i = 0; i < cells.length; i++){
			if (i >= oils && state[i] != BURNT) level.block( cells[i], true );
			level.flamable[cells[i]] = state[i] == WET;
		}
		for (int i = 0; i < drums.length; i++) if (drums[i] != BURNT) level.block( layout.drums[i], true );
	}

	//--- the lanterns

	private int lantern( int wall ){
		for (int i = 0; i < dropped.length; i++) if (dropped[i] == 0 && layout.lanterns[i*3] == wall) return i;
		return -1;
	}

	//does a lantern hang on this wall that still has oil under it?
	public boolean isLantern( int wall ){
		int i = lantern( wall );
		return i != -1 && state[index( layout.lanterns[i*3 + 1] )] == WET;
	}

	//where to stand for dropping it: outside, one step off the oil
	public int standFor( int wall ){
		return layout.lanterns[lantern( wall )*3 + 2];
	}

	public boolean canDrop( int from, int wall ){
		return isLantern( wall ) && index( from ) == -1 && level.adjacent( from, layout.lanterns[lantern( wall )*3 + 1] );
	}

	public void drop( Hero hero, int wall ){
		int i = lantern( wall ), at = layout.lanterns[i*3 + 1];
		dropped[i] = 1;
		if (hero.sprite != null) hero.sprite.operate( wall );
		Sample.INSTANCE.play( Assets.Sounds.SHATTER, 0.8f, 1.2f );
		light( index( at ) );
		hero.spendAndNext( 1f );
	}

	//--- the fire

	private boolean burning( int i ){
		return state[i] > 0;
	}

	private void light( int i ){
		boolean first = true;
		for (int s : state) first &= s == WET;
		state[i] = i < oils ? OIL_BURNS : WOOD_BURNS;
		int cell = cells[i];
		//nothing that has burnt once burns again
		level.flamable[cell] = false;
		GameScene.add( Blob.seed( cell, state[i], Fire.class, level ) );
		Fire.burn( cell );
		//whoever stands in the oil gets more of it than in an ordinary fire
		Char ch = Actor.findChar( cell );
		Burning b = ch == null ? null : ch.buff( Burning.class );
		if (b != null && ch.isAlive()) ch.damage( Random.NormalIntRange( 3, 6 ), b );
		int d = drum( cell );
		if (d != -1) drums[d] = 2;
		if (!first) return;
		Sample.INSTANCE.play( Assets.Sounds.BURNING );
		if (level.heroFOV[cell]) GLog.w( Messages.get( this, "lit" ) );
		Dungeon.hero.interrupt();
	}

	//one turn (MineClock)
	void turn(){
		if (cells.length == 0) return;
		for (int i = 0; i < cells.length; i++){
			if (!burning( i ) || --state[i] > 0) continue;
			state[i] = BURNT;
			if (i < oils) continue;
			level.block( cells[i], false );
			if (level.heroFOV[cells[i]] && drawn()) CellEmitter.get( cells[i] ).burst( SmokeParticle.FACTORY, 4 );
		}
		for (int i = 0; i < drums.length; i++) if (drums[i] > 0 && --drums[i] == 0) blast( i );
		spread();
		if (Random.Float() < QUICK) spread();
	}

	private void spread(){
		Blob fire = level.blobs.get( Fire.class );
		ArrayList<Integer> next = new ArrayList<>();
		for (int i = 0; i < cells.length; i++){
			if (state[i] != WET) continue;
			boolean lit = fire != null && fire.volume > 0 && fire.cur[cells[i]] > 0;
			for (int d : PathFinder.NEIGHBOURS4){
				int j = index( cells[i] + d );
				lit |= j != -1 && burning( j );
			}
			if (lit) next.add( i );
		}
		for (int i : next) light( i );
	}

	private void blast( int i ){
		int cell = layout.drums[i];
		drums[i] = BURNT;
		level.block( cell, false );
		boolean seen = false;
		for (int d : PathFinder.NEIGHBOURS9){
			int c = cell + d;
			seen |= level.heroFOV[c];
			if (level.heroFOV[c] && drawn()) CellEmitter.get( c ).burst( d == 0 ? BlastParticle.FACTORY : SmokeParticle.FACTORY, d == 0 ? 30 : 4 );
			Char ch = Actor.findChar( c );
			if (ch == null || !ch.isAlive()) continue;
			if (ch == Dungeon.hero){
				GLog.n( Messages.get( this, "hit" ) );
				Dungeon.hero.interrupt();
			}
			ch.damage( Random.NormalIntRange( 8, 14 ), new Blast() );
		}
		float near = seen ? 1f : Math.max( 0.35f, 1f - level.distance( Dungeon.hero.pos, cell ) / 40f );
		Sample.INSTANCE.play( Assets.Sounds.BLAST, near );
		PixelScene.shake( 3*near, 0.5f );
		GLog.w( Messages.get( this, seen ? "blast_seen" : "blast_heard" ) );
		level.falls().call( cell );
	}

	private static boolean drawn(){
		return Dungeon.hero.sprite != null && Dungeon.hero.sprite.parent != null;
	}

	//what hit someone, for the record of the hero's death
	public static class Blast implements Hero.Doom {
		@Override
		public void onDeath() {
			Dungeon.fail( Blast.class );
			GLog.n( Messages.get( Blast.class, "ondeath" ) );
		}
	}

	//--- what is drawn (art/mine/gimmick/rooms.js)

	private static final int PIECE = 48;

	private static Pixmap stains;

	void addVisuals( Group g ){
		if (cells.length == 0) return;
		if (stains != null) TextureCache.remove( stains );
		stains = stains();
		for (int i = 0; i < cells.length; i++) g.add( new Stain( i ) );
		for (int i = oils; i < cells.length; i++) g.add( new Stands( i, false ) );
		for (int i = 0; i < drums.length; i++) g.add( new Stands( -1-i, false ) );
	}

	void addWallVisuals( Group g ){
		for (int i = oils; i < cells.length; i++) g.add( new Stands( i, true ) );
		for (int i = 0; i < drums.length; i++) g.add( new Stands( -1-i, true ) );
		for (int i = 0; i < dropped.length; i++){
			g.add( new Lantern( i, false ) );
			g.add( new Lantern( i, true ) );
		}
	}

	//for every cell the part of the oil that is nearest to it, and below that what the fire leaves of it
	private Pixmap stains(){
		Pixmap pm = new Pixmap( PIECE*cells.length, PIECE*2, Pixmap.Format.RGBA8888 );
		pm.setBlending( Pixmap.Blending.None );
		pour();
		for (int i = 0; i < cells.length; i++){
			int X = cells[i] % N * 16 - 16, Y = cells[i] / N * 16 - 16;
			for (int py = 0; py < PIECE; py++) for (int px = 0; px < PIECE; px++){
				int x = X + px, y = Y + py;
				if (!layout.open( x >> 4, y >> 4 )) continue;
				if (i >= oils){
					if (x >> 4 == cells[i] % N && y >> 4 == cells[i] / N && smooth( x, y, 6, 19 )*.65 + MineLayout.hash( x, y, 20 )*.35 > .40){
						pm.drawPixel( i*PIECE + px, PIECE + py, 0x14101175 );
					}
					continue;
				}
				if (owner( x, y ) != i) continue;
				double f = depth( x, y );
				if (f < 0) continue;
				pm.drawPixel( i*PIECE + px, py, oil( x, y, f ) );
				double soot = smooth( x, y, 6, 17 )*.6 + MineLayout.hash( x, y, 18 )*.4;
				if (soot > .22) pm.drawPixel( i*PIECE + px, PIECE + py, f < .08 ? 0x16111242 : soot > .55 ? 0x1611129E : 0x16111275 );
			}
		}
		return pm;
	}

	//thick and dirty: nothing shows through it but at its soaked edge, its rim stands up a little, scum and grit float on it
	private int oil( int x, int y, double f ){
		double grit = MineLayout.hash( x, y, 41 );
		if (f < .05) return grit < .25 ? 0x2C1E1A70 : 0x2C1E1AB4;
		//on which side of it this is: the light comes from the upper left
		double lit = depth( x+2, y+2 ) - depth( x-2, y-2 );
		if (f < .11) return lit > .08 ? 0x4A382CFF : lit < -.04 ? 0x0C0807FF : 0x17100DFF;
		if (f < .17 && lit > .08 && smooth( x, y, 7, 42 ) > .55) return smooth( x, y, 14, 9 ) < .55 ? 0xA88C66FF : 0x8B7A9AFF;

		//a bubble in some blocks of 12 pixels
		int bx = Math.floorDiv( x, 12 ), by = Math.floorDiv( y, 12 );
		if (f > .22 && MineLayout.hash( bx, by, 43 ) < .13){
			int dx = x - bx*12 - 4 - (int) (MineLayout.hash( bx, by, 44 )*4), dy = y - by*12 - 4 - (int) (MineLayout.hash( bx, by, 45 )*4);
			if (dx == -1 && dy == -1) return 0xC9B08AFF;
			if (Math.abs( dx ) + Math.abs( dy ) == 1) return dx + dy < 0 ? 0x5A4534FF : 0x100B09FF;
		}
		if (grit < .012) return 0x100B09FF;
		//folds where it creeps along
		double fold = smooth( x + smooth( x, y, 13, 46 )*16, y*1.9, 11, 47 );
		//wet streaks along some of them
		if (f > .2 && fold > .60 && fold < .66 && smooth( x, y, 9, 49 ) > .56){
			double hue = smooth( x, y, 16, 9 );
			return hue < .42 ? 0x56695FFF : hue < .6 ? 0x6E5F79FF : 0x7A6449FF;
		}
		return fold > .70 ? 0x3D2D22FF : fold > .50 ? 0x2E221AFF : fold > .28 ? 0x231914FF : 0x1A120FFF;
	}

	private int owner( int x, int y ){
		int best = -1;
		double near = 99;
		for (int i = 0; i < oils; i++){
			double d = MineLayout.hyp( x - cells[i] % N * 16 - 8, (y - cells[i] / N * 16 - 9)*1.12 );
			if (d < near){
				near = d;
				best = i;
			}
		}
		return best;
	}

	//the shape of the puddle: for every cell where its middle lies and how broad it is there, and single drops {x, y, radius}
	private double[][] middle, drops;

	private void pour(){
		middle = new double[oils][];
		ArrayList<double[]> d = new ArrayList<>();
		for (int i = 0; i < oils; i++){
			int cx = cells[i] % N, cy = cells[i] / N, near = 0;
			double x = 0, y = 0;
			for (int j = 0; j < oils; j++){
				int dx = cells[j] % N - cx, dy = cells[j] / N - cy;
				if (Math.abs( dx ) + Math.abs( dy ) != 1) continue;
				near++;
				x += dx;
				y += dy;
			}
			//corners are cut, and it never runs quite straight
			x = cx*16 + 8 + (near > 0 ? x/near*7 : 0) + (MineLayout.hash( cx, cy, 31 ) - .5)*7;
			y = cy*16 + 9 + (near > 0 ? y/near*7 : 0) + (MineLayout.hash( cx, cy, 32 ) - .5)*5;
			middle[i] = new double[]{ x, y, near > 2 ? 8.5 : 5.5 + MineLayout.hash( cx, cy, 33 )*3.5 };
			if (MineLayout.hash( cx, cy, 34 ) < .6){
				double a = MineLayout.hash( cx, cy, 35 )*6.28, r = 11 + MineLayout.hash( cx, cy, 36 )*4;
				d.add( new double[]{ x + Math.cos( a )*r, y + Math.sin( a )*r*.8, 1.2 + MineLayout.hash( cx, cy, 37 )*1.6 } );
			}
		}
		drops = d.toArray( new double[0][] );
	}

	//how far inside it a pixel lies: above 0 is in it
	private double depth( int x, int y ){
		double m = 99;
		for (int i = 0; i < oils; i++) for (int j = i; j < oils; j++){
			int apart = Math.abs( cells[j] % N - cells[i] % N ) + Math.abs( cells[j] / N - cells[i] / N );
			//a block of four is filled in the middle, too
			if (apart > 1 && !(apart == 2 && cells[j] % N != cells[i] % N && cells[j] / N != cells[i] / N
					&& index( cells[i] / N * N + cells[j] % N ) != -1 && index( cells[j] / N * N + cells[i] % N ) != -1)) continue;
			double[] a = middle[i], b = middle[j];
			double dx = b[0]-a[0], dy = b[1]-a[1], l = dx*dx + dy*dy;
			double t = l == 0 ? 0 : Math.max( 0, Math.min( 1, ((x-a[0])*dx + (y-a[1])*dy)/l ) );
			m = Math.min( m, MineLayout.hyp( x - a[0] - dx*t, (y - a[1] - dy*t)*1.15 ) - a[2] - (b[2]-a[2])*t );
		}
		m += (smooth( x, y, 11, 3 ) - .5)*6 + (smooth( x, y, 4.5, 4 ) - .5)*2.5;
		//ragged
		m += (MineLayout.hash( x >> 1, y >> 1, 48 ) - .5)*1.6;
		for (double[] d : drops) m = Math.min( m, MineLayout.hyp( x - d[0], (y - d[1])*1.25 ) - d[2] );
		return -m/20;
	}

	private static double smooth( double x, double y, double c, int s ){
		double gx = x/c, gy = y/c;
		int a = (int) Math.floor( gx ), b = (int) Math.floor( gy );
		double u = gx-a, v = gy-b;
		double p = MineLayout.hash( a, b, s ), q = MineLayout.hash( a, b+1, s );
		p += (MineLayout.hash( a+1, b, s ) - p)*u;
		q += (MineLayout.hash( a+1, b+1, s ) - q)*u;
		return p + (q-p)*v;
	}

	private class Stain extends Image {
		private final int i;
		private int shown = -1;

		Stain( int i ){
			super( TextureCache.get( stains ) );
			this.i = i;
			x = cells[i] % N * 16 - 16;
			y = cells[i] / N * 16 - 16;
			brightness( Math.min( 1, MineArt.brightness( layout, x + 24, y + 26 ) ) );
			show();
		}

		private void show(){
			//the soot shows from under the flames a turn after it caught fire
			int now = state[i] == WET || state[i] == (i < oils ? OIL_BURNS : WOOD_BURNS) ? 0 : 1;
			if (now == shown) return;
			shown = now;
			frame( i*PIECE, now*PIECE, PIECE, PIECE );
		}

		@Override
		public void update() {
			super.update();
			show();
		}
	}

	//a woodpile, or a drum (below 0). Its top hides who stands behind it
	private class Stands extends Image {
		private final int i;

		Stands( int i, boolean upper ){
			super( MineArt.THINGS );
			this.i = i;
			int cell = i < 0 ? layout.drums[-1-i] : cells[i];
			Thing t = i < 0 ? Thing.DRUM : new Thing[]{ Thing.PILE_A, Thing.PILE_B, Thing.PILE_C }[(i - oils)%3];
			int up = i < 0 ? 5 : 3;
			frame( t.sx, t.sy, t.w, upper ? up : t.h );
			x = cell % N * 16 + (16 - t.w)/2f;
			y = cell / N * 16 - up;
			brightness( MineArt.brightness( layout, cell % N * 16 + 8, cell / N * 16 + 10 ) );
			visible = stands();
		}

		private boolean stands(){
			return i < 0 ? drums[-1-i] != BURNT : state[i] == WET || state[i] > 3;
		}

		@Override
		public void update() {
			super.update();
			visible = stands();
		}
	}

	//on a hook in the wall: over the way from its wall in the north, or at its side
	private class Lantern extends Image {
		private final int i;
		private final boolean hook;
		private final float hangs;
		private float fallen = 0;

		Lantern( int i, boolean hook ){
			super( MineArt.THINGS );
			this.i = i;
			this.hook = hook;
			Thing t = hook ? Thing.HOOK : Thing.LANTERN;
			frame( t.sx, t.sy, t.w, t.h );
			int wall = layout.lanterns[i*3], at = layout.lanterns[i*3 + 1];
			int X = wall % N * 16, Y = wall / N * 16;
			if (at == wall + N){
				x = X + (hook ? 1 : 4);
				hangs = Y + (hook ? -5 : 4);
			} else {
				boolean west = at == wall + 1;
				x = west ? X + (hook ? 4 : 7) : X + (hook ? -2 : -5);
				hangs = Y + (hook ? -9 : 0);
				if (hook && !west){
					flipHorizontal = true;
					updateFrame();
				}
			}
			y = hangs;
			visible = hook || dropped[i] == 0;
		}

		@Override
		public void update() {
			super.update();
			if (hook || !visible || dropped[i] == 0) return;
			fallen += Game.elapsed;
			y = hangs + Math.round( 260*fallen*fallen );
			visible = fallen < 0.26f;
		}
	}

	//--- saving

	private static final String STATE = "mine_oil_state", DRUMS = "mine_drums_state", DROPPED = "mine_lanterns_state";

	void store( Bundle b ){
		b.put( STATE, state );
		b.put( DRUMS, drums );
		b.put( DROPPED, dropped );
	}

	void restore( Bundle b ){
		read( b, STATE, state );
		read( b, DRUMS, drums );
		read( b, DROPPED, dropped );
	}

	private static void read( Bundle b, String key, int[] to ){
		int[] from = b.contains( key ) ? b.getIntArray( key ) : new int[0];
		if (from.length == to.length) System.arraycopy( from, 0, to, 0, to.length );
	}
}
