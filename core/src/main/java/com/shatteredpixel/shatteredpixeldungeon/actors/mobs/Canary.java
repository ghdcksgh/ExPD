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
import com.shatteredpixel.shatteredpixeldungeon.levels.VeinLevel;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CanarySprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.tweeners.Delayer;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.LinkedHashSet;

public class Canary extends Mob implements WarnedCells.Source {

	private static final float DEFENSE = 0.10f;
	private static final int DRIFT = 3, DRIFT_LOW = 2, FLAIL = 4, SPENT = 6, RAIN_WAIT = 2, CRY_WAIT = 4,
			BIRTH = 2, REGEN = 5, OVERSHOOT = 3, SHOT_RANGE = 8;

	public static final int NONE = 0, RAIN = 1, DIVE = 2, TWIN = 3, CRY = 4;
	//what deals the damage right now
	private static final int SHOT = 10, COPY = 11;

	//the move shown on the floor: which, cells, turns until it comes down
	private int move = NONE;
	private int[] cells = null;
	private int turns = 0;
	//the move after the drifting
	private int next = RAIN;
	private int drift = DRIFT;
	//turns left on the floor, and whether it flails (a missed dive) or lies spent (after the cry)
	private int down = 0;
	private boolean flailing = false;
	//turns of being born
	private int birth = 0;
	//scattered at half health: turns until it is whole again
	private int scatter = 0;
	private boolean halved = false, toScatter = false;
	//the hero is outside the hollow
	private boolean away = false;
	//the big feathers standing in the floor
	private int[] feathers = new int[0];
	private int from = -1, end = -1, aim = -1, copyFrom = -1, copyEnd = -1;
	private int[] copyCells = null;
	//the first of two dives in a row (below half health) does not end on the floor
	private boolean firstOfTwo = false;
	//the cell the small feathers fly at
	private int shotAt = -1;

	private int dealing = NONE;

	private CanarySprite.Copy copy;

	{
		spriteClass = CanarySprite.class;

		HP = HT = 120;
		defenseSkill = 8;
		EXP = 20;
		maxLvl = 16;
		flying = true;

		properties.add( Property.BOSS );
		properties.add( Property.INORGANIC );

		state = FIGHT = new Fight();
	}

	private AiState FIGHT;

	//--- what the sprite asks

	public int down(){ return down; }
	public boolean flailing(){ return flailing; }
	public int charging(){ return cells != null && move == CRY ? turns : 0; }
	public boolean raining(){ return cells != null && move == RAIN; }
	public boolean aiming(){ return cells != null && (move == DIVE || move == TWIN); }
	public boolean isGone(){ return away || scatter > 0; }
	public boolean away(){ return away; }
	public int shotAt(){ return shotAt; }
	public int[] feathers(){ return feathers; }

	//close blows do not reach it
	public boolean aloft(){
		return down == 0;
	}

	@Override
	public int[] warnedCells() {
		return cells;
	}

	@Override
	public boolean strongWarning() {
		return true;
	}

	@Override
	public boolean hitsNext() {
		return turns <= 1;
	}

	private VeinLevel level(){
		return (VeinLevel) Dungeon.level;
	}

	private boolean low(){
		return HP <= HT/2;
	}

	private int driftTurns(){
		return low() ? DRIFT_LOW : DRIFT;
	}

	//--- being born from the great crystal

	public void born(){
		birth = BIRTH;
	}

	//it comes out of the broken crystal: only now its bar, its cry and its song (VeinLevel.wake)
	public void shown(){
		BossHealthBar.assignBoss( this );
		Sample.INSTANCE.play( Assets.Sounds.CHALLENGE, 1f, 1.3f );
		song( true );
	}

	private void song( boolean on ){
		if (on) Music.INSTANCE.play( Assets.Music.CAVES_BOSS, true );
		else    Dungeon.level.playLevelMusic();
	}

	//--- the turns

	private class Fight implements AiState {
		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			Hero hero = Dungeon.hero;

			if (birth > 0){
				if (--birth == 0) sprite.idle();
				spend( TICK );
				return true;
			}

			//the hero left the hollow: whatever it did stops, it circles and heals
			if (!level().inHollow( hero.pos ) || !hero.isAlive()){
				if (!away) leave();
				if (HP < HT) HP = Math.min( HT, HP + REGEN );
				if (HP == HT && (feathers.length > 0 || next != RAIN || halved)){
					feathers = new int[0];
					next = RAIN;
					halved = false;
					drift = DRIFT;
				}
				spend( TICK );
				return true;
			}
			if (away){
				away = false;
				if (sprite instanceof CanarySprite) ((CanarySprite) sprite).reform();
				song( true );
				spend( TICK );
				return true;
			}

			if (toScatter){
				toScatter = false;
				return scatter();
			}
			if (scatter > 0){
				if (--scatter == 0){
					if (sprite instanceof CanarySprite) ((CanarySprite) sprite).reform();
					drift = driftTurns();
				}
				spend( TICK );
				return true;
			}

			if (down > 0){
				if (--down == 0){
					if (!flailing) song( true );
					flailing = false;
					drift = driftTurns();
					if (sprite instanceof CanarySprite) ((CanarySprite) sprite).getUp();
					if (Dungeon.level.heroFOV[pos]) Sample.INSTANCE.play( Assets.Sounds.PUFF, 0.8f, 1.3f );
				} else {
					sprite.idle();
				}
				spend( TICK );
				return true;
			}

			if (cells != null){
				if (--turns <= 0) return strike();
				sprite.idle();
				spend( TICK );
				return true;
			}

			if (drift > 0){
				drift--;
				if (drift == driftTurns() - 2 && canShoot( hero )){
					enemy = hero;
					shotAt = hero.pos;
					return doAttack( hero );
				}
				hover( hero );
				spend( TICK );
				return true;
			}

			return begin( hero );
		}
	}

	@Override
	protected boolean act() {
		if (state != FIGHT) state = FIGHT;
		return super.act();
	}

	//--- drifting: it keeps a few cells from the hero and moves a step at a time

	private boolean open( int cell ){
		return cell >= 0 && cell < Dungeon.level.length() && level().inHollow( cell ) && !Dungeon.level.solid[cell];
	}

	private boolean free( int cell ){
		return open( cell ) && (Actor.findChar( cell ) == null || Actor.findChar( cell ) == this);
	}

	private void hover( Hero hero ){
		int best = -1;
		float score = -1e9f;
		for (int d : PathFinder.NEIGHBOURS9){
			int c = pos + d;
			if (!free( c )) continue;
			float dist = Dungeon.level.trueDistance( c, hero.pos );
			float s = -Math.abs( dist - 4 ) + Random.Float( 0.8f );
			if (d == 0) s += 0.3f;
			if (s > score){
				score = s;
				best = c;
			}
		}
		if (best >= 0 && best != pos){
			int old = pos;
			move( best, true );
			if (sprite != null && sprite.parent != null) ((CanarySprite) sprite).flyTo( best, 0.35f, false, null );
			else sprite.place( best );
			if (old != pos) sprite.turnTo( pos, hero.pos );
		} else {
			sprite.turnTo( pos, hero.pos );
		}
	}

	private boolean canShoot( Hero hero ){
		if (Dungeon.level.distance( pos, hero.pos ) > SHOT_RANGE || !fieldOfView[hero.pos]) return false;
		return new Ballistica( pos, hero.pos, Ballistica.PROJECTILE ).collisionPos == hero.pos;
	}

	//--- the moves

	private boolean begin( Hero hero ){
		int m = next;
		if (m == CRY && feathers.length == 0){
			//nothing to stand by: it throws feathers first, and the cry comes after
			startRain( hero );
			next = CRY;
			return true;
		}
		switch (m){
			case RAIN: default: startRain( hero ); next = DIVE; break;
			case DIVE:
				firstOfTwo = low();
				startDive( hero, false );
				next = low() ? TWIN : CRY;
				break;
			case TWIN:
				firstOfTwo = false;
				startDive( hero, true );
				next = CRY;
				break;
			case CRY: startCry(); next = RAIN; break;
		}
		return true;
	}

	private void show( int which, int[] where, int wait ){
		move = which;
		cells = where;
		turns = wait;
		sprite.idle();
		if (Dungeon.level.heroFOV[pos]) Dungeon.hero.interrupt();
		spend( TICK );
	}

	private void startRain( Hero hero ){
		ArrayList<Integer> mids = new ArrayList<>();
		mids.add( hero.pos );
		ArrayList<Integer> spots = new ArrayList<>();
		for (int c = 0; c < Dungeon.level.length(); c++){
			int d = Dungeon.level.distance( c, hero.pos );
			if (open( c ) && d >= 3 && d <= 6) spots.add( c );
		}
		java.util.Collections.shuffle( spots, new java.util.Random( Random.Int( Integer.MAX_VALUE ) ) );
		for (int c : spots){
			if (mids.size() >= 3) break;
			boolean ok = true;
			for (int m : mids) ok &= Dungeon.level.distance( c, m ) >= 3;
			if (ok) mids.add( c );
		}
		rainMids = new int[mids.size()];
		LinkedHashSet<Integer> area = new LinkedHashSet<>();
		for (int i = 0; i < mids.size(); i++){
			rainMids[i] = mids.get( i );
			for (int d : PathFinder.NEIGHBOURS9) if (open( mids.get( i ) + d )) area.add( mids.get( i ) + d );
		}
		sprite.turnTo( pos, hero.pos );
		if (sprite instanceof CanarySprite && Dungeon.level.heroFOV[pos]){
			if (Dungeon.level.heroFOV[pos]) Sample.INSTANCE.play( Assets.Sounds.CHARGEUP, 0.8f, 1.4f );
			((CanarySprite) sprite).rise( null );
		}
		show( RAIN, toArray( area ), RAIN_WAIT );
	}

	private int[] rainMids = new int[0];

	private void startDive( Hero hero, boolean twin ){
		aim = hero.pos;
		int start = start( aim, -1 );
		from = start;
		if (start != pos){
			move( start, false );
			if (sprite.parent != null) ((CanarySprite) sprite).flyTo( start, 0.3f, false, null );
			else sprite.place( start );
		}
		sprite.turnTo( pos, aim );
		int[] e = new int[1];
		int[] lane = lane( from, aim, e );
		end = e[0];
		LinkedHashSet<Integer> all = new LinkedHashSet<>();
		for (int c : lane) all.add( c );
		copyCells = null;
		copyFrom = copyEnd = -1;
		if (twin){
			copyFrom = start( aim, from );
			if (copyFrom >= 0 && copyFrom != from){
				int[] e2 = new int[1];
				copyCells = lane( copyFrom, aim, e2 );
				copyEnd = e2[0];
				for (int c : copyCells) all.add( c );
				showCopy();
			} else {
				copyFrom = -1;
			}
		}
		if (Dungeon.level.heroFOV[pos]) Sample.INSTANCE.play( Assets.Sounds.CHARGEUP, 0.7f, twin ? 1.7f : 1.5f );
		show( twin ? TWIN : DIVE, toArray( all ), 1 );
		mainLane = lane;
	}

	private int[] mainLane = new int[0];

	private void showCopy(){
		if (copy != null) copy.vanish();
		copy = null;
		if (copyFrom < 0 || sprite == null || sprite.parent == null) return;
		int w = Dungeon.level.width();
		copy = new CanarySprite.Copy( copyFrom, aim % w < copyFrom % w );
		CellEmitter.get( pos ).burst( Speck.factory( Speck.LIGHT ), 8 );
	}

	//a cell 4 to 6 steps from the aim with a clear way to it: near itself, or (for the double) at another angle than other
	private int start( int aim, int other ){
		int w = Dungeon.level.width(), best = -1;
		float score = -1e9f;
		for (int c = 0; c < Dungeon.level.length(); c++){
			if (!free( c ) || c == aim) continue;
			float d = Dungeon.level.trueDistance( c, aim );
			if (d < 3.6f || d > 6.4f) continue;
			if (other >= 0 && Actor.findChar( c ) != null) continue;
			if (!clear( c, aim )) continue;
			float s;
			if (other < 0){
				s = -Dungeon.level.trueDistance( c, pos ) + Random.Float( 1.5f );
			} else {
				if (c == other) continue;
				double a1 = Math.atan2( other / w - aim / w, other % w - aim % w ), a2 = Math.atan2( c / w - aim / w, c % w - aim % w );
				double da = Math.abs( a1 - a2 );
				if (da > Math.PI) da = 2*Math.PI - da;
				da = Math.toDegrees( da );
				if (da < 60 || da > 150) continue;
				s = -(float) Math.abs( da - 105 ) / 20f + Random.Float( 1.5f );
			}
			if (s > score){
				score = s;
				best = c;
			}
		}
		return best >= 0 ? best : (other < 0 ? pos : -1);
	}

	private boolean clear( int a, int b ){
		Ballistica l = new Ballistica( a, b, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID );
		for (int c : l.subPath( 1, l.dist )) if (!open( c )) return false;
		return l.collisionPos == b;
	}

	//the cells three wide from a cell through the aim and up to OVERSHOOT cells past it; end[0] = where it ends
	private int[] lane( int a, int aim, int[] end ){
		int w = Dungeon.level.width();
		float ax = a % w, ay = a / w, tx = aim % w, ty = aim / w, dx = tx - ax, dy = ty - ay, L = (float) Math.hypot( dx, dy );
		if (L < 0.5f){
			dx = 1; dy = 0; L = 0;
		} else {
			dx /= L; dy /= L;
		}
		float len = L;
		for (int k = 1; k <= OVERSHOOT; k++){
			int c = Math.round( ty + dy*k ) * w + Math.round( tx + dx*k );
			if (!open( c )) break;
			len = L + k;
		}
		end[0] = Math.round( ay + dy*len ) * w + Math.round( ax + dx*len );
		ArrayList<Integer> out = new ArrayList<>();
		int r = (int) Math.ceil( len ) + 2;
		for (int y = (int) ay - r; y <= ay + r; y++) for (int x = (int) ax - r; x <= ax + r; x++){
			int c = y*w + x;
			if (x < 0 || y < 0 || x >= w || y >= Dungeon.level.height() || !open( c )) continue;
			float px = x - ax, py = y - ay, t = px*dx + py*dy, n = Math.abs( -px*dy + py*dx );
			if (t >= 0.5f && t <= len + 0.5f && n <= 1.2f) out.add( c );
		}
		int[] o = new int[out.size()];
		for (int i = 0; i < o.length; i++) o[i] = out.get( i );
		return o;
	}

	private void startCry(){
		int w = Dungeon.level.width();
		float mx = 0, my = 0;
		for (int f : feathers){
			mx += f % w;
			my += f / w;
		}
		mx /= feathers.length;
		my /= feathers.length;
		int best = pos;
		float bd = 1e9f;
		for (int c = 0; c < Dungeon.level.length(); c++){
			if (!free( c )) continue;
			float d = (float) Math.hypot( c % w - mx, c / w - my );
			if (d < bd){
				bd = d;
				best = c;
			}
		}
		if (best != pos){
			move( best, false );
			if (sprite.parent != null) ((CanarySprite) sprite).flyTo( best, 0.5f, false, null );
			else sprite.place( best );
		}
		boolean[] safe = safe();
		ArrayList<Integer> hit = new ArrayList<>();
		for (int c = 0; c < Dungeon.level.length(); c++) if (open( c ) && !safe[c]) hit.add( c );
		Music.INSTANCE.end();
		if (Dungeon.level.heroFOV[pos]){
			GLog.w( Messages.get( this, "cry" ) );
			Sample.INSTANCE.play( Assets.Sounds.CHARGEUP, 1f, 0.7f );
		}
		show( CRY, toArray( hit ), CRY_WAIT );
	}

	private boolean[] safe(){
		boolean[] safe = new boolean[Dungeon.level.length()];
		for (int f : feathers) for (int d : PathFinder.NEIGHBOURS9) if (f + d >= 0 && f + d < safe.length) safe[f + d] = true;
		return safe;
	}

	private static int[] toArray( java.util.Collection<Integer> c ){
		int[] o = new int[c.size()];
		int i = 0;
		for (int v : c) o[i++] = v;
		return o;
	}

	//--- the moment it comes down

	private boolean strike(){
		final int which = move;
		final int[] where = cells;
		cells = null;
		move = NONE;
		spend( TICK );
		boolean seen = sprite != null && sprite.parent != null && (Dungeon.level.heroFOV[pos] || Dungeon.level.heroFOV[Dungeon.hero.pos]);

		switch (which){
			case RAIN: {
				//the feathers fall (StuckFeathers lets them drop) and strike when they are down
				int[] f = new int[feathers.length + rainMids.length];
				System.arraycopy( feathers, 0, f, 0, feathers.length );
				System.arraycopy( rainMids, 0, f, feathers.length, rainMids.length );
				feathers = unique( f );
				drift = driftTurns();
				sprite.idle();
				if (seen){
					sprite.parent.add( new Delayer( 0.3f ){
						@Override
						protected void onComplete() {
							hitAll( where, RAIN );
							next();
						}
					} );
					return false;
				}
				hitAll( where, RAIN );
				return true;
			}
			case DIVE: case TWIN: {
				final boolean heroHit = contains( mainLane, Dungeon.hero.pos );
				final boolean crashes = !heroHit && !firstOfTwo;
				final int to = crashes ? skid() : landing( end );
				final int[] copyWay = which == TWIN ? copyCells : null;
				final int start = pos;
				if (to != pos) move( to, false );
				if (crashes){
					down = FLAIL;
					flailing = true;
				} else {
					drift = which == DIVE && firstOfTwo ? 0 : driftTurns();
				}
				final CanarySprite.Copy c = copy;
				copy = null;
				if (seen){
					float time = 0.05f * Math.max( 2, Dungeon.level.distance( start, to ) );
					if (c != null && copyEnd >= 0) c.diveTo( copyEnd, time );
					((CanarySprite) sprite).flyTo( to, time, true, new Callback() {
						@Override
						public void call() {
							hitAll( mainLane, DIVE );
							if (copyWay != null) hitAll( copyWay, COPY );
							if (crashes){
								((CanarySprite) sprite).crash();
								if (Dungeon.level.heroFOV[pos]){
									Sample.INSTANCE.play( Assets.Sounds.ROCKS, 0.7f, 1.2f );
									sprite.showStatus( CharSprite.WARNING, Messages.get( Canary.this, "crash" ) );
								}
							} else {
								sprite.idle();
							}
							next();
						}
					} );
					return false;
				}
				if (c != null) c.vanish();
				sprite.place( to );
				hitAll( mainLane, DIVE );
				if (copyWay != null) hitAll( copyWay, COPY );
				sprite.idle();
				return true;
			}
			case CRY: {
				feathers = new int[0];
				down = SPENT;
				flailing = false;
				if (seen){
					GameScene.flash( 0x66DDF6F2 );
					Sample.INSTANCE.play( Assets.Sounds.BLAST, 0.9f, 1.3f );
					for (int c : where) if (Dungeon.level.heroFOV[c] && Random.Int( 3 ) == 0) CellEmitter.get( c ).burst( Speck.factory( Speck.LIGHT ), 2 );
				}
				hitAll( where, CRY );
				if (seen && sprite instanceof CanarySprite){
					((CanarySprite) sprite).release( null );
					sprite.showStatus( CharSprite.WARNING, Messages.get( this, "spent" ) );
				}
				return true;
			}
		}
		return true;
	}

	private static boolean contains( int[] a, int v ){
		if (a == null) return false;
		for (int x : a) if (x == v) return true;
		return false;
	}

	private static int[] unique( int[] a ){
		LinkedHashSet<Integer> s = new LinkedHashSet<>();
		for (int v : a) s.add( v );
		return toArray( s );
	}

	//a free cell at or before this one on the way
	private int landing( int cell ){
		if (free( cell )) return cell;
		int best = pos;
		int bd = Integer.MAX_VALUE;
		for (int c : mainLane){
			if (!free( c )) continue;
			int d = Dungeon.level.distance( c, cell );
			if (d < bd){
				bd = d;
				best = c;
			}
		}
		return best;
	}

	//a missed dive hits the floor at the aim and slides on one or two cells
	private int skid(){
		int w = Dungeon.level.width();
		float dx = aim % w - from % w, dy = aim / w - from / w, L = (float) Math.max( 0.5, Math.hypot( dx, dy ) );
		dx /= L;
		dy /= L;
		int slide = Random.IntRange( 1, 2 );
		for (int k = slide; k >= 0; k--){
			int c = Math.round( aim / w + dy*k ) * w + Math.round( aim % w + dx*k );
			if (free( c ) && (k == 0 || clear( aim, c ) || Dungeon.level.adjacent( aim, c ))) return c;
		}
		return landing( aim );
	}

	private void hitAll( int[] where, int what ){
		if (where == null) return;
		dealing = what;
		for (int c : where){
			Char ch = Actor.findChar( c );
			if (ch == null || ch == this || !ch.isAlive()) continue;
			attack( ch, 1, 0, INFINITE_ACCURACY );
		}
		dealing = NONE;
	}

	@Override
	public int damageRoll() {
		switch (dealing){
			case RAIN: return Random.NormalIntRange( 8, 12 );
			case DIVE: return Random.NormalIntRange( 10, 15 );
			case COPY: return Random.NormalIntRange( 3, 5 );
			case CRY:  return Random.NormalIntRange( 12, 18 );
			default:   return Random.NormalIntRange( 4, 8 );
		}
	}

	@Override
	public int attackSkill( Char target ) {
		return 14;
	}

	//--- scattering at half health, and when the hero walks out

	private boolean scatter(){
		if (cells != null){
			next = move;
			cells = null;
			move = NONE;
		}
		if (copy != null) copy.vanish();
		copy = null;
		down = 0;
		flailing = false;
		int to = farFrom( Dungeon.hero.pos );
		if (Dungeon.level.heroFOV[pos]){
			GLog.w( Messages.get( this, "scatter" ) );
			Sample.INSTANCE.play( Assets.Sounds.PUFF, 1f, 1.5f );
		}
		if (to != pos) move( to, false );
		scatter = 2;
		if (sprite instanceof CanarySprite) ((CanarySprite) sprite).scatterTo( to, null );
		spend( TICK );
		return true;
	}

	private int farFrom( int cell ){
		ArrayList<Integer> c = new ArrayList<>();
		for (int i = 0; i < Dungeon.level.length(); i++) if (free( i ) && Dungeon.level.distance( i, cell ) >= 5 && Dungeon.level.distance( i, cell ) <= 8) c.add( i );
		return c.isEmpty() ? pos : Random.element( c );
	}

	private void leave(){
		away = true;
		if (cells != null){
			next = move;
			cells = null;
			move = NONE;
		}
		if (copy != null) copy.vanish();
		copy = null;
		down = 0;
		flailing = false;
		scatter = 0;
		toScatter = false;
		drift = 0;
		int mid = level().hollowMiddle();
		int to = free( mid ) ? mid : pos;
		if (to != pos) move( to, false );
		if (sprite instanceof CanarySprite){
			sprite.place( pos );
			((CanarySprite) sprite).circle( pos );
		}
		song( false );
	}

	@Override
	public void damage( int dmg, Object src ) {
		if (isGone() || birth > 0) return;
		super.damage( dmg, src );
		if (isAlive() && !halved && low()){
			halved = true;
			toScatter = true;
		}
	}

	@Override
	public int defenseProc( Char enemy, int damage ) {
		return com.shatteredpixel.shatteredpixeldungeon.actors.mobs.EmptyClothes.lowered( super.defenseProc( enemy, damage ), DEFENSE );
	}

	@Override
	public boolean isInvulnerable( Class effect ) {
		return isGone() || birth > 0 || super.isInvulnerable( effect );
	}

	@Override
	public void die( Object cause ) {
		cells = null;
		if (copy != null) copy.vanish();
		copy = null;
		super.die( cause );
		GLog.p( Messages.get( this, "gone" ) );
		song( false );
		if (Dungeon.level instanceof VeinLevel) ((VeinLevel) Dungeon.level).canaryFell();
	}

	//nothing calls it anywhere: it keeps to the hollow by its own rules
	@Override
	public void beckon( int cell ) {
	}

	@Override
	public void notice() {
	}

	@Override
	protected boolean getCloser( int target ) {
		return false;
	}

	@Override
	protected boolean getFurther( int target ) {
		return false;
	}

	@Override
	public float lootChance() {
		return 0;
	}

	private static final String MOVE = "move", CELLS = "cells", TURNS = "turns", NEXT = "next", DRIFT_LEFT = "drift", DOWN = "down",
			FLAILING = "flailing", BIRTH_LEFT = "birth", SCATTER = "scatter", HALVED = "halved", TO_SCATTER = "to_scatter",
			AWAY = "away", FEATHERS = "feathers", FROM = "from", END = "end", AIM = "aim", COPY_FROM = "copy_from",
			COPY_END = "copy_end", COPY_CELLS = "copy_cells", FIRST = "first_of_two", MAIN = "main_lane", MIDS = "rain_mids";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( MOVE, move );
		if (cells != null) bundle.put( CELLS, cells );
		bundle.put( TURNS, turns );
		bundle.put( NEXT, next );
		bundle.put( DRIFT_LEFT, drift );
		bundle.put( DOWN, down );
		bundle.put( FLAILING, flailing );
		bundle.put( BIRTH_LEFT, birth );
		bundle.put( SCATTER, scatter );
		bundle.put( HALVED, halved );
		bundle.put( TO_SCATTER, toScatter );
		bundle.put( AWAY, away );
		bundle.put( FEATHERS, feathers );
		bundle.put( FROM, from );
		bundle.put( END, end );
		bundle.put( AIM, aim );
		bundle.put( COPY_FROM, copyFrom );
		bundle.put( COPY_END, copyEnd );
		if (copyCells != null) bundle.put( COPY_CELLS, copyCells );
		bundle.put( FIRST, firstOfTwo );
		bundle.put( MAIN, mainLane );
		bundle.put( MIDS, rainMids );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		state = FIGHT;
		move = bundle.getInt( MOVE );
		cells = bundle.contains( CELLS ) ? bundle.getIntArray( CELLS ) : null;
		turns = bundle.getInt( TURNS );
		next = bundle.getInt( NEXT );
		drift = bundle.getInt( DRIFT_LEFT );
		down = bundle.getInt( DOWN );
		flailing = bundle.getBoolean( FLAILING );
		birth = bundle.getInt( BIRTH_LEFT );
		scatter = bundle.getInt( SCATTER );
		halved = bundle.getBoolean( HALVED );
		toScatter = bundle.getBoolean( TO_SCATTER );
		away = bundle.getBoolean( AWAY );
		feathers = bundle.getIntArray( FEATHERS );
		from = bundle.getInt( FROM );
		end = bundle.getInt( END );
		aim = bundle.getInt( AIM );
		copyFrom = bundle.getInt( COPY_FROM );
		copyEnd = bundle.getInt( COPY_END );
		copyCells = bundle.contains( COPY_CELLS ) ? bundle.getIntArray( COPY_CELLS ) : null;
		firstOfTwo = bundle.getBoolean( FIRST );
		mainLane = bundle.getIntArray( MAIN );
		rainMids = bundle.getIntArray( MIDS );
		if (feathers == null) feathers = new int[0];
		if (mainLane == null) mainLane = new int[0];
		if (rainMids == null) rainMids = new int[0];
		if (HP > 0 && !away) BossHealthBar.assignBoss( this );
	}

	public void spriteReady(){
		if (move == TWIN && cells != null && copyFrom >= 0) showCopy();
	}
}
