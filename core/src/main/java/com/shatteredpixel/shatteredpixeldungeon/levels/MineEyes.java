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
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.items.LootChest;
import com.shatteredpixel.shatteredpixeldungeon.items.LootTable;
import com.shatteredpixel.shatteredpixeldungeon.levels.MineArt.Thing;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.Arrays;
import java.util.TreeSet;
import java.util.concurrent.atomic.AtomicReferenceArray;

import static com.shatteredpixel.shatteredpixeldungeon.levels.MineLayout.N;

public class MineEyes {

	private static final int BREAKS = 3;

	private static final int WEST = 0, NORTH = 1, EAST = 2, EYES = 3;
	private static final int SHUT = 0, NEXT = 1, OPEN = 2;

	private final MineLevel level;
	private final MineLayout layout;
	private final int heart;

	private int cracks = 0;
	private final int[] state = new int[EYES];
	//counts the turns, to know whose turn it is
	private int beat = 0;
	//of the open eyes: the cells their light will fall on, and whether the big crystal is at their end. The arrays of cells are
	// never changed, only replaced: the drawing runs beside the rules
	private final int[][] paths = { {}, {}, {} };
	private final boolean[] ends = new boolean[EYES];
	//has the crystal been touched?
	private boolean awake = false;

	public MineEyes( MineLevel level ){
		this.level = level;
		layout = level.layout();
		heart = layout.crystal;
	}

	public boolean broken(){
		return cracks >= BREAKS;
	}

	public int cracks(){
		return cracks;
	}

	//the cells that will be hit next turn
	public int[] path(){
		int n = 0;
		int[] all = new int[EYES*8];
		for (int[] p : paths) for (int c : p) all[n++] = c;
		return Arrays.copyOf( all, n );
	}

	private int cell( int eye ){
		return eye == WEST ? heart - 3 : eye == NORTH ? heart - 3*N : heart + 3;
	}

	//in the room, not yet in its mouth
	public boolean inside( int cell ){
		return heart != -1 && Math.abs( cell % N - heart % N ) <= 2 && Math.abs( cell / N - heart / N ) <= 2;
	}

	String what( int cell ){
		if (heart == -1) return null;
		if (cell == heart) return broken() ? null : cracks > 0 ? "heart_cracked" : "heart";
		return cell == cell( WEST ) || cell == cell( NORTH ) || cell == cell( EAST ) ? "eye" : null;
	}

	Image heart(){
		return Thing.HEART.image( Math.min( 2, cracks ) );
	}

	void block(){
		if (heart != -1 && !broken()) level.block( heart, true );
	}

	//--- what wakes them

	public boolean isHeart( int cell ){
		return heart != -1 && cell == heart && !broken();
	}

	public void touch( Hero hero ){
		if (awake){
			GLog.i( Messages.get( this, "awake" ) );
			return;
		}
		if (hero.sprite != null) hero.sprite.operate( heart );
		Sample.INSTANCE.play( Assets.Sounds.CLICK, 1f, 0.6f );
		GLog.w( Messages.get( this, "wakes" ) );
		awake = true;
		beat = Random.Int( EYES );
		hero.spendAndNext( 1f );
	}

	//--- one turn (MineClock)

	void turn(){
		if (heart == -1 || broken() || !awake) return;
		Hero hero = Dungeon.hero;
		if (!inside( hero.pos )){
			GLog.i( Messages.get( this, "asleep" ) );
			sleep();
			return;
		}

		boolean hit = false;
		for (int e = 0; e < EYES; e++) if (state[e] == OPEN){
			hit |= ends[e];
			shine( e );
		}
		if (hit) crack();
		if (broken() || !hero.isAlive()) return;

		beat++;
		for (int e = 0; e < EYES; e++){
			if (opens( e, beat )) aim( e, hero.pos );
			else state[e] = opens( e, beat+1 ) ? NEXT : SHUT;
		}
		Sample.INSTANCE.play( Assets.Sounds.CHARGEUP, 0.5f, 1.5f );
		hero.interrupt();
	}

	private boolean opens( int e, int beat ){
		return e == beat % EYES;
	}

	private void sleep(){
		awake = false;
		for (int e = 0; e < EYES; e++){
			state[e] = SHUT;
			paths[e] = new int[0];
		}
	}

	private void aim( int e, int at ){
		int[] line = new int[8];
		int n = 0;
		ends[e] = false;
		for (int c : new Ballistica( cell( e ), at, Ballistica.WONT_STOP ).path){
			if (c == cell( e )) continue;
			if (c == heart) ends[e] = true;
			if (ends[e] || !inside( c ) || n == line.length) break;
			line[n++] = c;
		}
		paths[e] = Arrays.copyOf( line, n );
		state[e] = OPEN;
	}

	private void shine( int e ){
		int[] on = paths[e];
		paths[e] = new int[0];
		state[e] = SHUT;
		if (level.heroFOV[heart]){
			rays.set( e, new int[]{ on[on.length-1], ends[e] ? 1 : 0 } );
			Sample.INSTANCE.play( Assets.Sounds.RAY, 0.8f, 1.2f );
		}
		for (int c : on){
			Char ch = Actor.findChar( c );
			if (ch == null || !ch.isAlive()) continue;
			if (ch == Dungeon.hero){
				GLog.n( Messages.get( this, "hit" ) );
				Dungeon.hero.interrupt();
			}
			ch.damage( Random.NormalIntRange( 6, 10 ), new Ray() );
		}
	}

	private void crack(){
		boolean seen = level.heroFOV[heart];
		cracks++;
		if (!broken()){
			if (seen) Sample.INSTANCE.play( Assets.Sounds.HIT_CRUSH, 0.8f, 1.5f );
			if (seen && drawn()) Splash.at( heart, 0xA6F0FF, 8 );
			GLog.i( Messages.get( this, "crack", cracks, BREAKS ) );
			return;
		}
		sleep();
		level.block( heart, false );
		LootTable.fill( new LootChest( LootChest.place( level, heart, LootChest.Kind.PIT_HIDDEN ) ), VillageLevel.MAX_GRADE );
		Sample.INSTANCE.play( Assets.Sounds.SHATTER );
		if (seen) PixelScene.shake( 2, 0.4f );
		if (seen && drawn()) Splash.at( heart, 0xA6F0FF, 14 );
		GLog.p( Messages.get( this, "broken" ) );
		Dungeon.hero.interrupt();
	}

	private static boolean drawn(){
		return Dungeon.hero.sprite != null && Dungeon.hero.sprite.parent != null;
	}

	//what hit someone, for the record of the hero's death
	public static class Ray implements Hero.Doom {
		@Override
		public void onDeath() {
			Dungeon.fail( Ray.class );
			GLog.n( Messages.get( Ray.class, "ondeath" ) );
		}
	}

	//--- what is drawn (art/mine/gimmick/rooms.js)

	//lights that have just fallen: of each eye the last cell, and whether it hit the big crystal. Taken by Light
	private final AtomicReferenceArray<int[]> rays = new AtomicReferenceArray<>( EYES );
	//how long they still shine
	private final float[] shines = new float[EYES];

	void addVisuals( Group g ){
		if (heart == -1) return;
		for (int e = 0; e < EYES; e++){
			rays.set( e, null );
			shines[e] = 0;
		}
		g.add( new Marks() );
		for (int e = 0; e < EYES; e++) g.add( new Eye( e ) );
		g.add( new Heart( false ) );
	}

	void addWallVisuals( Group g ){
		if (heart == -1) return;
		g.add( new Heart( true ) );
		for (int e = 0; e < EYES; e++) g.add( new Light( e ) );
	}

	private class Eye extends Image {
		private final int e;
		private int shown = -1;

		Eye( int e ){
			super( MineArt.THINGS );
			this.e = e;
			int X = cell( e ) % N * 16, Y = cell( e ) / N * 16;
			x = e == WEST ? X+9 : e == NORTH ? X-1 : X-9;
			y = e == NORTH ? Y-1 : Y-3;
			brightness( MineArt.brightness( layout, heart % N * 16 + 8, heart / N * 16 + 8 ) );
			show();
		}

		private void show(){
			int now = shines[e] > 0 ? 3 : state[e];
			if (now == shown) return;
			shown = now;
			Thing t = e == NORTH ? Thing.LENS : e == WEST ? Thing.LENS_SIDE : Thing.LENS_SIDE_E;
			frame( t.sx + now*(t.w+1), t.sy, t.w, t.h );
		}

		@Override
		public void update() {
			super.update();
			show();
		}
	}

	private class Heart extends Image {
		private final boolean upper;
		private final float at;
		private int shown = -1;
		private float shakes = 0;

		Heart( boolean upper ){
			super( MineArt.THINGS );
			this.upper = upper;
			x = at = heart % N * 16 + 8 - 15;
			y = heart / N * 16 + 17 - 38;
			brightness( MineArt.brightness( layout, at + 15, y + 30 ) );
			show();
		}

		private void show(){
			visible = !broken();
			if (cracks == shown || broken()) return;
			if (shown != -1 && cracks > shown) shakes = 0.3f;
			shown = cracks;
			Thing t = Thing.HEART;
			frame( t.sx + Math.min( 2, cracks )*(t.w+1), t.sy, t.w, upper ? 21 : t.h );
		}

		@Override
		public void update() {
			super.update();
			boolean was = visible;
			show();
			if (was && !visible && !upper) for (int i = 0; i < 14; i++) GameScene.effect( new Shard( i ) );
			if (shakes > 0) shakes -= Game.elapsed;
			x = at + (shakes > 0 ? (int) (shakes*20) % 2 : 0);
		}
	}

	private class Shard extends Image {
		private float time = 0;
		private final float dx, dy, fromX, fromY;

		Shard( int i ){
			super( MineArt.THINGS );
			Thing t = Thing.SHARD;
			frame( t.sx + i%3*(t.w+1), t.sy, t.w, t.h );
			fromX = heart % N * 16 + 4;
			fromY = heart / N * 16 - 6;
			double a = Random.Float( 6.28f );
			float v = Random.Float( 24, 62 );
			dx = (float) Math.cos( a )*v;
			dy = (float) Math.sin( a )*v*0.8f;
			x = fromX;
			y = fromY;
		}

		@Override
		public void update() {
			super.update();
			time += Game.elapsed;
			x = Math.round( fromX + dx*time );
			y = Math.round( fromY + dy*time + 60*time*time );
			alpha( Math.min( 1, (0.55f - time)*6 ) );
			if (time > 0.55f) killAndErase();
		}
	}

	//where the light is going to fall. Pale blue: cells filled with red are kept for elites
	private class Marks extends Group {
		private final int[][] shown = new int[EYES][];

		@Override
		public void update() {
			super.update();
			if (paths[0] == shown[0] && paths[1] == shown[1] && paths[2] == shown[2]) return;
			for (int e = 0; e < EYES; e++) shown[e] = paths[e];
			TreeSet<Integer> now = new TreeSet<>();
			for (int[] p : shown) for (int c : p) now.add( c );
			for (Object o : members.toArray()) if (o != null) ((Gizmo) o).killAndErase();
			clear();
			for (int c : now){
				int x = c % N * 16, y = c / N * 16;
				block( x, y, 16, 16, 0x38A8E8F6 );
				for (int k = 0; k < 4; k++){
					boolean right = k % 2 == 1, low = k > 1;
					block( x + (right ? 12 : 1), y + (low ? 14 : 1), 3, 1, 0xE6CEF6FF );
					block( x + (right ? 14 : 1), y + (low ? 12 : 2), 1, 2, 0xE6CEF6FF );
				}
			}
		}

		private void block( int x, int y, int w, int h, int color ){
			ColorBlock b = new ColorBlock( w, h, color );
			b.x = x;
			b.y = y;
			add( b );
		}
	}

	private class Light extends Group {
		static final float LASTS = 0.4f;
		private final int e;

		Light( int e ){
			this.e = e;
		}

		@Override
		public void update() {
			super.update();
			int[] ray = rays.getAndSet( e, null );
			if (ray != null){
				show( ray );
				shines[e] = LASTS;
			}
			if (shines[e] <= 0) return;
			float time = shines[e] -= Game.elapsed;
			float a = Math.max( 0, Math.min( 1, time/LASTS*2 ) );
			for (int i = 0; i < members.size(); i++) ((ColorBlock) members.get( i )).am = i == 0 ? a*0.45f : a;
			if (time <= 0) for (Object o : members.toArray()) ((Gizmo) o).visible = false;
		}

		private void show( int[] r ){
			for (Object o : members.toArray()) if (o != null) ((Gizmo) o).killAndErase();
			clear();
			float X = heart % N * 16, Y = heart / N * 16;
			float x0 = e == WEST ? X - 26 : e == NORTH ? X + 8 : X + 42, y0 = e == NORTH ? Y - 40 : Y + 7;
			float x1 = r[0] % N * 16 + 8, y1 = r[0] / N * 16 + 8;
			if (r[1] == 1){
				x1 = e == WEST ? X - 3 : e == NORTH ? X + 8 : X + 19;
				y1 = e == NORTH ? Y - 16 : Y + 7;
			}
			float length = (float) MineLayout.hyp( x1-x0, y1-y0 ), angle = (float) Math.toDegrees( Math.atan2( y1-y0, x1-x0 ) );
			int[] wide = { 7, 5, 3 }, colors = { 0xFF62B5BC, 0xFFA6F0FF, 0xFFFFFFFF };
			for (int i = 0; i < 3; i++){
				ColorBlock b = new ColorBlock( length, wide[i], colors[i] );
				//turned around its left end; a block is one pixel drawn larger
				b.origin.set( 0, 0.5f );
				b.x = x0;
				b.y = y0 - 0.5f;
				b.angle = angle;
				add( b );
			}
		}
	}

	//--- saving

	private static final String CRACKS = "mine_heart", AWAKE = "mine_eyes_awake", STATE = "mine_eyes_state", HEAT = "mine_eyes_heat",
			BEAT = "mine_eyes_beat", PATH = "mine_eyes_path", ENDS = "mine_eyes_ends";

	void store( Bundle b ){
		b.put( CRACKS, cracks );
		b.put( AWAKE, awake );
		b.put( STATE, state );
		b.put( BEAT, beat );
		for (int e = 0; e < EYES; e++) b.put( PATH + e, paths[e] );
		b.put( ENDS, ends );
	}

	void restore( Bundle b ){
		//a game saved before the eyes had a state each starts this room over
		if (!b.contains( STATE )){
			if (b.contains( CRACKS ) && b.getInt( CRACKS ) == 3) cracks = BREAKS;
			return;
		}
		cracks = b.getInt( CRACKS );
		awake = b.getBoolean( AWAKE );
		System.arraycopy( b.getIntArray( STATE ), 0, state, 0, EYES );
		//for a short while it took six cracks to break it
		if (b.contains( HEAT )) cracks = cracks >= 6 ? BREAKS : cracks/2;
		beat = b.getInt( BEAT );
		for (int e = 0; e < EYES; e++) paths[e] = b.getIntArray( PATH + e );
		System.arraycopy( b.getBooleanArray( ENDS ), 0, ends, 0, EYES );
	}
}
