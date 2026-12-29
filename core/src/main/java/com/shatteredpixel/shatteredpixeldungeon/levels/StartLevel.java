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
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.LootChest;
import com.shatteredpixel.shatteredpixeldungeon.items.LootTable;
import com.shatteredpixel.shatteredpixeldungeon.items.Silver;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.raid.RaidArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.AreaKey;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.raid.RaidWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.gear.ArmyPack;
import com.shatteredpixel.shatteredpixeldungeon.items.gear.HikingPack;
import com.shatteredpixel.shatteredpixeldungeon.items.gear.Rucksack;
import com.shatteredpixel.shatteredpixeldungeon.items.gear.SchoolBag;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.Bone;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.Cloth;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.EmptyVial;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.Fang;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.Feather;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.HerbBundle;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.IronIngot;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.IronOre;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.Leather;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.ManaStone;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.Nail;
import com.shatteredpixel.shatteredpixeldungeon.items.valuables.BrassCup;
import com.shatteredpixel.shatteredpixeldungeon.items.valuables.PorcelainVase;
import com.shatteredpixel.shatteredpixeldungeon.items.valuables.RawCrystal;
import com.shatteredpixel.shatteredpixeldungeon.items.valuables.SilverSpoon;
import com.shatteredpixel.shatteredpixeldungeon.items.valuables.FoxFur;
import com.shatteredpixel.shatteredpixeldungeon.items.valuables.GoldCoin;
import com.shatteredpixel.shatteredpixeldungeon.items.valuables.SilverKettle;
import com.shatteredpixel.shatteredpixeldungeon.items.valuables.Anvil;
import com.shatteredpixel.shatteredpixeldungeon.items.valuables.SilverWeight;
import com.shatteredpixel.shatteredpixeldungeon.items.valuables.JewelNecklace;
import com.shatteredpixel.shatteredpixeldungeon.items.valuables.GoldCandelabra;
import com.shatteredpixel.shatteredpixeldungeon.items.food.DriedMushroom;
import com.shatteredpixel.shatteredpixeldungeon.items.food.SaltedFish;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MinerLunchbox;
import com.shatteredpixel.shatteredpixeldungeon.items.food.HoneyJar;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.SteelIngot;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.WolfMane;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.WolfEye;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.MinerTag;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.GlowingThread;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.Plank;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.RopeCoil;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.StoneBrick;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.Timber;
import com.shatteredpixel.shatteredpixeldungeon.levels.KeyRoomFurniture.Piece;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.noosa.Group;
import com.watabou.utils.Bundle;

import java.util.Arrays;

//Extract Pixel Dungeon: the starting point. A walled 7x7 room with the entrance on the bottom row, stairs
// down to the sunken village (raid floor 1) on the top row,
// and the 15 prototype materials laid out one per tile, for testing.
//TEMPORARY: the five key rooms are set out above it along a hallway, with their
// furniture and the five area keys in the start room, so they can be looked at and tried out.
// Their doors are locked and each opens with its own key (the guild office has two doors).
public class StartLevel extends Level {

	//7x7 floor plus a 1-tile wall on every side
	private static final int ROOM = 7;

	//the whole map: key rooms on top (doors facing down onto a hallway), the start room below
	private static final int W = 36;
	private static final int H = 18;

	//top-left corner of the start room's walls
	private static final int OX = 13;
	private static final int OY = 9;

	// # wall  . floor  D locked door  ~ water channel (shallow, can be waded)  E aether crystal node (placeholder)
	// furniture: B bookshelf  T long table  K file cabinet  Y desk  F forge  N anvil  R weapon rack
	//            S herb shelf  H dried herb pile
	// chests:    C wooden chest  A armoury chest  L alchemy chest  V vault chest
	//            (only the wooden chest and the crate exist yet, so A and V use the crate, L the wooden chest)
	private static final Object[][] ROOMS = {
			{ 0, 1, AreaKey.VillageHall.class, new String[]{
					"#########",
					"#B.B.B.B#",
					"#.......#",
					"#.TT.TT.#",
					"#.......#",
					"#C.....C#",
					"####D####" }},
			{ 8, 2, AreaKey.Smithy.class, new String[]{
					"#######",
					"#A.F.A#",
					"#..N..#",
					"#R...R#",
					"#.....#",
					"###D###" }},
			{ 14, 2, AreaKey.HerbStore.class, new String[]{
					"######",
					"#SSSS#",
					"#H..L#",
					"#H.H.#",
					"#L..H#",
					"###D##" }},
			{ 19, 0, AreaKey.GuildOffice.class, new String[]{
					"#########",
					"#K..Y..K#",
					"#......C#",
					"#.#####.#",
					"#.#V.V#.#",
					"#.##D##.#",
					"#.......#",
					"####D####" }},
			{ 27, 1, AreaKey.Sluice.class, new String[]{
					"#########",
					"#A.~~~.L#",
					"#..~~~..#",
					"#.......#",
					"#..~~~..#",
					"#E.~~~..#",
					"####D####" }},
	};

	//each room's wall and door look, in the order of ROOMS (art/walls, KeyRoomWalls)
	private static final String[] THEMES = { "village_hall", "smithy", "herb_store", "guild_office", "sluice" };

	{
		color1 = 0x48763c;
		color2 = 0x59994a;
	}

	@Override
	public String tilesTex() {
		//TEMPORARY: city tiles, as the key rooms belong to the sunken village
		return Assets.Environment.TILES_CITY;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_CITY;
	}

	private static int cellOf( int x, int y ){
		return x + W * y;
	}

	private static char roomChar( int x, int y ){
		for (Object[] room : ROOMS){
			int rx = (Integer)room[0], ry = (Integer)room[1];
			String[] rows = (String[])room[3];
			if (y >= ry && y < ry + rows.length && x >= rx && x < rx + rows[0].length()){
				char c = rows[y - ry].charAt(x - rx);
				//shared walls: a later room's wall must not hide an earlier room's door
				if (c != '#') return c;
			}
		}
		return '#';
	}

	//furniture on each cell of the map (Piece ordinal or -1); fixed by the layout above
	private static int[] furniture(){
		int[] data = new int[W * H];
		Arrays.fill( data, -1 );
		for (int y = 0; y < H; y++){
			for (int x = 0; x < W; x++){
				Piece p = null;
				switch (roomChar(x, y)){
					case 'B': p = Piece.BOOKSHELF; break;
					case 'K': p = Piece.FILE_CABINET; break;
					case 'T':
						boolean left = roomChar(x-1, y) == 'T', right = roomChar(x+1, y) == 'T';
						p = !left ? Piece.TABLE_LEFT : !right ? Piece.TABLE_RIGHT : Piece.TABLE_MID;
						break;
					case 'Y': p = Piece.DESK; break;
					case 'F': p = Piece.FORGE; break;
					case 'N': p = Piece.ANVIL; break;
					case 'R': p = Piece.WEAPON_RACK; break;
					case 'S': p = Piece.HERB_SHELF; break;
					case 'H': p = Piece.HERB_PILE; break;
				}
				if (p != null) data[cellOf(x, y)] = p.ordinal();
			}
		}
		return data;
	}

	@Override
	protected boolean build() {

		setSize(W, H);

		//the first-game tutorial waits for the guidebook page on floor 1, which this room does not have.
		// Without this the toolbar and status bar would stay hidden.
		SPDSettings.intro(false);

		Arrays.fill( map, Terrain.WALL );

		//the key rooms
		for (int y = 0; y < H; y++){
			for (int x = 0; x < W; x++){
				switch (roomChar(x, y)){
					case '#': break;
					case 'D': map[cellOf(x, y)] = Terrain.LOCKED_DOOR; break;
					case '~': map[cellOf(x, y)] = Terrain.WATER; break;
					case 'E': map[cellOf(x, y)] = Terrain.STATUE; break;
					default:  map[cellOf(x, y)] = Terrain.EMPTY; break;
				}
			}
		}
		customTiles.add( new KeyRoomFurniture( W, H, furniture() ) );
		for (int r = 0; r < ROOMS.length; r++){
			int rx = (Integer)ROOMS[r][0], ry = (Integer)ROOMS[r][1];
			String[] rows = (String[])ROOMS[r][3];
			customTiles.add( new KeyRoomWalls( THEMES[r], false, rx, ry, rows[0].length(), rows.length ) );
			customWalls.add( new KeyRoomWalls( THEMES[r], true, rx, ry, rows[0].length(), rows.length ) );
		}
		//the same doors as in the village
		VillageDoors.addTo( this );

		//the hallway under the key room doors, and a door down into the start room
		for (int x = 1; x < W - 1; x++){
			map[cellOf(x, 8)] = Terrain.EMPTY;
		}
		map[cellOf(OX + 2, OY)] = Terrain.DOOR;

		//the start room
		for (int y = 1; y <= ROOM; y++) {
			for (int x = 1; x <= ROOM; x++) {
				map[cellOf(OX + x, OY + y)] = Terrain.EMPTY;
			}
		}

		for (int y = 1; y <= ROOM; y++) for (int x = ROOM + 1; x <= ROOM + 6; x++) map[cellOf(OX + x, OY + y)] = Terrain.EMPTY;
		//TEMPORARY: a room to the left of it with all 52 weapons and 12 armours, to try them
		for (int y = ARMS_Y; y < ARMS_Y + ROOM; y++) for (int x = ARMS_X; x < ARMS_X + 11; x++) map[cellOf(x, y)] = Terrain.EMPTY;
		map[cellOf(OX - 1, OY + 4)] = Terrain.EMPTY;
		map[cellOf(OX, OY + 4)] = Terrain.EMPTY;

		customTiles.add( new TollGate( SHOW_GATE % W - 1, SHOW_GATE / W ) );

		//entrance in the middle of the bottom row of the room
		int entrance = cellOf(OX + (ROOM + 1) / 2, OY + ROOM);
		transitions.add(new LevelTransition(this, entrance, LevelTransition.Type.REGULAR_ENTRANCE));
		map[entrance] = Terrain.ENTRANCE;

		//stairs down to raid floor 1 (the sunken village) in the middle of the top row
		int exit = cellOf(OX + (ROOM + 1) / 2, OY + 1);
		transitions.add(new LevelTransition(this, exit, LevelTransition.Type.REGULAR_EXIT));
		map[exit] = Terrain.EXIT;

		addCampGate();

		return true;
	}

	private void addCampGate(){
		transitions.add( new LevelTransition( this, SHOW_GATE, LevelTransition.Type.BRANCH_EXIT, 1, CampLevel.BRANCH, null ) );
	}

	//games saved before the camp was made have the gate, but it led nowhere
	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		VillageDoors.addTo( this );
		if (!showGate()) return;
		//(looks them up by itself: LevelTransition.inside needs the level to be the current one, which it is not yet)
		for (LevelTransition t : transitions) if (t.centerCell == SHOW_GATE) return;
		addCampGate();
	}

	//top left floor cell of the room of weapons
	private static final int ARMS_X = 1, ARMS_Y = OY + 1;

	//the middle cell of the toll gate on show. Games saved before it have wall there
	private static final int SHOW_GATE = (OX + 10) + W * (OY + 4);

	private boolean showGate(){
		return map[SHOW_GATE] != Terrain.WALL;
	}

	@Override
	public Group addVisuals() {
		Group g = super.addVisuals();
		if (showGate()) g.add( new TollGate.Arch( SHOW_GATE, W, false ) );
		return g;
	}

	@Override
	public Group addWallVisuals() {
		Group g = super.addWallVisuals();
		if (showGate()) g.add( new TollGate.Arch( SHOW_GATE, W, true ) );
		return g;
	}

	@Override
	public void buildFlagMaps() {
		super.buildFlagMaps();

		//its pillars stand in the way; the middle can be walked through, to see how that looks
		for (int i : new int[]{ SHOW_GATE - 1, SHOW_GATE + 1 }){
			passable[i] = avoid[i] = false;
			solid[i] = true;
		}

		int[] furniture = furniture();
		for (int i = 0; i < length(); i++){
			if (furniture[i] >= 0){
				//furniture stands in the way like a statue; tall pieces also hide what is behind them
				passable[i] = avoid[i] = false;
				solid[i] = true;
				if (Piece.values()[furniture[i]].blocksSight) losBlocking[i] = true;
			}
		}
	}

	@Override
	public Class<? extends AreaKey> keyForDoor( int cell ) {
		int x = cell % W, y = cell / W;
		for (Object[] room : ROOMS){
			int rx = (Integer)room[0], ry = (Integer)room[1];
			String[] rows = (String[])room[3];
			if (y >= ry && y < ry + rows.length && x >= rx && x < rx + rows[0].length()
					&& rows[y - ry].charAt(x - rx) == 'D'){
				@SuppressWarnings("unchecked")
				Class<? extends AreaKey> key = (Class<? extends AreaKey>)room[2];
				return key;
			}
		}
		return null;
	}

	@Override
	public Mob createMob() {
		return null;
	}

	@Override
	protected void createMobs() {
	}

	@Override
	public Actor addRespawner() {
		return null;
	}

	//a cell of the start room, counted from its top-left wall corner like the old 7x7 room
	private int room( int x, int y ){
		return cellOf(OX + x, OY + y);
	}

	@Override
	protected void createItems() {
		Item[] materials = new Item[]{
				new Nail(), new Feather(), new HerbBundle(), new EmptyVial(), new IronOre(),
				new Fang(), new ManaStone(), new Timber(), new Leather(), new Plank(),
				new RopeCoil(), new Cloth(), new StoneBrick(), new IronIngot(), new Bone()
		};

		//a 5x3 block in the middle of the room: columns 2-6, rows 2-4
		int i = 0;
		for (int y = 2; y <= 4; y++) {
			for (int x = 2; x <= 6; x++) {
				drop(materials[i++], room(x, y));
			}
		}

		//the five area keys, one per key room: row 5, columns 2-6
		drop(new AreaKey.VillageHall(), room(2, 5));
		drop(new AreaKey.Smithy(),      room(3, 5));
		drop(new AreaKey.HerbStore(),   room(4, 5));
		drop(new AreaKey.GuildOffice(), room(5, 5));
		drop(new AreaKey.Sluice(),      room(6, 5));

		Item[] finds = {
				new BrassCup(), new PorcelainVase(), new RawCrystal(), new SilverSpoon(), new FoxFur(), new GoldCoin(),
				new SilverKettle(), new Anvil(), new SilverWeight(), new JewelNecklace(), new GoldCandelabra(), new SteelIngot(),
				new DriedMushroom(), new SaltedFish(), new MinerLunchbox(), new HoneyJar(),
				new WolfMane(), new WolfEye(), new MinerTag(), new GlowingThread()
		};
		for (int n = 0; n < finds.length; n++) drop( finds[n], room( 8 + n%6, n < 12 ? 1 + n/6 : 4 + n/6 ) );

		int[] put = new int[RaidWeapon.Family.values().length];
		for (RaidWeapon.Model m : RaidWeapon.Model.values()){
			int row = m.family.ordinal();
			drop( RaidWeapon.make( m ), cellOf( ARMS_X + put[row]++, ARMS_Y + row ) );
		}

		for (RaidArmor.Model m : RaidArmor.Model.values()){
			drop( RaidArmor.make( m ), cellOf( ARMS_X + 8 + m.weight.ordinal(), ARMS_Y + 1 + m.grade.ordinal() ) );
		}

		//the three backpacks to try wearing, swapping and carrying one inside another, small to big: row 6, columns 2, 4 and 6
		drop(new SchoolBag(),   room(2, 6));
		drop(new HikingPack(),  room(4, 6));
		drop(new ArmyPack(),    room(6, 6));

		drop(new Silver(VillageLevel.GATE_PRICE), room(1, 5));

		//two loot chests to try the chest window: a wooden chest top-left, a crate top-right
		LootChest.place(this, room(1, 1), LootChest.Kind.WOODEN,
				new Nail(), new Feather(), new HerbBundle(), new Plank());
		//the crate's backpack already holds a few things, to try opening it there and moving it with them
		Rucksack loaded = new SchoolBag();
		for (Item stuff : new Item[]{ new Cloth(), new RopeCoil(), new Nail() }){
			if (loaded.findSpotInside(stuff, true)) loaded.items.add(stuff);
		}
		LootChest.place(this, room(ROOM, 1), LootChest.Kind.CRATE,
				RaidArmor.make( RaidArmor.Model.LEATHER ), loaded);

		//the key rooms' chests: each room's own chest kind, filled from its drop table (LootTable) with the
		// first map's grade cap, so drops and rummaging can be tried here
		for (int y = 0; y < H; y++){
			for (int x = 0; x < W; x++){
				LootChest.Kind kind = null;
				switch (roomChar(x, y)){
					case 'C': kind = roomKey(x, y) == AreaKey.VillageHall.class ? LootChest.Kind.HALL_SAFE : LootChest.Kind.GUILD_SAFE; break;
					case 'L': kind = LootChest.Kind.HERB_CHEST; break;
					case 'A': kind = LootChest.Kind.ARMORY; break;
					case 'V': kind = LootChest.Kind.GUILD_SAFE; break;
				}
				if (kind != null){
					LootTable.fill( new LootChest( LootChest.place(this, cellOf(x, y), kind) ), VillageLevel.MAX_GRADE );
				}
			}
		}
	}

	//the key of the room a cell is in (null outside the key rooms)
	private static Class<?> roomKey( int x, int y ){
		for (Object[] room : ROOMS){
			int rx = (Integer)room[0], ry = (Integer)room[1];
			String[] rows = (String[])room[3];
			if (y >= ry && y < ry + rows.length && x >= rx && x < rx + rows[0].length()) return (Class<?>)room[2];
		}
		return null;
	}

	@Override
	public String tileName( int tile ) {
		if (tile == Terrain.WATER) return Messages.get(StartLevel.class, "water_name");
		if (tile == Terrain.STATUE) return Messages.get(StartLevel.class, "crystal_name");
		return super.tileName( tile );
	}

	@Override
	public String tileDesc( int tile ) {
		if (tile == Terrain.EXIT) return Messages.get(StartLevel.class, "exit_desc");
		if (tile == Terrain.WATER) return Messages.get(StartLevel.class, "water_desc");
		if (tile == Terrain.STATUE) return Messages.get(StartLevel.class, "crystal_desc");
		return super.tileDesc( tile );
	}

	@Override
	public int randomRespawnCell( Char ch ) {
		return entrance() - width();
	}
}
