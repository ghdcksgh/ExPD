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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.CartRunning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MineClock;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.BlindMole;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.BurrowRat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CrystalLizard;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.EmptyClothes;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Overseer;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.StoneToad;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.LightBirds;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.DirtParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.LootChest;
import com.shatteredpixel.shatteredpixeldungeon.items.LootTable;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.AreaKey;
import com.shatteredpixel.shatteredpixeldungeon.levels.MineArt.Thing;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ShadowCaster;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;

import static com.shatteredpixel.shatteredpixeldungeon.levels.MineLayout.N;

public class MineLevel extends Level {

	{
		color1 = 0x86705A;
		color2 = 0xB9D6D2;
	}

	private MineLayout layout;
	private ArrayList<int[]> chests;
	private MineFalls falls;
	private MineLift lift;
	private MineOil oil;
	private MineEyes eyes;

	public MineLayout layout(){
		return layout;
	}

	public MineFalls falls(){
		return falls;
	}

	public MineLift lift(){
		return lift;
	}

	public MineOil oil(){
		return oil;
	}

	public MineEyes eyes(){
		return eyes;
	}

	@Override
	protected boolean build() {
		feeling = Feeling.NONE;
		viewDistance = Dungeon.isChallenged( Challenges.DARKNESS ) ? 2 : 8;

		//the village is smaller, so its middle lies over the mine's
		int hole = Raid.hole, off = (N - VillageLayout.N) / 2;
		int hx = hole < 0 ? -1 : hole % VillageLayout.N + off, hy = hole < 0 ? -1 : hole / VillageLayout.N + off;
		//about every second try finds a place for everything. Of a few that do, the one where the hero who falls in lands
		// nearest to right below
		layout = null;
		float best = 0;
		for (int found = 0; found < (hole < 0 ? 1 : 12) && (layout == null || best > 6); ){
			MineLayout l = new MineLayout();
			if (!l.generate( Random.Int( 1, 1000000 ), hx, hy ) || l.stepsToLift() < LIFT_STEPS) continue;
			found++;
			float away = l.landing < 0 ? N : (float) MineLayout.hyp( l.landing % N - hx, l.landing / N - hy );
			if (layout != null && away >= best) continue;
			layout = l;
			best = away;
		}
		chests = layout.chests;
		falls = new MineFalls( this );
		lift = new MineLift( this );
		oil = new MineOil( this );
		eyes = new MineEyes( this );

		setSize( N, N );
		for (int c = 0; c < map.length; c++) map[c] = terrain( c );
		map[layout.start] = Terrain.ENTRANCE;
		transitions.add( new LevelTransition( this, layout.start, LevelTransition.Type.REGULAR_ENTRANCE ) );
		openStairs();

		addWaysOut();
		perchBirds();

		customTiles.add( new MineInfo( N, N ) );
		return true;
	}

	private LightBirds.Perches birds = new LightBirds.Perches();

	private void perchBirds(){
		birds = new LightBirds.Perches();
		ArrayList<int[]> crystals = new ArrayList<>(), carts = new ArrayList<>();
		for (int[] t : layout.things){
			Thing what = Thing.values()[t[0]];
			if (what == Thing.CART || what == Thing.CART_EMPTY) carts.add( t );
			if (what != Thing.CRYSTAL_S) continue;
			int x = (t[1] + what.w/2) / 16, y = (t[3] - 1) / 16;
			for (MineLayout.Room o : layout.rooms){
				if (!"dig".equals( o.tag ) || x < o.x || x >= o.x + o.w || y < o.y || y >= o.y + o.h) continue;
				if (bare( x-1, y ) || bare( x+1, y )) crystals.add( new int[]{ x, y, bare( x-1, y ) && bare( x+1, y ) ? 1 : 0 } );
				break;
			}
		}
		//one with room on both sides if there is one
		ArrayList<int[]> both = new ArrayList<>();
		for (int[] c : crystals) if (c[2] == 1) both.add( c );
		if (!both.isEmpty()) crystals = both;
		if (!crystals.isEmpty()){
			int[] c = crystals.get( Random.Int( crystals.size() ) );
			//one on each side of it, standing on the floor beside it
			for (int side = -1; side <= 1; side += 2)
				if (bare( c[0]+side, c[1] )) birds.sitAt( (c[0] + .5f)*16 + side*11, (c[1]+1)*16 - 3, false );
		}
		if (!carts.isEmpty()){
			//on the rim of an empty one, on the heap of a full one
			int[] t = carts.get( Random.Int( carts.size() ) );
			boolean empty = t[0] == Thing.CART_EMPTY.ordinal();
			birds.sitAt( t[1] + (empty ? 6 : 5), t[2] + (empty ? 5 : 2), false );
		}
	}

	//floor with nothing on it
	private boolean bare( int x, int y ){
		return layout.walk( x, y ) && layout.info[y][x] < 0 && layout.K[y][x] != MineLayout.DOOR;
	}

	//the stairs down to floor 3
	private void openStairs(){
		layout.solid[layout.down / N][layout.down % N] = false;
		map[layout.down] = Terrain.EXIT;
		transitions.add( new LevelTransition( this, layout.down, LevelTransition.Type.REGULAR_EXIT ) );
	}

	//--- the ways out: all lead to the camp and end the raid

	static LevelTransition wayOut( Level level, int cell ){
		return new LevelTransition( level, cell, LevelTransition.Type.SURFACE, 1, CampLevel.BRANCH, LevelTransition.Type.REGULAR_ENTRANCE );
	}

	private void addWaysOut(){
		if (!layout.hasSluice()) return;
		LevelTransition t = wayOut( this, layout.drain[2]*N + (layout.drain[0] < 0 ? 1 : N-2) );
		t.top--;
		t.bottom++;
		transitions.add( t );
	}

	//"sewer" if this cell is the way out that is walked, or null
	public String wayOutAt( int cell ){
		LevelTransition t = getTransition( cell );
		return t == null || t.type != LevelTransition.Type.SURFACE ? null : "sewer";
	}

	//the outermost cells cannot be walked on: whoever taps them where a way leads outside means that way
	public int inside( int cell ){
		int x = cell % N, y = cell / N;
		int in = Math.max( 1, Math.min( N-2, y ) )*N + Math.max( 1, Math.min( N-2, x ) );
		return in != cell && layout.open( x, y ) && wayOutAt( in ) != null ? in : cell;
	}

	void leaveBy( Hero hero, int cell, Raid.Way way ){
		Raid.escape( way );
		super.activateTransition( hero, wayOut( this, cell ) );
	}

	@Override
	public boolean activateTransition( Hero hero, LevelTransition transition ) {
		if (transition.type != LevelTransition.Type.SURFACE) return super.activateTransition( hero, transition );
		leaveBy( hero, transition.cell(), Raid.Way.SEWER );
		return true;
	}

	//one turn of the hero's here (MineClock)
	public void clockTurn(){
		lift.turn();
		oil.turn();
		eyes.turn();
	}

	private int terrain( int cell ){
		int x = cell % N, y = cell / N;
		//the very edge of a map is always wall
		if (x == 0 || y == 0 || x == N-1 || y == N-1) return Terrain.WALL;
		switch (layout.K[y][x]){
			case MineLayout.ROCK:  return Terrain.WALL;
			case MineLayout.DOOR:  return Terrain.DOOR;
			case MineLayout.LOCK:  return Terrain.LOCKED_DOOR;
			case MineLayout.SHAFT: return Terrain.CHASM; //the railing is in the way, except where it is broken
			case MineLayout.WATER: return Terrain.WATER;
			case MineLayout.WOOD: case MineLayout.FLAG: return Terrain.EMPTY_SP;
			default: return layout.PUD[y][x] ? Terrain.WATER : Terrain.EMPTY;
		}
	}

	@Override
	public void buildFlagMaps() {
		super.buildFlagMaps();
		if (layout == null) return;
		for (int c = 0; c < length(); c++) if (layout.solid[c / N][c % N]) block( c, true );
		if (cart != RUNNING) block( layout.cartPath[cartAt], true );
		falls.block();
		oil.block();
		eyes.block();
	}

	//a monster that steps under a ceiling on its last turn brings it down on itself
	@Override
	public void occupyCell( Char ch ) {
		super.occupyCell( ch );
		if (ch != Dungeon.hero && ch.isAlive()) falls.entered( ch.pos );
	}

	void block( int cell, boolean on ){
		passable[cell] = !on;
		avoid[cell] = false;
		solid[cell] = on;
	}

	@Override
	public Class<? extends AreaKey> keyForDoor( int cell ) {
		return cell == cartDoor() ? null : AreaKey.Sluice.class;
	}

	//where the hero lands who fell through the village's floor, and what fell with them
	public int landing(){
		return layout.landing >= 0 ? layout.landing : entrance();
	}

	@Override
	public int fallCell( boolean fallIntoPit ) {
		return freeCell( landing() );
	}

	//the nearest cell to this one where nobody stands
	private int freeCell( int from ){
		PathFinder.buildDistanceMap( from, passable );
		int best = from;
		int d = Integer.MAX_VALUE;
		for (int c = 0; c < length(); c++){
			if (PathFinder.distance[c] >= d || !passable[c] || Actor.findChar( c ) != null) continue;
			d = PathFinder.distance[c];
			best = c;
		}
		return best;
	}


	private static final int WAITING = 0, RUNNING = 1, CRASHED = 2;
	//cells per second: how it starts, what it gains each second, and the most it reaches
	private static final float CART_STARTS = 4, CART_GAINS = 14, CART_FASTEST = 26;
	//the crash calls monsters from this far, moles from twice as far
	private static final int CRASH_HEARD = 15;

	private int cart = WAITING;
	//where on its path it is
	private int cartAt = 0;
	//holds everyone's turn while the cart is on its way
	private CartRunning runner;

	public boolean isLever( int cell ){
		return cell == layout.lever;
	}

	public boolean cartRuns(){
		return cart == RUNNING;
	}

	public boolean cartCrashed(){
		return cart == CRASHED;
	}

	public int cartDoor(){
		return layout.cartPath[layout.cartDoor];
	}

	public int cartCell(){
		return layout.cartPath[cartAt];
	}

	public void pullLever( Hero hero ){
		if (cart != WAITING){
			GLog.i( Messages.get( this, "lever_done" ) );
			return;
		}
		cart = RUNNING;
		block( cartCell(), false );
		Sample.INSTANCE.play( Assets.Sounds.UNLOCK );
		GLog.w( Messages.get( this, "lever_pulled" ) );
		Buff.affect( hero, CartRunning.class );
		hero.spendAndNext( 1f );
	}

	//called by CartRunning when the turn has come: from here on the picture of the cart moves it (CartImage)
	public void runCart( CartRunning by ){
		runner = by;
	}

	//one cell further
	public void cartStep(){
		if (cart != RUNNING) return;
		cartAt++;
		if (cartAt == layout.cartDoor) breakDoor();
		if (cartAt == layout.cartPath.length - 1) stopCart();
		Char ch = Actor.findChar( cartCell() );
		if (ch != null && !ch.flying) runOver( ch );
		if (cart == CRASHED) clearWreck();
	}

	private float cartSpeed, nextRattle;

	private void rollCart(){
		if (cart != RUNNING || runner == null) return;
		if (cartSpeed == 0){
			cartSpeed = CART_STARTS;
			nextRattle = 0;
		}
		cartSpeed = Math.min( CART_FASTEST, cartSpeed + CART_GAINS * Game.elapsed );
		cartShown = Math.min( layout.cartPath.length - 1, cartShown + cartSpeed * Game.elapsed );
		while (cart == RUNNING && cartAt < (int) cartShown) cartStep();

		if (cart != RUNNING){
			CartRunning r = runner;
			runner = null;
			r.done();
		} else if ((nextRattle -= Game.elapsed) <= 0){
			nextRattle = 0.8f;
			float near = Math.max( 0, 1f - distance( Dungeon.hero.pos, cartCell() ) / 30f );
			Sample.INSTANCE.play( Assets.Sounds.CHAINS, 0.2f + 0.6f*near, 0.7f );
		}
	}

	private void runOver( Char ch ){
		if (ch == Dungeon.hero || heroFOV[ch.pos]){
			Sample.INSTANCE.play( Assets.Sounds.HIT_CRUSH );
			PixelScene.shake( 2, 0.4f );
		}
		if (ch == Dungeon.hero){
			GLog.n( Messages.get( this, "cart_hit" ) );
			Dungeon.hero.interrupt();
		}
		ch.damage( Random.NormalIntRange( 8, 14 ), new Cart() );
	}

	private void breakDoor(){
		int door = cartDoor();
		set( door, Terrain.EMPTY_SP, this );
		GameScene.updateMap( door );
		for (Mob m : mobs) if (distance( m.pos, door ) <= CRASH_HEARD * (m instanceof BlindMole ? 2 : 1)) m.beckon( door );
		float near = Math.max( 0.35f, 1f - distance( Dungeon.hero.pos, door ) / 40f );
		Sample.INSTANCE.play( Assets.Sounds.ROCKS, near, 0.9f );
		PixelScene.shake( 4*near, 0.7f );
		if (heroFOV[door]){
			CellEmitter.get( door ).burst( DirtParticle.CHIPS, 12 );
			CellEmitter.get( door ).burst( DirtParticle.HAZE, 14 );
		}
		GLog.w( Messages.get( this, heroFOV[door] ? "crash_seen" : "crash_heard" ) );
		Dungeon.hero.interrupt();
		Dungeon.observe();
	}

	private void stopCart(){
		cart = CRASHED;
		block( cartCell(), true );
	}

	//whoever stands where the cart came to rest is pushed aside
	private void clearWreck(){
		Char ch = Actor.findChar( cartCell() );
		if (ch == null) return;
		int to = freeCell( cartCell() );
		if (ch.sprite != null && ch.isAlive()) Actor.add( new Pushing( ch, ch.pos, to ) );
		ch.pos = to;
		occupyCell( ch );
	}

	//what hit the hero, for the record of their death
	public static class Cart implements Hero.Doom {
		@Override
		public void onDeath() {
			Dungeon.fail( Cart.class );
			GLog.n( Messages.get( Cart.class, "ondeath" ) );
		}
	}

	//--- what is drawn

	@Override
	public int tileVisual( int pos, int visual, boolean walls, String tex ) {
		return -1; //all of it is in the picture
	}

	@Override
	public boolean regionFeatures() {
		return false;
	}

	@Override
	public Group addVisuals() {
		Group g = super.addVisuals();
		falls.arrive();
		Buff.affect( Dungeon.hero, MineClock.class );
		if (cart == RUNNING) Buff.affect( Dungeon.hero, CartRunning.class );
		cartShown = cartAt;
		g.add( MineArt.ground( layout ) );
		oil.addVisuals( g );
		eyes.addVisuals( g );
		falls.addVisuals( g );
		lift.addVisuals( g );
		for (int c = 0; c < length(); c++) if (isDoor( c )) g.add( new Door( this, layout, c, false ) );
		g.add( new Wreckage( this ) );
		g.add( Lever.rod( this ) );
		g.add( new Lever( this ) );
		g.add( new CartImage( this, false ) );
		return g;
	}

	@Override
	public Group addWallVisuals() {
		Group g = super.addWallVisuals();
		g.add( new CartImage( this, true ) );
		for (int c = 0; c < length(); c++) if (isDoor( c )) g.add( new Door( this, layout, c, true ) );
		oil.addWallVisuals( g );
		eyes.addWallVisuals( g );
		falls.addWallVisuals( g );
		g.add( MineArt.over( layout ) );
		g.add( new LightBirds( birds, null, false ) );
		falls.addTopVisuals( g );
		return g;
	}

	private boolean isDoor( int cell ){
		int k = layout.K[cell / N][cell % N];
		return k == MineLayout.DOOR || k == MineLayout.LOCK;
	}

	private static void lightUp( Image i, MineLayout l ){
		i.brightness( MineArt.brightness( l, i.x + i.width/2, i.y + i.height - 6 ) );
	}

	//where on its path the cart is drawn
	private static float cartShown = 0;

	private boolean doorStands( int cell ){
		return cell != cartDoor() || cartShown < layout.cartDoor;
	}

	//a door: seen from the front its lower part lies under characters and its top over them; seen from the side (in a wall
	// beside an east-west way) it is over them, and gone while open
	static class Door extends Group {
		private final Level level;
		private final MineLayout layout;
		private final int cell;
		private final boolean upper, side;
		private final int[][] look;
		private int shown = -2;

		Door( Level level, MineLayout layout, int cell, boolean upper ){
			this.level = level;
			this.layout = layout;
			this.cell = cell;
			this.upper = upper;
			int x = cell % N, y = cell / N;
			side = !layout.open( x, y-1 );
			look = layout.ST[y][x] == MineLayout.L_STONE ? MineArt.DOOR_SLUICE
					: layout.K[y][x] == MineLayout.LOCK ? MineArt.DOOR_RAIL : MineArt.DOOR_PIT;
			show();
		}

		private int state(){
			if (level instanceof MineLevel && cell == ((MineLevel) level).cartDoor()) return ((MineLevel) level).doorStands( cell ) ? 1 : -1;
			switch (level.map[cell]){
				case Terrain.LOCKED_DOOR: return 1;
				case Terrain.OPEN_DOOR:   return 2;
				case Terrain.DOOR:        return 0;
				default:                  return -1;
			}
		}

		private void show(){
			int s = state();
			if (s == shown) return;
			shown = s;
			for (Object o : members.toArray()) ((com.watabou.noosa.Gizmo) o).killAndErase();
			clear();
			if (s == -1) return;
			int X = cell % N * 16, Y = cell / N * 16;
			if (side){
				if (!upper || s == 2) return;
				put( new Image( MineArt.THINGS, look[3+s][0], look[3+s][1], 6, 14 ), X+5, Y-4 );
				return;
			}
			if (s != 2){
				ColorBlock back = new ColorBlock( 16, upper ? 4 : 11, 0xFF241B17 );
				back.x = X;
				back.y = upper ? Y-4 : Y;
				add( back );
			}
			if (s == 2) put( new Image( openLook( look[2] ), 0, upper ? 0 : 4, 14, upper ? 4 : 11 ), X+1, upper ? Y-4 : Y );
			else put( new Image( MineArt.THINGS, look[s][0], look[s][1] + (upper ? 0 : 4), 14, upper ? 4 : 11 ), X+1, upper ? Y-4 : Y );
		}

		static com.watabou.gltextures.SmartTexture openLook( int[] at ){
			String key = "mine_door_open_" + at[0] + "_" + at[1];
			if (com.watabou.gltextures.TextureCache.contains( key )) return com.watabou.gltextures.TextureCache.get( key );
			com.badlogic.gdx.graphics.Pixmap src = com.watabou.gltextures.TextureCache.get( MineArt.THINGS ).bitmap;
			com.watabou.gltextures.SmartTexture tx = com.watabou.gltextures.TextureCache.create( key, 14, 15 );
			tx.filter( com.watabou.glwrap.Texture.NEAREST, com.watabou.glwrap.Texture.NEAREST );
			com.badlogic.gdx.graphics.Pixmap pm = tx.bitmap;
			pm.setBlending( com.badlogic.gdx.graphics.Pixmap.Blending.None );
			for (int y = 0; y < 15; y++) for (int x = 0; x < 14; x++){
				int c = src.getPixel( at[0] + x, at[1] + y );
				//inside the frame: columns 3 to 12, rows 1 to 13 (the bottom row is the threshold)
				if (x >= 3 && x <= 12 && y >= 1 && y <= 13){
					float a = y == 1 ? .4f : y <= 3 ? .2f - (y-2)*.1f : x == 3 ? .3f : 0;
					c = a <= 0 ? 0 : (c & 0xFFFFFF00) | Math.round( a * 255 );
				}
				pm.drawPixel( x, y, c );
			}
			return tx;
		}

		private void put( Image i, int x, int y ){
			i.x = x;
			i.y = y;
			lightUp( i, layout );
			add( i );
		}

		@Override
		public void update() {
			super.update();
			show();
		}
	}

	//what is left of the door the cart broke
	private static class Wreckage extends Image {
		private final MineLevel level;

		Wreckage( MineLevel level ){
			super( Thing.DOOR_BROKEN.image() );
			this.level = level;
			x = level.cartDoor() % N * 16;
			y = level.cartDoor() / N * 16 + 1;
			lightUp( this, level.layout );
			visible = !level.doorStands( level.cartDoor() );
		}

		@Override
		public void update() {
			super.update();
			visible = !level.doorStands( level.cartDoor() );
		}
	}

	private static class Lever extends Image {
		private final MineLevel level;
		private boolean pulled;

		Lever( MineLevel level ){
			super( Thing.LEVER.image() );
			this.level = level;
			x = level.layout.lever % N * 16 - 1;
			y = level.layout.lever / N * 16 - 2;
			lightUp( this, level.layout );
			update();
		}

		@Override
		public void update() {
			super.update();
			if (pulled == (level.cart != WAITING)) return;
			pulled = !pulled;
			Thing t = Thing.LEVER;
			frame( t.sx + (pulled ? t.w+1 : 0), t.sy, t.w, t.h );
		}

		//the iron rod on the ground, from the lever to the rails
		static Image rod( MineLevel level ){
			int at = level.layout.lever, rail = level.layout.cartPath[0];
			int dx = rail % N - at % N, dy = rail / N - at / N;
			Image i = (dx != 0 ? Thing.ROD_H : Thing.ROD_V).image();
			i.x = at % N * 16 + (dx > 0 ? 11 : dx < 0 ? -5 : 7);
			i.y = at / N * 16 + (dy > 0 ? 11 : dy < 0 ? -5 : 11);
			lightUp( i, level.layout );
			return i;
		}
	}

	//the empty cart. Over characters only while it runs
	private static class CartImage extends Image {
		private final MineLevel level;
		private final boolean upper;
		private Thing shown;

		CartImage( MineLevel level, boolean upper ){
			super( MineArt.THINGS );
			this.level = level;
			this.upper = upper;
			show();
		}

		private void show(){
			int[] path = level.layout.cartPath;
			int i = Math.min( (int) cartShown, path.length - 1 );
			float f = cartShown - i;
			int a = path[i], b = path[Math.min( i+1, path.length-1 )];
			boolean lies = i == path.length - 1;
			Thing t = lies ? Thing.CART_WRECK : Math.abs( a-b ) == 1 ? Thing.CART_EMPTY : Thing.CART_END;
			if (t != shown){
				shown = t;
				frame( t.sx, t.sy, t.w, t.h );
			}
			float cx = a % N + (b % N - a % N)*f, cy = a / N + (b / N - a / N)*f;
			x = Math.round( cx*16 + (16 - t.w)/2f );
			y = Math.round( (cy+1)*16 - t.h - (lies ? 0 : 2) );
			visible = upper == (level.cart == RUNNING);
			lightUp( this, level.layout );
		}

		@Override
		public void update() {
			super.update();
			if (!upper) level.rollCart();
			show();
		}
	}


	//no monster closer than this to the two ways in, nor in sight of them
	private static final int SAFE_STEPS = 12;
	private static final int LIFT_STEPS = 20;
	private static final int MOB_GAP = 7;
	private static final int MOB_LIMIT = 14;
	private static final float RESPAWN_TURNS = 75;
	private static final int RESPAWN_STEPS = 15;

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
		switch (Random.chances( new float[]{ 3, 4, 4, 2, 2 } )){
			case 0:  return new BlindMole();
			case 1:  return new StoneToad();
			default: return new CrystalLizard();
			case 3:  return new EmptyClothes();
			case 4:  return new BurrowRat();
		}
	}

	//cells a monster may stand on: where the hero can walk to from here, at least this many steps away
	private boolean[] mobCells( int from, int steps ){
		PathFinder.buildDistanceMap( from, passable );
		boolean[] free = new boolean[length()];
		for (int c = 0; c < length(); c++){
			free[c] = passable[c] && PathFinder.distance[c] != Integer.MAX_VALUE && PathFinder.distance[c] >= steps
					&& map[c] != Terrain.DOOR && map[c] != Terrain.OPEN_DOOR && map[c] != Terrain.EXIT && heaps.get( c ) == null;
		}
		for (int[] c : layout.chests) free[c[0]] = false;
		int[] q = layout.quiet;
		for (int i = 0; i < q.length; i += 4){
			for (int y = q[i+1]; y < q[i+1] + q[i+3]; y++) for (int x = q[i]; x < q[i] + q[i+2]; x++) free[y*N + x] = false;
		}
		return free;
	}

	@Override
	public boolean spawnMob( int disLimit ) {
		if (!Raid.MONSTERS) return false;
		if (!Dungeon.hero.isAlive()) return false;
		boolean[] free = mobCells( Dungeon.hero.pos, Math.max( disLimit, RESPAWN_STEPS ) );
		ArrayList<Integer> spots = new ArrayList<>();
		for (int c = 0; c < length(); c++) if (free[c] && !heroFOV[c] && c != layout.start && Actor.findChar( c ) == null) spots.add( c );
		if (spots.isEmpty()) return false;
		Mob mob = createMob();
		mob.pos = Random.element( spots );
		mob.state = mob.WANDERING;
		GameScene.add( mob );
		return true;
	}

	@Override
	protected void createMobs() {
		if (!Raid.MONSTERS) return;
		boolean[] free = mobCells( entrance(), SAFE_STEPS );
		keepClear( free, entrance() );
		if (layout.landing >= 0) keepClear( free, layout.landing );

		ArrayList<Integer> taken = new ArrayList<>();
		for (int i = Random.IntRange( 2, 3 ); i > 0; i--) addMob( new BlindMole(), mobSpot( free, taken ), false );
		for (int i = Random.IntRange( 3, 4 ); i > 0; i--) addMob( new StoneToad(), mobSpot( free, taken ), Random.Int( 2 ) == 0 );
		for (int i = Random.IntRange( 2, 3 ); i > 0; i--){
			int c = mobSpot( free, taken );
			if (c == -1) continue;
			boolean asleep = Random.Int( 2 ) == 0;
			addMob( new CrystalLizard(), c, asleep );
			ArrayList<Integer> beside = new ArrayList<>();
			for (int o : PathFinder.NEIGHBOURS8) if (free[c + o]) beside.add( c + o );
			if (!beside.isEmpty()) addMob( new CrystalLizard(), Random.element( beside ), asleep );
		}
		for (int i = Random.IntRange( 1, 2 ); i > 0; i--) addMob( new EmptyClothes(), mobSpot( free, taken ), false );

		int rats = mobSpot( free, taken );
		if (rats != -1){
			ArrayList<Integer> cells = new ArrayList<>();
			for (int o : PathFinder.NEIGHBOURS8) if (free[rats + o]) cells.add( rats + o );
			Random.shuffle( cells );
			cells.add( 0, rats );
			boolean asleep = Random.Int( 3 ) != 0;
			int n = Random.IntRange( 2, 3 );
			for (int i = 0; i < n && i < cells.size(); i++) addMob( new BurrowRat(), cells.get( i ), asleep );
		}

		int post = overseerPost();
		if (post != -1){
			Overseer o = new Overseer();
			o.guard( post );
			addMob( o, post, false );
		}
	}

	//in front of the ore lift
	private int overseerPost(){
		for (MineLayout.Room r : layout.rooms){
			if (!r.tag.equals( "lift" )) continue;
			PathFinder.buildDistanceMap( entrance(), passable );
			int best = -1;
			double near = Double.MAX_VALUE;
			for (int y = r.y; y < r.y + r.h; y++) for (int x = r.x; x < r.x + r.w; x++){
				int c = y*N + x;
				if (!passable[c] || PathFinder.distance[c] == Integer.MAX_VALUE || map[c] == Terrain.DOOR) continue;
				double d = MineLayout.hyp( x - r.cx, y - (r.cy + 2) );
				if (d < near){
					near = d;
					best = c;
				}
			}
			return best;
		}
		return -1;
	}

	//nothing in sight of where the hero comes in, nor a few steps from it
	private void keepClear( boolean[] free, int cell ){
		boolean[] seen = new boolean[length()];
		Point p = cellToPoint( cell );
		ShadowCaster.castShadow( p.x, p.y, width(), seen, losBlocking, 8 );
		PathFinder.buildDistanceMap( cell, passable );
		for (int c = 0; c < length(); c++) if (seen[c] || PathFinder.distance[c] < SAFE_STEPS) free[c] = false;
	}

	private int mobSpot( boolean[] free, ArrayList<Integer> taken ){
		ArrayList<Integer> spots = new ArrayList<>();
		for (int c = 0; c < free.length; c++){
			boolean ok = free[c];
			for (int i = 0; i < taken.size() && ok; i++) ok = distance( c, taken.get( i ) ) >= MOB_GAP;
			if (ok) spots.add( c );
		}
		if (spots.isEmpty()) return -1;
		int c = Random.element( spots );
		taken.add( c );
		return c;
	}

	private void addMob( Mob mob, int cell, boolean asleep ){
		if (cell == -1) return;
		mob.pos = cell;
		mob.state = asleep ? mob.SLEEPING : mob.WANDERING;
		mobs.add( mob );
	}

	//--- what is found here

	private static final float SLUICE_KEY = 0.1f;

	private ArrayList<LooseItems.Spot> looseSpots(){
		ArrayList<LooseItems.Spot> spots = new ArrayList<>();
		for (int i = 0; i < layout.rooms.size(); i++){
			MineLayout.Room o = layout.rooms.get( i );
			int kind;
			switch (o.tag){
				case "dig":   kind = LooseItems.MINE; break;
				case "rest":  kind = LooseItems.HOME | LooseItems.KITCHEN; break;
				case "store": kind = LooseItems.WORK | LooseItems.MINE; break;
				default: continue; //the others keep clear
			}
			for (int y = o.y; y < o.y+o.h; y++) for (int x = o.x; x < o.x+o.w; x++){
				if (layout.K[y][x] == MineLayout.CAVE || layout.K[y][x] == MineLayout.WOOD) spots.add( new LooseItems.Spot( y*N + x, kind, i ) );
			}
		}
		//not on the rails, nor where something will run, burn or fall
		spots.removeIf( s -> {
			int x = s.cell % N, y = s.cell / N;
			if (layout.RAIL[y][x] || layout.PUD[y][x] || layout.info[y][x] >= 0 || s.cell == layout.landing) return true;
			for (int c : layout.oil) if (c == s.cell) return true;
			for (int c : layout.cartPath) if (c == s.cell) return true;
			for (int[] w : layout.weak) if (Math.max( Math.abs( w[0]-x ), Math.abs( w[1]-y ) ) <= 2) return true;
			return false;
		} );
		return spots;
	}

	@Override
	protected void createItems() {
		if (chests == null) return;
		ArrayList<LootChest> plain = new ArrayList<>();
		for (int[] c : chests){
			LootChest chest = new LootChest( LootChest.place( this, c[0], LootChest.Kind.values()[c[1]] ) );
			LootTable.fill( chest, VillageLevel.MAX_GRADE );
			int x = c[0] % N, y = c[0] / N;
			if (layout.K[y][x] != MineLayout.FLAG) plain.add( chest );
		}
		if (Random.Float() < SLUICE_KEY){
			Random.shuffle( plain );
			for (LootChest c : plain) if (LootTable.addHidden( c, new AreaKey.Sluice() )) break;
		}
		plain.removeIf( c -> c.kind() != LootChest.Kind.PIT_BOX && c.kind() != LootChest.Kind.PIT_CRATE && c.kind() != LootChest.Kind.MINER );
		LooseItems.scatter( this, plain, looseSpots(), birds );
	}

	@Override
	public void playLevelMusic() {
		Music.INSTANCE.playTracks( CavesLevel.CAVES_TRACK_LIST, CavesLevel.CAVES_TRACK_CHANCES, false );
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_CAVES; //all of it lies under the picture
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_CAVES;
	}

	@Override
	public String tileName( int tile ) {
		return tile == Terrain.WATER ? Messages.get( MineLevel.class, "water_name" ) : super.tileName( tile );
	}

	private static final String CART = "mine_cart", CART_AT = "mine_cart_at";
	private static final String BIRDS = "mine_birds";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		layout.store( bundle );
		bundle.put( CART, cart );
		bundle.put( CART_AT, cartAt );
		falls.store( bundle );
		lift.store( bundle );
		oil.store( bundle );
		eyes.store( bundle );
		birds.store( bundle, BIRDS );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		//read first: the flag maps need them
		layout = MineLayout.restore( bundle );
		cart = bundle.getInt( CART );
		cartAt = bundle.getInt( CART_AT );
		falls = new MineFalls( this );
		falls.restore( bundle );
		lift = new MineLift( this );
		lift.restore( bundle );
		oil = new MineOil( this );
		oil.restore( bundle );
		eyes = new MineEyes( this );
		eyes.restore( bundle );
		birds = LightBirds.Perches.restore( bundle, BIRDS );
		super.restoreFromBundle( bundle );
		//mines saved earlier had one more way out, which is no more
		transitions.removeIf( t -> t.type == LevelTransition.Type.SURFACE
				&& !(layout.hasSluice() && t.cell() == layout.drain[2]*N + (layout.drain[0] < 0 ? 1 : N-2)) );
		//and their stairs were shut
		if (map[layout.down] != Terrain.EXIT){
			openStairs();
			buildFlagMaps();
		}
		boolean info = false;
		for (CustomTilemap t : customTiles) info |= t instanceof MineInfo;
		if (!info) customTiles.add( new MineInfo( N, N ) );
	}
}
