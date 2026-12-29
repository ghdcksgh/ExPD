package com.shatteredpixel.shatteredpixeldungeon.items.gear;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.GridContainer;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Vest extends Bag implements GridContainer {

	public static final String AC_EQUIP   = EquipableItem.AC_EQUIP;
	public static final String AC_UNEQUIP = EquipableItem.AC_UNEQUIP;

	public enum Kind {
		HARBORLINE_N2( 2, Plate.Stuff.CLOTH, 40, 0, 3, 26, null, null ),
		OLDGUARD_T2( 2, Plate.Stuff.TITANIUM, 64, 0, 3, 18, null, null ),
		CITYSHIELD_N3( 3, Plate.Stuff.CLOTH, 48, 0, 3, 56, null, null ),
		IRONBACK_S3( 3, Plate.Stuff.STEEL, 64, 0, 3, 33, null, null ),
		CORAL_C4( 4, Plate.Stuff.CERAMIC, 44, 0, 4, 51, new int[][]{ {0,0,2,1}, {2,0,2,1} }, new float[]{ 0 } ),
		SLIT( 0, null, 0, 6, 3, 31, null, null ),
		PATROL( 0, null, 0, 4, 3, 16, new int[][]{ {0,0,1,2}, {1,0,1,2}, {2,0,1,2} }, new float[]{ .5f, .5f } ),
		COASTGUARD( 0, null, 0, 4, 3, 9, new int[][]{ {0,0,1,1}, {1,0,1,1}, {0,1,1,2}, {1,1,1,2}, {2,1,1,2} }, new float[]{ 1, .5f, .5f } ),
		RANGER( 0, null, 0, 6, 4, 52, new int[][]{ {0,0,2,2}, {0,2,1,2}, {1,2,1,2}, {2,2,1,2} }, new float[]{ 1, 1, .5f, .5f } ),
		BREACHER( 0, null, 0, 6, 4, 59, new int[][]{ {0,0,1,1}, {1,0,2,2}, {3,0,1,1}, {0,2,1,2}, {1,2,1,2}, {2,2,1,2}, {3,2,1,2} }, new float[]{ 0, 0, 0, 0 } ),
		BASTION( 0, null, 0, 6, 4, 82, new int[][]{ {0,0,2,1}, {2,0,2,1}, {0,1,1,2}, {1,1,1,2}, {2,1,1,2}, {3,1,1,2} }, new float[]{ 0, 0, 0 } );

		public final int level;
		public final Plate.Stuff stuff;
		public final int most;
		public final int takes;
		private final int h, worth;
		public final int[][] pockets;
		private final float[] shift;

		Kind( int level, Plate.Stuff stuff, int most, int takes, int h, int worth, int[][] pockets, float[] shift ){
			this.level = level;
			this.stuff = stuff;
			this.most = most;
			this.takes = takes;
			this.h = h;
			this.worth = worth;
			this.pockets = pockets == null ? new int[0][] : pockets;
			this.shift = shift == null ? new float[0] : shift;
		}

		public boolean carrier(){ return level == 0; }

		//cells of all its pockets
		public int room(){
			int n = 0;
			for (int[] p : pockets) n += p[2] * p[3];
			return n;
		}
	}

	//the two sides, as cells of its window
	private static final int BACK_X = 2, PLATE_ROWS = 2;
	public static final int COLS = 4;

	private Kind kind;
	private float front, back; //what is left of armour sewn in

	{
		stackable = false;
	}

	public Vest() {
		this( Kind.SLIT );
	}

	public Vest( Kind kind ) {
		set( kind );
		front = kind.most;
		back = most( true );
	}

	private void set( Kind kind ){
		this.kind = kind;
		image = ItemSpriteSheet.VESTS + kind.ordinal();
	}

	public Kind kind() { return kind; }

	//the plate in it, or null
	public Plate plate( boolean behind ){
		for (Item i : items) if (i instanceof Plate && i.gridX == (behind ? BACK_X : 0) && i.gridY == 0) return (Plate) i;
		return null;
	}

	public Vest with( Plate plate, boolean behind ){
		plate.gridX = behind ? BACK_X : 0;
		plate.gridY = 0;
		plate.gridRotated = false;
		items.add( plate );
		return this;
	}

	//(the back of the coral one is thinner, as in Tarkov: 44 and 40)
	public int most( boolean behind ){ return behind && kind == Kind.CORAL_C4 ? 40 : kind.most; }

	public float left( boolean behind ){ return behind ? back : front; }

	public Vest left( float left, boolean behind ){
		left = Math.max( 0, Math.min( most( behind ), left ) );
		if (behind) back = left;
		else        front = left;
		return this;
	}

	//its class on that side now, 0: nothing there
	public int level( boolean behind ){
		if (!kind.carrier()) return left( behind ) > 0 ? kind.level : 0;
		Plate p = plate( behind );
		return p == null || p.left() <= 0 ? 0 : p.kind().level;
	}

	//is there anything to open?
	public boolean opens(){ return shownRows() > 0; }

	//--- as an item

	@Override
	public boolean takesCells() { return true; }

	@Override
	public int gridW() { return 3; }

	@Override
	public int gridH() { return kind.h; }

	@Override
	public ItemGrade grade() {
		if (!kind.carrier()) return Plate.gradeOf( kind.level );
		return kind.takes < 6 ? ItemGrade.JANHEUN : kind == Kind.SLIT ? ItemGrade.JANYEONG : ItemGrade.JANGWANG;
	}

	@Override
	public int value() {
		float worth = kind.worth;
		if (!kind.carrier()) worth *= 0.4f + 0.6f * (front + back) / (kind.most + most( true ));
		for (Item i : items) worth += i.value();
		return Math.max( 1, Math.round( worth ) );
	}

	//the pips: what is left of the weaker of its sides
	@Override
	public int fillLevel() {
		if (!kind.carrier()) return Plate.pips( Math.min( front, back ), kind.most );
		int least = -1;
		for (boolean behind : new boolean[]{ false, true }){
			Plate p = plate( behind );
			if (p != null && (least < 0 || p.fillLevel() < least)) least = p.fillLevel();
		}
		return least;
	}

	//(with armour sewn in: both sides together)
	@Override
	public String status() {
		return kind.carrier() ? null : Messages.get( Plate.class, "value_left", (int) (Math.ceil( front ) + Math.ceil( back )), kind.most + most( true ) );
	}

	private String key() { return kind.name().toLowerCase( Locale.ENGLISH ); }

	@Override
	public String name() { return Messages.get( Vest.class, key() ); }

	@Override
	public String desc() { return Messages.get( Vest.class, key() + "_desc" ); }

	@Override
	public String kindName() { return Messages.get( Vest.class, kind.carrier() ? "kind_carrier" : "kind_armor" ); }

	@Override
	public String[][] stats() {
		ArrayList<String[]> all = new ArrayList<>();
		if (kind.carrier()){
			for (boolean behind : new boolean[]{ false, true }){
				Plate p = plate( behind );
				all.add( new String[]{ Messages.get( Vest.class, behind ? "back" : "front" ), p == null ? Messages.get( Vest.class, "empty" ) : Messages.titleCase( p.name() ) } );
			}
			all.add( new String[]{ Messages.get( Vest.class, "stat_takes" ), Messages.get( Vest.class, "value_takes", kind.takes ) } );
		} else {
			all.add( new String[]{ Messages.get( Plate.class, "stat_level" ), Messages.get( Plate.class, "value_level", kind.level ) } );
			all.add( new String[]{ Messages.get( Plate.class, "stat_stuff" ), Messages.get( Plate.class, kind.stuff.name().toLowerCase( Locale.ENGLISH ) ) } );
			all.add( new String[]{ Messages.get( Vest.class, "stat_front" ), Messages.get( Plate.class, "value_left", (int) Math.ceil( front ), kind.most ) } );
			all.add( new String[]{ Messages.get( Vest.class, "stat_back" ), Messages.get( Plate.class, "value_left", (int) Math.ceil( back ), most( true ) ) } );
		}
		if (kind.pockets.length > 0) all.add( new String[]{ Messages.get( Vest.class, "stat_pockets" ), Messages.get( Vest.class, "value_pockets", kind.room() ) } );
		return all.toArray( new String[0][] );
	}

	//what its window says under the two sides (WndGear, WndPackView)
	public String[][] sheetLines(){
		String[] first = kind.carrier() ? new String[]{ Messages.get( Vest.class, "stat_takes" ), Messages.get( Vest.class, "value_takes", kind.takes ) }
				: new String[]{ Messages.get( Plate.class, "stat_stuff" ), Messages.get( Plate.class, kind.stuff.name().toLowerCase( Locale.ENGLISH ) ) };
		return kind.pockets.length == 0 ? new String[][]{ first } : new String[][]{ first, { Messages.get( Vest.class, "stat_pockets" ), Messages.get( Vest.class, "value_pockets", kind.room() ) } };
	}

	@Override
	public Image gridIcon() {
		int i = kind.ordinal();
		return new Image( Assets.Sprites.ARMOR_INV, i % 6 * 62 + 1, i / 6 * 83 + 1, 60, kind.h * 21 - 3 );
	}

	//the small picture for its place in the equipment frame, which is as wide as two cells (Tarkov's measure)
	@Override
	public Image wornIcon() {
		int i = kind.ordinal();
		return new Image( Assets.Sprites.VESTS_WORN, i % 6 * 36, i / 6 * 46, 36, 46 );
	}

	@Override
	public boolean isSimilar( Item item ) {
		return super.isSimilar( item ) && ((Vest) item).kind == kind;
	}

	//--- what is in it. Nothing goes in by itself, only by being moved there (WndBag), or when there is no room anywhere else (Belongings.Backpack.intoVest)

	@Override
	public boolean canHold( Item item ) { return false; }

	@Override
	public void grabItems( Bag container ) {}

	@Override
	public List<Item> contents() { return items; }

	@Override
	public String containerName() { return name(); }

	private int top(){ return kind.carrier() ? PLATE_ROWS : 0; }

	//the row of its cells its pockets begin with. While it is worn they are in the inventory window, between his own pockets and the backpack
	public int pocketsFrom(){ return top(); }

	public boolean onBody = false;
	public int shownRows(){ return isEquipped( Dungeon.hero ) || onBody ? top() : packRows(); }

	@Override
	public int packCols() { return COLS; }

	@Override
	public int packRows() { return top() + kind.shift.length; }

	//which pocket a cell belongs to, -1: none
	private int pocketAt( int x, int y ){
		y -= top();
		for (int i = 0; i < kind.pockets.length; i++){
			int[] p = kind.pockets[i];
			if (x >= p[0] && x < p[0] + p[2] && y >= p[1] && y < p[1] + p[3]) return i;
		}
		return -1;
	}

	@Override
	public boolean isCell( int x, int y ) {
		return x >= 0 && x < COLS && y >= 0 && (y < top() || pocketAt( x, y ) >= 0);
	}

	@Override
	public float rowShift( int y ) {
		return y < top() || y - top() >= kind.shift.length ? 0 : kind.shift[y - top()];
	}

	//a little air between the plates and the pockets
	@Override
	public int gapAbove( int y ) { return top() > 0 && y == top() ? 5 : 0; }

	@Override
	public int[][] places() {
		int[][] all = new int[kind.pockets.length + (kind.carrier() ? 2 : 0)][];
		int n = 0;
		if (kind.carrier()){
			all[n++] = new int[]{ 0, 0, 2, 2 };
			all[n++] = new int[]{ BACK_X, 0, 2, 2 };
		}
		for (int[] p : kind.pockets) all[n++] = new int[]{ p[0], p[1] + top(), p[2], p[3] };
		return all;
	}

	@Override
	public String placeName( int place ) {
		return kind.carrier() && place < 2 ? Messages.get( Vest.class, place == 0 ? "front" : "back" ) : null;
	}

	//a plate over either half of the top goes into the place there
	@Override
	public int[] snap( Item item, int x, int y ) {
		if (!(item instanceof Plate) || !kind.carrier() || y > 1) return new int[]{ x, y };
		return new int[]{ x >= 1 ? BACK_X : 0, 0 };
	}

	//why this cannot go in at all, or null
	@Override
	public String refuses( Item item ) {
		if (item instanceof Plate){
			if (!kind.carrier()) return Messages.get( Vest.class, "no_plates", name() );
			if (((Plate) item).kind().level > kind.takes) return Messages.get( Vest.class, "too_high", name(), kind.takes );
		}
		return null;
	}

	@Override
	public boolean fitsInside( Item item, int x, int y, boolean rotated ) {
		if (item == this || item instanceof Rucksack || item instanceof Vest || !item.takesCells() || refuses( item ) != null) return false;
		int w = rotated ? item.gridH() : item.gridW();
		int h = rotated ? item.gridW() : item.gridH();
		if (x < 0 || y < 0 || x + w > COLS || y + h > packRows()) return false;
		if (item instanceof Plate){
			//only in its places, never in a pocket
			if (y != 0 || (x != 0 && x != BACK_X)) return false;
		} else {
			if (y < top()) return false;
			int pocket = pocketAt( x, y );
			for (int cx = x; cx < x + w; cx++) for (int cy = y; cy < y + h; cy++) if (pocket < 0 || pocketAt( cx, cy ) != pocket) return false;
		}
		for (Item i : items){
			if (i == item || i.gridX < 0) continue;
			if (x < i.gridX + i.gridWidth() && i.gridX < x + w && y < i.gridY + i.gridHeight() && i.gridY < y + h) return false;
		}
		return true;
	}

	//(plates: the front first, then the back)
	@Override
	public boolean findSpotInside( Item item, boolean apply ) {
		boolean[] turns = item.gridW() == item.gridH() ? new boolean[]{ false } : new boolean[]{ false, true };
		for (boolean turned : turns) for (int y = 0; y < packRows(); y++) for (int x = 0; x < COLS; x++){
			if (!fitsInside( item, x, y, turned )) continue;
			if (apply){
				item.gridX = x;
				item.gridY = y;
				item.gridRotated = turned;
			}
			return true;
		}
		return false;
	}


	@Override
	public boolean isEquipped( Hero hero ) {
		return hero != null && hero.belongings.vest == this;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.remove( AC_THROW );
		actions.remove( AC_OPEN );
		//(worn: a click on it shows the plates, and the pockets are in sight anyway)
		if (opens() && !isEquipped( hero )) actions.add( 0, AC_OPEN );
		actions.add( isEquipped( hero ) ? AC_UNEQUIP : AC_EQUIP );
		return actions;
	}

	@Override
	public String defaultAction() { return null; }

	@Override
	public boolean keepsBagOpen( String action ) {
		return action.equals( AC_OPEN ) || action.equals( AC_EQUIP ) || action.equals( AC_UNEQUIP );
	}

	@Override
	public String actionName( String action, Hero hero ) {
		if (action.equals( AC_EQUIP ) || action.equals( AC_UNEQUIP )) return Messages.get( Vest.class, "ac_" + action.toLowerCase( Locale.ENGLISH ) );
		if (action.equals( AC_OPEN )) return Messages.get( Rucksack.class, "ac_" + action.toLowerCase( Locale.ENGLISH ) );
		return super.actionName( action, hero );
	}

	@Override
	public void execute( Hero hero, String action ) {
		if (action.equals( AC_OPEN )){
			GameScene.cancel();
			WndBag.showPack( this );
		} else if (action.equals( AC_EQUIP )){
			Vest old = hero.belongings.vest;
			detachAll( hero.belongings.backpack );
			wear( hero, this );
			if (old != null && !old.collect( hero.belongings.backpack )) Dungeon.level.drop( old, hero.pos ).sprite.drop();
		} else if (action.equals( AC_UNEQUIP )){
			wear( hero, null );
			if (!collect( hero.belongings.backpack )) Dungeon.level.drop( this, hero.pos ).sprite.drop();
		} else {
			super.execute( hero, action );
		}
	}

	//sets what he wears (null: nothing); the vests themselves are moved by the caller
	public static void wear( Hero hero, Vest vest ){
		hero.belongings.vest = vest;
		if (vest != null){
			vest.owner = hero;
			vest.gridX = vest.gridY = -1;
			vest.gridRotated = false;
		}
		Sample.INSTANCE.play( Assets.Sounds.PICK_UP, 0.6f, vest != null ? 0.85f : 0.95f ); //his own
		GameScene.updateAvatar();
		updateQuickslot();
		WndBag.refreshSoon();
	}

	//as with a backpack: with none on, one picked up goes straight on
	@Override
	public boolean doPickUp( Hero hero, int pos ) {
		if (hero.belongings.vest == null){
			wear( hero, this );
			GameScene.pickUp( this, pos );
			GLog.i( Messages.get( Vest.class, "worn", name() ) );
			hero.spendAndNext( 0f );
			return true;
		}
		return super.doPickUp( hero, pos );
	}

	@Override
	public void doDrop( Hero hero ) {
		if (isEquipped( hero )) wear( hero, null );
		super.doDrop( hero );
	}

	private static final String KIND = "kind", FRONT = "front", BACK = "back";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( KIND, kind );
		bundle.put( FRONT, front );
		bundle.put( BACK, back );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		set( bundle.getEnum( KIND, Kind.class ) );
		front = bundle.getFloat( FRONT );
		back = bundle.getFloat( BACK );
	}
}
