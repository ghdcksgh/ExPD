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
package com.shatteredpixel.shatteredpixeldungeon.items.gear;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.GridContainer;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

import java.util.ArrayList;

//Extract Pixel Dungeon: a backpack, worn in the backpack equipment slot (Belongings.pack).
// While it is worn its grid (packCols x packRows) is the PACK area of Belongings.Backpack, and the
// items in it live in the hero's backpack item list. Without one only the pockets can hold items.
// Each kind of backpack has its own outside size (gridW/gridH, the cells it takes when carried) and its own inside size
// (packCols/packRows): SlingBag, SchoolBag, SportsBag, HikingPack, TacticalPack and ArmyPack, small to big.
//
// A backpack that is not worn keeps its contents in its own item list (it is an SPD Bag, so SPD still
// finds those items, e.g. for using them from a quickslot), each with its own cell in its grid.
// Taking a backpack off, dropping it or swapping it keeps its contents in it.
//
// Bags inside bags (no "infinite compression"): the worn backpack can carry at most one other
// backpack (Belongings.Backpack.bagRoom), and a backpack inside another can never hold a backpack
// (fitsInside). So backpacks nest at most one deep.
// It never fits in a pocket: taking it off with no other backpack worn drops it at the hero's feet,
// and picking one up with no backpack worn puts it on straight away.
// Pictures: art/items/packs_modern.js (floor, grid) and packs_modern_worn.js, put into the game by art/tools/PutPacks.java.
public abstract class Rucksack extends Bag implements GridContainer {

	public static final String AC_EQUIP   = EquipableItem.AC_EQUIP;
	public static final String AC_UNEQUIP = EquipableItem.AC_UNEQUIP;

	private static final float TIME_TO_EQUIP = 1f;

	private static float equipTime(){
		return 0f;
	}

	{
		stackable = false;
	}

	//still on somebody who fell: what was in it is in the body's window (LootChest.follow)
	public boolean onBody = false;

	//he put it down to fight (dragged out of the window: doUnequip), and has not had it on again since: a raider may go through it (Raider.findsPack)
	public boolean left = false;

	private static final String LEFT = "left_lying";

	//in bundles of banknotes, after Tarkov's; with all that is in it
	protected abstract int worth();

	@Override
	public int value(){
		int all = worth();
		for (Item i : items) all += i.value();
		return all;
	}

	@Override
	public void storeInBundle( com.watabou.utils.Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( LEFT, left );
	}

	@Override
	public void restoreFromBundle( com.watabou.utils.Bundle bundle ) {
		super.restoreFromBundle( bundle );
		left = bundle.getBoolean( LEFT );
	}

	//inside size: its grid
	public abstract int packCols();
	public abstract int packRows();

	@Override
	public boolean takesCells() { return true; }

	@Override
	public String desc() {
		return super.desc() + "\n\n" + Messages.get( Rucksack.class, "inside", packCols(), packRows() ) + "\n" + Messages.get( Rucksack.class, "carry_note" );
	}

	//its picture in an inventory grid: 64x64 cells in packs_inventory.png, in the order of the item sheet
	@Override
	public Image gridIcon() {
		return new Image( Assets.Sprites.PACKS_INV, (image - ItemSpriteSheet.PACKS) * 64, 0, gridW() * 16, gridH() * 16 );
	}

	//drawn anew for its place (art/items/packs_modern_worn.js)
	@Override
	public Image wornIcon() {
		int n = image - ItemSpriteSheet.PACKS;
		int[] b = WORN[Math.min( n, WORN.length - 1 )];
		return new Image( Assets.Sprites.PACKS_WORN, n * 32 + b[0], b[1], b[2], b[3] );
	}
	//(only what is drawn of each, so that the small ones are not shown smaller than they need be): x, y, width, height
	private static final int[][] WORN = { { 5, 11, 22, 23 }, { 3, 5, 26, 34 }, { 0, 11, 32, 22 }, { 0, 1, 32, 41 }, { 0, 1, 32, 41 }, { 0, 0, 32, 44 } };

	@Override
	public boolean isEquipped( Hero hero ) {
		return hero != null && hero.belongings.pack == this;
	}

	//--- contents of a backpack that is not worn ---

	//items only go in by being moved there on purpose (WndBag), never by SPD's automatic sorting
	@Override
	public boolean canHold( Item item ) {
		return false;
	}

	@Override
	public void grabItems( Bag container ) {
		//never pulls items in by itself
	}

	@Override
	public java.util.List<Item> contents() { return items; }

	@Override
	public String containerName() { return name(); }

	public boolean holdsBag(){ return holdsBag( null ); }

	private boolean holdsBag( Item but ){
		for (Item i : items){
			if (i != but && i instanceof Rucksack) return true;
		}
		return false;
	}

	//on the back of the one he is searching?
	private boolean onDead(){
		return WndBag.openChest instanceof com.shatteredpixel.shatteredpixeldungeon.items.LootChest && ((com.shatteredpixel.shatteredpixeldungeon.items.LootChest) WndBag.openChest).wears( this );
	}

	private boolean[][] occupiedInside( Item ignore ){
		boolean[][] taken = new boolean[packCols()][packRows()];
		for (Item i : items){
			if (i == ignore || i.gridX < 0) continue;
			for (int x = i.gridX; x < i.gridX + i.gridWidth(); x++){
				for (int y = i.gridY; y < i.gridY + i.gridHeight(); y++){
					if (x >= 0 && x < taken.length && y >= 0 && y < taken[0].length) taken[x][y] = true;
				}
			}
		}
		return taken;
	}

	//finds the first free spot for the item in this (carried) backpack: rows top to bottom, cells left
	// to right, first as drawn and then turned. If apply is true the item gets that spot.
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

	public boolean fitsInside( Item item, int x, int y, boolean rotated ){
		if (item == this || item instanceof Rucksack && (!onDead() || ((Rucksack) item).holdsBag() || holdsBag( item )) || !item.takesCells()) return false;
		int w = rotated ? item.gridH() : item.gridW();
		int h = rotated ? item.gridW() : item.gridH();
		if (x < 0 || y < 0 || x + w > packCols() || y + h > packRows()) return false;
		boolean[][] taken = occupiedInside( item );
		for (int cx = x; cx < x + w; cx++){
			for (int cy = y; cy < y + h; cy++){
				if (taken[cx][cy]) return false;
			}
		}
		return true;
	}

	//worn backpack's grid -> this backpack's own list (when it is taken off)
	private void takeContentsFromWorn( Belongings b ){
		for (Item i : b.backpack.items.toArray( new Item[0] )){
			if (i != this && i.takesCells() && i.gridX >= 0 && i.gridArea == Belongings.Backpack.PACK){
				b.backpack.items.remove( i );
				items.add( i );
			}
		}
	}

	//this backpack's own list -> worn backpack's grid (when it is put on)
	private void putContentsInWorn( Hero hero ){
		Belongings b = hero.belongings;
		for (Item i : items){
			i.gridArea = Belongings.Backpack.PACK;
			if (i instanceof Bag) ((Bag) i).owner = hero;
			b.backpack.items.add( i );
		}
		items.clear();
	}

	//--- wearing ---

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.remove( AC_THROW );
		if (isEquipped( hero )){
			actions.add( AC_UNEQUIP );
		} else {
			actions.add( 0, AC_OPEN );
			actions.add( AC_EQUIP );
		}
		return actions;
	}

	@Override
	public String defaultAction() {
		return isEquipped( Dungeon.hero ) ? null : AC_OPEN;
	}

	@Override
	public void execute( Hero hero, String action ) {
		if (action.equals( AC_OPEN )){
			GameScene.cancel();
			WndBag.showPack( this );
			return;
		}

		super.execute( hero, action );

		if (action.equals( AC_EQUIP )){
			doEquip( hero );
		} else if (action.equals( AC_UNEQUIP )){
			doUnequip( hero, true, true );
		}
	}

	@Override
	public boolean doPickUp( Hero hero, int pos ) {
		if (hero.belongings.pack == null){
			wear( hero );
			GameScene.pickUp( this, pos );
			Sample.INSTANCE.play( Assets.Sounds.PICK_UP, 0.7f, Random.Float( 0.93f, 1.07f ) );
			GLog.i( Messages.get( this, "worn" ) );
			hero.spendAndNext( equipTime() );
			return true;
		}
		return super.doPickUp( hero, pos );
	}


	private void wear( Hero hero ){
		hero.belongings.pack = this;
		left = false;
		owner = hero;
		gridX = gridY = -1;
		gridRotated = false;
		putContentsInWorn( hero );
	}

	//put on a backpack carried in the worn one. The backpack taken off goes, with its contents,
	// into the new one (where the new one was if it fits there), or else on the floor.
	public boolean doEquip( Hero hero ){
		Belongings b = hero.belongings;
		if (isEquipped( hero ) || !b.backpack.items.contains( this ) && !com.shatteredpixel.shatteredpixeldungeon.items.InBox.holds( this )) return false;

		Rucksack old = b.pack;
		int oldX = gridX, oldY = gridY;

		//straight out of the list, not detach(): it stays with the hero, and so do quickslots
		if (!b.backpack.items.remove( this )) detachAll( b.backpack );
		if (old != null) old.takeContentsFromWorn( b );
		wear( hero );

		if (old != null){
			if (old.collect( b.backpack )){
				if (oldX >= 0 && b.backpack.fits( old, Belongings.Backpack.PACK, oldX, oldY, false )){
					old.gridArea = Belongings.Backpack.PACK;
					old.gridX = oldX;
					old.gridY = oldY;
					old.gridRotated = false;
				}
			} else {
				old.onDetach();
				Dungeon.level.drop( old, hero.pos ).sprite.drop();
			}
		}

		hero.spendAndNext( equipTime() );
		return true;
	}

	//take it off, with its contents. With collect it goes into the pockets / backpack if it can
	// (it never can: it does not fit a pocket and no backpack is worn any more), else on the floor.
	public boolean doUnequip( Hero hero, boolean collect, boolean single ){
		Belongings b = hero.belongings;
		if (!isEquipped( hero )) return false;

		takeContentsFromWorn( b );
		b.pack = null;

		if (single) {
			hero.spendAndNext( equipTime() );
		} else {
			hero.spend( equipTime() );
		}

		if (!collect || !collect( b.backpack )){
			onDetach();
			left = true;
			if (collect) Dungeon.level.drop( this, hero.pos ).sprite.drop();
		}
		return true;
	}

	@Override
	public void doDrop( Hero hero ) {
		//(off his back it falls at once, so that it can be let go of in a fight)
		if (!isEquipped( hero )) super.doDrop( hero );
		else if (doUnequip( hero, false, true )) Dungeon.level.drop( this, hero.pos ).sprite.drop( hero.pos );
	}
}
