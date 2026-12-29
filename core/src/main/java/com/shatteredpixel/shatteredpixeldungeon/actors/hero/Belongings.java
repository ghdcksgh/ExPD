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

package com.shatteredpixel.shatteredpixeldungeon.actors.hero;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LostInventory;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.KindofMisc;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.gear.Rucksack;
import com.shatteredpixel.shatteredpixeldungeon.items.gear.Vest;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.TestHeadset;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRemoveCurse;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ShardOfOblivion;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Iterator;

public class Belongings implements Iterable<Item> {

	private Hero owner;

	public static class Backpack extends Bag {
		{
			image = ItemSpriteSheet.BACKPACK;
		}
		public static final int POCKETS = 0;
		public static final int PACK = 1;

		public static final int POCKET_COLS = 4;
		public static final int POCKET_ROWS = 2;
		//how deep each pocket is
		private static final int[] POCKET_DEPTH = { 1, 2, 2, 1 };

		public static int pocketDepth( int x ){ return POCKET_DEPTH[x]; }

		//is there a cell here? (the outer pockets have no second one)
		public static boolean isCell( int area, int x, int y ){
			return area != POCKETS || (x >= 0 && x < POCKET_COLS && y >= 0 && y < POCKET_DEPTH[x]);
		}
		//only used by SPD's slot-count code for other bags, not by the grid
		public static final int SLOTS = 6 + 25;

		public Belongings belongings;

		//size of an area in cells (0 for the backpack area while no backpack is worn)
		public int cols( int area ){
			if (area == POCKETS) return POCKET_COLS;
			return areaOpen( PACK ) ? belongings.pack.packCols() : 0;
		}
		public int rows( int area ){
			if (area == POCKETS) return POCKET_ROWS;
			return areaOpen( PACK ) ? belongings.pack.packRows() : 0;
		}

		//can the area be used right now?
		public boolean areaOpen( int area ){
			return area == POCKETS || (belongings != null && belongings.pack != null);
		}

		//pockets only take things of one cell, or of two in a line
		public static boolean areaTakes( int area, Item item ){
			return area != POCKETS || item.gridW() * item.gridH() <= 2;
		}

		//the worn backpack can carry at most one other backpack, and only one with no backpack inside it
		// (backpacks nest at most one deep; Rucksack.fitsInside keeps backpacks out of a carried one)
		public boolean bagRoom( int area, Item item ){
			if (area != PACK || !(item instanceof Rucksack)) return true;
			if (((Rucksack) item).holdsBag()) return false;
			for (Item i : items){
				if (i != item && i instanceof Rucksack && i.gridX >= 0 && i.gridArea == PACK) return false;
			}
			return true;
		}

		//true if nothing is stored in the backpack grid (needed before taking the backpack off)
		public boolean packEmpty(){
			return packEmpty( null );
		}

		//same, leaving out one item
		public boolean packEmpty( Item ignore ){
			for (Item i : items){
				if (i != ignore && i.takesCells() && i.gridX >= 0 && i.gridArea == PACK) return false;
			}
			return true;
		}

		//which cells of an area are taken, leaving out one item (e.g. the one being placed)
		private boolean[][] occupied( int area, Item ignore ){
			boolean[][] taken = new boolean[cols(area)][rows(area)];
			for (int x = 0; x < taken.length; x++) for (int y = 0; y < taken[x].length; y++) taken[x][y] = !isCell( area, x, y );
			for (Item i : items){
				if (i == ignore || !i.takesCells() || i.gridX < 0 || i.gridArea != area) continue;
				for (int x = i.gridX; x < i.gridX + i.gridWidth(); x++){
					for (int y = i.gridY; y < i.gridY + i.gridHeight(); y++){
						if (x >= 0 && x < taken.length && y >= 0 && y < taken[0].length) taken[x][y] = true;
					}
				}
			}
			return taken;
		}

		private static boolean fits( boolean[][] taken, int x, int y, int w, int h ){
			if (x < 0 || y < 0 || x + w > taken.length || y + h > taken[0].length) return false;
			for (int cx = x; cx < x + w; cx++){
				for (int cy = y; cy < y + h; cy++){
					if (taken[cx][cy]) return false;
				}
			}
			return true;
		}

		//can the item sit in the area with its top-left corner on cell (x, y), turned or not?
		public boolean fits( Item item, int area, int x, int y, boolean rotated ){
			if (!areaOpen( area ) || !areaTakes( area, item ) || !bagRoom( area, item )) return false;
			int w = rotated ? item.gridH() : item.gridW();
			int h = rotated ? item.gridW() : item.gridH();
			//never across two pockets
			if (area == POCKETS && w > 1) return false;
			return fits( occupied( area, item ), x, y, w, h );
		}

		//is the item's current spot a valid one?
		public boolean validSpot( Item item ){
			return item.gridX >= 0 && fits( item, item.gridArea, item.gridX, item.gridY, item.gridRotated );
		}

		//finds a spot for the item and, if apply is true, puts it there.
		// When a save is loading, the item keeps its saved spot if that is still valid.
		// Otherwise the first free spot is used: pockets first, then the backpack; in each area rows
		// top to bottom and cells left to right, first as drawn and then turned 90 degrees.
		private boolean findSpot( Item item, boolean apply ){
			if (loading && validSpot( item )){
				return true;
			}

			boolean[] turns = item.gridW() == item.gridH() ? new boolean[]{false} : new boolean[]{false, true};
			for (int area : new int[]{POCKETS, PACK}){
				if (!areaOpen( area ) || !areaTakes( area, item ) || !bagRoom( area, item )) continue;
				boolean[][] taken = occupied( area, item );
				for (boolean rotated : turns){
					int w = rotated ? item.gridH() : item.gridW();
					int h = rotated ? item.gridW() : item.gridH();
					if (area == POCKETS && w > 1) continue;
					for (int y = 0; y < rows(area); y++){
						for (int x = 0; x < cols(area); x++){
							if (fits( taken, x, y, w, h )){
								if (apply){
									item.gridArea = area;
									item.gridX = x;
									item.gridY = y;
									item.gridRotated = rotated;
								}
								return true;
							}
						}
					}
				}
			}
			return false;
		}

		public Vest wornVest(){
			return belongings == null ? null : belongings.vest;
		}

		//into a pocket of the vest he wears, onto what is alike there first
		public boolean intoVest( Item item ){
			Vest vest = wornVest();
			if (vest == null || loading || item instanceof com.shatteredpixel.shatteredpixeldungeon.items.gear.Plate) return false;
			if (item.stackable) for (Item i : vest.items){
				if (!item.isSimilar( i )) continue;
				i.merge( item );
				Item.updateQuickslot();
				return true;
			}
			if (!vest.findSpotInside( item, true )) return false;
			vest.items.add( item );
			Dungeon.quickslot.replacePlaceholder( item );
			Item.updateQuickslot();
			return true;
		}

		public boolean place( Item item ){
			return findSpot( item, true );
		}

		@Override
		public boolean canHold( Item item ){
			if (!loading && owner != null && owner.buff(LostInventory.class) != null
					&& !item.keptThroughLostInventory()){
				return false;
			}
			if (items.contains(item) || !item.takesCells()){
				return true;
			}
			if (item.stackable){
				for (Item i : items){
					if (item.isSimilar( i )) return true;
				}
			}
			return findSpot( item, false );
		}

		public int capacity(){
			int cap = SLOTS;
			for (Item item : items){
				if (item instanceof Bag){
					cap++;
				}
			}
			if (Dungeon.hero != null && Dungeon.hero.belongings.secondWep != null){
				//secondary weapons still occupy an inv. slot
				cap--;
			}
			return cap;
		}
	}

	public Backpack backpack;
	
	public Belongings( Hero owner ) {
		this.owner = owner;
		
		backpack = new Backpack();
		backpack.owner = owner;
		backpack.belongings = this;
	}

	//Extract Pixel Dungeon: the worn backpack. Without one only the pockets can hold items.
	public Rucksack pack = null;

	public static final int GUN1 = 0, GUN2 = 1, HOLSTER = 2;
	public final TestGun[] guns = new TestGun[3];
	//the gun in his hands: GUN1, GUN2 or HOLSTER; -1 for none
	public int inHand = -1;
	public TestHeadset headset = null;
	public com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet helmet = null;

	//guns, headsets, helmets and vests go into places of their own (WndBag)
	public static boolean hasPlace( Item item ){
		return item instanceof TestGun || item instanceof TestHeadset || item instanceof Vest || item instanceof com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet;
	}
	public Vest vest = null;
	//the safe pouch (Pouch): never lost. null until he has got it, in the hideout
	public com.shatteredpixel.shatteredpixeldungeon.items.gear.Pouch pouch = null;

	//the backpack more than two thirds full (Strength)
	public boolean fullPack(){
		if (pack == null) return false;
		int cells = 0;
		for (Item i : backpack.items) if (i.takesCells() && i.gridArea == Backpack.PACK && i.gridX >= 0) cells += i.gridW() * i.gridH();
		return cells * 3 > pack.packCols() * pack.packRows() * 2;
	}

	public static boolean dear( Item item ){
		com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade g = item.grade();
		return g != null && g.ordinal() >= com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade.JANGWANG.ordinal();
	}

	public boolean intoPouch( Item item ){
		if (pouch == null || Dungeon.level == null || !(Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.BayLevel) || !item.takesCells() || pouch.refuses( item ) != null) return false;
		if (item.stackable){
			for (Item i : pouch.items) if (item.isSimilar( i )){
				i.merge( item );
				Item.updateQuickslot();
				return true;
			}
			for (Item i : backpack.items) if (item.isSimilar( i )) return false;
			if (vest != null) for (Item i : vest.items) if (item.isSimilar( i )) return false;
		}
		if (!pouch.findSpotInside( item, true )) return false;
		pouch.items.add( item );
		Dungeon.quickslot.replacePlaceholder( item );
		Item.updateQuickslot();
		return true;
	}

	public int loseAll(){
		com.shatteredpixel.shatteredpixeldungeon.items.gear.Pouch kept = pouch;
		TestGun side = guns[HOLSTER];
		pouch = null;
		int n = side == null ? 0 : side.strip() - 1;
		for (Item i : this) n += i.stackable ? 1 : i.quantity();
		clear();
		pouch = kept;
		if (side != null) putGun( HOLSTER, side );
		com.shatteredpixel.shatteredpixeldungeon.Dungeon.quickslot.reset();
		return n;
	}

	public TestGun gunInHand(){
		return inHand < 0 ? null : guns[inHand];
	}

	//where a gun is worn, -1 if it is not
	public int gunSlot( Item gun ){
		for (int i = 0; i < guns.length; i++) if (gun != null && guns[i] == gun) return i;
		return -1;
	}

	//pistols go in the holster, everything longer on the two slings
	public static boolean slotTakes( int slot, Item item ){
		return item instanceof TestGun && (((TestGun) item).family() == TestGun.Family.PISTOL) == (slot == HOLSTER);
	}

	//an empty place for this gun, -1 if there is none
	public int freeGunSlot( Item gun ){
		for (int i = 0; i < guns.length; i++) if (guns[i] == null && slotTakes( i, gun )) return i;
		return -1;
	}

	//with nothing in his hands and no enemy in sight it goes straight to hand; with one in sight that takes its turn
	public void putGun( int slot, TestGun gun ){
		guns[slot] = gun;
		gun.gridX = gun.gridY = -1;
		gun.gridRotated = false;
		if (inHand < 0 && owner.visibleEnemies() == 0) inHand = slot;
	}

	public TestGun takeGun( int slot ){
		TestGun gun = guns[slot];
		guns[slot] = null;
		if (inHand == slot) inHand = -1;
		return gun;
	}

	//one long gun's place changes with the other's; what is in his hands stays there
	public void swapGuns(){
		TestGun g = guns[GUN1];
		guns[GUN1] = guns[GUN2];
		guns[GUN2] = g;
		if (inHand == GUN1)      inHand = GUN2;
		else if (inHand == GUN2) inHand = GUN1;
	}

	public KindOfWeapon weapon = null;
	public Armor armor = null;
	public Artifact artifact = null;
	public KindofMisc misc = null;
	public Ring ring = null;

	//used when thrown weapons temporary become the current weapon
	public KindOfWeapon thrownWeapon = null;

	//used to ensure that the duelist always uses the weapon she's using the ability of
	public KindOfWeapon abilityWeapon = null;

	//used by the champion subclass
	public KindOfWeapon secondWep = null;

	//*** these accessor methods are so that worn items can be affected by various effects/debuffs
	// we still want to access the raw equipped items in cases where effects should be ignored though,
	// such as when equipping something, showing an interface, or dealing with items from a dead hero

	//normally the primary equipped weapon, but can also be a thrown weapon or an ability's weapon
	public KindOfWeapon attackingWeapon(){
		if (thrownWeapon != null) return thrownWeapon;
		if (abilityWeapon != null) return abilityWeapon;
		return weapon();
	}

	//we cache whether belongings are lost to avoid lots of calls to hero.buff(LostInventory.class)
	private boolean lostInvent;
	public void lostInventory( boolean val ){
		lostInvent = val;
	}

	public boolean lostInventory(){
		return lostInvent;
	}

	public KindOfWeapon weapon(){
		if (!lostInventory() || (weapon != null && weapon.keptThroughLostInventory())){
			return weapon;
		} else {
			return null;
		}
	}

	public Armor armor(){
		if (!lostInventory() || (armor != null && armor.keptThroughLostInventory())){
			return armor;
		} else {
			return null;
		}
	}

	public Artifact artifact(){
		if (!lostInventory() || (artifact != null && artifact.keptThroughLostInventory())){
			return artifact;
		} else {
			return null;
		}
	}

	public KindofMisc misc(){
		if (!lostInventory() || (misc != null && misc.keptThroughLostInventory())){
			return misc;
		} else {
			return null;
		}
	}

	public Ring ring(){
		if (!lostInventory() || (ring != null && ring.keptThroughLostInventory())){
			return ring;
		} else {
			return null;
		}
	}

	public KindOfWeapon secondWep(){
		if (!lostInventory() || (secondWep != null && secondWep.keptThroughLostInventory())){
			return secondWep;
		} else {
			return null;
		}
	}

	// ***
	
	private static final String WEAPON		= "weapon";
	private static final String ARMOR		= "armor";
	private static final String ARTIFACT   = "artifact";
	private static final String MISC       = "misc";
	private static final String RING       = "ring";

	private static final String SECOND_WEP = "second_wep";
	private static final String PACK       = "pack";
	private static final String GUN        = "gun_";
	private static final String IN_HAND    = "in_hand";
	private static final String HEADSET    = "headset";
	private static final String HELMET     = "helmet";
	private static final String VEST       = "vest";
	private static final String POUCH      = "pouch";

	public void storeInBundle( Bundle bundle ) {
		
		backpack.storeInBundle( bundle );
		
		bundle.put( WEAPON, weapon );
		bundle.put( ARMOR, armor );
		bundle.put( ARTIFACT, artifact );
		bundle.put( MISC, misc );
		bundle.put( RING, ring );
		bundle.put( SECOND_WEP, secondWep );
		bundle.put( PACK, pack );
		for (int i = 0; i < guns.length; i++) bundle.put( GUN + i, guns[i] );
		bundle.put( IN_HAND, inHand );
		bundle.put( HEADSET, headset );
		bundle.put( HELMET, helmet );
		bundle.put( VEST, vest );
		bundle.put( POUCH, pouch );
	}

	public static boolean bundleRestoring = false;
	
	public void restoreFromBundle( Bundle bundle ) {
		bundleRestoring = true;
		backpack.clear();
		//Extract Pixel Dungeon: the worn backpack first, so items saved in its cells can go back there
		pack = (Rucksack) bundle.get( PACK );
		backpack.restoreFromBundle( bundle );
		
		weapon = (KindOfWeapon) bundle.get(WEAPON);
		if (weapon() != null)       weapon().activate(owner);
		
		armor = (Armor)bundle.get( ARMOR );
		if (armor() != null)        armor().activate( owner );

		artifact = (Artifact) bundle.get(ARTIFACT);
		if (artifact() != null)     artifact().activate(owner);

		misc = (KindofMisc) bundle.get(MISC);
		if (misc() != null)         misc().activate( owner );

		ring = (Ring) bundle.get(RING);
		if (ring() != null)         ring().activate( owner );

		secondWep = (KindOfWeapon) bundle.get(SECOND_WEP);
		if (secondWep() != null)    secondWep().activate(owner);

		for (int i = 0; i < guns.length; i++) guns[i] = (TestGun) bundle.get( GUN + i );
		inHand = bundle.contains( IN_HAND ) ? bundle.getInt( IN_HAND ) : -1;
		headset = (TestHeadset) bundle.get( HEADSET );
		helmet = (com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet) bundle.get( HELMET );
		vest = (Vest) bundle.get( VEST );
		if (vest != null) vest.owner = owner;
		pouch = (com.shatteredpixel.shatteredpixeldungeon.items.gear.Pouch) bundle.get( POUCH );
		if (pouch != null) pouch.owner = owner;

		bundleRestoring = false;
	}

	public void clear(){
		backpack.clear();
		weapon = secondWep = null;
		pack = null;
		java.util.Arrays.fill( guns, null );
		inHand = -1;
		headset = null;
		helmet = null;
		vest = null;
		pouch = null;
		armor = null;
		artifact = null;
		misc = null;
		ring = null;
	}
	
	public static void preview( GamesInProgress.Info info, Bundle bundle ) {
		if (bundle.contains( ARMOR )){
			Armor armor = ((Armor)bundle.get( ARMOR ));
			if (armor instanceof ClassArmor){
				info.armorTier = 6;
			} else {
				info.armorTier = armor.tier;
			}
		} else {
			info.armorTier = 0;
		}
	}

	//ignores lost inventory debuff
	public ArrayList<Bag> getBags(){
		ArrayList<Bag> result = new ArrayList<>();

		result.add(backpack);

		for (Item i : this){
			if (i instanceof Bag && !(i instanceof Rucksack) && !(i instanceof Vest)){ //Extract Pixel Dungeon: backpacks are not tabs
				result.add((Bag)i);
			}
		}

		return result;
	}
	
	@SuppressWarnings("unchecked")
	public<T extends Item> T getItem( Class<T> itemClass ) {

		boolean lostInvent = lostInventory();

		for (Item item : this) {
			if (itemClass.isInstance( item )) {
				if (!lostInvent || item.keptThroughLostInventory()) {
					return (T) item;
				}
			}
		}
		
		return null;
	}

	public<T extends Item> ArrayList<T> getAllItems( Class<T> itemClass ) {
		ArrayList<T> result = new ArrayList<>();

		boolean lostInvent = lostInventory();

		for (Item item : this) {
			if (itemClass.isInstance( item )) {
				if (!lostInvent || item.keptThroughLostInventory()) {
					result.add((T) item);
				}
			}
		}

		return result;
	}
	
	public boolean contains( Item contains ){

		boolean lostInvent = lostInventory();
		
		for (Item item : this) {
			if (contains == item) {
				if (!lostInvent || item.keptThroughLostInventory()) {
					return true;
				}
			}
		}
		
		return false;
	}
	
	public Item getSimilar( Item similar ){

		boolean lostInvent = lostInventory();
		
		for (Item item : this) {
			if (similar != item && similar.isSimilar(item)) {
				if (!lostInvent || item.keptThroughLostInventory()) {
					return item;
				}
			}
		}
		
		return null;
	}
	
	public ArrayList<Item> getAllSimilar( Item similar ){
		ArrayList<Item> result = new ArrayList<>();

		boolean lostInvent = lostInventory();
		
		for (Item item : this) {
			if (item != similar && similar.isSimilar(item)) {
				if (!lostInvent || item.keptThroughLostInventory()) {
					result.add(item);
				}
			}
		}
		
		return result;
	}

	//triggers when a run ends, so ignores lost inventory effects
	public void identify() {
		for (Item item : this) {
			item.identify(false);
		}
	}
	
	public void observe() {
		if (weapon() != null) {
			if (ShardOfOblivion.passiveIDDisabled() && weapon() instanceof Weapon){
				((Weapon) weapon()).setIDReady();
			} else {
				weapon().identify();
				Badges.validateItemLevelAquired(weapon());
			}
		}
		if (secondWep() != null){
			if (ShardOfOblivion.passiveIDDisabled() && secondWep() instanceof Weapon){
				((Weapon) secondWep()).setIDReady();
			} else {
				secondWep().identify();
				Badges.validateItemLevelAquired(secondWep());
			}
		}
		if (armor() != null) {
			if (ShardOfOblivion.passiveIDDisabled()){
				armor().setIDReady();
			} else {
				armor().identify();
				Badges.validateItemLevelAquired(armor());
			}
		}
		if (artifact() != null) {
			//oblivion shard does not prevent artifact IDing
			artifact().identify();
			Badges.validateItemLevelAquired(artifact());
		}
		if (misc() != null) {
			if (ShardOfOblivion.passiveIDDisabled() && misc() instanceof Ring){
				((Ring) misc()).setIDReady();
			} else {
				misc().identify();
				Badges.validateItemLevelAquired(misc());
			}
		}
		if (ring() != null) {
			if (ShardOfOblivion.passiveIDDisabled()){
				ring().setIDReady();
			} else {
				ring().identify();
				Badges.validateItemLevelAquired(ring());
			}
		}
		if (ShardOfOblivion.passiveIDDisabled()){
			GLog.p(Messages.get(ShardOfOblivion.class, "identify_ready_worn"));
		}
		for (Item item : backpack) {
			if (item instanceof EquipableItem || item instanceof Wand) {
				item.cursedKnown = true;
			}
		}
		Item.updateQuickslot();
	}
	
	public void uncurseEquipped() {
		ScrollOfRemoveCurse.uncurse( owner, armor(), weapon(), artifact(), misc(), ring(), secondWep());
	}
	
	public Item randomUnequipped() {
		if (owner.buff(LostInventory.class) != null) return null;

		return Random.element( backpack.items );
	}
	
	public int charge( float charge ) {
		
		int count = 0;
		
		for (Wand.Charger charger : owner.buffs(Wand.Charger.class)){
			charger.gainCharge(charge);
			count++;
		}
		
		return count;
	}

	@Override
	public Iterator<Item> iterator() {
		return new ItemIterator();
	}
	
	private class ItemIterator implements Iterator<Item> {

		private int index = 0;
		
		private Iterator<Item> backpackIterator = backpack.iterator();
		//what is in the vest he wears comes last, and then what is in the pouch
		private Iterator<Item> vestIterator = vest == null ? null : vest.iterator();
		private Iterator<Item> pouchIterator = pouch == null ? null : pouch.iterator();
		private Iterator<Item> last;
		
		private Item[] equipped = {weapon, armor, artifact, misc, ring, secondWep, pack, guns[GUN1], guns[GUN2], guns[HOLSTER], headset, vest, helmet};
		private int backpackIndex = equipped.length;
		
		@Override
		public boolean hasNext() {
			
			for (int i=index; i < backpackIndex; i++) {
				if (equipped[i] != null) {
					return true;
				}
			}
			
			return backpackIterator.hasNext() || vestIterator != null && vestIterator.hasNext() || pouchIterator != null && pouchIterator.hasNext();
		}

		@Override
		public Item next() {
			
			while (index < backpackIndex) {
				Item item = equipped[index++];
				if (item != null) {
					return item;
				}
			}
			
			last = backpackIterator.hasNext() ? backpackIterator : vestIterator != null && vestIterator.hasNext() ? vestIterator : pouchIterator != null ? pouchIterator : backpackIterator;
			return last.next();
		}

		@Override
		public void remove() {
			switch (index) {
			case 0:
				equipped[0] = weapon = null;
				break;
			case 1:
				equipped[1] = armor = null;
				break;
			case 2:
				equipped[2] = artifact = null;
				break;
			case 3:
				equipped[3] = misc = null;
				break;
			case 4:
				equipped[4] = ring = null;
				break;
			case 5:
				equipped[5] = secondWep = null;
				break;
			case 6:
				equipped[6] = pack = null;
				break;
			case 7: case 8: case 9:
				equipped[index] = null;
				takeGun( index - 7 );
				break;
			case 10:
				equipped[10] = headset = null;
				break;
			case 11:
				equipped[11] = vest = null;
				vestIterator = null;
				break;
			case 12:
				equipped[12] = helmet = null;
				break;
			default:
				last.remove();
			}
		}
	}
}
