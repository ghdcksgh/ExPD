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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.GateWaking;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.BurrowRat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.EmptyClothes;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Wolf;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.LightBirds;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.PitfallParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.items.LootChest;
import com.shatteredpixel.shatteredpixeldungeon.items.LootTable;
import com.shatteredpixel.shatteredpixeldungeon.items.Silver;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.AreaKey;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ShadowCaster;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTileSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class VillageLevel extends Level {

	{
		color1 = 0x4b6636;
		color2 = 0xf2f2f2;
	}

	private static final int N = VillageLayout.N;

	//cells drawn from the house sheet (VillageArt.HOUSE) instead of the village sheet
	private boolean[] house;
	//ground looks over plain floor: a tile number of the village sheets, or 0
	private int[] ground;
	//decorations: {deco index, x, y, footprint w, footprint h} each
	private int[] decos;
	//roofs: {x, y, w, h, style, chimney, hole} each
	private int[] roofs;
	private boolean[] wild;
	//key-room furniture (KeyRoomFurniture.Piece ordinal or -1)
	private int[] furniture;
	//locked doors and the key room each one belongs to
	private int[] keyDoors;
	private String[] keyThemes;

	private boolean[] cracked;
	//where that room is: x, y, w, h, or null
	private int[] fallenRoom;

	private ArrayList<int[]> chests;
	//where things may lie about: only needed while the village is made (LooseItems)
	private ArrayList<LooseItems.Spot> loose;
	private ArrayList<Integer> bones;

	public static final ItemGrade MAX_GRADE = ItemGrade.JANGWANG;

	@Override
	protected boolean build() {
		//no SPD level feelings (large, dark, traps, ...): every raid on this floor has the same rules
		feeling = Feeling.NONE;
		viewDistance = Dungeon.isChallenged( Challenges.DARKNESS ) ? 2 : 8;

		VillageLayout L = new VillageLayout();
		try {
			if (!L.generate()) return false;
		} catch (RuntimeException e){
			//an unlucky layout (nowhere left to put something): roll another
			return false;
		}
		if (L.spawns.isEmpty()) return false;

		setSize( N, N );
		System.arraycopy( L.map, 0, map, 0, map.length );

		house = L.house;
		ground = L.ground;
		furniture = L.furniture;
		cracked = L.cracked;
		fallenRoom = null;
		for (VillageLayout.Room o : L.rooms) if ("collapse".equals( o.tag )) fallenRoom = new int[]{o.x, o.y, o.w, o.h};
		tellHole();
		chests = L.chests;
		bones = new ArrayList<>();
		for (VillageLayout.Obj o : L.objs) if (o.id.equals( "bones" )) bones.add( o.y*N + o.x );
		L.objs.removeIf( o -> o.id.equals( "bones" ) );

		loose = looseSpots( L );
		decos = new int[L.objs.size() * 5];
		for (int i = 0; i < L.objs.size(); i++){
			VillageLayout.Obj o = L.objs.get( i );
			decos[i*5]   = VillageArt.decoIndex( o.id );
			decos[i*5+1] = o.x;
			decos[i*5+2] = o.y;
			decos[i*5+3] = o.fw;
			decos[i*5+4] = o.fh;
		}

		ArrayList<VillageLayout.Room> rr = new ArrayList<>();
		for (VillageLayout.Room o : L.rooms) if (o.roofed) rr.add( o );
		int[] grp = new int[rr.size()];
		for (int i = 0; i < grp.length; i++) grp[i] = i;
		for (int i = 0; i < rr.size(); i++) for (int j = i+1; j < rr.size(); j++){
			VillageLayout.Room a = rr.get( i ), b = rr.get( j );
			int gx = Math.max( b.x - (a.x+a.w), a.x - (b.x+b.w) ), gy = Math.max( b.y - (a.y+a.h), a.y - (b.y+b.h) );
			if (Math.max( gx, gy ) <= 4){
				int ra = i, rb = j;
				while (grp[ra] != ra) ra = grp[ra];
				while (grp[rb] != rb) rb = grp[rb];
				grp[rb] = ra;
			}
		}
		int[] dirOf = new int[rr.size()];
		for (int i = 0; i < dirOf.length; i++) dirOf[i] = Random.Int( 2 );

		ArrayList<Integer> rf = new ArrayList<>();
		for (VillageLayout.Room o : L.rooms){
			if (!o.roofed) continue;
			boolean chimney = o.name.equals( "부엌" ) || o.name.equals( "작업장" ) || o.name.equals( "민가" )
					|| o.name.equals( "대장간" ) || o.name.equals( "목공소" );
			boolean hole = "collapse".equals( o.tag ) || o.name.equals( "무너진 집" ) || o.name.equals( "무너진 종탑" );
			int root = rr.indexOf( o );
			while (grp[root] != root) root = grp[root];
			int style = Math.min( 3, Math.max( 0, o.d ) ) | (dirOf[root] << 2);
			int[] r = {o.x, o.y, o.w, o.h, style, chimney ? 1 : 0, hole ? 1 : 0};
			for (int v : r) rf.add( v );
		}
		roofs = new int[rf.size()];
		for (int i = 0; i < roofs.length; i++) roofs[i] = rf.get( i );

		wild = new boolean[map.length];
		for (int i = 0; i < map.length; i++) wild[i] = map[i] == Terrain.HIGH_GRASS;

		keyDoors = new int[L.keyDoors.size()];
		keyThemes = new String[L.keyDoors.size()];
		for (int i = 0; i < keyDoors.length; i++){
			keyDoors[i] = L.keyDoors.get( i )[0];
			keyThemes[i] = L.keyThemes.get( i );
		}

		//the raid starts at one of the ways in, chosen at random. For now it is stairs back to the start room.
		// Now and then one of them is cut off from the village (about 1 map in 50 trapped the hero there): skip those.
		ArrayList<int[]> ways = new ArrayList<>();
		for (int[] p : L.spawns) if (openGround( p[1]*N + p[0] ) >= MIN_OPEN_GROUND && !nearHatch( p[1]*N + p[0] )) ways.add( p );
		if (ways.isEmpty()) return false;
		int[] sp = Random.element( ways );
		int entrance = sp[1]*N + sp[0];
		map[entrance] = Terrain.ENTRANCE;
		ground[entrance] = 0;
		transitions.add( new LevelTransition( this, entrance, LevelTransition.Type.REGULAR_ENTRANCE ) );
		openHatch();

		customTiles.add( new VillageArt.HouseTiles( false, N, N ) );
		customTiles.add( new KeyRoomFurniture( N, N, furniture ) );
		//what stands on each cell, for examining decorations (every cell of a decoration's footprint)
		int[] info = new int[N*N];
		java.util.Arrays.fill( info, -1 );
		for (int i = 0; i + 4 < decos.length; i += 5){
			if (decos[i] < 0) continue;
			for (int y = decos[i+2]; y < decos[i+2] + decos[i+4]; y++){
				for (int x = decos[i+1]; x < decos[i+1] + decos[i+3]; x++) info[y*N + x] = decos[i];
			}
		}
		customTiles.add( new VillageDecoInfo( N, N, info ) );

		if (!placeGate( entrance, info )) return false;
		customTiles.add( new TollGate( gate % N - 1, gate / N ) );

		customWalls.add( new VillageArt.HouseTiles( true, N, N ) );
		customWalls.add( new VillageArt.Shadow( N, N, L.shadow ) );
		addLooks();
		perchBirds();

		Raid.begin();

		return true;
	}

	//the hatch leads down to the mine (MineLevel)
	private void openHatch(){
		for (int c = 0; c < ground.length; c++){
			if (ground[c] == VillageLayout.G_HATCH) transitions.add( new LevelTransition( this, c, LevelTransition.Type.REGULAR_EXIT ) );
			if (ground[c] == VillageLayout.G_CELLAR) transitions.add( new LevelTransition( this, c, LevelTransition.Type.BRANCH_EXIT,
					Dungeon.depth, SmithyCellarLevel.BRANCH, LevelTransition.Type.BRANCH_ENTRANCE ) );
		}
	}

	public static final int WAYS_APART = 30;

	private boolean nearHatch( int cell ){
		for (int c = 0; c < ground.length; c++) if (ground[c] == VillageLayout.G_HATCH && distance( c, cell ) < WAYS_APART) return true;
		return false;
	}

	public boolean isHatch( int cell ){
		return ground != null && cell >= 0 && cell < ground.length && ground[cell] == VillageLayout.G_HATCH;
	}

	@Override
	public boolean chasersFollow( LevelTransition by ) {
		return by.type == LevelTransition.Type.BRANCH_EXIT;
	}

	public boolean isCellarStairs( int cell ){
		return ground != null && cell >= 0 && cell < ground.length && ground[cell] == VillageLayout.G_CELLAR;
	}

	private void tellHole(){
		Raid.hole = fallenRoom == null ? -1 : (fallenRoom[1] + fallenRoom[3]/2)*N + fallenRoom[0] + fallenRoom[2]/2;
	}

	//the doors and the water's banks, drawn over the village's tile sheets
	private void addLooks(){
		VillageArt.Shore.addTo( this );
		VillageDoors.addTo( this );
		VillageFloor.addTo( this );
	}

	//the ground each water cell lies in (VillageArt.SHORE_*): what there is most of around its pond. Worked out when first
	// asked for, not saved. The pond keeps its look even if the grass around it burns or is trampled later.
	private int[] shores;

	public int shore( int cell ){
		if (shores == null){
			shores = new int[map.length];
			boolean[] done = new boolean[map.length];
			for (int c = 0; c < map.length; c++) if (map[c] == Terrain.WATER && !done[c]) markPond( c, done );
		}
		return shores[cell];
	}

	private void markPond( int from, boolean[] done ){
		ArrayList<Integer> pond = new ArrayList<>();
		int[] count = new int[4];
		pond.add( from );
		done[from] = true;
		for (int i = 0; i < pond.size(); i++){
			int c = pond.get( i ), x = c % N, y = c / N;
			for (int[] d : new int[][]{ {1, 0}, {-1, 0}, {0, 1}, {0, -1} }){
				int X = x + d[0], Y = y + d[1], n = Y*N + X;
				if (X < 0 || Y < 0 || X >= N || Y >= N) continue;
				int t = map[n];
				if (t == Terrain.WATER){
					if (!done[n]){
						done[n] = true;
						pond.add( n );
					}
				} else if (t == Terrain.GRASS || t == Terrain.HIGH_GRASS || t == Terrain.FURROWED_GRASS || t == Terrain.EMBERS){
					count[VillageArt.SHORE_GRASS]++;
				} else if (!DungeonTileSheet.wallStitcheable( t )){
					int look = ground[n] == VillageLayout.G_DIRT ? VillageArt.SHORE_DIRT
							: ground[n] == VillageLayout.G_PLAZA ? VillageArt.SHORE_FLAGS : VillageArt.SHORE_COBBLE;
					count[look]++;
				}
			}
		}
		int most = 0;
		for (int i = 1; i < count.length; i++) if (count[i] > count[most]) most = i;
		for (int c : pond) shores[c] = most;
	}

	//a way in must lead to at least this many cells
	private static final int MIN_OPEN_GROUND = 400;

	//how many cells can be walked to from here, going by terrain alone
	private int openGround( int from ){
		boolean[] walk = new boolean[map.length];
		for (int c = 0; c < map.length; c++) walk[c] = (Terrain.flags[map[c]] & Terrain.PASSABLE) != 0;
		walk[from] = true;
		PathFinder.buildDistanceMap( from, walk );
		int n = 0;
		for (int d : PathFinder.distance) if (d != Integer.MAX_VALUE) n++;
		return n;
	}

	@Override
	public void buildFlagMaps() {
		super.buildFlagMaps();
		if (decos != null){
			for (int i = 0; i + 4 < decos.length; i += 5){
				VillageArt.Deco d = VillageArt.DECOS[decos[i]];
				if (!d.blocks) continue;
				for (int y = decos[i+2]; y < decos[i+2] + decos[i+4]; y++){
					for (int x = decos[i+1]; x < decos[i+1] + decos[i+3]; x++){
						int c = y*width() + x;
						passable[c] = avoid[c] = false;
						solid[c] = true;
						if (d.blocksSight) losBlocking[c] = true;
					}
				}
			}
		}
		if (gate > 0){
			for (int c = gate - 1; c <= gate + 1; c++){
				if (c == gate && gateOpen()) continue;
				passable[c] = avoid[c] = false;
				solid[c] = true;
			}
		}
		if (furniture != null){
			for (int c = 0; c < furniture.length && c < length(); c++){
				if (furniture[c] < 0) continue;
				passable[c] = avoid[c] = false;
				solid[c] = true;
				if (KeyRoomFurniture.Piece.values()[furniture[c]].blocksSight) losBlocking[c] = true;
			}
		}
	}

	//each cell is drawn from exactly one sheet: houses from the house sheet, the rest from the village sheet.
	// Ground looks the terrain has no code for (the square's flagstones, dirt, worn cobbles, the hatch) are
	// drawn over plain floor, and a hidden door shows a gap in the hedge.
	@Override
	public int tileVisual( int pos, int visual, boolean walls, String tex ) {
		if (house == null || pos < 0 || pos >= house.length) return visual;
		if (house[pos] != VillageArt.HOUSE.equals( tex )) return -1;
		if (walls || visual < 0) return visual;

		int t = map[pos];
		//drawn by VillageArt.Shore
		if (t == Terrain.WATER) return -1;
		//drawn by VillageFloor
		if (t == Terrain.CHASM || cracked( pos )) return -1;
		if (ground[pos] != 0 && (t == Terrain.EMPTY || t == Terrain.EMPTY_SP)){
			int gv = ground[pos];
			boolean alt = DungeonTileSheet.tileVariance != null && pos < DungeonTileSheet.tileVariance.length
					&& DungeonTileSheet.tileVariance[pos] < 50;
			if (alt && gv == VillageLayout.G_PLAZA) gv = 11;
			else if (alt && gv == VillageLayout.G_DIRT) gv = 14;
			return gv;
		}
		if (t == Terrain.GRASS && wild != null && pos < wild.length && wild[pos]){
			boolean alt = DungeonTileSheet.tileVariance != null && pos < DungeonTileSheet.tileVariance.length
					&& DungeonTileSheet.tileVariance[pos] < 50;
			return alt ? VillageArt.SHORT_GRASS_ALT : VillageArt.SHORT_GRASS;
		}
		if (t == Terrain.SECRET_DOOR && ((visual >= 80 && visual < 84) || (visual >= 96 && visual < 100))){
			return visual + 4;
		}
		return visual;
	}

	@Override
	public boolean regionFeatures() {
		return false;
	}

	@Override
	public Group addVisuals() {
		Group g = super.addVisuals();
		if (decos != null) VillageArt.addLower( g, decos );
		if (gate > 0) g.add( new TollGate.Arch( gate, width(), false ) );
		return g;
	}

	@Override
	public Group addWallVisuals() {
		Group g = super.addWallVisuals();
		if (decos != null) VillageArt.addUpper( g, decos );
		if (gate > 0) g.add( new TollGate.Arch( gate, width(), true ) );
		if (roofs != null) VillageArt.addRoofs( g, this, roofs );
		if (decos != null) VillageArt.addLight( g, this, decos, furniture, roofs, gate );
		g.add( new LightBirds( birds, null, false ) );
		return g;
	}

	private LightBirds.Perches birds = new LightBirds.Perches();

	private boolean underRoof( int x, int y ){
		if (roofs == null) return false;
		for (int r = 0; r + 6 < roofs.length; r += 7)
			if (x >= roofs[r]-1 && x <= roofs[r]+roofs[r+2] && y >= roofs[r+1]-1 && y <= roofs[r+1]+roofs[r+3]) return true;
		return false;
	}

	private void perchBirds(){
		birds = new LightBirds.Perches();
		int bench = VillageArt.decoIndex( "bench" ), grave = VillageArt.decoIndex( "grave" ), tomb = VillageArt.decoIndex( "tomb" );
		java.util.ArrayList<int[]> seats = new java.util.ArrayList<>();
		for (int i = 0; i + 4 < decos.length; i += 5){
			int d = decos[i];
			if (d != bench && d != grave && d != tomb) continue;
			//only out of doors: the birds are drawn over the roofs
			if (underRoof( decos[i+1], decos[i+2] )) continue;
			VillageArt.Deco o = VillageArt.DECOS[d];
			//where the top of it is, as addLower draws it: the bench's back is 3 rows down its picture, a stone's top the first
			float left = decos[i+1]*16 + ((decos[i+3]*16 - o.w) >> 1), top = (decos[i+2] + decos[i+4])*16 - o.h;
			seats.add( new int[]{ Math.round( left + o.w/2f ), Math.round( top ) + (d == bench ? 3 : 0) } );
		}
		java.util.Collections.shuffle( seats, new java.util.Random( Random.Int( Integer.MAX_VALUE ) ) );
		for (int n = Math.min( seats.size(), Random.IntRange( 1, 2 ) ), k = 0; k < n; k++) birds.sitAt( seats.get( k )[0], seats.get( k )[1], false );
	}

	@Override
	public Class<? extends AreaKey> keyForDoor( int cell ) {
		if (keyDoors == null) return null;
		for (int i = 0; i < keyDoors.length; i++){
			if (keyDoors[i] != cell) continue;
			switch (keyThemes[i]){
				case "village_hall": return AreaKey.VillageHall.class;
				case "guild_office": return AreaKey.GuildOffice.class;
				case "smithy":       return AreaKey.Smithy.class;
				case "herb_store":   return AreaKey.HerbStore.class;
				case "sluice":       return AreaKey.Sluice.class;
			}
		}
		return null;
	}


	public static final int GATE_PRICE = 300;
	//turns from paying to the portal opening
	public static final int GATE_TURNS = 20;
	//the gate only goes on waking while the hero is this near
	public static final int GATE_RANGE = 5;

	//the middle cell of the gate's three (the portal); the pillars stand on both sides of it
	private int gate = -1;
	//-1 until the toll is paid, then the turns the gate has been waking
	private int gateCharge = -1;
	private boolean gatePaused = false;

	public int gate(){ return gate; }
	public int gateCharge(){ return Math.max( 0, gateCharge ); }
	public boolean gatePaid(){ return gateCharge >= 0; }
	public boolean gateOpen(){ return gateCharge >= GATE_TURNS; }
	public boolean onGate( int cell ){
		return gate > 0 && cell >= gate - 1 && cell <= gate + 1;
	}

	private boolean placeGate( int entrance, int[] info ){
		boolean[] walk = new boolean[map.length];
		for (int c = 0; c < map.length; c++){
			walk[c] = (Terrain.flags[map[c]] & Terrain.PASSABLE) != 0 && furniture[c] < 0
					&& (info[c] < 0 || !VillageArt.DECOS[info[c]].blocks);
		}
		walk[entrance] = true;
		int[] steps = stepsFrom( entrance, walk );
		int reach = reached( steps );
		//now and then the house with the hatch is cut off: another village then
		boolean down = false;
		for (int c = 0; c < map.length; c++) down |= isHatch( c ) && steps[c] != Integer.MAX_VALUE;
		if (!down) return false;

		boolean[] chest = new boolean[map.length];
		for (int[] c : chests) chest[c[0]] = true;

		//the well stands on cells 29-30 both ways. North and south either middle will do; west and east the gate's foot
		// is level with the well's
		int m = Random.IntRange( 29, 30 );
		ArrayList<Integer> spots = new ArrayList<>();
		for (int[] s : new int[][]{ {m, 25}, {m, 34}, {26, 30}, {33, 30} }){
			int c = s[1]*N + s[0];
			boolean ok = true;
			for (int g = c-1; g <= c+1 && ok; g++){
				ok = walk[g] && info[g] < 0 && !chest[g] && steps[g] != Integer.MAX_VALUE
						&& walk[g+N] && info[g+N] < 0 && !chest[g+N];
			}
			if (ok) spots.add( c );
		}
		Random.shuffle( spots );
		for (int c : spots){
			for (int g = c-1; g <= c+1; g++) walk[g] = false;
			boolean cutsOff = reached( stepsFrom( entrance, walk ) ) != reach - 3;
			for (int g = c-1; g <= c+1; g++) walk[g] = true;
			if (cutsOff) continue;

			gate = c;
			for (int g = c-1; g <= c+1; g++){
				map[g] = Terrain.EMPTY;
				wild[g] = false;
				//no tall grass hiding the gate from the front
				if (map[g+N] == Terrain.HIGH_GRASS) map[g+N] = Terrain.GRASS;
			}
			return true;
		}
		return false;
	}

	private static int[] stepsFrom( int from, boolean[] walk ){
		PathFinder.buildDistanceMap( from, walk );
		return PathFinder.distance.clone();
	}

	private static int reached( int[] steps ){
		int n = 0;
		for (int d : steps) if (d != Integer.MAX_VALUE) n++;
		return n;
	}

	//the hero stands at the gate: offer to put the money in
	public void askToll( Hero hero ){
		if (gateOpen()) return;
		if (gatePaid()){
			GLog.i( Messages.get( this, "gate_wait", GATE_TURNS - gateCharge ) );
			return;
		}
		final int has = Silver.carried( hero );
		Game.runOnRenderThread( () -> GameScene.show( new WndOptions( TollGate.icon(),
				Messages.get( TollGate.class, "name" ),
				Messages.get( this, "gate_ask", GATE_PRICE, GATE_TURNS, GATE_RANGE ) + "\n\n" + Messages.get( this, "gate_purse", has ),
				Messages.get( this, "gate_pay", GATE_PRICE ), Messages.get( this, "gate_leave" ) ){
			@Override
			protected boolean enabled( int index ) {
				return index != 0 || has >= GATE_PRICE;
			}

			@Override
			protected void onSelect( int index ) {
				if (index != 0 || gatePaid() || !Silver.spend( hero, GATE_PRICE )) return;
				gateCharge = 0;
				gatePaused = false;
				Buff.affect( hero, GateWaking.class );
				Sample.INSTANCE.play( Assets.Sounds.GOLD );
				Sample.INSTANCE.play( Assets.Sounds.BEACON );
				PixelScene.shake( 1, 0.7f );
				GLog.w( Messages.get( VillageLevel.class, "gate_start" ) );
				hero.spendAndNext( 1f );
			}
		} ) );
	}

	//one turn of waking (GateWaking)
	public void gateTurn(){
		if (distance( Dungeon.hero.pos, gate ) > GATE_RANGE){
			if (!gatePaused) GLog.w( Messages.get( this, "gate_paused" ) );
			gatePaused = true;
			return;
		}
		if (gatePaused) GLog.i( Messages.get( this, "gate_resumed" ) );
		gatePaused = false;
		gateCharge++;

		if (gateOpen()){
			openGate();
			return;
		}
		CellEmitter.center( gate ).burst( Speck.factory( Speck.LIGHT ), 2 );
		if (gateCharge % 4 == 1) Sample.INSTANCE.play( Assets.Sounds.CHARGEUP, 0.6f, 0.8f + 0.4f * gateCharge / GATE_TURNS );
		for (int[] c : GATE_CALLS) if (c[0] == gateCharge) callMonsters( c[1] );
		//those on their way keep coming
		if (gateCharge % 4 == 1) for (Mob m : called) if (m.isAlive() && m.state != m.HUNTING) m.beckon( gate + width() );
	}

	private static final int[][] GATE_CALLS = { {1, 3}, {5, 1}, {10, 1}, {15, 3} };
	//the hum is heard this many steps away
	private static final int GATE_HEARD = 30;
	private final ArrayList<Mob> called = new ArrayList<>();

	//the nearest monsters not called yet come to the gate
	private void callMonsters( int count ){
		int[] steps = stepsFrom( gate + width(), passable );
		ArrayList<Mob> near = new ArrayList<>();
		for (Mob m : mobs) if (m.alignment == Char.Alignment.ENEMY && !called.contains( m ) && steps[m.pos] <= GATE_HEARD) near.add( m );
		near.sort( (a, b) -> steps[a.pos] - steps[b.pos] );
		for (int i = 0; i < count && i < near.size(); i++){
			near.get( i ).beckon( gate + width() );
			called.add( near.get( i ) );
		}
	}

	private void openGate(){
		passable[gate] = true;
		solid[gate] = false;
		addGatePortal();
		Sample.INSTANCE.play( Assets.Sounds.TELEPORT );
		PixelScene.shake( 2, 0.7f );
		CellEmitter.center( gate ).burst( Speck.factory( Speck.LIGHT ), 12 );
		GLog.p( Messages.get( this, "gate_open" ) );
		Dungeon.hero.interrupt();
	}

	private void addGatePortal(){
		transitions.add( new LevelTransition( this, gate, LevelTransition.Type.SURFACE, 1, CampLevel.BRANCH, LevelTransition.Type.REGULAR_ENTRANCE ) );
	}

	@Override
	public boolean activateTransition( Hero hero, LevelTransition transition ) {
		//up is always the camp: by the rope ladder or through the gate
		if (transition.destDepth == 1) transition.destBranch = CampLevel.BRANCH;
		if (transition.type == LevelTransition.Type.SURFACE && !locked){
			Raid.escape( Raid.Way.GATE );
			Sample.INSTANCE.play( Assets.Sounds.TELEPORT );
		}
		return super.activateTransition( hero, transition );
	}


	public boolean cracked( int cell ){
		return cracked != null && cell >= 0 && cell < cracked.length && cracked[cell];
	}

	private boolean inFallenRoom( int cell ){
		if (fallenRoom == null) return false;
		int x = cell % width(), y = cell / width();
		return x >= fallenRoom[0] && y >= fallenRoom[1] && x < fallenRoom[0] + fallenRoom[2] && y < fallenRoom[1] + fallenRoom[3];
	}

	//the planks have creaked under the hero: said once
	private boolean creaked = false;

	@Override
	public void occupyCell( Char ch ) {
		super.occupyCell( ch );
		if (ch == Dungeon.hero && !creaked && !ch.flying && ch.isAlive() && cracked( ch.pos )){
			creaked = true;
			GLog.w( Messages.get( VillageFloor.class, "creak" ) );
			Dungeon.hero.interrupt();
		}
	}

	@Override
	public void leftCell( Char ch, int cell ) {
		if (cracked( cell ) && !ch.flying && Actor.findChar( cell ) == null) breakPlanks( cell );
	}

	public static class Splinter extends PixelParticle {

		public static final Emitter.Factory FACTORY = new Emitter.Factory() {
			
			public void emit( Emitter emitter, int index, float x, float y ) {
				((Splinter) emitter.recycle( Splinter.class )).reset( x, y );
			}
		};

		private static final int[] COLORS = { 0xC49A66, 0xA07A4C, 0x7A5936, 0x553C26 };

		public Splinter(){
			super();
			acc.set( 0, 160 );
		}

		public void reset( float x, float y ){
			revive();
			this.x = x;
			this.y = y;
			speed.set( Random.Float( -28, 28 ), Random.Float( -55, -20 ) );
			color( COLORS[Random.Int( COLORS.length )] );
			size( Random.Int( 3 ) == 0 ? 2 : 1 );
			left = lifespan = Random.Float( 0.45f, 0.65f );
		}

		
		public void update() {
			super.update();
			am = Math.min( 1, left / lifespan * 3 );
		}
	}

	private void breakPlanks( int cell ){
		cracked[cell] = false;
		if (plants.get( cell ) != null) uproot( cell );
		set( cell, Terrain.CHASM, this );
		GameScene.updateMap( cell );
		if (heroFOV[cell]){
			Sample.INSTANCE.play( Assets.Sounds.ROCKS, 0.7f, Random.Float( 1.2f, 1.4f ) );
			CellEmitter.get( cell ).burst( Splinter.FACTORY, 12 );
			CellEmitter.floor( cell ).burst( PitfallParticle.FACTORY4, 8 );
			PixelScene.shake( 1, 0.3f );
		}
		//what lay on them falls too
		Heap heap = heaps.get( cell );
		if (heap != null){
			ArrayList<Item> fallen = new ArrayList<>( heap.items );
			heap.destroy();
			for (Item i : fallen) drop( i, cell );
		}
	}

	//monsters do not go wandering into that room, nor does anything appear there: the planks are left for the hero. Those
	// that hunt the hero do follow
	@Override
	public int randomDestination( Char ch ) {
		int c = super.randomDestination( ch );
		for (int i = 0; i < 20 && inFallenRoom( c ); i++) c = super.randomDestination( ch );
		return c;
	}

	@Override
	public int randomRespawnCell( Char ch ) {
		int c = super.randomRespawnCell( ch );
		for (int i = 0; i < 20 && c != -1 && inFallenRoom( c ); i++) c = super.randomRespawnCell( ch );
		return c != -1 && inFallenRoom( c ) ? -1 : c;
	}

	//--- monsters (numbers per floor are stand-ins until the first map is balanced).

	//no monster closer to the way in than this many steps, nor in sight of it
	private static final int SAFE_STEPS = 12;
	//distance between two packs or lone monsters
	private static final int MOB_GAP = 7;

	private static final int MOB_LIMIT = 12;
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
		switch (Random.chances( new float[]{ 5, 2, 3 } )){
			default: return new BurrowRat();
			case 1:  return new Wolf();
			case 2:  return new EmptyClothes();
		}
	}

	@Override
	public boolean spawnMob( int disLimit ) {
		if (!Raid.MONSTERS) return false;
		if (!Dungeon.hero.isAlive()) return false;
		Mob mob = createMob();
		int[] steps = stepsFrom( Dungeon.hero.pos, passable );
		ArrayList<Integer> spots = new ArrayList<>();
		for (int c = 0; c < length(); c++){
			//only where the hero could walk to: not in the locked key rooms or the hidden room
			if (!passable[c] || steps[c] == Integer.MAX_VALUE || steps[c] < Math.max( disLimit, RESPAWN_STEPS ) || heroFOV[c]
					|| map[c] == Terrain.DOOR || Actor.findChar( c ) != null || getTransition( c ) != null || inFallenRoom( c )) continue;
			//rats in the houses, wolves in the streets, as when the raid starts
			if ((mob instanceof BurrowRat && !house[c]) || (mob instanceof Wolf && house[c])) continue;
			spots.add( c );
		}
		if (spots.isEmpty()) return false;
		mob.pos = Random.element( spots );
		mob.state = mob.WANDERING;
		GameScene.add( mob );
		return true;
	}

	@Override
	protected void createMobs() {
		if (!Raid.MONSTERS) return;
		//only cells the hero can walk to from the start: not the locked key rooms or the hidden room
		boolean[] seen = new boolean[length()];
		Point e = cellToPoint( entrance() );
		ShadowCaster.castShadow( e.x, e.y, width(), seen, losBlocking, viewDistance );
		PathFinder.buildDistanceMap( entrance(), passable );
		boolean[] free = new boolean[length()];
		for (int c = 0; c < length(); c++){
			free[c] = passable[c] && PathFinder.distance[c] != Integer.MAX_VALUE
					&& PathFinder.distance[c] >= SAFE_STEPS && !seen[c] && map[c] != Terrain.DOOR
					&& !inFallenRoom( c );
		}
		if (chests != null) for (int[] c : chests) free[c[0]] = false;
		if (bones != null) for (int c : bones) free[c] = false;

		ArrayList<Integer> taken = new ArrayList<>();

		for (int i = Random.IntRange( 4, 5 ); i > 0; i--){
			int c = mobSpot( free, taken, 1 );
			if (c == -1) continue;
			int n = Random.IntRange( 2, 3 );
			boolean asleep = Random.Int( 3 ) != 0;
			ArrayList<Integer> cells = new ArrayList<>();
			for (int o : PathFinder.NEIGHBOURS8) if (free[c + o]) cells.add( c + o );
			Random.shuffle( cells );
			cells.add( 0, c );
			for (int k = 0; k < n && k < cells.size(); k++) addMob( new BurrowRat(), cells.get( k ), asleep );
		}
		for (int i = Random.IntRange( 2, 3 ); i > 0; i--){
			int c = mobSpot( free, taken, -1 );
			if (c != -1) addMob( new Wolf(), c, Random.Int( 2 ) == 0 );
		}
		for (int i = Random.IntRange( 3, 4 ); i > 0; i--){
			int c = mobSpot( free, taken, 0 );
			if (c != -1) addMob( new EmptyClothes(), c, false );
		}
	}

	//a free cell at least MOB_GAP from the others. where: 1 = in a house, -1 = outdoors, 0 = either
	private int mobSpot( boolean[] free, ArrayList<Integer> taken, int where ){
		ArrayList<Integer> spots = new ArrayList<>();
		for (int c = 0; c < free.length; c++){
			if (!free[c] || (where == 1 && !house[c]) || (where == -1 && house[c])) continue;
			boolean near = false;
			for (int t : taken) if (distance( c, t ) < MOB_GAP) { near = true; break; }
			if (!near) spots.add( c );
		}
		if (spots.isEmpty()) return -1;
		int c = Random.element( spots );
		taken.add( c );
		return c;
	}

	private void addMob( Mob mob, int cell, boolean asleep ){
		mob.pos = cell;
		mob.state = asleep ? mob.SLEEPING : mob.WANDERING;
		mobs.add( mob );
	}


	//cells in the houses, and what fits there
	private static ArrayList<LooseItems.Spot> looseSpots( VillageLayout L ){
		ArrayList<LooseItems.Spot> spots = new ArrayList<>();
		for (int i = 0; i < L.rooms.size(); i++){
			VillageLayout.Room o = L.rooms.get( i );
			if (!o.roofed || o.tag != null && o.theme == null) continue;
			int kind;
			switch (o.name){
				case "부엌": case "버섯 움막": case "약재고":
					kind = LooseItems.KITCHEN; break;
				case "창고": case "짐 창고": case "작업장": case "목공소": case "대장간": case "조합 사무소":
					kind = LooseItems.WORK; break;
				case "무너진 집": case "무너진 종탑": case "뒷마당": case "마을 묘지":
					kind = LooseItems.RUIN; break;
				case "민가": case "가게": case "노점 터":
					kind = LooseItems.HOME | LooseItems.KITCHEN; break;
				default:
					kind = LooseItems.HOME;
			}
			for (int y = o.y+1; y < o.y+o.h-1; y++) for (int x = o.x+1; x < o.x+o.w-1; x++){
				spots.add( new LooseItems.Spot( y*N + x, kind, i ) );
			}
		}
		return spots;
	}

	@Override
	protected void createItems() {
		if (chests == null) return;
		ArrayList<LootChest> plain = new ArrayList<>();
		for (int[] c : chests){
			LootChest.Kind kind = LootChest.Kind.values()[c[1]];
			LootChest chest = new LootChest( LootChest.place( this, c[0], kind ) );
			LootTable.fill( chest, MAX_GRADE );
			if (kind == LootChest.Kind.WOODEN || kind == LootChest.Kind.CRATE) plain.add( chest );
		}
		//bones fall apart when searched and leave what they held on the ground, as in the original
		if (bones != null) for (int c : bones){
			for (Item item : LootTable.bones()) drop( item, c ).type = Heap.Type.SKELETON;
		}
		if (loose != null){
			loose.removeIf( s -> gate >= 0 && distance( s.cell, gate ) <= 2 );
			LooseItems.scatter( this, plain, loose, birds );
			loose = null;
		}
	}

	@Override
	public void playLevelMusic() {
		//the raid map's three floors (village, mine, vein) share the original's caves tracks 1-3 in rotation
		Music.INSTANCE.playTracks( CavesLevel.CAVES_TRACK_LIST, CavesLevel.CAVES_TRACK_CHANCES, false );
	}

	@Override
	public String tilesTex() {
		return VillageArt.TILES;
	}

	@Override
	public String waterTex() {
		return VillageArt.WATER;
	}

	@Override
	public String tileName( int tile ) {
		switch (tile) {
			case Terrain.WATER:
				return Messages.get(VillageLevel.class, "water_name");
			case Terrain.WALL_DECO:
				return Messages.get(VillageLevel.class, "window_name");
			default:
				return super.tileName( tile );
		}
	}

	@Override
	public String tileDesc( int tile ) {
		switch (tile) {
			case Terrain.ENTRANCE:
			case Terrain.ENTRANCE_SP:
				return Messages.get(VillageLevel.class, "entrance_desc");
			case Terrain.WALL_DECO:
				return Messages.get(VillageLevel.class, "window_desc");
			case Terrain.EMPTY_DECO:
				return Messages.get(VillageLevel.class, "deco_desc");
			default:
				return super.tileDesc( tile );
		}
	}

	private static final String HOUSE = "village_house";
	private static final String GROUND = "village_ground";
	private static final String DECOS = "village_decos";
	private static final String ROOFS = "village_roofs";
	private static final String FURNITURE = "village_furniture";
	private static final String KEY_DOORS = "village_key_doors";
	private static final String KEY_THEMES = "village_key_themes";
	private static final String WILD = "village_wild_grass";
	private static final String CRACKED = "village_cracked";
	private static final String FALLEN_ROOM = "village_fallen_room";
	private static final String CREAKED = "village_creaked";
	private static final String GATE = "village_gate";
	private static final String GATE_CHARGE = "village_gate_charge";
	private static final String BIRDS = "village_birds";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( HOUSE, house );
		bundle.put( GROUND, ground );
		bundle.put( DECOS, decos );
		bundle.put( ROOFS, roofs );
		bundle.put( FURNITURE, furniture );
		bundle.put( KEY_DOORS, keyDoors );
		bundle.put( KEY_THEMES, keyThemes );
		bundle.put( WILD, wild );
		if (cracked != null) bundle.put( CRACKED, cracked );
		if (fallenRoom != null) bundle.put( FALLEN_ROOM, fallenRoom );
		bundle.put( CREAKED, creaked );
		bundle.put( GATE, gate );
		bundle.put( GATE_CHARGE, gateCharge );
		birds.store( bundle, BIRDS );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		//read first: Level.restoreFromBundle ends by building the flag maps, which need the decorations
		house = bundle.getBooleanArray( HOUSE );
		ground = bundle.getIntArray( GROUND );
		decos = bundle.getIntArray( DECOS );
		roofs = bundle.getIntArray( ROOFS );
		furniture = bundle.getIntArray( FURNITURE );
		keyDoors = bundle.getIntArray( KEY_DOORS );
		keyThemes = bundle.getStringArray( KEY_THEMES );
		wild = bundle.contains( WILD ) ? bundle.getBooleanArray( WILD ) : null;
		cracked = bundle.contains( CRACKED ) ? bundle.getBooleanArray( CRACKED ) : null;
		fallenRoom = bundle.contains( FALLEN_ROOM ) ? bundle.getIntArray( FALLEN_ROOM ) : null;
		creaked = bundle.getBoolean( CREAKED );
		gate = bundle.contains( GATE ) ? bundle.getInt( GATE ) : -1;
		gateCharge = bundle.contains( GATE_CHARGE ) ? bundle.getInt( GATE_CHARGE ) : -1;
		birds = LightBirds.Perches.restore( bundle, BIRDS );
		shores = null;
		super.restoreFromBundle( bundle );
		addLooks();
		tellHole();
		//villages saved before the mine existed
		boolean down = false;
		for (LevelTransition t : transitions) down |= t.type == LevelTransition.Type.REGULAR_EXIT;
		if (!down) openHatch();
	}
}
