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
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.LootChest;
import com.shatteredpixel.shatteredpixeldungeon.items.LootTable;
import com.shatteredpixel.shatteredpixeldungeon.items.valuables.Anvil;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.watabou.noosa.Group;
import com.watabou.noosa.Tilemap;
import com.watabou.noosa.audio.Music;

import com.watabou.utils.Random;
import java.util.Arrays;

public class SmithyCellarLevel extends Level {

	public static final int BRANCH = 1;

	//sooty bricks and a stone floor: the city sheet with the smithy's walls, the floor sooty too (art/tools/CellarArt.java)
	private static final String TILES = "environment/tiles_smithy_cellar.png";

	// # wall  S stairs up  F cold forge  U quenching tub  I iron bars  N cold anvil  R weapon rack  A armory chest  B bookcase
	private static final String[] PLAN = {
			"###########",
			"#S.RFR.BII#",
			"#.........#",
			"#...N....A#",
			"#.........#",
			"#U........#",
			"#I.......A#",
			"#.........#",
			"###########" };

	//rock all round it, so that no edge of the map comes into view
	private static final int MARGIN = 8;
	private static final int W = PLAN[0].length() + 2*MARGIN, H = PLAN.length + 2*MARGIN;

	private static char at( int cell ){
		int x = cell % W - MARGIN, y = cell / W - MARGIN;
		return x < 0 || y < 0 || y >= PLAN.length || x >= PLAN[0].length() ? '#' : PLAN[y].charAt( x );
	}

	private static KeyRoomFurniture.Piece piece( int cell ){
		switch (at( cell )){
			case 'F': return KeyRoomFurniture.Piece.FORGE_COLD;
			case 'U': return KeyRoomFurniture.Piece.QUENCH_TUB;
			case 'I': return KeyRoomFurniture.Piece.INGOT_PILE;
			case 'N': return KeyRoomFurniture.Piece.ANVIL_COLD;
			case 'R': return KeyRoomFurniture.Piece.WEAPON_RACK;
			default:  return null;
		}
	}

	{
		color1 = 0x6E5C4A;
		color2 = 0xA08A6E;
	}

	@Override
	protected boolean build() {
		feeling = Feeling.NONE;
		viewDistance = Dungeon.isChallenged( Challenges.DARKNESS ) ? 2 : 8;
		setSize( W, H );

		int[] furniture = new int[W*H];
		for (int c = 0; c < W*H; c++){
			char ch = at( c );
			map[c] = ch == '#' ? Terrain.WALL : ch == 'S' ? Terrain.ENTRANCE : Terrain.EMPTY;
			furniture[c] = piece( c ) == null ? -1 : piece( c ).ordinal();
			if (ch == 'S'){
				transitions.add( new LevelTransition( this, c, LevelTransition.Type.BRANCH_ENTRANCE,
						Dungeon.depth, 0, LevelTransition.Type.BRANCH_EXIT ) );
				customTiles.add( new Stairs( c % W, c / W ) );
			}
		}
		customTiles.add( new KeyRoomFurniture( W, H, furniture ) );
		return true;
	}

	@Override
	public void buildFlagMaps() {
		super.buildFlagMaps();
		for (int c = 0; c < length(); c++){
			if (piece( c ) == null) continue;
			passable[c] = avoid[c] = false;
			solid[c] = true;
		}
	}

	//a loaded game may ask for the usual way in
	@Override
	public LevelTransition getTransition( LevelTransition.Type type ) {
		LevelTransition t = super.getTransition( type );
		return t != null ? t : super.getTransition( LevelTransition.Type.BRANCH_ENTRANCE );
	}

	@Override
	public boolean chasersFollow( LevelTransition by ) {
		return true;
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

	@Override
	protected void createItems() {
		boolean anvil = false;
		int second = Random.Int( 2 );
		for (int c = 0; c < length(); c++){
			LootChest.Kind kind = at( c ) == 'A' ? LootChest.Kind.ARMORY : at( c ) == 'B' ? LootChest.Kind.BOOKCASE : null;
			if (kind == null) continue;
			LootChest chest = new LootChest( LootChest.place( this, c, kind ) );
			if (kind == LootChest.Kind.ARMORY && !anvil && second-- == 0) anvil = LootTable.addHidden( chest, new Anvil() );
			LootTable.fill( chest, VillageLevel.MAX_GRADE );
		}
	}

	@Override
	public void playLevelMusic() {
		//the same as in the village above
		Music.INSTANCE.playTracks( CavesLevel.CAVES_TRACK_LIST, CavesLevel.CAVES_TRACK_CHANCES, false );
	}

	//as dim as the houses above, with the light of the smithy falling down the stairs
	@Override
	public Group addWallVisuals() {
		Group g = super.addWallVisuals();
		int s = getTransition( LevelTransition.Type.BRANCH_ENTRANCE ).cell();
		VillageArt.addLight( g, this, new int[]{ VillageArt.decoIndex( "lamp" ), s % W, s / W, 1, 1 }, null, null, -1 );
		return g;
	}

	@Override
	public String tilesTex() {
		return TILES;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_CITY;
	}

	//the stairs up to the smithy
	public static class Stairs extends CustomTilemap {

		private static final int PICTURE = 15;

		{
			texture = Assets.Environment.KEY_ROOM_FURNITURE;
			tileW = tileH = 1;
		}

		public Stairs(){
		}

		public Stairs( int x, int y ){
			pos( x, y );
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			v.map( new int[]{ PICTURE }, 1 );
			return v;
		}

		@Override
		public String name( int tileX, int tileY ) {
			return Messages.get( this, "name" );
		}

		@Override
		public String desc( int tileX, int tileY ) {
			return Messages.get( this, "desc" );
		}
	}
}
