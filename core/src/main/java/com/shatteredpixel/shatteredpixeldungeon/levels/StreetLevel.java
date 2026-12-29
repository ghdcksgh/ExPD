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
import com.shatteredpixel.shatteredpixeldungeon.actors.SoundCloud;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.AetherShard;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CutsceneScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Halo;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GrenadeFuse;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.shatteredpixel.shatteredpixeldungeon.effects.GlassChips;
import com.watabou.noosa.Image;

import java.util.ArrayList;
import java.util.Arrays;

public class StreetLevel extends Level {

	public static final String GROUND = "environment/street_ground.png";
	public static final String OVER = "environment/street_over.png";

	private static final int W = 112, H = 64;

	{
		color1 = 0x48763c;
		color2 = 0x59994a;
	}

	@Override
	public String[] pictures() {
		return new String[]{ GROUND, OVER, BROKEN };
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_CITY;
	}

	//no stone stairs down into a dungeon here
	@Override
	public boolean ofTheCity() {
		return true;
	}

	@Override
	public float[] ambience( int cell ) {
		return new float[]{ 1f, 0f, 0f };
	}

	@Override
	public String stepSound( int cell ) {
		return stepOn( "lawn".equals( thingAt( cell ) ) ? Assets.Sounds.STEP_GRASS : Assets.Sounds.STEP_CONCRETE );
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_CITY;
	}

	//low walls are not climbed yet (Climb): he learns it in the alley behind the shelter, and here there would be ways round the mutants that are to be drawn
	// away with a stone. (The checks turn it on: HeldShot -Dclimb)
	public static boolean climbs = false;

	@Override
	public boolean climbing() {
		return climbs;
	}

	protected static int cellOf( int x, int y ){
		return x + W * y;
	}

	//--- the map's data and pictures. The street after the disaster (StreetAfterLevel) is the same street, painted
	// and laid out anew by the same preview (?after): it gives its own

	protected String[] layoutRows(){ return StreetData.LAYOUT; }
	protected String[] infoRows(){ return StreetData.INFO; }
	protected String codes(){ return StreetData.CODES; }
	protected String[] keys(){ return StreetData.KEYS; }
	protected int[][] overPieces(){ return StreetData.OVER; }
	protected String groundTex(){ return GROUND; }
	protected String overTex(){ return OVER; }
	protected StreetInfo newInfo( int[] info ){ return new StreetInfo( W, H, info ); }

	private char kindAt( int i ){
		return layoutRows()[i / W].charAt( i % W );
	}

	private int keyAt( int i ){
		char k = infoRows()[i / W].charAt( i % W );
		return k == ' ' ? -1 : codes().indexOf( k );
	}

	//what it is made of: Materials
	@Override
	public String thingAt( int cell ){
		int k = keyAt( cell );
		return k < 0 ? null : keys()[k];
	}

	//---- the bus stop's glass (Level.glass): all of it comes down at once. BROKEN: for the street before and after, one below the other, the
	// part over characters (the piece at BUS_X, BUS_Y of overPieces) and the ground's (art/tools/GlassBreak.java)
	private static final String BROKEN = "environment/glass_street.png";
	private static final int BUS_X = 415, BUS_Y = 219, BUS_GROUND = 230, BUS_CELL = cellOf( 26, 15 );

	protected int brokenRow(){ return 0; }

	@Override
	public int[] pane( int cell ) {
		return new int[]{ BUS_CELL, BUS_CELL + 1, BUS_CELL + 2, BUS_CELL + 3 };
	}

	@Override
	public Image brokenPicture( int cell ) {
		return new Image( BROKEN, 1 + (cell - BUS_CELL) * 16, brokenRow() + 32, 16, 16 );
	}

	//from the lobby: the west end of the main road's south pavement, by the apartment complex
	private static final int ENTRANCE = cellOf( 1, 16 );
	//the shelter: the gym's four glass doors
	protected static final int DOOR_L = 92, DOOR_R = 95, DOOR_Y = 26;
	public static final int SHARD = cellOf( 22, 37 );

	@Override
	protected boolean build() {

		setSize( W, H );

		int[] info = new int[W * H];
		for (int y = 0; y < H; y++){
			for (int x = 0; x < W; x++){
				int cell = cellOf( x, y );
				char c = kindAt( cell );
				map[cell] = c == '#' ? Terrain.WALL : c == 'o' ? Terrain.STATUE : Terrain.EMPTY;
				info[cell] = keyAt( cell );
				if (c == '#') visited[cell] = true;
			}
		}
		customTiles.add( newInfo( info ) );

		addTransitions();

		return true;
	}

	protected void addTransitions(){
		//back: to the lobby's way out
		transitions.add( new LevelTransition( this, ENTRANCE, LevelTransition.Type.REGULAR_ENTRANCE,
				1, 2, LevelTransition.Type.REGULAR_EXIT ) );

		//the shelter's doors. Locked before the disaster: it is just the school's gym then
		LevelTransition out = new LevelTransition( this, cellOf( DOOR_L, DOOR_Y ), LevelTransition.Type.REGULAR_EXIT,
				ShelterLevel.DEPTH, ShelterLevel.BRANCH, LevelTransition.Type.REGULAR_ENTRANCE );
		out.set( DOOR_L, DOOR_Y, DOOR_R, DOOR_Y );
		transitions.add( out );
	}

	@Override
	public boolean activateTransition( Hero hero, LevelTransition transition ) {
		if (transition.type == LevelTransition.Type.REGULAR_EXIT){
			say( hero, Messages.get( StreetLevel.class, "gym_locked" ) );
			return false;
		}
		return super.activateTransition( hero, transition );
	}

	protected static void say( Hero hero, String line ){
		if (hero.sprite != null) hero.sprite.showStatus( CharSprite.NEUTRAL, line );
		GLog.i( line );
	}

	//--- the shard. It glows (its item picture pulses, a soft light round it) so that it is seen in the dark park; the
	// first time the hero sees it he wonders what it is

	private boolean shardSeen = false;
	private static final String SHARD_SEEN = "shard_seen";

	@Override
	protected void createItems() {
		drop( new AetherShard(), SHARD );
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( SHARD_SEEN, shardSeen );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		shardSeen = bundle.getBoolean( SHARD_SEEN );
	}

	//picked up (AetherShard): a white flash, the ears ring, he falls. Then the cutscene, and he wakes up on the street
	// after the disaster (StreetAfterLevel, branch 2 depth 4), where he fell
	public void shardTaken( Hero hero ){
		hero.interrupt();
		GameScene.flash( 0xCCF4FF, false );
		Sample.INSTANCE.play( Assets.Sounds.CHARGEUP ); //his own
		say( hero, Messages.get( StreetLevel.class, "shard_touch" ) );
		//what he shot out stays so on the street he wakes up on
		StreetAfterLevel.glassBefore = brokenGlass();
		hero.sprite.parent.add( new Gizmo(){
			private float t = 0;
			@Override
			public void update() {
				super.update();
				t += Game.elapsed;
				if (t < 1.4f) return;
				killAndErase();
				beforeTransition();
				InterlevelScene.curTransition = new LevelTransition( StreetLevel.this, SHARD, LevelTransition.Type.REGULAR_EXIT,
						4, 2, LevelTransition.Type.REGULAR_ENTRANCE );
				InterlevelScene.mode = InterlevelScene.Mode.DESCEND;
				CutsceneScene.show( Messages.get( StreetLevel.class, "faint" ), InterlevelScene.class );
			}
		} );
	}

	//the sea: not walked on, seen across, and no cover (the map's edge stays sight-blocking for ShadowCaster)
	@Override
	public void buildFlagMaps() {
		super.buildFlagMaps();
		for (int y = 1; y < H - 1; y++){
			for (int x = 1; x < W - 1; x++){
				if (kindAt( cellOf( x, y ) ) != '~') continue;
				int i = cellOf( x, y );
				passable[i] = avoid[i] = false;
				losBlocking[i] = solid[i] = false;
			}
		}
	}

	//solid things are drawn in the picture; without this SPD would draw them pitch black (see HomeLevel)
	@Override
	public void cleanWalls() {
		super.cleanWalls();
		Arrays.fill( discoverable, true );
	}


	//per cell: the wall thing it belongs to (-1 for none), and the cells of each (worked out once per level, not saved)
	private int[] wallGroup;
	private int[][] groups;

	private void groupWalls(){
		if (wallGroup != null) return;
		int n = W * H;
		int[] code = new int[n];
		String aptWall = String.valueOf( codes().charAt( Arrays.asList( keys() ).indexOf( "apt_wall" ) ) );
		String apartment = String.valueOf( codes().charAt( Arrays.asList( keys() ).indexOf( "apartment" ) ) );
		for (int i = 0; i < n; i++){
			char c = infoRows()[i / W].charAt( i % W );
			//the complex's wall and the complex behind it are one
			if (String.valueOf( c ).equals( aptWall )) c = apartment.charAt( 0 );
			code[i] = kindAt( i ) == '#' ? c : -1;
		}
		int[] group = new int[n];
		Arrays.fill( group, -1 );
		ArrayList<int[]> all = new ArrayList<>();
		int[] queue = new int[n];
		for (int s = 0; s < n; s++){
			if (code[s] < 0 || group[s] >= 0) continue;
			int head = 0, tail = 0, id = all.size();
			queue[tail++] = s;
			group[s] = id;
			while (head < tail){
				int c = queue[head++], x = c % W;
				for (int d : new int[]{ c - W, c + W, x > 0 ? c - 1 : -1, x < W - 1 ? c + 1 : -1 }){
					if (d < 0 || d >= n || group[d] >= 0 || code[d] != code[s]) continue;
					group[d] = id;
					queue[tail++] = d;
				}
			}
			all.add( Arrays.copyOf( queue, tail ) );
		}
		groups = all.toArray( new int[0][] );
		wallGroup = group;
	}


	private static final int RAMP_LOW = 57;
	private boolean[] low, rim, edge;

	private void heights(){
		if (low != null) return;
		int n = W * H;
		low = new boolean[n];
		rim = new boolean[n];
		edge = new boolean[n];
		java.util.List<String> keys = Arrays.asList( keys() );
		int pit = keys.indexOf( "pit" ), digger = keys.indexOf( "excavator" ), ramp = keys.indexOf( "ramp" ), rail = keys.indexOf( "pit_rail" ), face = keys.indexOf( "pit_wall" );
		for (int i = 0; i < n; i++){
			int k = keyAt( i );
			low[i] = k == pit || k == digger || (k == ramp && i % W >= RAMP_LOW);
			//the railing and the face of the pit's north wall (not stood on) are neither up nor down: seen from both
			rim[i] = k >= 0 && (k == rail || k == face);
		}
		for (int i = 0; i < n; i++){
			if (low[i] || rim[i] || kindAt( i ) != '.') continue;
			int x = i % W;
			for (int dy = -1; dy <= 1 && !edge[i]; dy++){
				for (int dx = -1; dx <= 1; dx++){
					int j = i + dx + dy * W;
					if (x + dx < 0 || x + dx >= W || j < 0 || j >= n) continue;
					if (rim[j] || low[j]){ edge[i] = true; break; }
				}
			}
		}
	}

	@Override
	public boolean heightBlocks( int a, int b ) {
		heights();
		if (a < 0 || b < 0 || a >= low.length || b >= low.length || low[a] == low[b]) return false;
		int up = low[a] ? b : a;
		return !edge[up] && !rim[up];
	}

	@Override
	public boolean looksDownOn( int from, int target ) {
		heights();
		return from >= 0 && target >= 0 && from < low.length && target < low.length && !low[from] && low[target];
	}

	@Override
	public void updateFieldOfView( Char c, boolean[] fieldOfView ) {
		super.updateFieldOfView( c, fieldOfView );
		//down in the pit only its walls and the edge above are seen; back from the edge, nothing down in it
		heights();
		for (int i = 0; i < fieldOfView.length; i++){
			if (fieldOfView[i] && heightBlocks( c.pos, i )) fieldOfView[i] = false;
		}
		if (c != Dungeon.hero) return;
		if (!shardSeen && fieldOfView[SHARD] && heaps.get( SHARD ) != null && distance( c.pos, SHARD ) > 1){
			shardSeen = true;
			say( Dungeon.hero, Messages.get( StreetLevel.class, "shard_seen" ) );
		}
		groupWalls();
		boolean[] add = new boolean[length()];
		boolean[] done = new boolean[groups.length];
		for (int i = 0; i < length(); i++){
			int gi = wallGroup[i];
			if (!fieldOfView[i] || gi < 0) continue;
			if (done[gi]) continue;
			done[gi] = true;
			for (int j : groups[gi]) add[j] = true;
		}
		for (int i = 0; i < add.length; i++) if (add[i]){
			fieldOfView[i] = true;
			visited[i] = true;
		}
		//the whole map's fog, not only near the hero: walls seen far off, and those no longer seen
		GameScene.updateFog();
	}

	//--- what is drawn: all of it is in the picture

	@Override
	public boolean plainFog() {
		return true;
	}

	@Override
	public int tileVisual( int pos, int visual, boolean walls, String tex ) {
		return -1;
	}

	@Override
	public boolean regionFeatures() {
		return false;
	}

	@Override
	public Group addVisuals() {
		Group g = super.addVisuals();
		g.add( new Image( groundTex() ) );
		g.add( new GlassChips.Pane( BROKEN, 0, brokenRow() + 22, 66, 32, BUS_X, BUS_GROUND, BUS_CELL ) );
		if (heaps.get( SHARD ) != null) g.add( new ShardGlow() );
		return g;
	}

	//the soft cold light round the shard, breathing slowly; gone once it is picked up
	private class ShardGlow extends Halo {
		private float t = 0;
		ShardGlow(){
			super( 22, 0x78E6FF, 0.4f );
			point( (SHARD % W + 0.5f) * 16, (SHARD / W + 0.55f) * 16 );
		}
		@Override
		public void update() {
			super.update();
			if (heaps.get( SHARD ) == null){ killAndErase(); return; }
			t += Game.elapsed;
			float k = 0.5f + 0.5f * (float) Math.sin( t * 2.2f );
			alpha( 0.22f + 0.28f * k );
			radius( 18 + 6 * k );
			point( (SHARD % W + 0.5f) * 16, (SHARD / W + 0.55f) * 16 );
		}
	}

	@Override
	public Group addWallVisuals() {
		Group g = super.addWallVisuals();
		for (int[] o : overPieces()){
			int bottom = coverBottom( layoutRows(), o );
			OverPiece p = new OverPiece( overTex(), o, bottom );
			GameScene.effectOverFog( p );
			if (o[0] == BUS_X && o[1] == BUS_Y){
				//the bus stop's roof: one with its glass, one without
				p.glass = 1;
				OverPiece q = new OverPiece( BROKEN, new int[]{ o[0], o[1], o[2], o[3], 0, brokenRow(), 1, 0 }, bottom );
				q.glass = 2;
				GameScene.effectOverFog( q );
			}
		}
		return g;
	}

	private static final int HEAD_RISES = 6;
	public static int coverBottom( String[] rows, int[] o ){
		int bottom = o[1] + o[3], row = bottom / 16;
		if (bottom % 16 != 0 && stands( rows, o, row )) return row * 16;
		if (stands( rows, o, row )) return bottom;
		if (stands( rows, o, row - 1 )) return (row - 1) * 16;
		return Math.min( bottom, row * 16 - HEAD_RISES );
	}

	//is a cell in this row, under the piece, not to be walked on
	private static boolean stands( String[] rows, int[] o, int row ){
		if (row < 0 || row >= rows.length) return false;
		for (int c = Math.max( 0, o[0] / 16 ); c <= Math.min( W - 1, (o[0] + o[2] - 1) / 16 ); c++){
			if (rows[row].charAt( c ) != '.') return true;
		}
		return false;
	}

	private static class OverPiece extends Image {
		private static final float SEE_THROUGH = 0.45f, SPEED = 4f, DIM = 0.4f, FPS = 8f;
		private final int fw, fh, ax, ay, frames;
		private final boolean leafy;
		private final int[] own;
		private float shown = 1f;
		//0: always there; 1: while the bus stop's glass is whole; 2: once it is broken
		private int glass = 0;

		OverPiece( String tex, int[] o, int bottom ){
			super( tex, o[4], o[5], o[2], Math.max( 1, bottom - o[1] ) );
			fh = bottom - o[1];
			x = o[0];
			y = o[1];
			fw = o[2];
			ax = o[4];
			ay = o[5];
			frames = Math.max( 1, o[6] );
			leafy = o[7] == 1;
			int row = (o[1] + o[3]) / 16, c0 = o[0] / 16, c1 = (o[0] + o[2] - 1) / 16;
			ArrayList<Integer> cells = new ArrayList<>();
			for (int r = row; r <= row; r++){
				if (r < 0 || r >= H) continue;
				for (int cx = c0; cx <= c1; cx++) if (cx >= 0 && cx < W) cells.add( cellOf( cx, r ) );
			}
			own = new int[cells.size()];
			for (int i = 0; i < own.length; i++) own[i] = cells.get( i );
		}

		@Override
		public void update() {
			super.update();
			if (!(Dungeon.level instanceof StreetLevel)) return;
			Level l = Dungeon.level;

			int state = 0;
			for (int cell : own){
				if (l.heroFOV[cell]){ state = 2; break; }
				if (l.visited[cell]) state = 1;
			}
			visible = state > 0 && fh > 0 && (glass == 0 || l.glassBroken( BUS_CELL ) == (glass == 2));
			if (!visible) return;
			brightness( state == 2 ? 1f : DIM );

			if (frames > 1) frame( ax + ((int)(Game.timeTotal * FPS) % frames) * fw, ay, fw, fh );

			boolean under = false;
			if (Dungeon.hero != null && Dungeon.hero.sprite != null){
				float hx = Dungeon.hero.sprite.x + Dungeon.hero.sprite.width() / 2f;
				float hy = leafy ? Dungeon.hero.sprite.y + Dungeon.hero.sprite.height() / 2f : Dungeon.hero.sprite.y + 1;
				under = hx >= x && hx < x + width && hy >= y && hy < y + height;
			}
			float to = under ? SEE_THROUGH : 1f;
			if (shown < to) shown = Math.min( to, shown + Game.elapsed * SPEED );
			else if (shown > to) shown = Math.max( to, shown - Game.elapsed * SPEED );
			alpha( shown );
		}
	}

	@Override
	public Mob createMob() {
		return null;
	}

	@Override
	protected void createMobs() {
	}

	//no monsters come back here; a new level: no grenade from before is burning, no sound heard
	@Override
	public Actor addRespawner() {
		GrenadeFuse.clearAll();
		SoundCloud.clear();
		return null;
	}
}
