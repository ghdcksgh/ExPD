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
package com.shatteredpixel.shatteredpixeldungeon.scenes;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Pain;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.Tactics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SmokeParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGrenade;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Trial;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PointF;

import java.util.ArrayList;

//Extract Pixel Dungeon: TEMPORARY throwing a test grenade. Press anywhere and drag: the finger sets the way and
// how far (at most MAX_REACH cells; up to the first wall the finger is where it lands, past it each cell of drag
// counts BEYOND_GAIN). The path is drawn: a wall on the way bounces it like a
// ball off a cushion, keeping BOUNCE_KEEP of the reach left but at least MIN_AFTER_BOUNCE cells, so aiming at a
// wall always banks it (MAX_BOUNCES at most). It flies over low cover and stops
// on anyone in its way. Where it will go off, the cells it will blow up are lit: red where it hurts most. Let go to
// throw (one turn); let go back on yourself to call it off.
// It always leaves from his own cell. A wall's end corner is shaved a little (CORNER_CUT): a throw just grazing it
// gets past, a deeper one meets the wall; at a corner right in front of him his hand reaches out to his cell's edge.
// The fuse is real seconds (FUSE, as Tarkov's F-1 and RGD-5) and, as in Tarkov, starts when it leaves the hand: no
// cooking. It flies FLY_SPEED cells a second (the fuse burning, a bar over it), and if the fuse ended on the way it
// would go off in the air (the preview shows where; with today's numbers it never reaches that far). Landed, it lies
// burning and goes off LANDED_TURNS turns later (GrenadeFuse).
public class GrenadeAim extends PointerAim {

	public static final float FUSE = 3.5f;
	//once it lies still, it goes off this many turns later
	public static final float LANDED_TURNS = 2f;
	public static final float MAX_REACH = 12f, BOUNCE_KEEP = 0.85f, MIN_AFTER_BOUNCE = 2f;
	//dragged past the first wall on the way, a cell of drag is this many cells of throw
	public static final float BEYOND_GAIN = 2.5f;
	//a wall's end corner is shaved off slantwise this far (of a cell) along each side: a throw grazing it gets past
	public static final float CORNER_CUT = 0.3f;
	//how far from the middle of his cell his hand can let go, to throw round a corner right in front of him
	public static final float HAND_REACH = 0.45f;
	public static final int MAX_BOUNCES = 2;
	public static final float GLASS_COST = 3f;
	private static final float PAST_GLASS = 1.6f;
	private static final float STEP = 0.05f, FLY_SPEED = 14f;

	private final TestGrenade grenade;
	private final Overlay overlay = new Overlay();

	private static final int IDLE = 0, HOLDING = 1, FLYING = 2, DONE = 3;
	private int phase = IDLE;

	//the finger, in cells (cell centres on whole numbers)
	private float fx, fy;
	//the path: where it starts, each bounce, where it stops; and the cell it stops in
	private final ArrayList<PointF> path = new ArrayList<>();
	private int landing = -1;
	//the panes on the way: which point of the path, which cell
	private final ArrayList<int[]> panes = new ArrayList<>();

	//in flight: how far along the path
	private float flown = 0;
	private int bouncesHeard = 0;
	//seconds of fuse burnt since it left the hand, and when the next tick sounds
	private float burnt = 0, nextTick = 0;

	public GrenadeAim( TestGrenade grenade ){
		this.grenade = grenade;
		//(over walls and furniture, as the sight of a gun: RecoilAim)
		GameScene.effectOverWalls( overlay );
	}

	@Override
	public void onSelect( Integer cell ) {
		if (cell == null && phase != FLYING) end();
	}

	@Override
	public String prompt() {
		return Messages.get( TestGrenade.class, com.watabou.utils.DeviceCompat.isDesktop() ? "prompt_mouse" : "prompt" );
	}

	private void hover(){
		Hero hero = Dungeon.hero;
		if (!com.watabou.utils.DeviceCompat.isDesktop() || !hero.ready || !hero.isAlive()) return;
		PointF m = PointerEvent.currentHoverPos();
		aimAt( m.x, m.y );
		landing = trace( hero, fx, fy, grenade.reach(), path, panes );
		if (landing == hero.pos && onSelf()) landing = -1;
		if (landing >= 0 && !hero.sprite.isMoving) hero.sprite.turnTo( hero.pos, cellOfPoint( fx, fy ) );
		overlay.show();
	}

	private void aimAt( float screenX, float screenY ){
		PointF at = Camera.main.screenToCamera( (int)screenX, (int)screenY );
		fx = at.x / DungeonTilemap.SIZE - 0.5f;
		fy = at.y / DungeonTilemap.SIZE - 0.5f;
	}

	private boolean onSelf(){
		int w = Dungeon.level.width();
		return Math.hypot( fx - Dungeon.hero.pos % w, fy - Dungeon.hero.pos / w ) < 0.75f;
	}

	//on its way, or a finger down
	public boolean busy(){
		return phase == HOLDING || phase == FLYING;
	}

	@Override
	public boolean holding() {
		return phase == HOLDING;
	}

	@Override
	public boolean press( int cell, PointerEvent event ) {
		if (phase != IDLE || !Dungeon.hero.ready) return false;
		phase = HOLDING;
		burnt = 0;
		drag( event );
		return true;
	}

	@Override
	public void drag( PointerEvent event ) {
		aimAt( event.current.x, event.current.y );
		plan();
	}

	@Override
	public void release( PointerEvent event ) {
		if (phase != HOLDING) return;
		drag( event );
		Hero hero = Dungeon.hero;
		int w = Dungeon.level.width();
		//let go back on yourself: no throw
		if (Math.hypot( fx - hero.pos % w, fy - hero.pos / w ) < 0.75f || landing < 0){
			phase = IDLE;
			overlay.clear();
			return;
		}
		//the pin comes out as it leaves the hand: the fuse burns from now
		phase = FLYING;
		flown = 0;
		bouncesHeard = 0;
		burnt = 0;
		nextTick = 1f;
		hero.busy();
		hero.sprite.turnTo( hero.pos, landing );
		Tactics.face( hero.pos, landing, false );
		Sample.INSTANCE.play( Assets.Sounds.GRENADE_PIN, 0.8f, 1f ); //his own
		Sample.INSTANCE.play( Assets.Sounds.MISS, 0.8f, 0.8f ); //his own
	}

	//the path from the hero toward the finger, walls bouncing it
	private void plan(){
		Hero hero = Dungeon.hero;
		int w = Dungeon.level.width();
		boolean away = Math.hypot( fx - hero.pos % w, fy - hero.pos / w ) >= 0.75f;
		//he turns the way he throws (which corners he leans out of follows it)
		if (away) Tactics.face( hero.pos, cellOfPoint( fx, fy ), false );
		landing = trace( hero, fx, fy, grenade.reach(), path, panes );
		if (landing == hero.pos && !away) landing = -1;
	}

	//the path a grenade thrown by `thrower` toward the point (fx, fy) takes, walls bouncing it, into `path`; returns
	// the cell it stops in (-1: no throw, the point is on the thrower). The hero's and the enemies' throws are the same
	// (GunnerDummy.throwGrenade). maxReach: how far it can be thrown (later by the strength stat, combat doc).
	// A stone (this one) glances off glass as off a wall; a grenade goes through it: `panes` takes the panes it breaks, each {point of the path, cell}
	public static int trace( Char thrower, float fx, float fy, float maxReach, ArrayList<PointF> path ){
		return trace( thrower, fx, fy, maxReach, path, null );
	}

	public static int trace( Char thrower, float fx, float fy, float maxReach, ArrayList<PointF> path, ArrayList<int[]> panes ){
		Level l = Dungeon.level;
		boolean glass = panes == null;
		if (panes != null) panes.clear();
		float gone = 0;
		int w = l.width();
		path.clear();
		float x = thrower.pos % w, y = thrower.pos / w;
		float dx = fx - x, dy = fy - y;
		float len = (float)Math.hypot( dx, dy );
		path.add( new PointF( x, y ) );
		if (len < 0.75f) return -1;
		//it leaves from his own cell: from the middle, or, when that way it would meet a wall at once (a corner right in
		// front of him), from the edge of his cell (HAND_REACH out to one side or the other, whichever flies farther):
		// his arm reaches round the corner
		if (flight( x, y, fx, fy, len, glass ) < 1.2f){
			float px = -dy / len, py = dx / len;
			float bestFar = flight( x, y, fx, fy, len, glass );
			float bx = x, by = y;
			for (int side : new int[]{ 1, -1 }){
				float hx = x + side * px * HAND_REACH, hy = y + side * py * HAND_REACH;
				float far = flight( hx, hy, fx, fy, (float)Math.hypot( fx - hx, fy - hy ), glass );
				if (far > bestFar + 0.5f){
					bestFar = far;
					bx = hx;
					by = hy;
				}
			}
			x = bx;
			y = by;
			path.set( 0, new PointF( x, y ) );
			dx = fx - x;
			dy = fy - y;
			len = (float)Math.hypot( dx, dy );
		}
		if (len < 0.5f) return -1;
		//up to the first wall the finger is where it lands; dragged past that wall, each cell of drag counts
		// BEYOND_GAIN cells, so a long bank shot needs only a short pull past the wall
		float toWall = Math.min( flight( x, y, fx, fy, len, glass ), len );
		dx /= len;
		dy /= len;
		float left = Math.min( toWall + (len - toWall) * BEYOND_GAIN, maxReach );
		int bounces = 0;
		int lastFree = thrower.pos;

		while (left > 0){
			float nx = x + dx * STEP, ny = y + dy * STEP;
			int cx = Math.round( x ), cy = Math.round( y ), nxc = Math.round( nx ), nyc = Math.round( ny );
			int next = nxc + w * nyc;
			if (blocked( nx, ny, glass )){
				if (bounces >= MAX_BOUNCES) break;
				//which face of the wall it met, by where it came from
				float ox = x - nxc, oy = y - nyc;
				boolean outX = Math.abs( ox ) >= 0.5f, outY = Math.abs( oy ) >= 0.5f;
				if (outX && !outY){
					dx = -dx;
				} else if (outY && !outX){
					dy = -dy;
				} else if (outX){
					//into a corner: whichever side is wall turns it back
					boolean flipX = wall( nxc + w * cy, glass ), flipY = wall( cx + w * nyc, glass );
					if (!flipX && !flipY) flipX = flipY = true;
					if (flipX) dx = -dx;
					if (flipY) dy = -dy;
				} else {
					//off a shaved corner's slanted face
					int sx = nx > nxc ? 1 : -1, sy = ny > nyc ? 1 : -1;
					float dot = dx * sx + dy * sy;
					dx -= dot * sx;
					dy -= dot * sy;
				}
				path.add( new PointF( x, y ) );
				bounces++;
				left = Math.max( left * BOUNCE_KEEP, MIN_AFTER_BOUNCE );
				continue;
			}
			if (nxc != cx || nyc != cy){
				Char ch = Actor.findChar( next );
				if (ch != null && ch != thrower){
					//it hits someone and drops there
					x = nxc;
					y = nyc;
					lastFree = next;
					break;
				}
				if (!l.solid[next]) lastFree = next;
				if (!glass && l.glassShut( next ) && !broken( l, panes, next )){
					panes.add( new int[]{ path.size(), next } );
					path.add( new PointF( nx, ny ) );
					left = Math.max( PAST_GLASS, Math.min( left, maxReach - gone - GLASS_COST ) );
				}
			}
			x = nx;
			y = ny;
			left -= STEP;
			gone += STEP;
		}
		path.add( new PointF( x, y ) );
		int end = cellOfPoint( x, y );
		return l.solid[end] ? lastFree : end;
	}

	//one that breaks as one with a pane it has gone through already
	private static boolean broken( Level l, ArrayList<int[]> panes, int cell ){
		for (int[] p : panes) for (int c : l.pane( p[1] )) if (c == cell) return true;
		return false;
	}

	//it is at the i-th point of its path: a pane there comes down. false: none there
	public static boolean crash( ArrayList<int[]> panes, int i, boolean mine ){
		for (int[] p : panes){
			if (p[0] != i) continue;
			if (!Dungeon.level.glassBroken( p[1] )){
				Dungeon.level.breakGlass( p[1] );
				TestGun.playGlass( p[1], mine );
			}
			return true;
		}
		return false;
	}

	//how far a straight flight from (x, y) toward (tx, ty) goes before it meets a wall (up to a cell past `len`)
	private static float flight( float x, float y, float tx, float ty, float len, boolean glass ){
		if (len < 0.01f) return 0;
		float dx = (tx - x) / len, dy = (ty - y) / len;
		for (float t = STEP; t < len + 1; t += STEP){
			if (blocked( x + dx * t, y + dy * t, glass )) return t;
		}
		return len + 1;
	}

	//is the point (px, py) inside a wall. Walls are their squares, except that a corner sticking out (a wall's end: both
	// cells beside that corner open) is shaved off slantwise by CORNER_CUT: a throw just grazing it gets past. Corners
	// where walls meet are not shaved, so a wall has no gaps.
	private static boolean blocked( float px, float py, boolean glass ){
		int w = Dungeon.level.width();
		int cx = Math.round( px ), cy = Math.round( py );
		int c = cx + w * cy;
		if (!wall( c, glass )) return false;
		float ox = px - cx, oy = py - cy;
		int sx = ox > 0 ? 1 : -1, sy = oy > 0 ? 1 : -1;
		boolean sticksOut = !wall( c + sx, glass ) && !wall( c + sy * w, glass );
		return !(sticksOut && Math.abs( ox ) + Math.abs( oy ) > 1f - CORNER_CUT);
	}

	static int cellOfPoint( float x, float y ){
		int w = Dungeon.level.width(), h = Dungeon.level.height();
		int cx = Math.max( 0, Math.min( w - 1, Math.round( x ) ) );
		int cy = Math.max( 0, Math.min( h - 1, Math.round( y ) ) );
		return cx + w * cy;
	}

	//(glass: does glass stop it)
	private static boolean wall( int cell, boolean glass ){
		if (com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow.of( Dungeon.hero ) != null && cell == Dungeon.hero.pos) return false;
		return cell < 0 || cell >= Dungeon.level.length() || Dungeon.level.losBlocking[cell] || glass && Dungeon.level.glassShut( cell );
	}

	public static float radius( TestGrenade.Kind kind ){
		switch (kind){
			case V40:   return 2.3f;
			case M7290: return 6.3f;
			case M18:   return 2.3f;
			default:    return Trial.oldGrenades() ? 3f : 4.3f;
		}
	}

	public static int blast( int at, int cell ){ return blast( TestGrenade.Kind.M67, at, cell ); }

	public static int blast( TestGrenade.Kind kind, int at, int cell ){
		Level l = Dungeon.level;
		//(the blast is down in the street, he is behind the sill above it)
		if (l.solid[cell] && !Tactics.lowCover( cell ) || com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow.at( cell ) != null) return 0;
		int w = l.width();
		int dx = at % w - cell % w, dy = at / w - cell / w;
		float far = radius( kind );
		if (dx * dx + dy * dy > far * far) return 0;
		if (kind == TestGrenade.Kind.M18) return Smoke.fills( at, cell ) ? 1 : 0;
		int d = l.distance( at, cell );
		if (cell != at && Tactics.traceShot( at, cell ) != cell) return 0;
		//(tried in TrialLevel: low cover between stops what flies about)
		if (kind == TestGrenade.Kind.M7290) return Smoke.between( at, cell ) ? 0 : 1;
		if (d > 1 && !Trial.oldGrenades() && Tactics.behindCover( at, cell )) return 0;
		return kind == TestGrenade.Kind.V40 ? dx * dx + dy * dy <= 1 ? 2 : 1 : d <= 1 ? 2 : 1;
	}

	//how many pieces of it hit someone there (blast 1)
	private static int pieces( TestGrenade.Kind kind, int at, int cell ){
		int w = Dungeon.level.width();
		int d = Math.round( (float) Math.hypot( at % w - cell % w, at / w - cell / w ) - 0.05f );
		return kind == TestGrenade.Kind.V40 ? d <= 1 ? 3 : 1 : d <= 2 ? 3 : d == 3 ? 2 : 1;
	}

	//it has stopped: what is left of the fuse burns on (GrenadeFuse), a turn for each second
	private void landed(){
		TestGun.playAt( Assets.Sounds.HIT_PARRY, landing, 0.6f, TestGun.STOP_FALL, 1.3f );
		GrenadeFuse.light( landing, grenade, grenade.kind().turns );
		done();
	}

	//the fuse ran out on the way
	private void wentOff( int at ){
		explode( at, grenade );
		done();
	}

	//the throw was the hero's turn
	private void done(){
		Hero hero = Dungeon.hero;
		Tactics.stopWatch();
		end();
		grenade.gone( hero );
		GameScene.ready();
		if (hero.isAlive()) hero.spendAndNext( Actor.TICK );
	}

	//the point `d` cells along the path, or null past its end
	private PointF pointAt( float d ){
		for (int i = 1; i < path.size(); i++){
			PointF a = path.get( i - 1 ), b = path.get( i );
			float seg = (float)Math.hypot( b.x - a.x, b.y - a.y );
			if (d <= seg){
				float t = seg == 0 ? 1 : d / seg;
				return new PointF( a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t );
			}
			d -= seg;
		}
		return null;
	}

	//where it will go off if thrown now: in the air on the way (the fuse runs out first), else where it stops
	private int blastCell(){
		PointF air = pointAt( (FUSE - burnt) * FLY_SPEED );
		return air != null ? cellOfPoint( air.x, air.y ) : landing;
	}

	//the fuse burning in flight: a tick each second, faster near the end
	private void burn(){
		burnt += Game.elapsed;
		if (burnt >= nextTick){
			PointF now = pointAt( flown );
			TestGun.playAt( Assets.Sounds.CLICK, now != null ? cellOfPoint( now.x, now.y ) : landing, 0.5f, TestGun.SMALL_FALL, FUSE - burnt < 1.5f ? 1.6f : 1.1f );
			nextTick += FUSE - burnt < 1.5f ? 0.5f : 1f;
		}
	}

	//the blast where it has stopped, and the cells it reaches (GrenadeFuse.act)
	public static void explode( int at, TestGrenade grenade ){
		Level l = Dungeon.level;
		final TestGrenade.Kind kind = grenade.kind();
		if (kind == TestGrenade.Kind.M18){
			TestGun.playAt( Assets.Sounds.GAS, at, 1f, TestGun.STOP_FALL, 1f );
			Smoke.at( at );
			return;
		}
		if (kind == TestGrenade.Kind.M7290){
			flash( at );
			return;
		}
		boolean small = kind == TestGrenade.Kind.V40;
		TestGun.playAt( Assets.Sounds.BLAST, at, small ? 0.85f : 1f, TestGun.SHOT_FALL, small ? 1.18f : 1f );
		PixelScene.shake( small ? 2 : 3, 0.3f );
		if (l.heroFOV[at]) CellEmitter.center( at ).burst( BlastParticle.FACTORY, 30 );
		for (int cell = 0; cell < l.length(); cell++){
			int hit = blast( kind, at, cell );
			if (hit == 0) continue;
			if (l.heroFOV[cell]) CellEmitter.get( cell ).burst( SmokeParticle.FACTORY, 4 );
			Char ch = Actor.findChar( cell );
			if (ch != null && ch.isAlive() && !Trial.oldGrenades()){
				fragments( at, ch, hit == 2, grenade );
			} else if (ch != null && ch.isAlive()){
				ch.damage( hit == 2 ? TestGrenade.BLAST_NEAR : TestGrenade.BLAST_FAR, grenade );
				com.shatteredpixel.shatteredpixeldungeon.items.guns.Voices.hit( ch, 0.45f );
				Pain.hit( ch );
				com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleed.wound( ch, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleed.BLAST );
			}
		}
		//panes within its reach come down
		boolean crash = false;
		for (int cell = 0; cell < l.length(); cell++){
			int gx = at % l.width() - cell % l.width(), gy = at / l.width() - cell / l.width();
			if (gx * gx + gy * gy > radius( kind ) * radius( kind ) || l.glassBroken( cell ) || !l.glass( cell ) || Tactics.traceShot( at, cell ) != cell) continue;
			l.breakGlass( cell );
			if (!crash) TestGun.playGlass( cell, true );
			crash = true;
		}
		//(his ears ring, near it: not in a room of its own)
		if (!Trial.oldGrenades()) deafen( at, DEAF_WITHIN, DEAF_BLAST );
		//everyone near hears it go off
		Tactics.heard( at, com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GunnerDummy.HEAR_RANGE );
	}

	private static final int DEAF_WITHIN = 6;
	private static final float DEAF_BLAST = 3, DEAF_FLASH = 6;

	private static void deafen( int at, int within, float turns ){
		Level l = Dungeon.level;
		for (Char ch : chars()) if (ch.isAlive() && l.distance( at, ch.pos ) <= within && TestGun.lineClear( at, ch.pos )) com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Deafened.hit( ch, turns );
	}

	private static ArrayList<Char> chars(){
		ArrayList<Char> all = new ArrayList<>();
		all.add( Dungeon.hero );
		all.addAll( java.util.Arrays.asList( Dungeon.level.mobs.toArray( new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob[0] ) ) );
		return all;
	}

	//the M7290: whoever it goes off before is blind, longer the nearer; with his back to it half as long
	private static final int BLIND_NEAR = 3;

	private static void flash( int at ){
		TestGun.playAt( Assets.Sounds.BLAST, at, 0.9f, TestGun.SHOT_FALL, 1.45f );
		int w = Dungeon.level.width();
		for (Char ch : chars()){
			if (!ch.isAlive() || blast( TestGrenade.Kind.M7290, at, ch.pos ) == 0) continue;
			boolean near = Math.hypot( at % w - ch.pos % w, at / w - ch.pos / w ) <= BLIND_NEAR + 0.3f;
			float turns = near ? 3 : 2;
			boolean hero = ch == Dungeon.hero;
			float x = hero ? Tactics.frontX() : ch instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GunnerDummy ? ((com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GunnerDummy) ch).frontX() : 0;
			float y = hero ? Tactics.frontY() : ch instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GunnerDummy ? ((com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GunnerDummy) ch).frontY() : 0;
			if (at != ch.pos && x * (at % w - ch.pos % w) + y * (at / w - ch.pos / w) < 0) turns /= 2;
			com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Dazzled.hit( ch, turns );
			if (hero) White.show( turns );
			if (near) com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Deafened.hit( ch, DEAF_FLASH );
		}
		if (Dungeon.level.heroFOV[at]) CellEmitter.center( at ).burst( BlastParticle.FACTORY, 12 );
		Tactics.heard( at, com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GunnerDummy.HEAR_RANGE );
		Tactics.changed();
	}

	//all white, then slowly back
	private static class White extends ColorBlock {
		private float left, all;

		private White( float seconds ){
			super( PixelScene.uiCamera.width, PixelScene.uiCamera.height, 0xFFFFFFFF );
			camera = PixelScene.uiCamera;
			left = all = seconds;
		}

		static void show( final float turns ){
			Game.runOnRenderThread( () -> ((PixelScene) Game.scene()).addToFront( new White( 0.8f + 0.5f * turns ) ) );
		}

		@Override
		public void update(){
			super.update();
			if ((left -= Game.elapsed) <= 0) killAndErase();
			else alpha( Math.min( 1, 1.25f * left / all ) );
		}
	}

	private static final int FRAGMENT = 8;

	private static void fragments( int at, Char ch, boolean beside, TestGrenade grenade ){
		if (beside){
			com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.detach( ch, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blackout.class );
			ch.HP = 0;
			ch.die( grenade );
			return;
		}
		int dmg = 0;
		for (int i = pieces( grenade.kind(), at, ch.pos ); i > 0; i--)
			dmg += ch == Dungeon.hero ? com.shatteredpixel.shatteredpixeldungeon.items.gear.Protection.strike( Dungeon.hero, at, FRAGMENT, new com.shatteredpixel.shatteredpixeldungeon.items.guns.Ammo9() ) : ch instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Raider ? ((com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Raider) ch).vestStops( at, FRAGMENT, new com.shatteredpixel.shatteredpixeldungeon.items.guns.Ammo9() ) : FRAGMENT;
		int stood = ch.pos;
		ch.damage( dmg, grenade );
		if (!ch.isAlive() || ch.pos != stood) return;
		com.shatteredpixel.shatteredpixeldungeon.items.guns.Voices.hit( ch, 0.45f );
		Pain.hit( ch );
		com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleed.wound( ch, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleed.BLAST );
	}

	private void end(){
		phase = DONE;
		overlay.gone();
		overlay.killAndErase();
	}

	private static final int PATH = 0xFFFFFFFF, BOUNCE = 0xFFFF8844, NEAR = 0xFFFF4444, FAR = 0xFFFFAA44,
			DARK = 0xFF000000, BALL = 0xFF557744, SMOKES = 0xFFC2C5C4, BLINDS = 0xFFFFFFE0, PANE = 0xFFA9DDF0;

	private class Overlay extends Dots {

		@Override
		public void update() {
			super.update();
			if (phase == IDLE){
				hover();
			} else if (phase == HOLDING){
				show();
			} else if (phase == FLYING){
				burn();
				flown += FLY_SPEED * Game.elapsed;
				clear();
				PointF p = pointAt( flown );
				knock();
				if (burnt >= FUSE){
					//the fuse ran out on the way: it goes off in the air, over the cell it is above
					PointF at = p != null ? p : path.get( path.size() - 1 );
					wentOff( p != null ? cellOfPoint( at.x, at.y ) : landing );
					return;
				}
				if (p == null){
					landed();
					return;
				}
				ball( wx( p.x ), wy( p.y ) );
				fuseBar( wx( p.x ), wy( p.y ) - 8 );
			}
		}

		//it itself, tumbling, as it looks lying on the floor
		private com.watabou.noosa.Image ball;

		private void ball( float x, float y ){
			if (ball == null){
				ball = com.shatteredpixel.shatteredpixeldungeon.effects.ThrownGrenade.look( grenade.kind() );
				Dungeon.hero.sprite.parent.add( ball );
			}
			ball.x = x - ball.origin.x;
			ball.y = y - ball.origin.y;
			ball.angle = burnt * 540f;
		}

		@Override
		public void destroy(){
			super.destroy();
			if (ball != null) ball.killAndErase();
		}

		private void gone(){
			if (ball != null) ball.killAndErase();
		}

		//a knock for each bounce passed in flight
		private void knock(){
			float d = flown;
			for (int i = 1; i < path.size() - 1; i++){
				PointF a = path.get( i - 1 ), b = path.get( i );
				d -= (float)Math.hypot( b.x - a.x, b.y - a.y );
				if (d >= 0 && i > bouncesHeard){
					bouncesHeard = i;
					if (crash( panes, i, true )) continue;
					TestGun.playAt( Assets.Sounds.HIT_PARRY, cellOfPoint( b.x, b.y ), 0.6f, TestGun.STOP_FALL, 1.6f );
				}
			}
		}

		//what is left of the fuse: a bar that shrinks and turns from green to red
		private void fuseBar( float cx, float cy ){
			float left = Math.max( 0, FUSE - burnt ) / FUSE;
			int color = left > 0.5f ? 0xFF66EE88 : left > 0.25f ? 0xFFFFDD44 : 0xFFFF4444;
			block( cx - 8, cy - 1.5f, 16, 3, DARK, 0.6f );
			block( cx - 7, cy - 0.5f, Math.max( 0.5f, 14 * left ), 1, color, 1f );
		}

		private void show(){
			clear();
			Level l = Dungeon.level;
			Hero hero = Dungeon.hero;
			int w = l.width();
			int S = DungeonTilemap.SIZE;
			if (landing < 0) return;

			//how far it gets before the fuse runs out, and the cells it will blow up there
			float reach = (FUSE - burnt) * FLY_SPEED;
			PointF air = pointAt( reach );
			int at = blastCell();
			int far = (int) radius( grenade.kind() );
			boolean kills = grenade.kind().kills();
			for (int cy = Math.max( 0, at / w - far ); cy <= Math.min( l.height() - 1, at / w + far ); cy++) for (int cx = Math.max( 0, at % w - far ); cx <= Math.min( w - 1, at % w + far ); cx++){
				int cell = cx + w * cy;
				int hit = blast( grenade.kind(), at, cell );
				if (hit == 0) continue;
				dot( wx( cell % w ), wy( cell / w ), S - 2, hit == 2 ? NEAR : kills ? FAR : grenade.kind() == TestGrenade.Kind.M18 ? SMOKES : BLINDS, hit == 2 ? 0.3f : kills ? 0.15f : grenade.kind() == TestGrenade.Kind.M18 ? 0.4f : 0.16f );
			}

			//the path, dotted, as far as it gets, and its bounces
			float gone = 0;
			for (int i = 1; i < path.size(); i++){
				PointF a = path.get( i - 1 ), b = path.get( i );
				float seg = (float)Math.hypot( b.x - a.x, b.y - a.y );
				for (float t = 0.3f; t < seg && gone + t < reach; t += 0.3f){
					float x = a.x + (b.x - a.x) * t / seg, y = a.y + (b.y - a.y) * t / seg;
					dot( wx( x ), wy( y ), 3, DARK, 0.5f );
					dot( wx( x ), wy( y ), 1.5f, PATH, 0.9f );
				}
				gone += seg;
				if (i < path.size() - 1 && gone < reach){
					dot( wx( b.x ), wy( b.y ), 5, DARK, 0.6f );
					dot( wx( b.x ), wy( b.y ), 3.5f, isPane( i ) ? PANE : BOUNCE, 1f );
				}
			}
			if (air != null){
				//it goes off in the air here: a red cross
				dot( wx( air.x ), wy( air.y ), 7, DARK, 0.6f );
				dot( wx( air.x ), wy( air.y ), 5, NEAR, 1f );
			} else {
				PointF end = path.get( path.size() - 1 );
				dot( wx( end.x ), wy( end.y ), 5, DARK, 0.6f );
				dot( wx( end.x ), wy( end.y ), 3.5f, BALL, 1f );
			}
		}

		private boolean isPane( int i ){
			for (int[] p : panes) if (p[0] == i) return true;
			return false;
		}

		private void dot( float cx, float cy, float size, int color, float alpha ){
			block( cx - size / 2, cy - size / 2, size, size, color, alpha );
		}

		private float wx( float x ){ return x * DungeonTilemap.SIZE + DungeonTilemap.SIZE / 2f; }
		private float wy( float y ){ return y * DungeonTilemap.SIZE + DungeonTilemap.SIZE / 2f; }
	}
}
