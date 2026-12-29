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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.HeadWound;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Pain;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.Eyes;
import com.shatteredpixel.shatteredpixeldungeon.actors.Tactics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GunnerDummy;

import com.shatteredpixel.shatteredpixeldungeon.effects.Bullet;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.GunPart;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class RecoilAim extends PointerAim {

	private final TestGun gun;
	private final Overlay overlay = new Overlay();
	private final ScopeGlass scopeGlass = new ScopeGlass();
	//(a finger looking through a scope) the gun of one round fires as the finger is lifted, not as it goes down: he has to look first
	private boolean holdsFire = false;

	private static final int IDLE = 0, HOLDING = 1, FIRING = 2, DONE = 3;
	private int phase = IDLE;

	private int target = -1;
	//the cell the rounds leave from: the hero's own, or a corner he leans out of (Tactics)
	private int origin = -1;
	private float held = 0;
	//the sight's centre, in cells (cell centres on whole numbers), and the way it climbs (a unit step away from the hero)
	private float sx, sy, ux, uy;
	//the circle's radius in cells
	private float radius;
	//the finger where it was last seen, in screen pixels
	private float lastX, lastY;
	//where the rounds fired so far went
	private final ArrayList<PointF> marks = new ArrayList<>();

	private static final float HEAD_UP = 9 / 16f, HEAD_R = 3.5f / 16f;
	//a round in the head takes from the head's own health (HeadWound), not the body's

	//is a point (in cells) on the head of whoever stands in `cell`; enemies shooting at the hero use it too
	public static boolean onHead( float x, float y, int cell ){
		int w = Dungeon.level.width();
		return Math.hypot( x - cell % w, y - (cell / w - HEAD_UP) ) <= HEAD_R;
	}

	//who a point (in cells) aims at: the cell it is in, unless it is on the head of someone standing in the cell
	// below (that head is drawn up here, in front of whatever is in this cell)
	public static int aimCell( float x, float y ){
		int cell = TestGun.pointCell( x, y );
		int below = cell + Dungeon.level.width();
		if (below < Dungeon.level.length() && Dungeon.level.heroFOV[below] && Actor.findChar( below ) != null && onHead( x, y, below )) return below;
		return cell;
	}

	private boolean onHead( PointF p ){
		return onHead( p.x, p.y, target );
	}

	//the rounds being shot off after letting go: their cells, which are headshots, the next one, and the time to it
	private int[] landing;
	private boolean[] head;
	//where each round stopped on its line (cells), for its trail (TestGun.fly)
	private PointF[] ends;
	//the point each round was sent at (cells): its trail goes through it (TestGun.trail)
	private PointF[] sent;
	//each round's share of the damage, by how far before or past the one it reached it was sent (TestGun.bodyHit)
	private float[] hitK;
	//each round that reached an enemy leaning out at a corner: its wall may stop it (Tactics.LEAN_BLOCKS)
	private boolean[] atLean;
	//how likely a wall takes it: 1 or 0 by where in him it was sent (Tactics.leanTakes, cornerTakes); a share of them if the gun went off by itself
	private float[] walled;

	private float walled( int from, float x, float y, int cell, boolean lean ){
		Char ch = Actor.findChar( cell );
		if (ch == null || ch == Dungeon.hero) return 0;
		if (!lean) return byItself ? Tactics.cornerStops( from, cell ) : Tactics.cornerTakes( from, x, y, cell ) ? 1 : 0;
		int[] out = byItself || !(ch instanceof GunnerDummy) ? null : ((GunnerDummy) ch).leanSeen( Dungeon.hero.pos );
		return out == null ? Tactics.LEAN_BLOCKS : Tactics.leanTakes( from, x, y, cell, out[0] ) ? 1 : 0;
	}

	private float leanHit( int from, float x, float y ){
		Char t = target < 0 ? null : Actor.findChar( target );
		if (!(t instanceof GunnerDummy) || !Tactics.leanSees( (GunnerDummy) t, Dungeon.hero.pos )) return 0;
		if (TestGun.beside( from, x, y, target ) > 0.5f) return 0;
		return TestGun.bodyHit( from, x, y, target );
	}
	private int next = 0;
	private float wait = 0;


	public RecoilAim( TestGun gun ){
		this.gun = gun;
		lastGun = gun;
		latest = this;
		GameScene.effectOverFog( overlay );
		GameScene.effectOverFog( scopeGlass );
	}

	@Override
	public void onSelect( Integer cell ) {
		//the pointer is handled in press, drag and release; a null comes when aiming is called off
		if (cell == null && phase != FIRING) end();
	}

	public boolean busy(){
		return phase == HOLDING || phase == FIRING;
	}

	//the gun aimed last, raised again first
	private static TestGun lastGun = null;

	public static TestGun lastGun(){
		return lastGun;
	}

	//the gun raised with the right button: the sight goes where the mouse is, or (again) where it was before the shot
	public static void rightAim( float screenX, float screenY, boolean again ){
		latest = null;
		raise();
		if (latest != null) latest.sight( screenX, screenY, again );
	}

	private static void raise(){
		Hero hero = Dungeon.hero;
		if (hero == null || !hero.isAlive() || !hero.ready) return;
		//the gun in his hands; empty-handed, the first one he wears comes to hand, and one lying in the bag only says
		// that it has to be worn (TestGun.execute)
		TestGun g = hero.belongings.gunInHand();
		if (g == null){
			for (TestGun worn : hero.belongings.guns) if (worn != null){ g = worn; break; }
		}
		if (g == null) g = hero.belongings.getItem( TestGun.class );
		//no gun: nothing to raise. An empty one only clicks (TestGun)
		if (g != null) g.execute( hero, TestGun.AC_AIM );
	}

	//Hero.ready runs on the actor thread, where the screen must not be touched (the prompt measures text): it only
	// asks, and the scene raises the gun on its own thread (CellSelector.update, raiseIfAsked)
	private static volatile boolean asked = false;

	public static void rearm(){
		if (CellSelector.rightHeld()) asked = true;
	}

	//the right button went down afresh, or came up: no shot to pick the sight up from
	public static void letGo(){
		rest = false;
	}

	public static void raiseIfAsked(){
		if (!asked) return;
		asked = false;
		//still up (he only stepped): nothing to raise
		if (latest != null && latest.sightingUp()) return;
		PointF m = CellSelector.rightAt();
		if (m != null && Dungeon.hero != null && Dungeon.hero.ready) rightAim( m.x, m.y, true );
	}

	private boolean sighting = false;
	private static float restX, restY;
	private static boolean rest = false;
	//the width the circle is easing toward while sighting
	private float wantRadius = 0;
	private static final float EASE = 8f;

	//the aim made last (TestGun makes it when the gun is raised)
	private static RecoilAim latest = null;

	//the right button went down here (or is still down after a shot: then the sight comes back where it was)
	public void sight( float screenX, float screenY, boolean again ){
		if (phase != IDLE) return;
		if (again && rest){
			//after a shot: from where it was let go it glides back under the cursor
			sx = restX;
			sy = restY;
			rest = false;
			gliding = true;
			glideX = screenX;
			glideY = screenY;
		} else {
			PointF at = Camera.main.screenToCamera( (int)screenX, (int)screenY );
			sx = at.x / DungeonTilemap.SIZE - 0.5f;
			sy = at.y / DungeonTilemap.SIZE - 0.5f;
			gliding = false;
			//the gun comes up
			gun.playRaise();
		}
		sighting = true;
		target = -1;
		retarget();
		radius = wantRadius;
	}

	private boolean gliding = false;

	//is the hero's gun up at his eye: aiming or firing (HeroSprite)
	public static boolean gunUp(){
		RecoilAim a = latest;
		return a != null && a.gun == Dungeon.hero.belongings.gunInHand() && (a.busy() || a.sightingUp());
	}

	//---- the scope on the gun (GunPart.Scope), while it is up

	//the one he looks through now, or null
	public static GunPart.Scope glass(){
		RecoilAim a = latest;
		return a != null && (a.busy() || a.sightingUp()) ? a.gun.scope() : null;
	}

	//where the gun is aimed (cells), or null
	public static PointF aimsAt(){
		RecoilAim a = latest;
		return a != null && (a.busy() || a.sightingUp()) ? new PointF( a.sx, a.sy ) : null;
	}

	//is whoever stands in this cell within the glass
	public static boolean inGlass( int cell ){
		PointF at = aimsAt();
		GunPart.Scope s = glass();
		if (at == null || s == null) return false;
		int w = Dungeon.level.width();
		return Math.hypot( cell % w - at.x, cell / w - .25f - at.y ) <= s.glass;
	}

	//farther that way than with his bare eyes (Tactics.addLeanSight): within this many degrees of where he aims
	private static final float WIDE = 0.42f; //half its width, of its length

	public static boolean thatWay( int from, int cell, int most ){
		PointF at = aimsAt();
		if (at == null) return false;
		int w = Dungeon.level.width();
		double ax = at.x - from % w, ay = at.y - from / w, l = Math.hypot( ax, ay ), x = cell % w - from % w, y = cell / w - from / w;
		if (l < 0.01) return false;
		double u = ((x * ax + y * ay) / l - most / 2.0) / (most / 2.0 + 2), v = (x * ay - y * ax) / l / (most * WIDE);
		return u * u + v * v <= 1;
	}

	//his sight is worked out again when the scope has turned far enough, came up or went down
	private static float seenWay = Float.NaN;
	//(what he sees followed the sight in leaps of 5 degrees, over two cells at the far end; now of 1.5, but on a slow phone never more often than it can bear: LOOKING of the time at most)
	private static final float TURNED = 1.5f, LOOKING = 0.12f;
	private static long lookedAt = 0, lookTook = 0;

	private void lookAgain( boolean up ){
		if (gun.scope() == null || Dungeon.hero == null || !Dungeon.hero.ready && up) return;
		int w = Dungeon.level.width(), p = Dungeon.hero.pos;
		float way = up ? (float) Math.toDegrees( Math.atan2( sy - p / w, sx - p % w ) ) : Float.NaN;
		if (up && Math.abs( way - seenWay ) < TURNED) return;
		long now = System.nanoTime();
		if (up && !Float.isNaN( seenWay ) && now - lookedAt < lookTook / LOOKING) return;
		if (!up && Float.isNaN( seenWay )) return;
		seenWay = way;
		Dungeon.observe();
		GameScene.afterObserve();
		lookedAt = System.nanoTime();
		lookTook = lookedAt - now;
	}

	//his shot of this turn or the last still shows where he is (Eyes)
	public static boolean flashed(){
		return Actor.now() - lastShot <= 1f && !(lastGun != null && lastGun.suppressed());
	}

	private void kick(){
		scopeGlass.jolt();
		if (Dungeon.hero.sprite instanceof HeroSprite) ((HeroSprite) Dungeon.hero.sprite).kick();
	}

	//held up by the right button, no shot under way: he may step with it (GameScene.ready keeps it)
	public boolean sightingUp(){
		return sighting && phase == IDLE;
	}
	private static final float GLIDE = 20f;
	private static final float GLIDE_STOP = 3f;
	private float glideX, glideY;

	public void follow( float screenX, float screenY ){
		if (!sighting || phase != IDLE) return;
		PointF at = Camera.main.screenToCamera( (int)screenX, (int)screenY );
		float cx = at.x / DungeonTilemap.SIZE - 0.5f, cy = at.y / DungeonTilemap.SIZE - 0.5f;
		if (gliding && Math.hypot( screenX - glideX, screenY - glideY ) > GLIDE_STOP) gliding = false;
		if (gliding){
			float k = Math.min( 1f, Game.elapsed * GLIDE );
			sx += (cx - sx) * k;
			sy += (cy - sy) * k;
			if (Math.hypot( cx - sx, cy - sy ) < 0.03f) gliding = false;
		} else {
			sx = cx;
			sy = cy;
		}
		retarget();
	}

	//the cell under the sight: he faces it, and the circle is as wide as shooting there would make it
	// (worked out again every time, not only when the cell changes: the turn after a shot it is wider, TestGun.followUp)
	private void retarget(){
		Hero hero = Dungeon.hero;
		int cell = aimCell( sx, sy );
		if (cell != hero.pos) wantRadius = radiusAt( cell );
		if (cell == target) return;
		target = cell;
		if (cell == hero.pos) return;
		if (!hero.sprite.isMoving) hero.sprite.turnTo( hero.pos, cell );
	}

	//when the hero last fired (RecoilAim.finish): a shot the very next turn has a wider circle
	private static float lastShot = -999f;

	//how wide the circle is for a shot at `cell`: the gun's spread, wider when hurting (Pain) and the turn after a shot
	private float radiusAt( int cell ){
		Hero hero = Dungeon.hero;
		return gun.spread( hero.pos, cell ) * Pain.spread( hero ) * TestGun.followUp( lastShot ) + com.shatteredpixel.shatteredpixeldungeon.levels.Trial.sideways( hero.pos, Actor.findChar( cell ) );
	}

	@Override
	public String prompt() {
		return Messages.get( TestGun.class, "prompt" );
	}

	public boolean holding(){
		return phase == HOLDING;
	}

	//CellSelector: the pointer went down on this cell. True if aiming took it.
	public boolean press( int cell, PointerEvent event ){
		if (phase != IDLE || !Dungeon.hero.ready) return false;
		Hero hero = Dungeon.hero;
		//the sight is up (right button): the shot goes from where it is, not from where the mouse is
		if (sighting){
			cell = aimCell( sx, sy );
			if (cell == hero.pos) return true;
		} else {
			//anywhere can be shot at, not only someone: an empty cell, the dark (a sound cloud), past the map's edge
			// (taken as its nearest cell). Only his own cell gives no way to shoot. A press on a head drawn in the cell
			// above is on that one (aimCell).
			PointF p = Camera.main.screenToCamera( (int)event.current.x, (int)event.current.y );
			cell = aimCell( p.x / DungeonTilemap.SIZE - 0.5f, p.y / DungeonTilemap.SIZE - 0.5f );
		}
		if (cell == hero.pos) return false;
		int w = Dungeon.level.width();
		target = cell;
		//he turns that way first: that decides which corners he can lean out of
		Tactics.face( hero.pos, cell, true );
		origin = Tactics.shotFrom( hero.pos, cell );
		float dx = cell % w - hero.pos % w, dy = cell / w - hero.pos / w;
		float len = (float)Math.hypot( dx, dy );
		ux = dx / len;
		uy = dy / len;
		//the sight starts exactly where the finger went down, so pressing on the head starts on the head
		if (!sighting){
			PointF at = Camera.main.screenToCamera( (int)event.current.x, (int)event.current.y );
			sx = at.x / DungeonTilemap.SIZE - 0.5f;
			sy = at.y / DungeonTilemap.SIZE - 0.5f;
		}
		//hurting (Pain): a wider circle; tremor: the sight shakes too (Overlay.update). Sighting, the circle goes on
		// from the width it has, easing on while held
		wantRadius = radiusAt( cell );
		if (!sighting) radius = wantRadius;
		flinch = Pain.shaking( hero );
		stopAt = Pain.burst( hero, gun.maxRounds() );
		cut = false;
		shook = 0;
		lastX = event.current.x;
		lastY = event.current.y;
		held = 0;
		marks.clear();
		phase = HOLDING;
		hero.sprite.turnTo( hero.pos, target );
		//the gun comes up (already up when sighting)
		if (!sighting) gun.playRaise();
		holdsFire = !sighting && gun.scope() != null && gun.maxRounds() == 1;
		sighting = false;
		zone = zone();
		lookAgain( true );
		if (holdsFire) return true;
		fireMark();
		if (gun.maxRounds() == 1) letFly();
		return true;
	}

	//the marked rounds go; the next aim (right button still held) picks the sight up here
	private void letFly(){
		restX = sx;
		restY = sy;
		rest = true;
		shoot();
	}

	public void drag( PointerEvent event ){
		float cellPx = DungeonTilemap.SIZE * Camera.main.zoom;
		sx += (event.current.x - lastX) / cellPx;
		sy += (event.current.y - lastY) / cellPx;
		lastX = event.current.x;
		lastY = event.current.y;
	}

	public void release( PointerEvent event ){
		if (phase != HOLDING) return;
		drag( event );
		if (holdsFire){
			holdsFire = false;
			target = aimCell( sx, sy );
			if (target == Dungeon.hero.pos){
				end();
				GameScene.ready();
				return;
			}
			Tactics.face( Dungeon.hero.pos, target, true );
			origin = Tactics.shotFrom( Dungeon.hero.pos, target );
			fireMark();
		}
		letFly();
	}

	//tremor (Pain): the sight wobbles by itself, a slow uneven circle the finger has to fight; `shook` is how
	// long it has been wobbling
	private boolean flinch = false;
	//pain (Pain.burst): after how many rounds this burst stops by itself, and whether it did and is still to be told
	private int stopAt = 0;
	private boolean cut = false;
	private float shook = 0;

	private static float wobbleX( float t ){ return (float)(Math.sin( t * 6.1 ) + 0.6 * Math.sin( t * 11.3 + 1 )) / 1.6f; }
	private static float wobbleY( float t ){ return (float)(Math.cos( t * 4.7 ) + 0.6 * Math.sin( t * 9.1 + 2 )) / 1.6f; }

	//a snap shot is a little wider than an aimed one: by this many times the gun's hastySpread
	public static final float SNAP = 1.5f;

	//watching (Tactics): the enemy that stepped into the fan is shot at once, no finger. The sight sits on its body
	// and climbs as it would; the rounds go anywhere in a slightly wider circle.
	public static float autoError = 0;

	//that circle, before pain, the shot before and stepping aside
	public static float watchCircle( TestGun gun, int from, int at ){
		return (gun.spread( from, at ) + SNAP * gun.hastySpread()) * gun.watchLoose();
	}

	private boolean byItself = false;

	public void autoFire( Char enemy, int rounds ){
		Hero hero = Dungeon.hero;
		int w = Dungeon.level.width();
		target = enemy.pos;
		byItself = true;
		Tactics.face( hero.pos, target, true );
		origin = Tactics.shotFrom( hero.pos, target );
		float dx = target % w - hero.pos % w, dy = target / w - hero.pos / w;
		float len = (float)Math.hypot( dx, dy );
		ux = dx / len;
		uy = dy / len;
		radius = watchCircle( gun, hero.pos, target ) * Pain.spread( hero ) * TestGun.followUp( lastShot ) + com.shatteredpixel.shatteredpixeldungeon.levels.Trial.sideways( hero.pos, enemy );
		marks.clear();
		int most = Math.min( rounds, gun.loaded() );
		rounds = Pain.burst( hero, rounds );
		cut = rounds < most;
		//vertical recoil climbs straight away; horizontal recoil knocks it across after each round (TestGun)
		float kx = 0, ky = 0;
		//(only for the checks: a hand as unsure as an enemy's, so that ways of fighting can be compared)
		double ea = com.watabou.utils.Random.Float( (float)(Math.PI * 2) );
		float er = autoError * (float)Math.sqrt( com.watabou.utils.Random.Float() );
		kx = (float)Math.cos( ea ) * er;
		ky = (float)Math.sin( ea ) * er;
		for (int i = 0; i < rounds; i++){
			if (!com.shatteredpixel.shatteredpixeldungeon.levels.HideoutLevel.atRange()) gun.spendRound();
			if (i > 0){
				float k = gun.horizontalKick();
				kx += -uy * k;
				ky += ux * k;
			}
			float up = gun.verticalRecoil() * com.shatteredpixel.shatteredpixeldungeon.actors.hero.Strength.climb();
			float cx = target % w + ux * up * i + kx, cy = target / w + uy * up * i + ky;
			marks.add( gun.pellets() > 1 ? new PointF( cx, cy ) : inCircle( cx, cy ) );
		}
		hero.sprite.turnTo( hero.pos, target );
		PointF p = DungeonTilemap.tileCenterToWorld( target );
		FloatingText.show( p.x, p.y - 12, target, "!", 0xFFFF4444 );
		shoot();
	}

	private void shoot(){
		Hero hero = Dungeon.hero;
		per = gun.pellets();
		int count = marks.size() * per;
		landing = new int[count];
		ends = new PointF[count];
		sent = new PointF[count];
		hitK = new float[count];
		atLean = new boolean[count];
		walled = new float[count];
		head = new boolean[count];
		for (int i = 0; i < landing.length; i++){
			PointF m = marks.get( i / per );
			//a pellet: anywhere in the circle, which was marked by its middle (atRandom)
			if (per > 1) m = inCircle( m.x, m.y );
			//a round on the target's head goes to the target, even where the head is drawn over the cell above.
			// Otherwise it flies through the point and on (TestGun.fly): the first one in its way takes it
			boolean h = onHead( m );
			float lk = h ? (leanHit( origin, target % Dungeon.level.width(), target / Dungeon.level.width() ) > 0 ? 1f : 0f)
					: leanHit( origin, m.x, m.y );
			if (lk > 0){
				landing[i] = target;
				ends[i] = new PointF( m.x, m.y );
				sent[i] = new PointF( m.x, m.y );
				hitK[i] = lk;
				atLean[i] = true;
				walled[i] = walled( origin, m.x, m.y, target, true );
				head[i] = h && !byItself;
				continue;
			}
			landing[i] = h ? TestGun.fly( origin, target, hero ) : TestGun.fly( origin, m.x, m.y, hero );
			ends[i] = new PointF( TestGun.flyX, TestGun.flyY );
			sent[i] = new PointF( m.x, m.y );
			hitK[i] = TestGun.flyK;
			head[i] = h && landing[i] == target && !byItself;
			walled[i] = walled( origin, m.x, m.y, landing[i], false );
		}
		next = 0;
		wait = 0;
		phase = FIRING;
		hero.busy();
	}

	//where the sight's centre is: 0 off the target, 1 on its body, 2 on its head. A tick sounds when it changes,
	// higher the better, so the sight can be held by ear too.
	private int zone = 0;

	private int zone(){
		PointF c = new PointF( sx, sy );
		if (onHead( c )) return 2;
		return TestGun.pointCell( sx, sy ) == target ? 1 : 0;
	}

	private void tick(){
		int now = zone();
		if (now == zone) return;
		zone = now;
		Sample.INSTANCE.play( Assets.Sounds.CLICK, 0.6f, now == 2 ? 1.7f : now == 1 ? 1.2f : 0.7f );
	}

	//a round will go somewhere inside the circle; a shaking gun then knocks the sight sideways
	private boolean clicked = false;

	private PointF inCircle( float x, float y ){
		double a = Random.Float( (float)(Math.PI * 2) );
		float r = radius * (float)Math.sqrt( Random.Float() );
		return new PointF( x + (float)Math.cos( a ) * r, y + (float)Math.sin( a ) * r );
	}

	private void fireMark(){
		if (!com.shatteredpixel.shatteredpixeldungeon.levels.HideoutLevel.atRange()) gun.spendRound();
		if (!marks.isEmpty()) gun.playHold( marks.size() );
		marks.add( gun.pellets() > 1 ? new PointF( sx, sy ) : inCircle( sx, sy ) );
		//side recoil: the sight knocked across the line of fire, either way (TestGun.horizontalRecoil)
		float k = gun.horizontalKick();
		sx += -uy * k;
		sy += ux * k;
		//(how many so far; a gun of one round has nothing to count)
		if (gun.maxRounds() == 1) return;
		PointF p = DungeonTilemap.tileCenterToWorld( target );
		FloatingText.show( p.x, p.y - 10, target, Messages.get( TestGun.class, "rounds", marks.size() ), 0xFFDD66 );
	}

	//the rounds in flight: each does its damage when it arrives (Bullet)
	private final Bullet.Landings landings = new Bullet.Landings();

	//pellets a round (TestGun.pellets)
	private int per = 1;

	private void fireOne(){
		if (per > 1){
			fireShell();
			return;
		}
		final Hero hero = Dungeon.hero;
		final boolean headshot = head[next];
		PointF end = ends[next], at = sent[next];
		final float k = hitK[next];
		final boolean lean = atLean[next];
		final float wall = walled[next];
		final int cell = landing[next++];
		kick();
		gun.playRound( next - 1, landing.length );
		gun.playCase();
		PixelScene.shake( 0.7f, 0.06f );
		PointF[] path = TestGun.path( hero, origin, at, end, cell );
		PointF from = path[0], to = path[1];
		TestGun.showRound( hero, gun, origin, from, to, Actor.findChar( cell ) == null );
		TestGun.breakOnWay( origin, end, cell, from, to, landings, true );
		landings.add( Bullet.time( from, to ), new Callback() {
			@Override
			public void call() {
				arrive( hero, cell, headshot, k, lean, wall );
			}
		} );
	}

	//a shell: all its pellets at once, one sound. Those that go into the same one, or into the same part of him, are one wound together
	private void fireShell(){
		final Hero hero = Dungeon.hero;
		kick();
		gun.playRound( next / per, landing.length / per );
		gun.playCase();
		PixelScene.shake( 1.2f, 0.09f );
		java.util.LinkedHashMap<Integer, java.util.ArrayList<Integer>> groups = new java.util.LinkedHashMap<>();
		java.util.HashMap<Integer, Float> times = new java.util.HashMap<>();
		for (int i = next; i < next + per; i++){
			PointF[] path = TestGun.path( hero, origin, sent[i], ends[i], landing[i] );
			TestGun.showRound( hero, gun, origin, path[0], path[1], Actor.findChar( landing[i] ) == null );
			TestGun.breakOnWay( origin, ends[i], landing[i], path[0], path[1], landings, true );
			int key = landing[i] * 4 + (head[i] ? 1 : 0) + (atLean[i] ? 2 : 0);
			if (!groups.containsKey( key )) groups.put( key, new java.util.ArrayList<>() );
			groups.get( key ).add( i );
			times.put( key, Math.max( Bullet.time( path[0], path[1] ), times.containsKey( key ) ? times.get( key ) : 0f ) );
		}
		next += per;
		int walls = 0;
		for (final int key : groups.keySet()){
			final int cell = key / 4;
			//(two of them heard going into walls are enough)
			if (Actor.findChar( cell ) == null && ++walls > 2) continue;
			final float[] k = new float[groups.get( key ).size()], wall = new float[k.length];
			for (int i = 0; i < k.length; i++){
				k[i] = hitK[groups.get( key ).get( i )];
				wall[i] = walled[groups.get( key ).get( i )];
			}
			landings.add( times.get( key ), new Callback() {
				@Override
				public void call() {
					arrive( hero, cell, (key & 1) != 0, k, (key & 2) != 0, wall );
				}
			} );
		}
	}

	private void arrive( Hero hero, int cell, boolean headshot, float[] ks, boolean lean, float[] walls ){
		Char ch = Actor.findChar( cell );
		if (ch == null || ch == hero){
			arrive( hero, cell, headshot, 1f, lean, 0 );
			return;
		}
		//each may be stopped by what he is behind
		float low = !lean && Tactics.behindCover( origin, cell ) ? Tactics.coverStops( origin, cell ) : -1, in = 0, off = offGuard( ch );
		for (int i = 0; i < ks.length; i++) if (Random.Float() >= (low >= 0 ? low : walls[i]) * off) in += headshot ? 1f : ks[i];
		if (in <= 0){
			ch.sprite.showStatus( CharSprite.NEUTRAL, Messages.get( GunnerDummy.class, "cover" ) );
			TestGun.playMyStopped( lean ? Tactics.wallBefore( origin, cell ) : Tactics.stopper( origin, cell ), offHero( cell ) );
			return;
		}
		int dmg = Math.max( 1, Math.round( gun.damageAt( hero.pos, cell ) * in ) );
		if (headshot){
			Pain.hit( ch );
			PointF p = DungeonTilemap.tileCenterToWorld( cell );
			FloatingText.show( p.x, p.y - 24, cell, Messages.get( TestGun.class, "headshot" ), 0xFFFF4444 );
			TestGun.hitHead( ch, dmg, gun, gun.round() );
		} else {
			TestGun.hitBody( ch, dmg, gun, origin, gun.round() );
			Pain.hit( ch );
		}
	}

	//whether he was caught unaware is settled by the first round that comes to him, for all of them that turn: he is not down behind his cover before the burst is over
	private final java.util.HashMap<Char, Float> caught = new java.util.HashMap<>();
	private float caughtAt = -1;

	private float offGuard( Char ch ){
		if (caughtAt != Actor.now()){
			caught.clear();
			caughtAt = Actor.now();
		}
		Float f = caught.get( ch );
		if (f == null) caught.put( ch, f = Tactics.offGuard( ch ) );
		return f;
	}

	//a cell's place from the hero's (cells)
	private static PointF offHero( int cell ){
		int w = Dungeon.level.width();
		return new PointF( cell % w - Dungeon.hero.pos % w, cell / w - Dungeon.hero.pos / w );
	}

	private void arrive( Hero hero, int cell, boolean headshot, float k, boolean lean, float wall ){
		Char ch = Actor.findChar( cell );
		if (ch == null && Dungeon.level.solid[cell]){
			TestGun.playMyStopped( cell, offHero( cell ) );
		} else if (ch != null && ch != hero){
			if (lean && Random.Float() < wall * offGuard( ch )){
				//it leans out at a corner: the wall it leans past takes what was sent at the rest of it
				ch.sprite.showStatus( CharSprite.NEUTRAL, Messages.get( GunnerDummy.class, "cover" ) );
				TestGun.playMyStopped( Tactics.wallBefore( origin, cell ), offHero( cell ) );
			} else if (Random.Float() < Tactics.coverStops( origin, cell ) * offGuard( ch ) || !lean && Random.Float() < wall * offGuard( ch )){
				//right behind low cover: this one is stopped by it
				ch.sprite.showStatus( CharSprite.NEUTRAL, Messages.get( GunnerDummy.class, "cover" ) );
				TestGun.playMyStopped( Tactics.stopper( origin, cell ), offHero( cell ) );
			} else if (headshot){
				//the head has its own health (HeadWound): a round there takes from it, not from the body
				Pain.hit( ch );
				PointF p = DungeonTilemap.tileCenterToWorld( cell );
				FloatingText.show( p.x, p.y - 24, cell, Messages.get( TestGun.class, "headshot" ), 0xFFFF4444 );
				TestGun.hitHead( ch, gun.damageAt( hero.pos, cell ), gun, gun.round() );
			} else {
				//a round sent before or past him goes in lower or higher: less (TestGun.bodyHit)
				TestGun.hitBody( ch, Math.max( 1, Math.round( gun.damageAt( hero.pos, cell ) * k ) ), gun, origin, gun.round() );
				Pain.hit( ch );
			}
		}
	}

	private void finish(){
		//shooting gives the angle up
		Tactics.stopWatch();
		//the shots are heard
		com.shatteredpixel.shatteredpixeldungeon.actors.SoundCloud.fires( Dungeon.hero.pos );
		Tactics.heard( Dungeon.hero.pos, gun.noise() );
		lastShot = Actor.now();
		end();
		GameScene.ready();
		Dungeon.hero.spendAndNext( Actor.TICK );
	}

	private void end(){
		phase = DONE;
		overlay.killAndErase();
		scopeGlass.killAndErase();
		lookAgain( false );
	}

	private static final int GREEN = 0xFF66EE88, ORANGE = 0xFFFF8844, DARK = 0xFF000000, HEAD = 0xFFFFE04A;
	//a round sent there would only go in low or high: less damage (TestGun.bodyHit)
	private static final int PART = 0xFFC8E050;

	private class Overlay extends Dots {

		@Override
		public void update() {
			super.update();

			if (phase == IDLE || phase == HOLDING){
				radius += (wantRadius - radius) * Math.min( 1f, Game.elapsed * EASE );
			}

			if (phase == IDLE && sighting || phase == HOLDING) lookAgain( true );
			scopeGlass.show( phase == DONE ? null : glass(), wx( sx ), wy( sy ), true );
			if (phase == HOLDING && holdsFire){
				target = aimCell( sx, sy );
				if (target != Dungeon.hero.pos) wantRadius = radiusAt( target );
				show();
			} else if (phase == IDLE && sighting){
				//the sight held up by the right button, before a shot: where it is and how wide it is
				if (target == Dungeon.hero.pos) clear();
				else show();
			} else if (phase == HOLDING){
				//the muzzle climbs: climb cells over each round's time
				float dt = Game.elapsed;
				float up = gun.verticalRecoil() * com.shatteredpixel.shatteredpixeldungeon.actors.hero.Strength.climb();
				sx += ux * up / gun.roundTime() * dt;
				sy += uy * up / gun.roundTime() * dt;
				if (flinch){
					//the shaking hand: the sight is pushed by how much the wobble changed this frame
					float t0 = shook;
					shook += dt;
					sx += Pain.TREMOR * (wobbleX( shook ) - wobbleX( t0 ));
					sy += Pain.TREMOR * (wobbleY( shook ) - wobbleY( t0 ));
				}
				held += dt;
				while (held >= gun.roundTime() && marks.size() < gun.maxRounds()){
					held -= gun.roundTime();
					if (marks.size() >= stopAt && gun.loaded() > 0){
						cut = true;
						letFly();
						return;
					}
					if (gun.loaded() <= 0){
						//the magazine ran dry in the burst: one click, then nothing more
						if (!clicked){
							clicked = true;
							gun.playClick();
							PointF p = DungeonTilemap.tileCenterToWorld( target );
							FloatingText.show( p.x, p.y - 18, target, Messages.get( TestGun.class, "click" ), 0xFFFF8844 );
						}
						held = 0;
						break;
					}
					fireMark();
				}
				tick();
				show();
			} else if (phase == FIRING){
				clear();
				landings.update();
				wait -= Game.elapsed;
				while (wait <= 0 && next < landing.length){
					fireOne();
					wait += gun.roundGap();
				}
				if (cut && next >= landing.length){
					cut = false;
					Pain.stopped( Dungeon.hero );
				}
				if (next >= landing.length && wait <= 0 && landings.isEmpty()) finish();
			}
		}

		private void block( float cx, float cy, float size, int color, float alpha ){
			block( cx - size / 2, cy - size / 2, size, size, color, alpha );
		}

		//world pixels of a point given in cells
		private float wx( float x ){ return x * DungeonTilemap.SIZE + DungeonTilemap.SIZE / 2f; }
		private float wy( float y ){ return y * DungeonTilemap.SIZE + DungeonTilemap.SIZE / 2f; }

		private int hitColor( int from, float x, float y ){
			float lk = leanHit( from, x, y );
			if (lk > 0) return behindWall( from, x, y, target, true, lk >= 1f ? GREEN : PART );
			int c = TestGun.fly( from, x, y, Dungeon.hero );
			Char ch = Actor.findChar( c );
			float k = ch == null || ch == Dungeon.hero ? 0 : TestGun.flyK;
			return k <= 0 ? ORANGE : behindWall( from, x, y, c, false, k >= 1f ? GREEN : PART );
		}

		//(a round sent there goes into the wall he is behind: orange, or yellow-green if he does not know of the hero and it may still get through)
		private int behindWall( int from, float x, float y, int cell, boolean lean, int open ){
			if (walled( from, x, y, cell, lean ) < 1) return open;
			return Tactics.offGuard( Actor.findChar( cell ) ) < 1 ? PART : ORANGE;
		}

		//on the head the same: what the wall hides of it is not to be hit
		private int headColor( int from, float x, float y ){
			boolean lean = leanHit( from, target % Dungeon.level.width(), target / Dungeon.level.width() ) > 0;
			return behindWall( from, x, y, target, lean, GREEN );
		}

		private static final int DOT = 0xFFFF3B2E, SOFT = 0xFFB8261E;

		private void centre( GunPart.Kind kind, float x, float y, int col ){
			if (kind == null){
				block( x, y, 3f, DARK, 0.5f );
				block( x, y, 1.5f, col, 1f );
				return;
			}
			if (kind == GunPart.Kind.EOTECH){
				for (int i = 0; i < 40; i++) block( x + (float) Math.cos( i * Math.PI / 20 ) * 8, y + (float) Math.sin( i * Math.PI / 20 ) * 8, 1f, DOT, .85f );
				for (int i = 0; i < 4; i++) bar( x + (i == 0 ? 10 : i == 1 ? -10 : 0), y + (i == 2 ? 10 : i == 3 ? -10 : 0), i < 2 ? 3 : 1, i < 2 ? 1 : 3, DOT );
			}
			block( x, y, 3f, DARK, .35f );
			if (kind == GunPart.Kind.RMR) block( x, y, 2f, DOT, 1f );
			else if (kind == GunPart.Kind.OKP7){
				//(its point is up there, over an open angle)
				for (int i = 0; i < 6; i++) for (int s = -1; s <= 1; s += 2) block( x + s * i * .7f, y + i * .9f, 1.1f, DOT, .95f );
				for (int s = -1; s <= 1; s += 2) bar( x + s * 7f, y + 4.5f, 3f, 1f, DOT );
			}
			else {
				bar( x, y, 3f, 1f, SOFT );
				bar( x, y, 1f, 3f, SOFT );
				block( x, y, 1.2f, 0xFFFF5A48, 1f );
			}
		}

		private void bar( float cx, float cy, float w, float h, int color ){
			block( cx - w / 2, cy - h / 2, w, h, color, .9f );
		}

		private void show(){
			clear();
			Hero hero = Dungeon.hero;
			int from = phase == IDLE ? (target < 0 || target == hero.pos ? hero.pos : Tactics.shotFrom( hero.pos, target )) : origin;
			int col = onHead( sx, sy, target ) && Actor.findChar( target ) != null && Actor.findChar( target ) != hero ? headColor( from, sx, sy ) : hitColor( from, sx, sy );
			float x = wx( sx ), y = wy( sy );
			float rpx = Math.max( 3f, radius * DungeonTilemap.SIZE );

			//the circle, dotted, dark-edged so it shows on any floor; and its centre
			int dots = Math.max( 16, Math.round( rpx * 2 ) );
			for (int pass = 0; pass < 2; pass++){
				for (int i = 0; i < dots; i++){
					double a = Math.PI * 2 * i / dots;
					float px = x + (float)Math.cos( a ) * rpx, py = y + (float)Math.sin( a ) * rpx;
					if (pass == 0) block( px, py, 2.5f, DARK, 0.5f );
					else block( px, py, 1.2f, col, 1f );
				}
			}
			int w = Dungeon.level.width();
			Char aimed = Actor.findChar( target );
			//(only someone he sees: an empty floor, or one hidden in the dark, shows no head)
			if (aimed != null && aimed != Dungeon.hero && Eyes.see( aimed ) == Eyes.CLEAR && (Dungeon.level.heroFOV[target]
					|| (aimed instanceof GunnerDummy && Tactics.leanSees( (GunnerDummy) aimed, Dungeon.hero.pos )))){
				boolean on = onHead( sx, sy, target );
				float hx = wx( target % w ), hy = wy( target / w - HEAD_UP ), hr = HEAD_R * DungeonTilemap.SIZE;
				int ring = 20;
				for (int pass = 0; pass < 2; pass++){
					for (int i = 0; i < ring; i++){
						double a = Math.PI * 2 * i / ring;
						float px = hx + (float)Math.cos( a ) * hr, py = hy + (float)Math.sin( a ) * hr;
						if (pass == 0) block( px, py, on ? 2.5f : 2f, DARK, 0.5f );
						else block( px, py, on ? 1.5f : 1f, HEAD, on ? 1f : 0.75f );
					}
				}
			}
			//the sight's centre, over the head ring: the dot of the sight on the gun, or of its glass (ScopeGlass)
			GunPart sightOn = gun.part( GunPart.SIGHT );
			if (gun.scope() == null) centre( sightOn == null ? null : sightOn.kind(), x, y, col );

			//where the rounds fired so far went: yellow on the head, green fully in someone, yellow-green low or high in
			// him, orange off
			for (PointF m : marks){
				int mc = onHead( m ) && (Actor.findChar( target ) == null || headColor( from, m.x, m.y ) == GREEN) ? HEAD : hitColor( from, m.x, m.y );
				block( wx( m.x ), wy( m.y ), 4f, DARK, 0.6f );
				block( wx( m.x ), wy( m.y ), 2.5f, mc, 1f );
			}
		}
	}
}
