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
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Raid;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Canary;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CrystalLizard;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Echo;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Knocker;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.LightDrop;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.BirdFlock;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.LightBirds;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.StuckFeathers;
import com.shatteredpixel.shatteredpixeldungeon.levels.MineArt.Thing;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ShadowCaster;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CanarySprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.tweeners.Delayer;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;

import static com.shatteredpixel.shatteredpixeldungeon.levels.MineLayout.N;

public class VeinLevel extends ShaftBottomLevel {

	private VeinLayout vein(){
		return (VeinLayout) layout;
	}

	@Override
	protected boolean build() {
		feeling = Feeling.NONE;
		viewDistance = Dungeon.isChallenged( Challenges.DARKNESS ) ? 2 : 8;
		layout = VeinLayout.make( Random.Int( 1, 1000000 ) );
		setSize( N, N );
		for (int c = 0; c < map.length; c++) map[c] = terrain( c );
		map[layout.start] = Terrain.ENTRANCE;
		transitions.add( new LevelTransition( this, layout.start, LevelTransition.Type.REGULAR_ENTRANCE ) );
		perchBirds();
		customTiles.add( new MineInfo( N, N ) );
		return true;
	}

	private LightBirds.Perches birds = new LightBirds.Perches();
	private LightBirds lightBirds;

	private void perchBirds(){
		birds = new LightBirds.Perches();
		java.util.ArrayList<int[]> got = new java.util.ArrayList<>(), spots = new java.util.ArrayList<>();
		int sx = layout.start % N, sy = layout.start / N;
		for (int y = 2; y < N-2; y++) for (int x = 2; x < N-2; x++){
			int k = layout.K[y][x];
			if ((k != MineLayout.GAL && k != MineLayout.TUN && k != MineLayout.CAVE) || layout.PUD[y][x] || !layout.walk( x, y ) || layout.info[y][x] >= 0) continue;
			if (MineLayout.hyp( x - sx, y - sy ) < 6 || nearHollow( x, y )) continue;
			spots.add( new int[]{ x, y } );
		}
		java.util.Collections.shuffle( spots, new java.util.Random( Random.Int( Integer.MAX_VALUE ) ) );
		int want = Random.IntRange( 4, 5 );
		for (int[] p : spots){
			if (got.size() >= want) break;
			boolean close = false;
			for (int[] q : got) close |= MineLayout.hyp( p[0] - q[0], p[1] - q[1] ) < 8;
			if (close) continue;
			got.add( p );
			birds.sitAt( (p[0] + .5f)*16 + Random.Int( -3, 4 ), (p[1]+1)*16 - 3, true );
		}
	}

	private boolean nearHollow( int x, int y ){
		for (int dy = -3; dy <= 3; dy++) for (int dx = -3; dx <= 3; dx++){
			int a = x+dx, b = y+dy;
			if (a >= 0 && b >= 0 && a < N && b < N && layout.K[b][a] == MineLayout.CORE) return true;
		}
		return false;
	}

	//where the birds fly to: over the great crystal
	private static PointF overCrystal(){
		return new PointF( (MineLayout.MID + 0.5f) * 16, (MineLayout.MID + 0.5f) * 16 - 26 );
	}

	private int terrain( int cell ){
		int x = cell % N, y = cell / N;
		switch (layout.K[y][x]){
			case MineLayout.ROCK: return Terrain.WALL;
			case MineLayout.LOCK: return Terrain.LOCKED_DOOR;
			case MineLayout.WOOD: return Terrain.EMPTY_SP;
			default: return layout.PUD[y][x] ? Terrain.WATER : Terrain.EMPTY;
		}
	}

	@Override
	protected boolean isInside( int cell ) {
		return vein().inCartRoom( cell );
	}

	@Override
	protected String greeting() {
		return isInside( Dungeon.hero.pos ) ? "arrive" : "arrive_caves";
	}

	private final VeinSpring spring = new VeinSpring( this );

	public VeinSpring spring(){
		return spring;
	}

	//--- the field of broken crystals: every step in it can be heard far around, and a good chest lies at its far end

	//how far a step is heard (a first guess)
	public static final int CRUNCH_HEARD = 14;

	public boolean isShards( int cell ){
		return layout.K[cell / N][cell % N] == MineLayout.SHARDS;
	}

	//whether the hero already stood among the crystals before this step
	private boolean inShards = false;

	@Override
	public void occupyCell( Char ch ) {
		super.occupyCell( ch );
		if (ch != Dungeon.hero || Dungeon.level != this) return;
		boolean on = isShards( ch.pos );
		if (on && !ch.flying && ch.isAlive()) crunch( ch.pos );
		inShards = on;
	}

	private void crunch( int cell ){
		Sample.INSTANCE.play( Assets.Sounds.SHATTER, 0.6f, Random.Float( 1.1f, 1.4f ) );
		CellEmitter.get( cell ).start( Speck.factory( Speck.LIGHT ), 0.05f, 3 );
		if (!inShards){
			//stop at the first step, so nobody walks on across them unawares
			Dungeon.hero.interrupt();
			GLog.w( Messages.get( this, "crunch" ) );
		}
		for (Mob m : mobs.toArray( new Mob[0] )){
			if ((m.alignment == Char.Alignment.ENEMY || m instanceof Knocker) && distance( m.pos, cell ) <= CRUNCH_HEARD) m.beckon( cell );
		}
	}


	//no monster closer to the way in than this many steps, nor in sight of it
	private static final int SAFE_STEPS = 12;
	private static final int MOB_GAP = 7;
	private static final int MOB_LIMIT = 7;
	private static final float RESPAWN_TURNS = 75;
	private static final int RESPAWN_STEPS = 15;
	//a knocker needs at least this much rock to move about in
	private static final int ROCK = 60;

	@Override
	protected boolean hasMonsters() {
		return Raid.MONSTERS;
	}

	@Override
	public int mobLimit() {
		return MOB_LIMIT;
	}

	@Override
	public float respawnCooldown() {
		return RESPAWN_TURNS;
	}

	@Override
	public Mob createMob() {
		switch (Random.chances( new float[]{ 5, 3, 2, 2 } )){
			default: return new LightDrop();
			case 1:  return new Knocker();
			case 2:  return new Echo();
			case 3:  return new CrystalLizard();
		}
	}

	@Override
	protected void createMobs() {
		if (!Raid.MONSTERS) return;
		boolean[] free = mobCells( entrance(), SAFE_STEPS );
		boolean[] seen = new boolean[length()];
		Point p = cellToPoint( entrance() );
		ShadowCaster.castShadow( p.x, p.y, width(), seen, losBlocking, 8 );
		for (int c = 0; c < length(); c++) if (seen[c]) free[c] = false;

		ArrayList<Integer> taken = new ArrayList<>();
		for (int i = Random.IntRange( 2, 3 ); i > 0; i--) put( new LightDrop(), free, taken );
		for (int i = Random.IntRange( 1, 2 ); i > 0; i--) put( new Knocker(), free, taken );
		put( new Echo(), free, taken );
		put( new CrystalLizard(), free, taken );
	}

	private void put( Mob mob, boolean[] free, ArrayList<Integer> taken ){
		ArrayList<Integer> spots = new ArrayList<>();
		for (int c = 0; c < free.length; c++){
			boolean ok = free[c] && (!(mob instanceof Knocker) || rockBeside( c ) != -1);
			for (int i = 0; i < taken.size() && ok; i++) ok = distance( c, taken.get( i ) ) >= MOB_GAP;
			if (ok) spots.add( c );
		}
		if (spots.isEmpty()) return;
		int c = Random.element( spots );
		taken.add( c );
		mob.pos = mob instanceof Knocker ? rockBeside( c ) : c;
		mob.state = mob instanceof CrystalLizard && Random.Int( 2 ) == 0 ? mob.SLEEPING : mob.WANDERING;
		mobs.add( mob );
	}

	//where the hero can walk to from here, at least this many steps away
	private boolean[] mobCells( int from, int steps ){
		PathFinder.buildDistanceMap( from, passable );
		boolean[] free = new boolean[length()];
		for (int c = 0; c < length(); c++){
			free[c] = passable[c] && PathFinder.distance[c] != Integer.MAX_VALUE && PathFinder.distance[c] >= steps
					&& layout.K[c / N][c % N] != MineLayout.CORE && map[c] != Terrain.DOOR && map[c] != Terrain.OPEN_DOOR && heaps.get( c ) == null;
		}
		for (int[] c : layout.chests) free[c[0]] = false;
		return free;
	}

	//a cell of rock beside this one, with enough rock behind it, or -1
	private int rockBeside( int cell ){
		for (int o : PathFinder.NEIGHBOURS4) if (Knocker.isRock( this, cell + o ) && rockSize( cell + o ) >= ROCK) return cell + o;
		return -1;
	}

	private int rockSize( int cell ){
		boolean[] rock = new boolean[length()];
		for (int c = 0; c < rock.length; c++) rock[c] = Knocker.isRock( this, c );
		PathFinder.buildDistanceMap( cell, rock );
		int n = 0;
		for (int c = 0; c < rock.length; c++) if (PathFinder.distance[c] != Integer.MAX_VALUE) n++;
		return n;
	}

	@Override
	public boolean spawnMob( int disLimit ) {
		if (!Raid.MONSTERS || !Dungeon.hero.isAlive()) return false;
		boolean[] free = mobCells( Dungeon.hero.pos, Math.max( disLimit, RESPAWN_STEPS ) );
		Mob mob = createMob();
		ArrayList<Integer> spots = new ArrayList<>();
		for (int c = 0; c < length(); c++){
			if (free[c] && !heroFOV[c] && c != layout.start && Actor.findChar( c ) == null && (!(mob instanceof Knocker) || rockBeside( c ) != -1)) spots.add( c );
		}
		if (spots.isEmpty()) return false;
		int c = Random.element( spots );
		mob.pos = mob instanceof Knocker ? rockBeside( c ) : c;
		mob.state = mob.WANDERING;
		GameScene.add( mob );
		return true;
	}


	public static final int ASLEEP = 0, AWAKE = 1, FALLEN = 2;
	private int boss = ASLEEP;

	public int boss(){
		return boss;
	}

	//the great hollow, where it fights
	public boolean inHollow( int cell ){
		return cell >= 0 && cell < length() && layout.K[cell / N][cell % N] == MineLayout.CORE;
	}

	private boolean dawning = false;
	private boolean[] hollowLit;

	public boolean hollowBright(){
		return boss != ASLEEP && !dawning;
	}

	@Override
	public void updateFieldOfView( Char c, boolean[] fieldOfView ) {
		super.updateFieldOfView( c, fieldOfView );
		if (c != Dungeon.hero || !c.isAlive() || !hollowBright() || !inHollow( c.pos )
				|| c.buff( com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness.class ) != null) return;
		if (hollowLit == null){
			hollowLit = new boolean[length()];
			for (int i = 0; i < length(); i++){
				if (!inHollow( i )) continue;
				for (int y = -1; y <= 1; y++) for (int x = -1; x <= 1; x++){
					int n = i + y*N + x;
					if (n >= 0 && n < length()) hollowLit[n] = true;
				}
			}
		}
		for (int i = 0; i < length(); i++) if (hollowLit[i]) fieldOfView[i] = true;
	}

	//the middle of the great crystal
	public int hollowMiddle(){
		return MineLayout.MID * N + MineLayout.MID;
	}

	private int[] crystalCells(){
		int[] c = new int[15];
		int k = 0;
		for (int y = MineLayout.MID-1; y <= MineLayout.MID+1; y++) for (int x = MineLayout.MID-2; x <= MineLayout.MID+2; x++) c[k++] = y*N + x;
		return c;
	}

	private int[] oldWay(){
		int o = vein().old, x = o % N, y = o / N;
		int[] c = new int[8];
		for (int j = 0; j < 4; j++) for (int i = 0; i <= 1; i++) c[j*2 + i] = (y - j)*N + x + i;
		return c;
	}

	public boolean isCrystal( int cell ){
		if (boss != ASLEEP) return false;
		for (int c : crystalCells()) if (c == cell) return true;
		return false;
	}

	public void touchCrystal( Hero hero, int cell ){
		if (boss != ASLEEP) return;
		//with a callback of its own: the usual end of reaching out would hand the turn on at once
		if (hero.sprite != null) hero.sprite.operate( cell, () -> hero.sprite.idle() );
		wake( hero );
	}

	private void wake( final Hero hero ){
		boss = AWAKE;
		for (int c : crystalCells()) layout.solid[c / N][c % N] = false;
		buildFlagMaps();
		final Canary bird = new Canary();
		bird.pos = hollowMiddle();
		GameScene.add( bird );
		bird.born();
		hero.interrupt();
		if (lightBirds != null){ lightBirds.to = null; lightBirds.passers = false; }
		if (visuals == null || bird.sprite == null || hero.sprite == null){
			GLog.w( Messages.get( this, "wake" ) );
			if (hollowBirds != null) hollowBirds.gather();
			bird.shown();
			hero.spendAndNext( 1f );
			return;
		}
		bird.sprite.alpha( 0 );
		dawning = true;
		hero.busy();
		final Camera cam = Camera.main;
		final PointF back = new PointF( cam.scroll.x + cam.width/2f, cam.scroll.y + cam.height/2f );
		cam.panTo( new PointF( (MineLayout.MID + 0.5f) * 16, (MineLayout.MID + 0.5f) * 16 - 12 ), 3f );
		visuals.add( new Show()
				.at( 0.7f, () -> {
					Sample.INSTANCE.play( Assets.Sounds.CHARGEUP, 0.8f, 0.6f );
					GLog.w( Messages.get( this, "wake" ) );
					if (hollowBirds != null) hollowBirds.gather();
				} )
				.at( 1.6f, () -> {
					for (Image i : crystal) shatter( i, crystalCells() );
					crystal.clear();
					Sample.INSTANCE.play( Assets.Sounds.SHATTER, 1f, 0.7f );
					GameScene.flash( 0x55E6F6F2 );
					dawning = false;
					Dungeon.observe();
					GameScene.updateFog();
					if (bird.sprite instanceof CanarySprite){
						bird.sprite.alpha( 1 );
						((CanarySprite) bird.sprite).born();
					}
					bird.shown();
				} )
				//the birth takes about 1.8 seconds
				.at( 3.9f, () -> cam.panTo( back, 3f ) )
				.at( 4.7f, () -> {
					if (hero.isAlive()) hero.spendAndNext( 1f );
				} ) );
	}

	//things done at set times after it is made, in order; gone with the scene
	private static class Show extends Gizmo {
		private final ArrayList<Float> when = new ArrayList<>();
		private final ArrayList<Runnable> what = new ArrayList<>();
		private float time;

		Show at( float t, Runnable r ){
			when.add( t );
			what.add( r );
			return this;
		}

		@Override
		public void update() {
			super.update();
			time += com.watabou.noosa.Game.elapsed;
			while (!when.isEmpty() && when.get( 0 ) <= time){
				when.remove( 0 );
				what.remove( 0 ).run();
			}
			if (when.isEmpty()) killAndErase();
		}
	}

	private void shatter( Image i, int[] cells ){
		for (int c : cells){
			if (!heroFOV[c] && !visited[c]) continue;
			CellEmitter.get( c ).burst( Speck.factory( Speck.LIGHT ), 3 );
			CellEmitter.center( c ).burst( StuckFeathers.ShardsOfLight.FACTORY, 6 );
		}
		i.killAndErase();
	}

	private boolean wayOpen = false, opening = false;

	public void canaryFell(){
		boss = FALLEN;
		if (visuals == null){
			openWay( false );
			return;
		}
		//in case the flight is never seen to end
		visuals.add( new Show().at( 7f, this::openWhenReady ) );
	}

	//the birds it came apart into have flown off (CanarySprite)
	public void scattered(){
		if (boss != FALLEN || wayOpen || visuals == null) return;
		visuals.add( new Show().at( 1f, this::openWhenReady ) );
	}

	//the level is changed only while the hero waits for orders, so nothing is moving through it meanwhile
	private void openWhenReady(){
		if (wayOpen || opening || visuals == null) return;
		opening = true;
		visuals.add( new Gizmo(){
			@Override
			public void update() {
				super.update();
				if (Dungeon.hero == null || !Dungeon.hero.isAlive() || Dungeon.hero.ready){
					killAndErase();
					openWay( true );
				}
			}
		} );
	}

	private void openWay( boolean seen ){
		if (wayOpen) return;
		wayOpen = true;
		for (int c : oldWay()) layout.solid[c / N][c % N] = false;
		buildFlagMaps();
		transitions.add( refuge() );
		if (!seen) return;
		for (Image i : plug) shatter( i, oldWay() );
		plug.clear();
		Sample.INSTANCE.play( Assets.Sounds.ROCKS, 1f, 0.8f );
		GLog.p( Messages.get( this, "refuge" ) );
	}

	private LevelTransition refuge(){
		int[] w = oldWay();
		LevelTransition t = MineLevel.wayOut( this, w[6] );
		t.right++;
		return t;
	}

	@Override
	public boolean activateTransition( Hero hero, LevelTransition transition ) {
		if (transition.type != LevelTransition.Type.SURFACE) return super.activateTransition( hero, transition );
		Raid.escape( Raid.Way.REFUGE );
		super.activateTransition( hero, MineLevel.wayOut( this, transition.cell() ) );
		return true;
	}

	@Override
	public void playLevelMusic() {
		for (Mob m : mobs) if (m instanceof Canary && m.isAlive() && !((Canary) m).away()){
			Music.INSTANCE.play( Assets.Music.CAVES_BOSS, true );
			return;
		}
		super.playLevelMusic();
	}

	//--- what will change during play is drawn here and not in the picture

	private final ArrayList<Image> crystal = new ArrayList<>(), plug = new ArrayList<>();
	private Group visuals;
	private HollowBirds hollowBirds;

	private boolean gone( Thing what ){
		return what == Thing.CORE_CRYSTAL && boss >= AWAKE || what == Thing.PLUG && wayOpen;
	}

	private void keep( Thing what, Image i ){
		if (what == Thing.CORE_CRYSTAL) crystal.add( i );
		if (what == Thing.PLUG) plug.add( i );
	}

	@Override
	public Group addVisuals() {
		Group g = super.addVisuals();
		visuals = g;
		crystal.clear();
		plug.clear();
		for (int[] t : vein().loose){
			Thing what = Thing.values()[t[0]];
			if (gone( what )) continue;
			Image i = image( t );
			keep( what, i );
			g.add( i );
		}
		spring.addTo( g );
		hollowBirds = boss == ASLEEP ? new HollowBirds() : null;
		if (hollowBirds != null) g.add( hollowBirds );
		return g;
	}

	@Override
	public Group addWallVisuals() {
		Group g = super.addWallVisuals();
		//the parts that hide whoever stands behind them
		for (int[] t : vein().loose) if (t[4] > t[2]){
			Thing what = Thing.values()[t[0]];
			if (gone( what )) continue;
			Image i = image( t );
			i.frame( what.sx, what.sy, what.w, t[4] - t[2] );
			keep( what, i );
			g.add( i );
		}
		boolean asleep = boss == ASLEEP;
		lightBirds = new LightBirds( birds, asleep ? overCrystal() : null, asleep );
		g.add( lightBirds );
		return g;
	}

	private class HollowBirds extends Gizmo {
		private BirdFlock flock;
		private boolean gathering = false;

		@Override
		public void update() {
			super.update();
			if (flock == null && !gathering && com.watabou.noosa.Game.scene() instanceof GameScene){
				PointF mid = new PointF( (MineLayout.MID + 0.5f) * 16, (MineLayout.MID + 0.5f) * 16 - 30 );
				flock = BirdFlock.circle( mid, 70, 34, 9 );
			}
		}

		void gather(){
			gathering = true;
			if (flock != null) flock.gather( new PointF( (MineLayout.MID + 0.5f) * 16, (MineLayout.MID + 0.5f) * 16 - 26 ), 0.8f, null );
			flock = null;
			killAndErase();
		}
	}

	private Image image( int[] t ){
		Image i = Thing.values()[t[0]].image();
		i.x = t[1];
		i.y = t[2];
		i.brightness( Math.min( 1, MineArt.brightness( layout, i.x + i.width/2, i.y + i.height - 6 ) ) );
		return i;
	}

	private static final String BOSS = "vein_boss";
	private static final String BIRDS = "vein_birds";
	private static final String WAY = "vein_way_open";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		spring.store( bundle );
		bundle.put( BOSS, boss );
		bundle.put( WAY, wayOpen );
		birds.store( bundle, BIRDS );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		spring.restore( bundle );
		boss = bundle.getInt( BOSS );
		//saved between its fall and the way opening, the way opens now; saves from before keep theirs open
		wayOpen = bundle.contains( WAY ) ? bundle.getBoolean( WAY ) : boss == FALLEN;
		if (boss == FALLEN && !wayOpen) openWay( false );
		birds = LightBirds.Perches.restore( bundle, BIRDS );
	}

	@Override
	protected MineLayout restoreLayout( Bundle bundle ) {
		return VeinLayout.restore( bundle );
	}
}
