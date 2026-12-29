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

package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Pixmap;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.SPDAction;
import com.shatteredpixel.shatteredpixeldungeon.items.CampStorage;
import com.shatteredpixel.shatteredpixeldungeon.items.Counter;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.LootChest;
import com.shatteredpixel.shatteredpixeldungeon.items.GridContainer;
import com.shatteredpixel.shatteredpixeldungeon.items.OpenBox;
import com.shatteredpixel.shatteredpixeldungeon.items.gear.Vest;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.InventorySlot;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.RightClickMenu;
import com.shatteredpixel.shatteredpixeldungeon.ui.GearSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.RimPatch;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.input.KeyBindings;
import com.watabou.input.KeyEvent;
import com.watabou.input.PointerEvent;
import com.watabou.input.ScrollEvent;
import com.watabou.glwrap.Texture;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.ScrollArea;
import com.watabou.noosa.SkinnedBlock;
import com.watabou.utils.GameMath;
import com.watabou.utils.Point;
import com.watabou.utils.PointF;

import java.util.ArrayList;

public class WndPackView extends Window implements GridPane {

	//where the player last moved each kind of window (null: next to the inventory window)
	private static Point savedPackOffset, savedChestOffset, savedStorageOffset;
	//(what is dealt with before somebody, and his store beside it: a pair of their own)
	private static Point savedCounterOffset, savedStoreOffset;

	final WndBag main;
	public final GridContainer bag;
	//a box standing on the map (a loot chest or the storage), not a backpack
	private final boolean isChest;
	private final boolean isStorage;
	private final boolean isCounter, byCounter;

	private final int slotWidth;
	private final int slotHeight;
	//where the grid begins: under the title, and under a vest's picture
	private final int gridTop;
	//between a vest's plates and its pockets: the class and what is left of either side; 0: no room for it
	private final int sides;
	private static final int HEAD = 52, SIDES = GearSheet.SIDE + 1;
	//rows of the grid that show
	private final int shownRows;

	final ArrayList<InventorySlot> slots = new ArrayList<>();

	//anchor, anchorWidth: offset and width of the window this one opens to the right of
	public WndPackView( WndBag main, GridContainer bag, int slotWidth, int slotHeight, Point anchor, int anchorWidth ){
		super( 0, 0, Chrome.get( Chrome.Type.ITEM_WINDOW ) );
		openSoftly();
		this.main = main;
		this.bag = bag;
		this.isChest = bag instanceof OpenBox;
		this.isStorage = bag instanceof CampStorage;
		this.isCounter = bag instanceof Counter;
		this.byCounter = isChest && !isCounter && WndBag.openChest instanceof Counter;
		if (isCounter){
			//(what he has scrolled to stays where it is although there are more rows above it now)
			int before = bag.packRows();
			((Counter) bag).settle();
			if (bag == lastScrolled && lastScroll > 0) lastScroll = Math.max( 0, lastScroll + (bag.packRows() - before) * (slotHeight + WndBag.SLOT_MARGIN) );
		}
		this.slotWidth = slotWidth;
		this.slotHeight = slotHeight;
		this.shownRows = bag instanceof Vest ? ((Vest) bag).shownRows() : bag.packRows();

		//a vest: its picture and words over the places, its button under them, as far as the screen has room
		final Vest vest = bag instanceof Vest ? (Vest) bag : null;
		final boolean worn = vest != null && vest.isEquipped( Dungeon.hero );
		final OpenBox deal = isChest && ((OpenBox) bag).action() != null ? (OpenBox) bag : null;
		final int buttons = deal != null ? 14 + GearSheet.FLAT_H : vest == null ? 0 : 3 + GearSheet.FLAT_H;
		int spare = 0;
		if (vest != null){
			spare = (int)PixelScene.uiCamera.height - chrome.marginVer() - WndBag.TITLE_HEIGHT - buttons - spanHeight( shownRows ) - 2;
			for (int y = 0; y < shownRows; y++) spare -= bag.gapAbove( y );
		}
		sides = vest != null && vest.kind().carrier() && spare >= SIDES ? SIDES : 0;
		final boolean head = vest != null && spare >= sides + HEAD;
		gridTop = WndBag.TITLE_HEIGHT + (head ? HEAD : 0);

		//clicks outside this window go on to the inventory window under it (which closes on them)
		blocker.active = false;

		int rows = shownRows;
		int fit = (PixelScene.uiCamera.height - SCREEN_SPARE) / (slotHeight + WndBag.SLOT_MARGIN);
		if (isCounter) rows = Math.min( rows, Math.max( 3, (int)(PixelScene.uiCamera.height - chrome.marginVer() - WndBag.TITLE_HEIGHT - buttons - 6) / (slotHeight + WndBag.SLOT_MARGIN) ) );
		else if (rows > MIN_ROWS && vest == null) rows = Math.min( rows, Math.max( MIN_ROWS, fit ) );
		viewHeight = rows == shownRows ? gridHeight() : spanHeight( rows );
		int w = Math.max( gridWidth() + (maxScroll() > 0 ? BAR_GAP + BAR_WIDTH : 0), 60 );
		int h = gridTop + viewHeight + buttons;
		resize( w, h );

		//the whole window swallows presses that hit nothing else, so they never reach what is behind it
		add( new PointerArea( chrome.x, chrome.y, chrome.width, chrome.height ) );
		//dragging the title bar moves the window
		add( new WndBag.WindowMover( this, 0, 0, w, WndBag.TITLE_HEIGHT, new Runnable() {
			@Override
			public void run() {
				if (isCounter)    savedCounterOffset = getOffset();
				else if (byCounter) savedStoreOffset = getOffset();
				else if (isStorage) savedStorageOffset = getOffset();
				else if (isChest) savedChestOffset = getOffset();
				else              savedPackOffset = getOffset();
			}
		} ) );

		RimPatch.titleStrip( this, 0, w );
		WndBag.placeTitleName( this, Messages.titleCase( bag.containerName() ), 0, w - (vest != null && !head ? 30 : 10) );
		if (head){
			GearSheet.box( this, 0, WndBag.TITLE_HEIGHT, 40, HEAD - 3, GearSheet.STAGE_EDGE, GearSheet.STAGE );
			GearSheet.middle( this, vest.wornIcon(), 0, WndBag.TITLE_HEIGHT, 40, HEAD - 3 );
			float y = WndBag.TITLE_HEIGHT + 1;
			RimPatch.label( this, vest.kindName(), 44, y, RimPatch.TEXT );
			for (String[] s : vest.sheetLines()){
				RenderedTextBlock t = RimPatch.label( this, s[0], 44, y += 11, RimPatch.LABEL );
				t.maxWidth( w - 44 );
				RimPatch.label( this, s[1], 44, y = t.bottom() + 1, RimPatch.TEXT );
			}
		}
		if (deal != null){
			RenderedTextBlock t = RimPatch.label( this, deal.note(), 0, 0, RimPatch.TEXT );
			t.setPos( 0, gridTop + viewHeight + 3 );
			PixelScene.align( t );
			GearSheet.Flat b = new GearSheet.Flat( deal.action(), deal.ready(), new Runnable() {
				@Override
				public void run() { deal.act(); }
			} );
			b.setRect( 0, h - GearSheet.FLAT_H, w, GearSheet.FLAT_H );
			add( b );
		} else if (buttons > 0){
			final String action = worn ? Vest.AC_UNEQUIP : Vest.AC_EQUIP;
			GearSheet.Flat b = new GearSheet.Flat( vest.actionName( action, Dungeon.hero ), !worn, new Runnable() {
				@Override
				public void run() {
					com.shatteredpixel.shatteredpixeldungeon.items.InBox.keep();
					if (Dungeon.hero.isAlive() && com.shatteredpixel.shatteredpixeldungeon.items.InBox.atHand( vest )) vest.execute( Dungeon.hero, action );
				}
			} );
			b.setRect( 0, h - GearSheet.FLAT_H, w, GearSheet.FLAT_H );
			add( b );
		}
		//no room for the picture: what it is is reached from here
		if (vest != null && !head){
			final RenderedTextBlock about = RimPatch.label( this, Messages.get( WndPackView.class, "about" ), 0, 0, RimPatch.LABEL );
			about.setPos( w - 12 - about.width(), -3 + (12 - about.height()) / 2f );
			PixelScene.align( about );
			add( new PointerArea( about.left() - 2, -3, about.width() + 4, 12 ){
				@Override
				protected void onClick( PointerEvent event ) {
					Game.scene().addToFront( WndInfoItem.about( vest ) );
				}
			} );
		}
		WndBag.placeClose( this, w );

		//the cells are drawn through their own camera, which shows the part of the grid scrolled to. A point of the
		// grid has the same coordinates as in this window, plus what is scrolled (see toGrid)
		grid = new Group();
		grid.camera = new Camera( 0, 0, gridWidth(), viewHeight, camera.zoom );
		Camera.add( grid.camera );
		add( grid );

		//one slot per item covering the cells it takes, then the empty cells in between
		boolean[][] taken = new boolean[bag.packCols()][bag.packRows()];
		for (Item item : bag.contents().toArray( new Item[0] )){
			if (item.gridY >= shownRows) continue;
			if (item.gridX < 0 || !bag.fitsInside( item, item.gridX, item.gridY, item.gridRotated )){
				//no valid cell (e.g. an older save): first free one, or it stays hidden until there is room
				if (!bag.findSpotInside( item, true )) continue;
			}
			//(a gun in its place on a body: as in one of the hero's own)
			int whole = filledBy( item );
			if (whole != -1){
				int[] p = bag.places()[whole];
				InventorySlot slot = placeSlot( item, cellLeft( p[0], p[1] ), cellTop( p[1] ), spanWidth( p[2] ), spanHeight( p[3] ) );
				slot.showWorn( bag.placeName( whole ), null, false );
				slots.add( slot );
				for (int x = p[0]; x < p[0] + p[2]; x++) for (int y = p[1]; y < p[1] + p[3]; y++) taken[x][y] = true;
				continue;
			}
			InventorySlot slot = placeSlot( item, cellLeft( item.gridX, item.gridY ), cellTop( item.gridY ),
					spanWidth( item.gridWidth() ), spanHeight( item.gridHeight() ) );
			if (vest != null && item instanceof com.shatteredpixel.shatteredpixeldungeon.items.gear.Plate && item.gridY == 0 && vest.kind().carrier()) slot.showInVest( sides == 0 );
			else slot.showGridIcon();
			if (WndBag.openChest instanceof com.shatteredpixel.shatteredpixeldungeon.items.Trade) slot.price( ((com.shatteredpixel.shatteredpixeldungeon.items.Trade) WndBag.openChest).price( item ) );
			slots.add( slot );
			for (int x = item.gridX; x < item.gridX + item.gridWidth(); x++){
				for (int y = item.gridY; y < item.gridY + item.gridHeight(); y++) taken[x][y] = true;
			}
		}
		if (sides > 0) for (boolean behind : new boolean[]{ false, true }){
			if (vest.plate( behind ) == null) continue; //(its place says so)
			GearSheet.side( grid, vest, behind, cellLeft( behind ? 2 : 0, 0 ) + (behind ? 1 : 0), cellTop( 1 ) + slotHeight + 3, spanWidth( 2 ) - 2 );
		}
		for (int y = 0; y < shownRows; y++) if (bag.header( y ) != null){
			RenderedTextBlock t = RimPatch.label( grid, bag.header( y ), 0, 0, RimPatch.LABEL );
			t.setPos( cellLeft( 0 ), cellTop( y ) - 2 - t.height() );
			PixelScene.align( t );
		}
		if (bag.places() != null) drawPlaces( this, grid, 0, shownRows, taken, slotWidth, slotHeight );
		//neighbouring empty cells of a row are one tiled picture: the storage has hundreds of them
		else for (int y = 0; y < bag.packRows(); y++){
			for (int x = 0; x < bag.packCols(); x++){
				int from = x;
				while (x < bag.packCols() && !taken[x][y]) x++;
				if (x == from) continue;
				Image cells = emptyCells( x - from, slotWidth, slotHeight );
				cells.x = cellLeft( from );
				cells.y = cellTop( y );
				grid.add( cells );
			}
		}

		if (maxScroll() > 0) addScrolling( w );
		scroll = bag == lastScrolled ? GameMath.gate( 0, lastScroll, maxScroll() ) : 0;
		scrollGoal = scroll;

		//presses here can start drags (handled by the inventory window); added last so it sees them first,
		// and it never swallows them
		add( new PointerArea( chrome.x, chrome.y, chrome.width, chrome.height ){
			{
				blockLevel = NEVER_BLOCK;
			}
			@Override
			protected void onPointerDown( PointerEvent event ) {
				WndPackView.this.main.dragPressed( event, WndPackView.this );
			}
			@Override
			protected void onDrag( PointerEvent event ) {
				WndPackView.this.main.dragMoved( event );
			}
			@Override
			protected void onPointerUp( PointerEvent event ) {
				WndPackView.this.main.dragReleased( event );
			}
		} );

		//to the right of the anchor window, unless the player moved this kind of window somewhere before
		Point saved = isCounter ? savedCounterOffset : byCounter ? savedStoreOffset : isStorage ? savedStorageOffset : isChest ? savedChestOffset : savedPackOffset;
		if (saved != null){
			offset( saved );
		} else {
			offset( anchor.x + (anchorWidth + (int)chrome.width) / 2 + 2, anchor.y );
			//the storage stands level with the inventory at the top
			if (isStorage) offset( getOffset().x, getOffset().y + Math.round( (main.camera.y - camera.y) / camera.zoom ) );
		}
		boundOffsetWithMargin( 2 );
		placeGridCamera();
	}

	//the places of a vest: the two for plates, named while empty, and its pockets, each with a frame of its own
	private static final int PLACE_EDGE = 0xFF6E7578;

	//the thin frame round a pocket whose cells are here
	static void frame( Group grid, int left, int top, int w, int h ){
		RimPatch.block( grid, left - 1, top - 1, w + 2, 1, PLACE_EDGE );
		RimPatch.block( grid, left - 1, top + h, w + 2, 1, PLACE_EDGE );
		RimPatch.block( grid, left - 1, top - 1, 1, h + 2, PLACE_EDGE );
		RimPatch.block( grid, left + w, top - 1, 1, h + 2, PLACE_EDGE );
	}

	//(those in the rows from `from` up to `end`)
	static void drawPlaces( GridPane pane, Group grid, int from, int end, boolean[][] taken, int slotWidth, int slotHeight ){
		GridContainer bag = pane.box();
		int[][] places = bag.places();
		for (int i = 0; i < places.length; i++){
			int[] p = places[i];
			if (p[1] < from || p[1] >= end) continue;
			int left = pane.cellLeft( p[0], p[1] ), top = pane.cellTop( p[1] ), w = pane.spanWidth( p[2] ), h = pane.spanHeight( p[3] );
			frame( grid, left, top, w, h );
			String name = bag.placeName( i );
			if (name != null){
				if (taken[p[0]][p[1]]) continue;
				Image outline = bag.placeOutline( i );
				if (outline != null){
					//as an empty place of the hero's own
					InventorySlot slot = new InventorySlot( new WndBag.Placeholder( com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet.SOMETHING ) );
					slot.setRect( left, top, w, h );
					grid.add( slot );
					slot.showWorn( name, outline, false );
					continue;
				}
				RimPatch.block( grid, left, top, w, h, InventorySlot.EMPTY_BG );
				RenderedTextBlock t = RimPatch.label( grid, name, 0, 0, RimPatch.LABEL );
				t.setPos( left + (w - t.width()) / 2f, top + (h - t.height()) / 2f );
				PixelScene.align( t );
				continue;
			}
			for (int y = p[1]; y < p[1] + p[3]; y++) for (int x = p[0]; x < p[0] + p[2]; x++){
				if (taken[x][y]) continue;
				Image cell = emptyCells( 1, slotWidth, slotHeight );
				cell.x = pane.cellLeft( x, y );
				cell.y = pane.cellTop( y );
				grid.add( cell );
			}
		}
	}

	//the place it fills all of (GridContainer.filled), or -1
	private int filledBy( Item item ){
		int[][] places = bag.places();
		if (places != null) for (int i = 0; i < places.length; i++){
			if (bag.filled( i ) && item.gridX == places[i][0] && item.gridY == places[i][1]) return i;
		}
		return -1;
	}

	private InventorySlot placeSlot( final Item item, int x, int y, int w, int h ){
		InventorySlot slot = new InventorySlot( item ){
			@Override
			protected void onClick() {
				if (item != null && item.hidden()){
					if (bag instanceof LootChest && Dungeon.hero.resumeSearch( (LootChest) bag )) return;
					if (WndBag.openChest instanceof LootChest && ((LootChest) WndBag.openChest).packIs( bag ) && Dungeon.hero.resumeSearch( (LootChest) WndBag.openChest )) return;
					Game.scene().addToFront( new WndMessage( Messages.get( WndPackView.class, "unknown" ) ) );
					return;
				}
				//with the quick move key held, it goes straight to the other side
				if (WndBag.quickMoveHeld()){
					main.quickMove( item, WndPackView.this );
					return;
				}
				if (isCounter){
					main.look( item );
					return;
				}
				//a backpack lying in the chest opens (or closes) its window, next to the chest's
				if (bag instanceof LootChest) ((LootChest) bag).openPack( item );
				if ((isChest || item instanceof Vest || item instanceof com.shatteredpixel.shatteredpixeldungeon.items.gear.Rucksack) && WndBag.boxOf( item ) != null){
					WndBag.openPack = (WndBag.openPack == item) ? null : WndBag.boxOf( item );
					return;
				}
				main.look( item );
			}

			@Override
			protected void onRightClick() {
				if (item != null && item.hidden()){
					onClick();
					return;
				}
				if (item == null || isCounter || item.actions( Dungeon.hero ).isEmpty()){
					if (item != null) main.look( item );
					return;
				}
				RightClickMenu r = new RightClickMenu( item ){
					@Override
					public void onSelect( int index ) {
						if (!item.keepsBagOpen( action( index ) )) main.hide();
					}
				};
				WndPackView.this.addToFront( r );
				r.camera = WndPackView.this.camera;
				PointF mousePos = PointerEvent.currentHoverPos();
				mousePos = WndPackView.this.camera.screenToCamera( (int)mousePos.x, (int)mousePos.y );
				r.setPos( mousePos.x - 3, mousePos.y - 3 );
			}

			@Override
			protected boolean onLongClick() {
				return false;
			}
		};
		slot.setRect( x, y, w, h );
		grid.add( slot );
		return slot;
	}

	//width of the window of a box that scrolls, without its frame
	static int widthOf( GridContainer bag, int slotWidth ){
		return bag.packCols() * (slotWidth + WndBag.SLOT_MARGIN) - WndBag.SLOT_MARGIN + BAR_GAP + BAR_WIDTH;
	}

	int chromeWidth(){
		return (int)chrome.width;
	}

	//has the player put this kind of window somewhere?
	static boolean wasMoved( GridContainer bag ){
		return (bag instanceof Counter ? savedCounterOffset : bag instanceof CampStorage ? savedStorageOffset : bag instanceof OpenBox ? savedChestOffset : savedPackOffset) != null;
	}

	//the cells have a camera of their own, which goes along
	@Override
	protected void nudge( int screenPixels ) {
		super.nudge( screenPixels );
		if (screenPixels != 0) grid.camera.nudge( screenPixels );
	}

	public GridContainer box(){ return bag; }
	public java.util.List<InventorySlot> slots(){ return slots; }

	//--- grid geometry, in this window's coordinates (used by WndBag's drag code) ---

	//(framed places: a pixel of air round them for the frames)
	private int rim(){ return bag.places() == null ? 0 : 1; }
	int cellLeft( int cx ){ return rim() + cx * (slotWidth + WndBag.SLOT_MARGIN); }
	public int cellLeft( int cx, int cy ){ return cellLeft( cx ) + Math.round( bag.rowShift( cy ) * (slotWidth + WndBag.SLOT_MARGIN) ); }
	public int cellTop( int cy ){
		int gaps = 0;
		for (int y = 0; y <= cy; y++) gaps += bag.gapAbove( y );
		if (cy > 1) gaps += sides;
		return gridTop + rim() + cy * (slotHeight + WndBag.SLOT_MARGIN) + gaps;
	}

	//the cell for this item with its corner here (coordinates of the grid)
	public Point cellAt( Item item, float x, float y ){
		int cy = Math.round( (y - gridTop) / (slotHeight + WndBag.SLOT_MARGIN) );
		if (bag.places() != null){
			int best = 0;
			for (int r = 1; r < shownRows; r++) if (Math.abs( cellTop( r ) - y ) < Math.abs( cellTop( best ) - y )) best = r;
			cy = best;
		}
		int cx = Math.round( (x - cellLeft( 0, cy )) / (slotWidth + WndBag.SLOT_MARGIN) );
		int[] to = bag.snap( item, cx, cy );
		return new Point( to[0], to[1] );
	}
	public int spanWidth( int cells ){ return cells * slotWidth + (cells - 1) * WndBag.SLOT_MARGIN; }
	public int spanHeight( int cells ){ return cells * slotHeight + (cells - 1) * WndBag.SLOT_MARGIN; }
	private int gridWidth(){ return spanWidth( bag.packCols() ) + 2 * rim(); }
	private int gridHeight(){ return cellTop( shownRows - 1 ) + slotHeight + rim() - gridTop + (shownRows == 2 ? sides : 0); }

	//is the point (this window's coordinates) over the grid?
	boolean overGrid( PointF p ){
		return p.x >= -WndBag.SLOT_MARGIN && p.x < gridWidth() + WndBag.SLOT_MARGIN
				&& p.y >= gridTop - WndBag.SLOT_MARGIN && p.y < gridTop + viewHeight + WndBag.SLOT_MARGIN;
	}

	//a point of this window, in the coordinates of the grid (cellLeft, cellTop, the slots)
	PointF toGrid( PointF p ){
		return new PointF( p.x, p.y + scroll );
	}

	//is the point (this window's coordinates) anywhere on the window?
	boolean overWindow( PointF p ){
		return p.x >= chrome.x && p.x < chrome.x + chrome.width && p.y >= chrome.y && p.y < chrome.y + chrome.height;
	}

	//--- scrolling, for a box with more rows than the screen has room for ---

	private static final int SCREEN_SPARE = 66; //of the screen's height, left free around the grid: frame, title, toolbar
	private static final int MIN_ROWS  = 6;
	private static final int BAR_GAP   = 2, BAR_WIDTH = 5;
	private static final int WHEEL_ROWS = 2;    //per notch of the wheel
	private static final int EDGE = 9;          //an item held this near the top or bottom scrolls the grid...
	private static final float EDGE_SPEED = 130; //...by this many pixels a second

	private final Group grid;
	private final int viewHeight;    //height of the part of the grid that shows
	private float scroll, scrollGoal; //pixels scrolled now, and where the wheel wants it
	private ColorBlock thumb, thumbLight, thumbDark;

	//a window is rebuilt whenever something moves; it goes on where the old one was
	private static GridContainer lastScrolled;
	private static float lastScroll;

	private int maxScroll(){
		return Math.max( 0, gridHeight() - viewHeight );
	}

	private void addScrolling( int w ){
		add( new ScrollArea( chrome.x, chrome.y, chrome.width, chrome.height ){
			{
				blockLevel = NEVER_BLOCK;
			}
			@Override
			protected void onScroll( ScrollEvent event ) {
				scrollGoal = GameMath.gate( 0, scrollGoal + event.amount * WHEEL_ROWS * (slotHeight + WndBag.SLOT_MARGIN), maxScroll() );
			}
		} );

		final int x = w - BAR_WIDTH;
		ColorBlock track = new ColorBlock( BAR_WIDTH, viewHeight, 0xC00B0C0C );
		track.x = x;
		track.y = gridTop;
		add( track );
		thumb = new ColorBlock( BAR_WIDTH - 2, thumbHeight(), 0xFF5F6466 );
		thumbLight = new ColorBlock( BAR_WIDTH - 2, 1, 0xFF5F6466 );
		thumbDark  = new ColorBlock( BAR_WIDTH - 2, 1, 0xFF5F6466 );
		thumb.x = thumbLight.x = thumbDark.x = x + 1;
		add( thumb );
		add( thumbLight );
		add( thumbDark );

		//the bar can be dragged, and pressing beside the thumb brings it there
		add( new PointerArea( x - 1, gridTop, BAR_WIDTH + 2, viewHeight ){
			private float held;
			@Override
			protected void onPointerDown( PointerEvent event ) {
				float y = at( event );
				held = y >= thumb.y && y < thumb.y + thumbHeight() ? y - thumb.y : thumbHeight() / 2f;
				follow( y );
			}
			@Override
			protected void onDrag( PointerEvent event ) {
				follow( at( event ) );
			}
			private float at( PointerEvent event ){
				return WndPackView.this.camera.screenToCamera( (int)event.current.x, (int)event.current.y ).y;
			}
			private void follow( float y ){
				float room = viewHeight - 2 - thumbHeight();
				scroll = scrollGoal = GameMath.gate( 0, (y - held - gridTop - 1) / room * maxScroll(), maxScroll() );
			}
		} );
	}

	private int thumbHeight(){
		return Math.max( 12, (viewHeight - 2) * viewHeight / gridHeight() );
	}

	//puts the grid's camera where this window is, showing the part scrolled to (whole pixels, so cells stay sharp)
	private void placeGridCamera(){
		Point p = camera.cameraToScreen( 0, gridTop );
		grid.camera.x = p.x;
		grid.camera.y = p.y;
		grid.camera.scroll.set( 0, gridTop + Math.round( scroll ) );
		if (thumb != null){
			thumb.y = thumbLight.y = gridTop + 1
					+ Math.round( (viewHeight - 2 - thumbHeight()) * scroll / maxScroll() );
			thumbDark.y = thumb.y + thumbHeight() - 1;
		}
		lastScrolled = bag;
		lastScroll = scroll;
	}

	@Override
	public void offset( int xOffset, int yOffset ) {
		super.offset( xOffset, yOffset );
		if (grid != null) placeGridCamera();
	}

	//the thing being searched for comes into view, once for each: after that he may scroll as he likes
	private Item looksFor = null;

	private void showSearched(){
		Item now = bag instanceof LootChest ? ((LootChest) bag).searching() : null;
		if (now == looksFor) return;
		looksFor = now;
		if (now == null || now.gridX < 0) return;
		int top = cellTop( now.gridY ) - gridTop - 2, end = cellTop( now.gridY ) - gridTop + spanHeight( now.gridHeight() ) + 2;
		if (end > scrollGoal + viewHeight) scrollGoal = end - viewHeight;
		if (top < scrollGoal) scrollGoal = top;
		scrollGoal = GameMath.gate( 0, scrollGoal, maxScroll() );
	}

	@Override
	public synchronized void update() {
		super.update();
		if (maxScroll() > 0){
			showSearched();
			PointF held = main.dragPoint( this );
			if (held != null && overGrid( held )){
				//an item held at the edge of the grid brings up the rows beyond it
				float before = scroll;
				if (held.y < gridTop + EDGE)                   scroll -= EDGE_SPEED * Game.elapsed;
				else if (held.y >= gridTop + viewHeight - EDGE) scroll += EDGE_SPEED * Game.elapsed;
				scroll = GameMath.gate( 0, scroll, maxScroll() );
				if (scroll != before) scrollGoal = scroll;
			}
			if (scroll != scrollGoal){
				float left = scrollGoal - scroll;
				scroll = Math.abs( left ) < 1 ? scrollGoal : scroll + left * Math.min( 1, 18 * Game.elapsed );
			}
			if (Math.round( scroll ) + gridTop != grid.camera.scroll.y){
				placeGridCamera();
				//the item being dragged now lies over other cells
				main.dragAgain();
			}
		}
	}

	@Override
	public void destroy() {
		super.destroy();
		Camera.remove( grid.camera );
	}

	//markers of the drag code go between the cells, so they scroll along
	void addToGrid( ColorBlock marker ){
		grid.add( marker );
	}

	//empty cells side by side: the picture of one and its gap, repeated
	static Image emptyCells( int count, int slotWidth, int slotHeight ){
		int w = slotWidth + WndBag.SLOT_MARGIN, h = slotHeight + WndBag.SLOT_MARGIN;
		SmartTexture tx = TextureCache.create( "empty_cell:" + w + "x" + h, w, h );
		Pixmap p = tx.bitmap;
		p.setBlending( Pixmap.Blending.None );
		p.setColor( 0 );
		p.fill();
		for (int y = 0; y < slotHeight; y++){
			for (int x = 0; x < slotWidth; x++){
				int color = y == 0 || x == 0 || y == slotHeight - 1 || x == slotWidth - 1 ? InventorySlot.EMPTY_EDGE : InventorySlot.EMPTY_BG;
				p.drawPixel( x, y, (color << 8) | (color >>> 24) );
			}
		}
		tx.filter( Texture.NEAREST, Texture.NEAREST );
		return new SkinnedBlock( count * w - WndBag.SLOT_MARGIN, slotHeight, tx );
	}

	@Override
	public boolean onSignal( KeyEvent event ) {
		//R turns the item being dragged, wherever the drag started
		if (main.dragging() && event.code == Input.Keys.R){
			if (event.pressed) main.rotateDrag();
			return true;
		}
		if (event.pressed && KeyBindings.getActionForKey( event ) == SPDAction.INVENTORY){
			main.onBackPressed();
			return true;
		}
		return super.onSignal( event );
	}

	//closing: WndBag sees that nothing is open here any more and hides this window
	@Override
	public void onBackPressed() {
		if (isChest) WndBag.openChest = null;
		else         WndBag.openPack = null;
	}
}
