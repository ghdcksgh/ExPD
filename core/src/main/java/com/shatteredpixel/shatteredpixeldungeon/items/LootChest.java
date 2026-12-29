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
package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;

import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;
import java.util.List;
import java.util.Locale;

public class LootChest implements OpenBox {

	public enum Kind {
		WOODEN    ( 3, 2, 1f,
				new Rustle( Assets.Sounds.GRASS, 0.75f ), new Rustle( Assets.Sounds.TRAMPLE, 0.9f ),
				new Rustle( Assets.Sounds.GRASS, 0.95f ), new Rustle( Assets.Sounds.TRAMPLE, 1.05f ) ),
		CRATE     ( 4, 3, 2f,
				new Rustle( Assets.Sounds.TRAMPLE, 0.65f ), new Rustle( Assets.Sounds.BONES, 0.6f ),
				new Rustle( Assets.Sounds.TRAMPLE, 0.8f ), new Rustle( Assets.Sounds.BONES, 0.7f ) ),
		HIDDEN    ( 3, 2, 1f,
				new Rustle( Assets.Sounds.BONES, 1.15f ), new Rustle( Assets.Sounds.GRASS, 1.0f ),
				new Rustle( Assets.Sounds.TRAMPLE, 1.1f ) ),
		HALL_SAFE ( 4, 3, 2f,
				new Rustle( Assets.Sounds.TRAMPLE, 0.95f ), new Rustle( Assets.Sounds.GRASS, 1.15f ),
				new Rustle( Assets.Sounds.READ, 1.0f ), new Rustle( Assets.Sounds.TRAMPLE, 1.1f ) ),
		ARMORY    ( 4, 3, 2f,
				new Rustle( Assets.Sounds.BONES, 0.9f ), new Rustle( Assets.Sounds.TRAMPLE, 0.7f ),
				new Rustle( Assets.Sounds.TRAMPLE, 0.85f ), new Rustle( Assets.Sounds.BONES, 0.75f ) ),
		HERB_CHEST( 4, 3, 2f,
				new Rustle( Assets.Sounds.GRASS, 1.3f ), new Rustle( Assets.Sounds.GRASS, 1.05f ),
				new Rustle( Assets.Sounds.TRAMPLE, 1.2f ), new Rustle( Assets.Sounds.GRASS, 1.45f ) ),
		GUILD_SAFE( 4, 3, 2f,
				new Rustle( Assets.Sounds.BONES, 1.0f ), new Rustle( Assets.Sounds.TRAMPLE, 1.0f ),
				new Rustle( Assets.Sounds.READ, 0.9f ), new Rustle( Assets.Sounds.GRASS, 0.9f ) ),

		PIT_BOX   ( 3, 2, 1f,
				new Rustle( Assets.Sounds.GRASS, 0.7f ), new Rustle( Assets.Sounds.TRAMPLE, 0.85f ),
				new Rustle( Assets.Sounds.GRASS, 0.9f ), new Rustle( Assets.Sounds.TRAMPLE, 1.0f ) ),
		PIT_CRATE ( 4, 3, 2f,
				new Rustle( Assets.Sounds.TRAMPLE, 0.6f ), new Rustle( Assets.Sounds.BONES, 0.55f ),
				new Rustle( Assets.Sounds.TRAMPLE, 0.75f ), new Rustle( Assets.Sounds.BONES, 0.65f ) ),
		PIT_HIDDEN( 3, 2, 1f,
				new Rustle( Assets.Sounds.BONES, 1.1f ), new Rustle( Assets.Sounds.GRASS, 0.95f ),
				new Rustle( Assets.Sounds.TRAMPLE, 1.05f ) ),
		MINER     ( 4, 3, 2f,
				new Rustle( Assets.Sounds.BONES, 0.8f ), new Rustle( Assets.Sounds.TRAMPLE, 0.65f ),
				new Rustle( Assets.Sounds.BONES, 0.65f ), new Rustle( Assets.Sounds.TRAMPLE, 0.8f ) ),
		SLUICE    ( 4, 3, 2f,
				new Rustle( Assets.Sounds.BONES, 1.0f ), new Rustle( Assets.Sounds.GRASS, 1.2f ),
				new Rustle( Assets.Sounds.TRAMPLE, 1.0f ), new Rustle( Assets.Sounds.GRASS, 1.0f ) ),

		//--- floor 3
		CARGO     ( 4, 3, 2f,
				new Rustle( Assets.Sounds.TRAMPLE, 0.7f ), new Rustle( Assets.Sounds.BONES, 0.9f ),
				new Rustle( Assets.Sounds.GRASS, 1.0f ), new Rustle( Assets.Sounds.TRAMPLE, 0.9f ) ),

		BOOKCASE  ( 4, 3, 1f,
				new Rustle( Assets.Sounds.READ, 0.85f ), new Rustle( Assets.Sounds.GRASS, 1.25f ),
				new Rustle( Assets.Sounds.READ, 1.05f ), new Rustle( Assets.Sounds.TRAMPLE, 1.15f ) ),

		//--- the opening
		NIGHTSTAND( 3, 2, 1f,
				Assets.Sounds.OPEN_DRAWER, Assets.Sounds.SEARCH_DRAWER ),

		CLOSET    ( 3, 3, 1f,
				Assets.Sounds.OPEN_CLOSET, Assets.Sounds.with( Assets.Sounds.SEARCH_CLOSET, Assets.Sounds.SEARCH_HANGERS ) ),
		DRAWERS   ( 2, 2, 1f,
				Assets.Sounds.OPEN_DRAWER, Assets.Sounds.SEARCH_DRAWER ),
		CUPBOARD  ( 3, 3, 1f,
				Assets.Sounds.OPEN_CUPBOARD, Assets.Sounds.SEARCH_CUPBOARD ),
		UNDER_SINK( 2, 2, 1f,
				Assets.Sounds.OPEN_VANITY, Assets.Sounds.SEARCH_SINK ),
		TOOLBOX   ( 3, 2, 1f,
				Assets.Sounds.OPEN_TOOLBOX, Assets.Sounds.SEARCH_TOOLS ),
		PARTS_BOX ( 4, 3, 1f,
				null, Assets.Sounds.SEARCH_PARTS ),
		GOODS     ( 4, 3, 2f,
				Assets.Sounds.OPEN_CRATE, Assets.Sounds.SEARCH_CRATE ),
		REGISTER  ( 2, 1, 1f,
				Assets.Sounds.OPEN_REGISTER, Assets.Sounds.SEARCH_REGISTER ),
		FILES     ( 2, 2, 1f,
				Assets.Sounds.OPEN_FILES, Assets.Sounds.SEARCH_FILES ),
		TRUNK     ( 4, 3, 2f,
				Assets.Sounds.OPEN_TRUNK, Assets.Sounds.SEARCH_TRUNK ),
		COUNTER   ( 3, 3, 1f,
				Assets.Sounds.OPEN_COUNTER, Assets.Sounds.SEARCH_COUNTER ),
		SINK      ( 3, 3, 1f,
				Assets.Sounds.OPEN_SINK, Assets.Sounds.SEARCH_KITCHEN ),
		DRINK_FRIDGE( 3, 3, 1f,
				Assets.Sounds.OPEN_FRIDGE, Assets.Sounds.SEARCH_BOTTLES ),
		SNACK_SHELF( 3, 3, 1f,
				null, Assets.Sounds.SEARCH_SNACKS ),

		//--- sections 1 to 3.
		MEDICINE  ( 2, 2, 1f,
				Assets.Sounds.OPEN_MEDICINE, Assets.Sounds.SEARCH_PILLS ),
		ELECTRONICS( 2, 2, 1f,
				Assets.Sounds.OPEN_CARTON, Assets.Sounds.SEARCH_ELECTRONICS ),
		AMMO_BOX  ( 3, 2, 1f,
				Assets.Sounds.OPEN_AMMO, Assets.Sounds.SEARCH_AMMO ),
		GUN_CASE  ( 5, 3, 2f,
				Assets.Sounds.OPEN_GUN_CASE, Assets.Sounds.SEARCH_GUN_CASE ),
		SAFE      ( 2, 2, 2f,
				Assets.Sounds.OPEN_SAFE, Assets.Sounds.SEARCH_SAFE ),

		BODY      ( 6, 10, 1f,
				null, Assets.Sounds.SEARCH_CLOSET ),

		//--- the hideout's storeroom (HideoutLevel): his own things, kept from raid to raid. Sixty cells at its first level
		STORE     ( 6, 10, 0f,
				null, Assets.Sounds.SEARCH_CRATE ),

		LUGGAGE   ( 3, 2, 1f,
				Assets.Sounds.OPEN_BAG, Assets.Sounds.SEARCH_CLOSET ),
		SEALED    ( 5, 4, 5f,
				Assets.Sounds.DOOR_STEEL, Assets.Sounds.SEARCH_CRATE );

		//is it drawn in its map's picture already?
		public boolean painted(){
			return ordinal() >= CLOSET.ordinal() && this != BODY;
		}

		public final int cols, rows;
		public final float openTime; //turns it takes to open
		public final Rustle[] rustles; //sounds of searching through it; each turn plays one of them
		public final String opening;   //its lid or drawer the first time, or null
		public final boolean recorded; //does it have sounds of its own?

		Kind( int cols, int rows, float openTime, Rustle... rustles ){
			this.cols = cols;
			this.rows = rows;
			this.openTime = openTime;
			this.rustles = rustles;
			this.opening = null;
			this.recorded = false;
		}

		Kind( int cols, int rows, float openTime, String opening, String[] sounds ){
			this.cols = cols;
			this.rows = rows;
			this.openTime = openTime;
			this.rustles = Rustle.each( sounds );
			this.opening = opening;
			this.recorded = true;
		}

		public String title(){
			return Messages.get( LootChest.class, name().toLowerCase( Locale.ENGLISH ) );
		}

		public String desc(){
			if (this == STORE) return Messages.get( LootChest.class, "store_desc" );
			return Messages.get( LootChest.class, name().toLowerCase( Locale.ENGLISH ) + "_desc" )
					+ "\n\n" + Messages.get( LootChest.class, "search_note" );
		}
	}

	private static final int CUT = 8;
	private static final float CUT_TURNS = 2f;

	public static boolean sealedFor( com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero hero, Heap heap ){
		return heap.chestKind == Kind.SEALED && !heap.chestOpened && !cutter();
	}

	private static boolean cutter(){
		for (Item i : Dungeon.hero.belongings) if (i instanceof com.shatteredpixel.shatteredpixeldungeon.items.valuables.CityFind
				&& ((com.shatteredpixel.shatteredpixeldungeon.items.valuables.CityFind) i).kind() == com.shatteredpixel.shatteredpixeldungeon.items.valuables.CityFind.Kind.BOLT_CUTTER) return true;
		return false;
	}

	//turns it takes the hero to open it, and what is heard of it
	public static float openedBy( com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero hero, Heap heap ){
		if (heap.chestKind != Kind.SEALED) return heap.chestKind.openTime;
		if (heap.chestOpened) return 1f;
		com.shatteredpixel.shatteredpixeldungeon.actors.Tactics.heard( hero.pos, CUT );
		return CUT_TURNS;
	}

	public final Heap heap;

	public LootChest( Heap heap ){
		this.heap = heap;
	}

	public Kind kind(){
		return heap.chestKind;
	}

	@Override
	public int packCols() { return kind().cols; }

	@Override
	public int packRows() { return body() ? packAt() + packShown() : kind() == Kind.STORE ? com.shatteredpixel.shatteredpixeldungeon.Hideout.storeRows() : kind().rows; }

	//rows of his pack that show here: none once it was opened and all in it is known, or it was taken with all that was in it
	private int packShown(){
		if (heap.packStowed) return 0;
		if (heap.bodyPack[1] == 0 || !heap.packOpened) return heap.bodyPack[1];
		for (Item i : heap.items) if (i.gridY >= packAt()) return heap.bodyPack[1];
		return 0;
	}


	@Override
	public List<Item> contents() { return heap.items; }

	@Override
	public String containerName() { return title( heap ); }

	//by the name of the thing one sees, if its map says so (BayLevel.boxKey), else by its kind
	private static String said( Heap heap, String what ){
		if (heap.chestKind == null || !heap.chestKind.painted() || Dungeon.level == null || Dungeon.level.heaps.get( heap.pos ) != heap) return null;
		String key = Dungeon.level.boxKey( heap.pos, heap.chestKind );
		return key == null ? null : Messages.get( com.shatteredpixel.shatteredpixeldungeon.levels.BayInfo.class, key + what );
	}

	private static com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GovSoldier.Unit unit( Heap heap ){
		return heap.bodyOf.equals( "raider" ) ? null : com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GovSoldier.Unit.valueOf( heap.bodyOf );
	}

	public static String title( Heap heap ){
		if (heap.chestKind == Kind.BODY) return Messages.get( unit( heap ) == null ? com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Raider.class : com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GovSoldier.class, "name" );
		String s = said( heap, "_name" );
		return s != null ? s : heap.chestKind.title();
	}

	public static String desc( Heap heap ){
		if (heap.chestKind == Kind.BODY && unit( heap ) != null) return Messages.get( LootChest.class, "body_gov", unit( heap ).title() ) + "\n\n" + Messages.get( LootChest.class, "search_note" );
		String s = said( heap, "_desc" );
		return s != null ? s + "\n\n" + Messages.get( LootChest.class, "search_note" ) : heap.chestKind.desc();
	}

	//is the chest still there, and is the hero next to it (or on it)?
	@Override
	public boolean inReach(){
		return Dungeon.level != null && Dungeon.hero != null
				&& Dungeon.level.heaps.get( heap.pos ) == heap
				&& Dungeon.level.besideBox( Dungeon.hero.pos, heap.pos );
	}

	private boolean[][] occupied( Item ignore ){
		boolean[][] taken = new boolean[packCols()][packRows()];
		for (Item i : heap.items){
			if (i == ignore || i.gridX < 0) continue;
			if (inOwnPlace( i, i.gridX, i.gridY )){
				int[] p = onBody()[ownPlaceAt( i, i.gridX, i.gridY )];
				for (int x = p[0]; x < p[0] + p[2]; x++) for (int y = p[1]; y < p[1] + p[3]; y++) taken[x][y] = true;
				continue;
			}
			for (int x = i.gridX; x < i.gridX + i.gridWidth(); x++){
				for (int y = i.gridY; y < i.gridY + i.gridHeight(); y++){
					if (x >= 0 && x < taken.length && y >= 0 && y < taken[0].length) taken[x][y] = true;
				}
			}
		}
		return taken;
	}

	private static final int GUN_AT = 2, POCKETS_AT = 6, PACK_AT = 8, GUN_PLACE = 0, HELMET_PLACE = 6, HEADSET_PLACE = 7, VEST_PLACE = 8, GUN2_PLACE = 9, PISTOL_PLACE = 10, PACK_PLACE = 11, PACK_CELLS = 5;
	private static final int[][] ON_BODY = { { 0, GUN_AT, 4, 2 }, { 0, POCKETS_AT, 1, 1 }, { 1, POCKETS_AT, 1, 2 }, { 2, POCKETS_AT, 1, 2 }, { 3, POCKETS_AT, 1, 1 }, { 0, PACK_AT, 5, 2 },
			{ 2, 0, 2, 2 }, { 0, 0, 2, 2 }, { 4, 0, 2, 4 }, { 0, GUN_AT + 2, 4, 2 }, { 4, GUN_AT + 2, 2, 2 }, { 4, POCKETS_AT, 2, 2 } };

	private int[][] own = null;

	private int ownRows = -1;

	private int[][] onBody(){
		int rows = packShown();
		if (own != null && ownRows == rows) return own;
		ownRows = rows;
		int[][] vest = heap.bodyVest == null ? new int[0][] : heap.bodyVest.pockets;
		int[][] all = java.util.Arrays.copyOf( ON_BODY, ON_BODY.length + vest.length );
		all[PACK_CELLS] = rows == 0 ? new int[]{ 0, -1, 0, 0 } : new int[]{ 0, packAt(), heap.bodyPack[0], heap.bodyPack[1] };
		for (int i = 0; i < vest.length; i++) all[ON_BODY.length + i] = new int[]{ vest[i][0], PACK_AT + vest[i][1], vest[i][2], vest[i][3] };
		return own = all;
	}

	private int packAt(){
		int rows = 0;
		if (heap.bodyVest != null) for (int[] p : heap.bodyVest.pockets) rows = Math.max( rows, p[1] + p[3] );
		return PACK_AT + rows;
	}

	//what was dealt out to the cells of his pack (packShown) goes into it: it shows only in the window of the pack, and is searched there once that is opened
	private void stow(){
		if (!body() || heap.packStowed || heap.packTaken || heap.bodyPack[1] == 0) return;
		com.shatteredpixel.shatteredpixeldungeon.items.gear.Rucksack pack = null;
		for (Item i : heap.items) if (i.gridX == ON_BODY[PACK_PLACE][0] && i.gridY == ON_BODY[PACK_PLACE][1] && goesIn( PACK_PLACE, i )) pack = (com.shatteredpixel.shatteredpixeldungeon.items.gear.Rucksack) i;
		if (pack == null) return;
		int from = packAt();
		for (Item i : heap.items.toArray( new Item[0] )) if (i.gridY >= from) intoPack( pack, i );
		pack.onBody = false;
		heap.packStowed = true;
	}

	//does it lie in the place of his pack?
	public boolean wears( Item pack ){
		return body() && pack.gridX == ON_BODY[PACK_PLACE][0] && pack.gridY == ON_BODY[PACK_PLACE][1] && heap.items.contains( pack );
	}

	//(the pack on him is this one)
	public boolean packIs( GridContainer box ){ return body() && !heap.packTaken && box != null && box == heap.packOnHim; }

	//his pack or vest taken from him: what is known to be in it goes along; what he has not found out yet stays (WndBag.update)
	public void follow(){
		if (!body()) return;
		stow();
		Item pack = null, vest = null;
		for (Item i : heap.items){
			if (i.gridRotated && inOwnPlace( i, i.gridX, i.gridY )) i.gridRotated = false;
			if (i.gridX == ON_BODY[PACK_PLACE][0] && i.gridY == ON_BODY[PACK_PLACE][1] && goesIn( PACK_PLACE, i )) pack = i;
			if (i.gridX == ON_BODY[VEST_PLACE][0] && i.gridY == ON_BODY[VEST_PLACE][1] && goesIn( VEST_PLACE, i )) vest = i;
		}
		if (!heap.packTaken && heap.bodyPack[1] > 0){
			if (heap.packOnHim == null) heap.packOnHim = pack;
			else if (pack != heap.packOnHim){
				heap.packTaken = true;
				((com.shatteredpixel.shatteredpixeldungeon.items.gear.Rucksack) heap.packOnHim).onBody = false;
				for (Item i : known( packAt(), packRows() )) intoPack( (com.shatteredpixel.shatteredpixeldungeon.items.gear.Rucksack) heap.packOnHim, i );
				//(taken as it is, he looks into it as into his own)
				for (Item i : ((com.shatteredpixel.shatteredpixeldungeon.items.gear.Rucksack) heap.packOnHim).items) i.searchLeft = 0;
				if (Dungeon.hero != null) for (Item i : Dungeon.hero.belongings.backpack.items) i.searchLeft = 0;
				heap.packOnHim = null;
			}
			if (heap.packOnHim != null){
				com.shatteredpixel.shatteredpixeldungeon.items.gear.Rucksack on = (com.shatteredpixel.shatteredpixeldungeon.items.gear.Rucksack) heap.packOnHim;
				on.onBody = !heap.packOpened && !heap.packStowed;
				if (heap.packOpened) for (Item i : known( packAt(), packRows() )) intoPack( on, i );
			}
		}
		if (!heap.vestTaken && heap.bodyVest != null){
			if (heap.vestOnHim == null) heap.vestOnHim = vest;
			else if (vest != heap.vestOnHim){
				heap.vestTaken = true;
				com.shatteredpixel.shatteredpixeldungeon.items.gear.Vest v = (com.shatteredpixel.shatteredpixeldungeon.items.gear.Vest) heap.vestOnHim;
				v.onBody = false;
				for (Item i : known( PACK_AT, packAt() )) if (v.findSpotInside( i, true )){
					heap.items.remove( i );
					v.items.add( i );
				}
				heap.vestOnHim = null;
			}
			if (heap.vestOnHim != null) ((com.shatteredpixel.shatteredpixeldungeon.items.gear.Vest) heap.vestOnHim).onBody = true;
		}
	}

	//somewhere for it in his pack as long as that is not opened, or null; turnedIn: lying the other way
	public boolean turnedIn = false;

	public com.watabou.utils.Point spotInPack( Item item ){
		if (!body() || heap.packTaken || heap.packOpened || heap.packOnHim == null || item instanceof com.shatteredpixel.shatteredpixeldungeon.items.gear.Rucksack) return null;
		for (int turned = 0; turned < 2; turned++) for (int y = packAt(); y < packRows(); y++) for (int x = 0; x < heap.bodyPack[0]; x++) if (fitsInside( item, x, y, turned == 1 )){
			turnedIn = turned == 1;
			return new com.watabou.utils.Point( x, y );
		}
		return null;
	}

	//his pack, still on him with its things among his: a click opens it. false: not that
	public boolean openPack( Item item ){
		if (!body() || heap.packTaken || heap.packOpened || item == null || item != heap.packOnHim) return false;
		heap.packOpened = true;
		follow();
		if (Dungeon.hero != null) Dungeon.hero.resumeSearch( this );
		return true;
	}

	private java.util.ArrayList<Item> known( int from, int end ){
		java.util.ArrayList<Item> all = new java.util.ArrayList<>();
		for (Item i : heap.items) if (i.gridY >= from && i.gridY < end && !i.hidden()) all.add( i );
		return all;
	}

	private void intoPack( com.shatteredpixel.shatteredpixeldungeon.items.gear.Rucksack pack, Item i ){
		int x = i.gridX, y = i.gridY - packAt();
		boolean turned = i.gridRotated;
		if (pack.isEquipped( Dungeon.hero )){
			com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings.Backpack b = Dungeon.hero.belongings.backpack;
			if (b.fits( i, com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings.Backpack.PACK, x, y, turned )){
				i.gridArea = com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings.Backpack.PACK;
				i.gridX = x;
				i.gridY = y;
			} else if (!b.place( i )) return;
			heap.items.remove( i );
			b.items.add( i );
			Item.updateQuickslot();
			return;
		}
		if (pack.fitsInside( i, x, y, turned )){
			i.gridX = x;
			i.gridY = y;
		} else if (!pack.findSpotInside( i, true )) return;
		heap.items.remove( i );
		pack.items.add( i );
	}
	//rows of a body before there was a second gun's place (Heap: older saves)
	public static final int OLD_ROWS = 8, OLD_POCKETS_AT = 4;

	//is that place on a body for such a thing?
	private static boolean goesIn( int place, Item item ){
		if (place == HELMET_PLACE) return item instanceof com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet;
		if (place == HEADSET_PLACE) return item instanceof com.shatteredpixel.shatteredpixeldungeon.items.guns.TestHeadset;
		if (place == VEST_PLACE) return item instanceof com.shatteredpixel.shatteredpixeldungeon.items.gear.Vest;
		if (place == PACK_PLACE) return item instanceof com.shatteredpixel.shatteredpixeldungeon.items.gear.Rucksack;
		if (place == PISTOL_PLACE) return com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings.slotTakes( com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings.HOLSTER, item );
		return (place == GUN_PLACE || place == GUN2_PLACE) && com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings.slotTakes( com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings.GUN1, item );
	}

	//the place of its own the thing would lie in at that cell, or -1
	private int ownPlaceAt( Item item, int x, int y ){
		if (body()) for (int i = 0; i < ON_BODY.length; i++) if (x == ON_BODY[i][0] && y == ON_BODY[i][1] && goesIn( i, item )) return i;
		return -1;
	}

	private boolean inOwnPlace( Item item, int x, int y ){
		return ownPlaceAt( item, x, y ) != -1;
	}

	private boolean body(){ return kind() == Kind.BODY; }

	private int placeAt( int x, int y ){
		int[][] all = onBody();
		for (int i = 0; i < all.length; i++){
			int[] p = all[i];
			if (x >= p[0] && x < p[0] + p[2] && y >= p[1] && y < p[1] + p[3]) return i;
		}
		return -1;
	}

	@Override
	public int[][] places(){ return body() ? onBody() : null; }

	@Override
	public boolean isCell( int x, int y ){ return !body() || placeAt( x, y ) != -1; }

	@Override
	public String placeName( int place ){
		if (!body()) return null;
		String key = place == GUN_PLACE ? "primary1" : place == GUN2_PLACE ? "primary2" : place == PISTOL_PLACE ? "pistol" : place == HELMET_PLACE ? "helmet" : place == HEADSET_PLACE ? "headset" : place == VEST_PLACE ? "vest" : place == PACK_PLACE ? "pack" : null;
		return key == null ? null : Messages.get( com.shatteredpixel.shatteredpixeldungeon.windows.WndBag.class, key );
	}

	@Override
	public com.watabou.noosa.Image placeOutline( int place ){
		if (!body()) return null;
		switch (place){
			case GUN_PLACE: case GUN2_PLACE: return com.shatteredpixel.shatteredpixeldungeon.ui.RimPatch.longGun();
			case PISTOL_PLACE:  return com.shatteredpixel.shatteredpixeldungeon.ui.RimPatch.pistol();
			case HELMET_PLACE:  return com.shatteredpixel.shatteredpixeldungeon.ui.RimPatch.helmet();
			case HEADSET_PLACE: return com.shatteredpixel.shatteredpixeldungeon.ui.RimPatch.headset();
			case VEST_PLACE:    return com.shatteredpixel.shatteredpixeldungeon.ui.RimPatch.vest();
			case PACK_PLACE:    return com.shatteredpixel.shatteredpixeldungeon.ui.RimPatch.pack();
			default:            return null;
		}
	}

	@Override
	public boolean filled( int place ){ return body() && (place == GUN_PLACE || place >= HELMET_PLACE && place <= PACK_PLACE); }

	@Override
	public int gapAbove( int y ){ return header( y ) != null ? 12 : 0; }

	@Override
	public String header( int y ){
		if (!body()) return null;
		return y == POCKETS_AT ? Messages.get( com.shatteredpixel.shatteredpixeldungeon.windows.WndBag.class, "pockets" )
				: y == packAt() && packShown() > 0 ? Messages.get( com.shatteredpixel.shatteredpixeldungeon.windows.WndBag.class, "pack" )
				: y == PACK_AT && heap.bodyVest != null ? Messages.get( com.shatteredpixel.shatteredpixeldungeon.windows.WndBag.class, "vest" ) : null;
	}

	//a gun held anywhere over its place goes into it
	@Override
	public int[] snap( Item item, int x, int y ){
		if (!body() || y >= POCKETS_AT && !(item instanceof com.shatteredpixel.shatteredpixeldungeon.items.gear.Rucksack && x >= 3 && y < PACK_AT)) return new int[]{ x, y };
		//(a long gun: the nearer of its two)
		int[] best = null;
		for (int i = 0; i < ON_BODY.length; i++) if (goesIn( i, item ) && (best == null || Math.abs( ON_BODY[i][1] - y ) < Math.abs( best[1] - y ))) best = ON_BODY[i];
		return best != null ? new int[]{ best[0], best[1] } : new int[]{ x, y };
	}

	//in one place with all its cells; in the gun's only one gun
	private boolean fitsOnBody( Item item, int x, int y, int w, int h, boolean rotated ){
		int place = placeAt( x, y );
		//(the places for one thing each: inOwnPlace)
		if (place == -1 || filled( place )) return false;
		for (int cx = x; cx < x + w; cx++) for (int cy = y; cy < y + h; cy++) if (placeAt( cx, cy ) != place) return false;
		return true;
	}

	//anything that takes cells, except the backpack the hero is wearing
	@Override
	public boolean fitsInside( Item item, int x, int y, boolean rotated ){
		if (!item.takesCells()) return false;
		if (Dungeon.hero != null && item == Dungeon.hero.belongings.pack) return false;
		if (inOwnPlace( item, x, y )){
			//(a turned one too: it is set upright there, follow)
			for (Item i : heap.items) if (i != item && i.gridX == x && i.gridY == y) return false;
			return true;
		}
		int w = rotated ? item.gridH() : item.gridW();
		int h = rotated ? item.gridW() : item.gridH();
		if (x < 0 || y < 0 || x + w > packCols() || y + h > packRows()) return false;
		if (body() && !fitsOnBody( item, x, y, w, h, rotated )) return false;
		boolean[][] taken = occupied( item );
		for (int cx = x; cx < x + w; cx++){
			for (int cy = y; cy < y + h; cy++){
				if (taken[cx][cy]) return false;
			}
		}
		return true;
	}

	@Override
	public boolean findSpotInside( Item item, boolean apply ){
		boolean[] turns = item.gridW() == item.gridH() ? new boolean[]{false} : new boolean[]{false, true};
		for (boolean turned : turns){
			for (int y = 0; y < packRows(); y++){
				for (int x = 0; x < packCols(); x++){
					if (fitsInside( item, x, y, turned )){
						if (apply){
							item.gridX = x;
							item.gridY = y;
							item.gridRotated = turned;
						}
						return true;
					}
				}
			}
		}
		return false;
	}


	//real seconds between two turns of rummaging, so the items come to light little by little
	public static final float SEARCH_DELAY = 0.45f;

	public static final int TURNS_PER_GRADE = 2;
	public static int searchTime( Item item ){
		ItemGrade g = item.rarity();
		return 1 + Math.max( 0, item.gridW()*item.gridH() - 1 ) + (g == null ? 0 : TURNS_PER_GRADE * g.ordinal());
	}

	//marks a new item as not yet known
	public static void hide( Item item ){
		item.searchTotal = item.searchLeft = searchTime( item );
	}

	//the item being searched for now: the first unknown one, in reading order
	public Item searching(){
		Item best = first( heap.items );
		//(then through his pack, once that is opened)
		if (best == null && body() && heap.packStowed && heap.packOpened && !heap.packTaken && heap.packOnHim != null) best = first( ((com.shatteredpixel.shatteredpixeldungeon.items.gear.Rucksack) heap.packOnHim).items );
		return best;
	}

	private static Item first( List<Item> items ){
		Item best = null;
		for (Item i : items.toArray( new Item[0] )){
			if (!i.hidden()) continue;
			if (best == null || i.gridY < best.gridY || (i.gridY == best.gridY && i.gridX < best.gridX)) best = i;
		}
		return best;
	}

	public boolean hasHidden(){
		return searching() != null;
	}

	//one rummaging sound: an SPD sound and the pitch it is played at
	public static class Rustle {
		public final String sound;
		public final float pitch;
		public Rustle( String sound, float pitch ){
			this.sound = sound;
			this.pitch = pitch;
		}
		static Rustle[] each( String[] sounds ){
			Rustle[] r = new Rustle[sounds.length];
			for (int i = 0; i < r.length; i++) r[i] = new Rustle( sounds[i], 1f );
			return r;
		}
	}

	//the rustle played last, so the next one is different (static: he rummages through one thing at a time, and the
	// first sound comes before the chest is open, see touch)
	private static int lastRustle = -1;
	private static float nextRustleAt = 0;
	private static final float RUSTLE_GAP_MIN = 1.2f, RUSTLE_GAP_MAX = 2f;
	//how many there were since he began on this one
	private static int rustled = 0;

	private static final Rustle[][] TOOLS = { Rustle.each( Assets.Sounds.SEARCH_TOOLS ), Rustle.each( Assets.Sounds.SEARCH_WRENCH ), Rustle.each( Assets.Sounds.SEARCH_TOOLBOX ) };

	private int toolbox(){
		int w = Dungeon.level == null ? 1 : Dungeon.level.width();
		return (heap.pos % w + heap.pos / w) % TOOLS.length;
	}

	private static final Rustle[] COPIER = Rustle.each( Assets.Sounds.SEARCH_COPIER ), SERVER = Rustle.each( Assets.Sounds.SEARCH_SERVER );

	private boolean is( String key ){
		return kind() == Kind.ELECTRONICS && Dungeon.level != null && key.equals( Dungeon.level.boxKey( heap.pos, kind() ) );
	}

	private Rustle[] rustles(){
		return is( "copier" ) ? COPIER : is( "server_rack" ) ? SERVER : kind() == Kind.TOOLBOX ? TOOLS[toolbox()] : kind().rustles;
	}

	public void touch(){
		if (!kind().recorded) return;
		String s = heap.chestOpened ? null : kind() == Kind.TOOLBOX && toolbox() > 0 ? (toolbox() == 1 ? Assets.Sounds.OPEN_WRENCH : Assets.Sounds.OPEN_TOOLBOX_PLASTIC) : is( "copier" ) ? Assets.Sounds.OPEN_COPIER : is( "server_rack" ) ? Assets.Sounds.OPEN_SERVER : is( "tv_shelf" ) ? null : kind().opening;
		if (s != null) Sample.INSTANCE.play( s, 0.7f ); //his own
		else           playRustle( pickRustle(), Random.Float( 0.44f, 0.52f ), 0 );
		rustled = 0;
		nextRustleAt = Game.timeTotal + (s != null ? lasts( s ) : Random.Float( RUSTLE_GAP_MIN, RUSTLE_GAP_MAX ));
	}

	private static float lasts( String opening ){
		switch (opening){
			case Assets.Sounds.OPEN_SAFE:         return 1.25f;
			case Assets.Sounds.OPEN_CLOSET: case Assets.Sounds.OPEN_REGISTER: case Assets.Sounds.OPEN_GUN_CASE:
			case Assets.Sounds.OPEN_FILES: case Assets.Sounds.OPEN_TRUNK: case Assets.Sounds.OPEN_CARTON: return 0.95f;
			case Assets.Sounds.OPEN_DRAWER: case Assets.Sounds.OPEN_FRIDGE: return 0.8f;
			case Assets.Sounds.OPEN_CUPBOARD: case Assets.Sounds.OPEN_COUNTER: case Assets.Sounds.OPEN_SINK: case Assets.Sounds.OPEN_VANITY: case Assets.Sounds.OPEN_CRATE: case Assets.Sounds.OPEN_SERVER: return 0.55f;
			default:                              return 0.7f;
		}
	}

	private int pickRustle(){
		Rustle[] r = rustles();
		int i = Random.Int( r.length );
		if (r.length > 1 && i == lastRustle) i = (i + 1 + Random.Int( r.length - 1 )) % r.length;
		lastRustle = i;
		return i;
	}

	//plays one rustle with its pitch, loudness and left/right balance a little off each time
	private void playRustle( int index, float volume, float delay ){
		Rustle r = rustles()[index];
		float pitch = r.pitch * Random.Float( 0.97f, 1.04f );
		float pan = Random.Float( -0.15f, 0.15f );
		float left = volume * (1f - pan), right = volume * (1f + pan);
		if (delay <= 0) Sample.INSTANCE.play( r.sound, left, right, pitch );
		else            Sample.INSTANCE.playDelayed( r.sound, delay, left, right, pitch );
	}

	public void searchTick(){
		Item item = searching();
		if (item == null) return;
		if (Game.timeTotal >= nextRustleAt){
			nextRustleAt = Game.timeTotal + Random.Float( RUSTLE_GAP_MIN, RUSTLE_GAP_MAX );
			float soft = Math.max( 0.75f, 1 - 0.08f * rustled++ );
			playRustle( pickRustle(), soft * Random.Float( 0.38f, 0.48f ), 0 );
			if (Random.Float() < 0.12f){
				playRustle( pickRustle(), soft * Random.Float( 0.18f, 0.26f ), Random.Float( 0.2f, 0.35f ) );
			}
		}
		item.searchLeft--;
		if (item.searchLeft <= 0){
			item.searchLeft = 0;
		}
		GameScene.updateItemDisplays = true;
	}

	private static final int BODY_FAR = 4;

	public static int placeForBody( Level l, int cell ){
		java.util.ArrayDeque<Integer> next = new java.util.ArrayDeque<>();
		java.util.HashSet<Integer> been = new java.util.HashSet<>();
		next.add( cell );
		been.add( cell );
		while (!next.isEmpty()){
			int c = next.poll();
			if (bodyFits( l, c )) return c;
			//(not on through a doorway into the next room, unless he fell in it)
			if (c != cell && doorway( l, c )) continue;
			//straight beside him before aslant
			for (int[] around : new int[][]{ com.watabou.utils.PathFinder.NEIGHBOURS4, com.watabou.utils.PathFinder.NEIGHBOURS8 }) for (int n : around){
				int to = c + n;
				if (to < 0 || to >= l.length() || l.distance( c, to ) != 1 || l.distance( cell, to ) > BODY_FAR || !l.passable[to] || l.solid[to] && !doorway( l, to )) continue;
				if (been.add( to )) next.add( to );
			}
		}
		return -1;
	}

	private static boolean doorway( Level l, int c ){
		return l.map[c] == com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.DOOR || l.map[c] == com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.OPEN_DOOR;
	}

	private static boolean bodyFits( Level l, int c ){
		return l.passable[c] && !l.solid[c] && !l.avoid[c] && !l.pit[c] && !doorway( l, c ) && l.heaps.get( c ) == null
				&& com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar( c ) == null && l.getTransition( c ) == null
				&& !(l instanceof com.shatteredpixel.shatteredpixeldungeon.levels.BayLevel && ((com.shatteredpixel.shatteredpixeldungeon.levels.BayLevel) l).stairsAt( c ) != -1);
	}

	//puts a new chest of the given kind on a cell, with the items that fit in it (the rest are left out).
	// Used while a level is being made, and for testing.
	public static Heap place( Level level, int cell, Kind kind, Item... items ){
		return place( new Heap(), level, cell, kind, items );
	}

	//someone who fell, with the sheet his picture is in
	public static Heap placeBody( Level level, int cell, String sheet, Item... items ){
		Heap heap = new Heap();
		heap.bodySheet = sheet;
		com.shatteredpixel.shatteredpixeldungeon.items.gear.Rucksack pack = null;
		com.shatteredpixel.shatteredpixeldungeon.items.gear.Vest vest = null;
		for (Item i : items){
			if (i instanceof com.shatteredpixel.shatteredpixeldungeon.items.gear.Rucksack && pack == null) pack = (com.shatteredpixel.shatteredpixeldungeon.items.gear.Rucksack) i;
			if (i instanceof com.shatteredpixel.shatteredpixeldungeon.items.gear.Vest && vest == null) vest = (com.shatteredpixel.shatteredpixeldungeon.items.gear.Vest) i;
		}
		heap.bodyHolds( pack, vest );
		heap.seen = level == Dungeon.level && level.heroFOV[cell];
		place( heap, level, cell, Kind.BODY, items );
		new LootChest( heap ).stow();
		return heap;
	}

	private static Heap place( Heap heap, Level level, int cell, Kind kind, Item... items ){
		heap.type = Heap.Type.CHEST;
		heap.chestKind = kind;
		heap.pos = cell;
		LootChest chest = new LootChest( heap );
		for (Item item : items){
			if (item != null && chest.findSpotInside( item, true )){
				heap.items.add( item );
			}
		}
		level.heaps.put( cell, heap );
		if (level == Dungeon.level){
			GameScene.add( heap );
		}
		return heap;
	}
}
