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


import com.shatteredpixel.shatteredpixeldungeon.items.GridContainer;
import com.shatteredpixel.shatteredpixeldungeon.items.CampStorage;
import com.shatteredpixel.shatteredpixeldungeon.items.OpenBox;
import com.shatteredpixel.shatteredpixeldungeon.items.LootChest;
import com.shatteredpixel.shatteredpixeldungeon.items.gear.Rucksack;
import com.shatteredpixel.shatteredpixeldungeon.items.gear.Vest;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.Ammo;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.InnerGun;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.Magazine;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.MagGun;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.TestHeadset;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Group;
import com.watabou.noosa.ScrollArea;
import com.watabou.input.ScrollEvent;
import com.watabou.utils.GameMath;
import com.watabou.noosa.ColorBlock;
import com.watabou.gltextures.TextureCache;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDAction;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Counter;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Silver;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.MagicalHolster;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.PotionBandolier;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.ScrollHolder;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.VelvetPouch;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.InventorySlot;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.RightClickMenu;
import com.shatteredpixel.shatteredpixeldungeon.ui.RimPatch;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.input.GameAction;
import com.watabou.input.KeyBindings;
import com.watabou.input.KeyEvent;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.PointF;

public class WndBag extends WndTabbed {
	
	//only one bag window can appear at a time
	public static Window INSTANCE;

	protected static final int COLS_P   = 5;
	protected static final int COLS_L   = 5;
	
	protected static int SLOT_WIDTH_P   = 28;
	protected static int SLOT_WIDTH_L   = 28;

	protected static int SLOT_HEIGHT_P	= 28;
	protected static int SLOT_HEIGHT_L	= 28;

	//Extract Pixel Dungeon: cell size of the inventory grids (equipment, pockets, backpack, chest and carried-backpack
	// windows), smaller than SPD's 28 so the windows stay small as backpacks get bigger. Item pictures are
	// not scaled: they are drawn at their own pixel size in the middle of their cells.
	protected static final int GRID_SLOT = 20;

	protected static final int SLOT_MARGIN	= 1;
	
	//Extract Pixel Dungeon: the title strip lies mostly in the frame's margin (RimPatch.titleStrip); the insides begin under it
	protected static final int TITLE_HEIGHT	= 13;

	//Extract Pixel Dungeon: equipment sits in its own row above the 5x5 bag grid, with a gap between them
	protected static final int EQUIP_GAP	= 4;
	
	private ItemSelector selector;

	private int nCols;
	private int nRows;

	private int slotWidth;
	private int slotHeight;

	protected int count;
	protected int col;
	protected int row;
	
	private static Bag lastBag;

	public WndBag( Bag bag ) {
		this(bag, null);
	}

	public WndBag( Bag bag, ItemSelector selector ) {

		super( Chrome.Type.ITEM_WINDOW );

		//taking the place of another bag window is not opening one: no fading out and in
		boolean before = instant;
		if( INSTANCE != null ){
			instant = true;
			INSTANCE.hide();
		}
		openSoftly();
		instant = before;
		INSTANCE = this;

		this.selector = selector;

		lastBag = bag;

		slotWidth = PixelScene.landscape() ? SLOT_WIDTH_L : SLOT_WIDTH_P;
		slotHeight = PixelScene.landscape() ? SLOT_HEIGHT_L : SLOT_HEIGHT_P;

		int windowWidth, windowHeight;
		if (bag == Dungeon.hero.belongings.backpack){
			slotWidth = slotHeight = GRID_SLOT;
			measureGear();
			nCols = Belongings.Backpack.POCKET_COLS;
			nRows = 1 + packRows();
			windowWidth = carriedWidth();
			windowHeight = carriedHeight();
			placeFrames( windowWidth, windowHeight );
		} else {
			//other bags: SPD's layout, equipment row on top and the bag's slots below it
			nCols = PixelScene.landscape() ? COLS_L : COLS_P;
			nRows = 1 + (int)Math.ceil(25/(float)nCols);
			windowWidth = slotWidth * nCols + SLOT_MARGIN * (nCols - 1);
			windowHeight = TITLE_HEIGHT + slotHeight * nRows + SLOT_MARGIN * (nRows - 1) + EQUIP_GAP;
		}

		if (PixelScene.landscape()){
			while (slotHeight >= 24 && (windowHeight + 20 + chrome.marginTop()) > PixelScene.uiCamera.height){
				slotHeight--;
				windowHeight -= nRows;
			}
		} else {
			while (slotWidth >= 26 && (windowWidth + chrome.marginHor()) > PixelScene.uiCamera.width){
				slotWidth--;
				windowWidth -= nCols;
			}
		}
		if (bag == Dungeon.hero.belongings.backpack){
			placeTitleText( Messages.get( WndBag.class, "equipment" ), 0, gearWidth );
			RenderedTextBlock strong = RimPatch.label( this, Messages.get( WndBag.class, "strength", com.shatteredpixel.shatteredpixeldungeon.actors.hero.Strength.level(), com.shatteredpixel.shatteredpixeldungeon.actors.hero.Agility.level() ), 0, 0, RimPatch.LABEL );
			strong.setPos( gearWidth - strong.width() - 3, -3 + (12 - strong.height()) / 2f );
			PixelScene.align( strong );
			placeTitle( bag, belongingsLeft(), windowWidth );
		} else {
			placeTitle( bag, 0, windowWidth );
		}

		if (bag == Dungeon.hero.belongings.backpack) openCarried( windowWidth, windowHeight );
		placeItems( bag );
		slotsIn = this;

		resize( windowWidth, windowHeight );
		addDrag( windowWidth, windowHeight );
		placeClose( this, windowWidth );

		int i = 1;
		if (hasTabs()) for (Bag b : Dungeon.hero.belongings.getBags()) {
			if (b != null) {
				BagTab tab = new BagTab( b, i++ );
				add( tab );
				tab.select( b == bag );
				if  (b == bag){
					selected = tab;
				}
			}
		}

		layoutTabs();

		//Extract Pixel Dungeon: the carried-items window opens where it was last moved to
		if (gridPack != null && savedOffset != null){
			offset( savedOffset );
			boundOffsetWithMargin( 2 );
		}
		placeCarried();
	}

	public ItemSelector getSelector() {
		return selector;
	}

	public static WndBag lastBag(ItemSelector selector ) {
		
		if (lastBag != null && Dungeon.hero.belongings.backpack.contains( lastBag )) {
			
			return new WndBag( lastBag, selector );
			
		} else {
			
			return new WndBag( Dungeon.hero.belongings.backpack, selector );
			
		}
	}

	public static WndBag getBag( ItemSelector selector ) {
		if (selector.preferredBag() == Belongings.Backpack.class){
			return new WndBag( Dungeon.hero.belongings.backpack, selector );

		} else if (selector.preferredBag() != null){
			Bag bag = Dungeon.hero.belongings.getItem( selector.preferredBag() );
			if (bag != null)    return new WndBag( bag, selector );
			//if a specific preferred bag isn't present, then the relevant items will be in backpack
			else                return new WndBag( Dungeon.hero.belongings.backpack, selector );
		}

		return lastBag( selector );
	}
	
	//Extract Pixel Dungeon: the two frames, drawn instead of the window's own, which still says where the window is
	private void placeFrames( int width, int height ){
		chrome.visible = false;
		int[][] insides = { { 0, gearWidth, height }, { belongingsLeft(), width, height } };
		for (int[] inside : insides){
			RimPatch frame = RimPatch.itemWindow();
			frame.x = inside[0] - frame.marginLeft();
			frame.y = -frame.marginTop();
			frame.size( inside[1] - inside[0] + frame.marginHor(), inside[2] + frame.marginVer() );
			add( frame );
		}
	}

	//a frame's title on its strip
	private void placeTitleText( String title, int left, int right ){
		RimPatch.titleStrip( this, left, right );
		placeTitleName( this, title, left, right - 1 );
	}

	static void placeTitleName( Window w, String title, int left, float right ){
		RenderedTextBlock t = RimPatch.label( w, title, 0, 0, RimPatch.TEXT );
		t.maxWidth( (int)(right - left) );
		t.setPos( left + 1, -3 + (12 - t.height()) / 2f );
		PixelScene.align( t );
	}

	//the cross at the right end of a title strip
	static void placeClose( final Window w, int right ){
		placeClose( w, right - 9, -3 );
	}

	static void placeClose( final Window w, int x, int y ){
		IconButton close = new IconButton( RimPatch.closeSign() ){
			@Override
			protected void onClick() {
				w.onBackPressed();
			}
		};
		close.setRect( x, y, 12, 12 );
		w.add( close );
	}

	//left, width: where the frame's inside begins and ends
	protected void placeTitle( Bag bag, int left, int width ){

		RimPatch.titleStrip( this, left, width );

		//SPD's gold, only if he has any, left of the cross
		float titleRight = width - 11;
		if (Dungeon.gold > 0) {
			Image gold = Icons.get(Icons.COIN_SML);
			gold.x = titleRight - gold.width();
			gold.y = -3 + (12 - gold.height()) / 2f;
			PixelScene.align(gold);
			add(gold);

			BitmapText amt = new BitmapText(Integer.toString(Dungeon.gold), PixelScene.pixelFont);
			amt.hardlight(TITLE_COLOR);
			amt.measure();
			amt.x = gold.x - amt.width() - 1;
			amt.y = -3 + (12 - amt.baseLine()) / 2f;
			PixelScene.align(amt);
			add(amt);
			titleRight = amt.x - 2;
		}

		String title = selector != null ? selector.textPrompt() : null;
		if (title == null && bag == Dungeon.hero.belongings.backpack) title = Messages.get(WndBag.class, "inventory");
		//Extract Pixel Dungeon: what he carries, and up to what weight he stays as quick as he is
		if (bag == Dungeon.hero.belongings.backpack && selector == null){
			loadText = RimPatch.label( this, "", 0, 0, RimPatch.TEXT );
			loadRight = titleRight;
			showLoad();
			titleRight = loadText.left() - 3;
		}
		placeTitleName( this, Messages.titleCase( title != null ? title : bag.name() ), left, titleRight );
	}

	private RenderedTextBlock loadText;
	private float loadRight, loadNext = 0;
	private String loadShown;

	private void showLoad(){
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero h = Dungeon.hero;
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.Load.Step step = com.shatteredpixel.shatteredpixeldungeon.actors.hero.Load.step( h );
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.Load.Step upTo = step == com.shatteredpixel.shatteredpixeldungeon.actors.hero.Load.Step.OVER ? com.shatteredpixel.shatteredpixeldungeon.actors.hero.Load.Step.HEAVY : step;
		String s = com.shatteredpixel.shatteredpixeldungeon.ui.LoadGauge.kg( com.shatteredpixel.shatteredpixeldungeon.actors.hero.Load.kg( h ) ) + " / " + com.shatteredpixel.shatteredpixeldungeon.ui.LoadGauge.limit( com.shatteredpixel.shatteredpixeldungeon.actors.hero.Load.most( h, upTo ) ) + "kg";
		if (s.equals( loadShown )) return;
		loadText.text( loadShown = s );
		loadText.hardlight( com.shatteredpixel.shatteredpixeldungeon.ui.LoadGauge.colour( step ) );
		loadText.setPos( loadRight - loadText.width(), -3 + (12 - loadText.height()) / 2f );
		PixelScene.align( loadText );
	}
	
	protected void placeItems( Bag container ) {
		
		Belongings stuff = Dungeon.hero.belongings;

		//Extract Pixel Dungeon: the carried items. Left frame: the equipment. Right frame: the pockets
		// and below them the backpack grid (only usable while a backpack is worn).
		// Items can be dragged between all of them.
		if (container == Dungeon.hero.belongings.backpack){
			equipTargets.clear();
			int far = gearWidth - SQUARE, low = topHeight + GEAR_GAP;
			int gun1 = low + vestHeight + GEAR_GAP, gun2 = gun1 + gunHeight + GEAR_GAP;
			int gunWidth = gunWidth(), beside = gunWidth + GEAR_GAP;
			placeHero( far - GEAR_GAP, gun1 - GEAR_GAP );
			placeEquip( EquipTarget.HEADSET, stuff.headset,                     "headset",  RimPatch.headset(), 0,   0,   SQUARE, topHeight );
			placeEquip( EquipTarget.HELMET,  stuff.helmet,                     "helmet",   RimPatch.helmet(),  far, 0,   SQUARE, topHeight );
			placeEquip( EquipTarget.VEST,    stuff.vest != null ? stuff.vest : stuff.armor, "vest", RimPatch.vest(), far, low, SQUARE, vestHeight );
			placeEquip( EquipTarget.HOLSTER, stuff.guns[Belongings.HOLSTER],    "pistol",   RimPatch.pistol(),  beside, gun1, gearWidth - beside, gunHeight );
			placeEquip( EquipTarget.GUN1,    stuff.guns[Belongings.GUN1],       "primary1", RimPatch.longGun(), 0,   gun1, gunWidth, gunHeight );
			placeEquip( EquipTarget.GUN2,    stuff.guns[Belongings.GUN2],       "primary2", RimPatch.longGun(), 0,   gun2, gunWidth, gunHeight );

			slotsIn = carried;
			int right = belongingsLeft();
			areaLeft[Belongings.Backpack.POCKETS] = right + LABEL_WIDTH;
			areaTop[Belongings.Backpack.POCKETS]  = TITLE_HEIGHT + 1; //(room for the frame above them)
			areaLeft[Belongings.Backpack.PACK]    = right + LABEL_WIDTH;
			areaTop[Belongings.Backpack.PACK]     = TITLE_HEIGHT + packTop();
			placeEquip( EquipTarget.PACK,    stuff.pack,                        "pack",     RimPatch.pack(),    right, packTop(), PACK_WIDTH, PACK_HEIGHT );
			placeGrid( stuff.backpack );
			return;
		}

		// Equipped items
		placeItem( stuff.weapon != null ? stuff.weapon : new Placeholder( ItemSpriteSheet.WEAPON_HOLDER ) );
		placeItem( stuff.armor != null ? stuff.armor : new Placeholder( ItemSpriteSheet.ARMOR_HOLDER ) );
		placeItem( stuff.artifact != null ? stuff.artifact : new Placeholder( ItemSpriteSheet.ARTIFACT_HOLDER ) );
		placeItem( stuff.misc != null ? stuff.misc : new Placeholder( ItemSpriteSheet.SOMETHING ) );
		placeItem( stuff.ring != null ? stuff.ring : new Placeholder( ItemSpriteSheet.RING_HOLDER ) );

		int equipped = 5;

		//the container itself if it's not the root backpack
		if (container != Dungeon.hero.belongings.backpack){
			placeItem(container);
			count--; //don't count this one, as it's not actually inside of itself
		} else if (stuff.secondWep != null) {
			//second weapon always goes to the front of view on main bag
			placeItem(stuff.secondWep);
			equipped++;
		}

		// Items in the bag, except other containers (they have tags at the bottom)
		for (Item item : container.items.toArray(new Item[0])) {
			if (!(item instanceof Bag)) {
				placeItem( item );
			} else {
				count++;
			}
		}
		
		// Free Space
		while ((count - equipped) < container.capacity()) {
			placeItem( null );
		}
	}
	
	protected InventorySlot placeItem( final Item item ) {

		count++;

		int x = col * (slotWidth + SLOT_MARGIN);
		int y = TITLE_HEIGHT + row * (slotHeight + SLOT_MARGIN) + (row > 0 ? EQUIP_GAP : 0);

		InventorySlot slot = placeSlot( item, x, y, slotWidth, slotHeight );

		if (++col >= nCols) {
			col = 0;
			row++;
		}
		return slot;
	}

	protected InventorySlot placeSlot( final Item item, int x, int y, int w, int h ) {

		InventorySlot slot = new InventorySlot( item ){
			@Override
			protected void onClick() {
				if (lastBag != item && !lastBag.contains(item) && !item.isEquipped(Dungeon.hero) && paneOf( item ) == null){

					hide();

				} else if (selector != null) {

					if (selector.hideAfterSelecting()){
						hide();
					}
					selector.onSelect( item );

				} else if (quickMoveHeld() && quickMove( item, paneOf( item ) )) {

					//Extract Pixel Dungeon: sent to the other side

				} else if (gridPack != null && boxOf( item ) != null && !(item.isEquipped( Dungeon.hero ) && !hasPlates( item ))) {

					//Extract Pixel Dungeon: clicking a carried backpack, or a vest, worn or not, opens (or closes) its window
					openPack = (openPack == item) ? null : boxOf( item );

				} else {

					look( item );

				}
			}

			@Override
			protected void onRightClick() {
				if (lastBag != item && !lastBag.contains(item) && !item.isEquipped(Dungeon.hero) && paneOf( item ) == null){

					hide();

				} else if (selector != null) {

					if (selector.hideAfterSelecting()){
						hide();
					}
					selector.onSelect( item );

				} else if (item.actions( Dungeon.hero ).isEmpty()) {

					look( item );

				} else {

					RightClickMenu r = new RightClickMenu(item){
						@Override
						public void onSelect(int index) {
							//Extract Pixel Dungeon: as from the item's own window (WndUseItem): magazines and guns are handled with the bag open
							if (!item.keepsBagOpen( action( index ) )) WndBag.this.hide();
						}
					};
					//(over the whole window, not only the part that scrolls)
					WndBag.this.addToFront(r);
					r.camera = WndBag.this.camera;
					PointF mousePos = PointerEvent.currentHoverPos();
					mousePos = r.camera.screenToCamera((int)mousePos.x, (int)mousePos.y);
					r.setPos(mousePos.x-3, mousePos.y-3);

				}
			}

			@Override
			protected boolean onLongClick() {
				if (selector == null && item.defaultAction() != null) {
					hide();
					QuickSlotButton.set( item );
					return true;
				} else if (selector != null) {
					Game.scene().addToFront( WndInfoItem.about( item ) );
					return true;
				} else {
					return false;
				}
			}
		};
		slot.setRect( x, y, w, h );
		slotsIn.add(slot);

		if (item == null || (selector != null && !selector.itemSelectable(item))){
			slot.enable(false);
		}

		return slot;
	}

	//Extract Pixel Dungeon: one place of the equipment frame, in pixels under its title
	private void placeEquip( int kind, Item worn, String name, Image outline, int x, int y, int w, int h ){
		InventorySlot slot = placeSlot( worn != null ? worn : new Placeholder( ItemSpriteSheet.SOMETHING ), x, TITLE_HEIGHT + y, w, h );
		slot.showWorn( Messages.get( WndBag.class, name ), outline, worn != null && worn == Dungeon.hero.belongings.gunInHand() );
		equipTargets.add( new EquipTarget( kind, slot ) );
	}

	//Extract Pixel Dungeon: the hero himself in the left column, under the headset's place, as large as there is room for
	private void placeHero( int w, int h ){
		int x = 0, top = TITLE_HEIGHT + topHeight, room = h - topHeight;
		RimPatch.block( this, x, TITLE_HEIGHT, w, h, 0x9024282A );
		Image hero = HeroSprite.avatar( Dungeon.hero );
		int times = Math.max( 1, Math.min( 4, Math.min( (int)((w - 4) / hero.width), (int)((room - 2) / hero.height) ) ) );
		hero.scale.set( times );
		hero.x = x + (w - hero.width()) / 2f;
		hero.y = top + (room - hero.height()) / 2f;
		PixelScene.align( hero );
		float feet = hero.y + hero.height();
		RimPatch.block( this, x + w*0.15f, feet - 1, w*0.7f, 2, 0x59000000 );
		RimPatch.block( this, x + w*0.24f, feet + 1, w*0.52f, 1, 0x40000000 );
		add( hero );
	}

	//Extract Pixel Dungeon: where the inside of the right frame begins
	private int belongingsLeft(){
		return gearWidth + FRAME_GAP;
	}

	//Extract Pixel Dungeon: the pockets and the backpack grid. Every item is one slot covering the cells it takes;
	// the other cells are drawn empty. Without a worn backpack its area only shows "no backpack".
	// areaLeft and areaTop must be set first.
	protected void placeGrid( Belongings.Backpack pack ){
		gridPack = pack;
		gridSlots.clear();

		for (int area : new int[]{ Belongings.Backpack.POCKETS, Belongings.Backpack.PACK }){
			if (!pack.areaOpen( area )){
				RenderedTextBlock noPack = PixelScene.renderTextBlock( Messages.get( WndBag.class, "no_pack" ), 6 );
				noPack.hardlight( 0x999999 );
				noPack.setPos( areaLeft[area] + (areaWidth( area ) - noPack.width()) / 2f,
						areaTop[area] + (areaHeight( area ) - noPack.height()) / 2f );
				PixelScene.align( noPack );
				carried.add( noPack );
			}
		}

		//"pockets" to the left of them, a thin line, and under the worn backpack its name
		int left = belongingsLeft();
		for (int x = 0; x < Belongings.Backpack.POCKET_COLS; x++){
			WndPackView.frame( carried, cellLeft( Belongings.Backpack.POCKETS, x ), cellTop( Belongings.Backpack.POCKETS, 0 ), slotWidth, spanHeight( Belongings.Backpack.pocketDepth( x ) ) );
		}
		RenderedTextBlock pockets = RimPatch.label( carried, Messages.get( WndBag.class, "pockets" ), left + 1, 0, RimPatch.LABEL );
		pockets.setPos( left + 1, TITLE_HEIGHT + (areaHeight( Belongings.Backpack.POCKETS ) - pockets.height()) / 2f );
		PixelScene.align( pockets );
		RimPatch.block( carried, left, TITLE_HEIGHT + packTop() - 4, carriedWidth() - left, 1, RimPatch.EDGE_DIM );
		placePouch();
		placeVest();
		Rucksack worn = Dungeon.hero.belongings.pack;
		if (worn != null){
			int y = TITLE_HEIGHT + packTop() + PACK_HEIGHT + 3;
			RenderedTextBlock name = RimPatch.label( carried, Messages.titleCase( worn.name() ), left + 1, y, RimPatch.TEXT );
			name.maxWidth( LABEL_WIDTH - 2 );
		}

		for (Item item : pack.items.toArray(new Item[0])) {
			if (!item.takesCells()) continue;
			//an item without a valid cell (e.g. from an older save) gets one now if there is room
			if (!pack.validSpot( item )){
				item.gridX = -1;
				if (!pack.place( item )) continue;
			}

			InventorySlot slot = placeSlot( item, cellLeft( item.gridArea, item.gridX ), cellTop( item.gridArea, item.gridY ),
					spanWidth(item.gridWidth()), spanHeight(item.gridHeight()) );
			slot.showGridIcon();
			gridSlots.add( slot );
		}

		for (int area : new int[]{ Belongings.Backpack.POCKETS, Belongings.Backpack.PACK }){
			if (!pack.areaOpen( area )) continue;
			for (int y = 0; y < pack.rows( area ); y++){
				for (int x = 0; x < pack.cols( area ); x++){
					if (!Belongings.Backpack.isCell( area, x, y )) continue;
					boolean free = true;
					for (InventorySlot s : gridSlots){
						Item i = s.item();
						if (i.gridArea == area && x >= i.gridX && x < i.gridX + i.gridWidth()
								&& y >= i.gridY && y < i.gridY + i.gridHeight()) free = false;
					}
					if (free) placeSlot( null, cellLeft( area, x ), cellTop( area, y ), slotWidth, slotHeight );
				}
			}
		}
	}


	private static final int WHEEL = 2 * (GRID_SLOT + SLOT_MARGIN); //pixels per notch
	private static final int HELD_EDGE = 9;         //an item held this near the edge...
	private static final float HELD_SPEED = 130;    //...scrolls by this many pixels a second

	private Group slotsIn = this;   //what placeSlot adds to
	private Group carried;
	private int carriedView;        //height of what shows of it
	private float scroll, scrollGoal;
	private static float lastScroll; //a window built anew because something moved goes on where the old one was
	private ColorBlock scrollThumb;

	private void openCarried( int width, int height ){
		carriedView = height - TITLE_HEIGHT;
		carried = new Group();
		carried.camera = new Camera( 0, 0, width - belongingsLeft() + 2, carriedView, camera.zoom );
		Camera.add( carried.camera );
		add( carried );
		scroll = scrollGoal = rebuilding ? GameMath.gate( 0, lastScroll, maxScroll() ) : 0;
		if (maxScroll() == 0) return;

		add( new ScrollArea( belongingsLeft(), TITLE_HEIGHT, width - belongingsLeft(), carriedView ){
			{
				blockLevel = NEVER_BLOCK;
			}
			@Override
			protected void onScroll( ScrollEvent event ) {
				if (overSide( event.pos )) return;
				scrollTo( scrollGoal + event.amount * WHEEL );
			}
		} );
		final int x = width + 1;
		RimPatch.block( this, x, TITLE_HEIGHT, 2, carriedView, 0xC00B0C0C );
		scrollThumb = RimPatch.block( this, x, TITLE_HEIGHT, 2, thumbHeight(), 0xFF8A9092 );
		add( new PointerArea( x - 1, TITLE_HEIGHT, 5, carriedView ){
			private float held;
			@Override
			protected void onPointerDown( PointerEvent event ) {
				float y = at( event );
				held = y >= scrollThumb.y && y < scrollThumb.y + thumbHeight() ? y - scrollThumb.y : thumbHeight() / 2f;
				onDrag( event );
			}
			@Override
			protected void onDrag( PointerEvent event ) {
				scrollNow( (at( event ) - held - TITLE_HEIGHT) / (carriedView - thumbHeight()) * maxScroll() );
			}
			private float at( PointerEvent event ){
				return WndBag.this.camera.screenToCamera( (int)event.current.x, (int)event.current.y ).y;
			}
		} );
	}

	private int maxScroll(){ return Math.max( 0, contentHeight() - carriedView ); }

	private int thumbHeight(){ return Math.max( 14, carriedView * carriedView / contentHeight() ); }

	private void scrollTo( float y ){ scrollGoal = GameMath.gate( 0, y, maxScroll() ); }
	private void scrollNow( float y ){ scrollTo( y ); scroll = scrollGoal; }

	//is this point of the screen over a window beside this one?
	private boolean overSide( PointF screen ){
		for (WndPackView w : new WndPackView[]{ packWnd, chestWnd }){
			if (w != null && w.overWindow( w.camera.screenToCamera( (int)screen.x, (int)screen.y ) )) return true;
		}
		return false;
	}

	//puts the camera where this window is, on whole pixels, so that the cells stay sharp
	private void placeCarried(){
		if (carried == null) return;
		com.watabou.utils.Point p = camera.cameraToScreen( belongingsLeft() - 1, TITLE_HEIGHT );
		carried.camera.x = p.x;
		carried.camera.y = p.y;
		carried.camera.scroll.set( belongingsLeft() - 1, TITLE_HEIGHT + Math.round( scroll ) );
		if (scrollThumb != null) scrollThumb.y = TITLE_HEIGHT + Math.round( (carriedView - thumbHeight()) * scroll / maxScroll() );
		lastScroll = scroll;
	}

	private void updateScroll(){
		if (maxScroll() == 0) return;
		if (dragging()){
			PointF p = camera.screenToCamera( (int)drag.lastScreen.x, (int)drag.lastScreen.y );
			if (p.x >= belongingsLeft() && p.x < chrome.x + chrome.width && p.y >= TITLE_HEIGHT && p.y < chrome.y + chrome.height && !overSide( drag.lastScreen )){
				float step = HELD_SPEED * Math.min( Game.elapsed, 0.05f );
				if (p.y < TITLE_HEIGHT + HELD_EDGE)                      scrollNow( scroll - step );
				else if (p.y >= TITLE_HEIGHT + carriedView - HELD_EDGE)  scrollNow( scroll + step );
			}
		}
		if (scroll != scrollGoal){
			float left = scrollGoal - scroll;
			scroll = Math.abs( left ) < 1 ? scrollGoal : scroll + left * Math.min( 1, 18 * Game.elapsed );
		}
		if (Math.round( scroll ) + TITLE_HEIGHT != carried.camera.scroll.y){
			placeCarried();
			//the item being dragged now lies over other cells
			dragAgain();
		}
	}

	@Override
	public void offset( int xOffset, int yOffset ) {
		super.offset( xOffset, yOffset );
		placeCarried();
	}

	@Override
	protected void nudge( int screenPixels ) {
		super.nudge( screenPixels );
		if (screenPixels != 0 && carried != null) carried.camera.nudge( screenPixels );
	}

	@Override
	public void destroy() {
		super.destroy();
		if (carried != null) Camera.remove( carried.camera );
	}

	//--- the pockets of the vest he wears, between his own and the backpack

	private CarriedPane vestPane, pouchPane;

	//the worn vest if it has pockets, or null
	private static Vest pocketVest(){
		Vest vest = Dungeon.hero.belongings.vest;
		return vest != null && vest.kind().pockets.length > 0 ? vest : null;
	}

	//of the cells of the vest he wears and of the safe pouch: those this lies in, or null
	private CarriedPane paneOf( Item item ){
		for (CarriedPane p : new CarriedPane[]{ pouchPane, vestPane }) if (p != null && item != null && p.box.contents().contains( item )) return p;
		return null;
	}

	private static boolean hasPlates( Item item ){
		return item instanceof Vest && ((Vest) item).kind().carrier();
	}

	private void placeVest(){
		Vest vest = pocketVest();
		if (vest == null) return;
		int left = belongingsLeft();
		RimPatch.block( carried, left, TITLE_HEIGHT + vestTop() - 4, carriedWidth() - left, 1, RimPatch.EDGE_DIM );
		RenderedTextBlock name = RimPatch.label( carried, Messages.titleCase( vest.name() ), left + 1, TITLE_HEIGHT + vestTop() + 2, RimPatch.TEXT );
		name.maxWidth( LABEL_WIDTH - 3 );
		vestPane = new CarriedPane( vest, vest.pocketsFrom(), vestTop() );
	}

	private void placePouch(){
		com.shatteredpixel.shatteredpixeldungeon.items.gear.Pouch pouch = Dungeon.hero.belongings.pouch;
		if (pouch == null) return;
		int left = belongingsLeft();
		RimPatch.block( carried, left, TITLE_HEIGHT + pouchTop() - 4, carriedWidth() - left, 1, RimPatch.EDGE_DIM );
		RenderedTextBlock name = RimPatch.label( carried, Messages.get( WndBag.class, "pouch" ), left + 1, 0, RimPatch.LABEL );
		name.maxWidth( LABEL_WIDTH - 3 );
		name.setPos( left + 1, TITLE_HEIGHT + pouchTop() + (spanHeight( pouch.packRows() ) - name.height()) / 2f );
		PixelScene.align( name );
		pouchPane = new CarriedPane( pouch, 0, pouchTop() );
	}

	//the cells of something he has on him besides his own: the vest's pockets, the safe pouch
	private class CarriedPane implements GridPane {

		private final GridContainer box;
		private final int from, top;
		private final java.util.ArrayList<InventorySlot> slots = new java.util.ArrayList<>();

		CarriedPane( GridContainer box, int from, int top ){
			this.box = box;
			this.from = from;
			this.top = top;
			boolean[][] taken = new boolean[box.packCols()][box.packRows()];
			for (Item item : box.contents().toArray( new Item[0] )){
				if (item.gridY < from) continue;
				InventorySlot slot = placeSlot( item, cellLeft( item.gridX, item.gridY ), cellTop( item.gridY ), spanWidth( item.gridWidth() ), spanHeight( item.gridHeight() ) );
				slot.showGridIcon();
				slots.add( slot );
				for (int x = item.gridX; x < item.gridX + item.gridWidth(); x++) for (int y = item.gridY; y < item.gridY + item.gridHeight(); y++) taken[x][y] = true;
			}
			WndPackView.drawPlaces( this, carried, from, box.packRows(), taken, slotWidth, slotHeight );
		}

		public GridContainer box(){ return box; }
		public java.util.List<InventorySlot> slots(){ return slots; }
		public int cellLeft( int cx, int cy ){ return areaLeft[Belongings.Backpack.PACK] + cx * (slotWidth + SLOT_MARGIN) + Math.round( box.rowShift( cy ) * (slotWidth + SLOT_MARGIN) ); }
		public int cellTop( int cy ){ return TITLE_HEIGHT + top + 1 + (cy - from) * (slotHeight + SLOT_MARGIN); }
		public int spanWidth( int cells ){ return WndBag.this.spanWidth( cells ); }
		public int spanHeight( int cells ){ return WndBag.this.spanHeight( cells ); }

		public com.watabou.utils.Point cellAt( Item item, float x, float y ){
			int cy = (int) GameMath.gate( from, from + Math.round( (y - cellTop( from )) / (slotHeight + SLOT_MARGIN) ), box.packRows() - 1 );
			return new com.watabou.utils.Point( Math.round( (x - cellLeft( 0, cy )) / (slotWidth + SLOT_MARGIN) ), cy );
		}

		//is the point (coordinates of what he carries) over its cells?
		boolean over( PointF p ){
			int left = areaLeft[Belongings.Backpack.PACK];
			return p.x >= left - SLOT_MARGIN && p.x < left + spanWidth( box.packCols() ) + SLOT_MARGIN
					&& p.y >= cellTop( from ) - SLOT_MARGIN && p.y < cellTop( box.packRows() - 1 ) + slotHeight + SLOT_MARGIN;
		}
	}

	//moving items by dragging, over the whole window (not while the window is picking an item for
	// something). Added last so it sees presses before the slots; it never swallows them.
	private void addDrag( int width, int height ){
		if (gridPack != null){
			//dragging the title bar moves the window
			add( new WindowMover( this, 0, 0, width, TITLE_HEIGHT, new Runnable() {
				@Override
				public void run() {
					if (openChest instanceof CampStorage) savedStorageOffset = getOffset();
					else                                  savedOffset = getOffset();
				}
			} ) );
		}
		if (selector == null && gridPack != null) {
			drag = new GridDrag( gridPack, width, height );
			add( drag );
		}
	}

	//Extract Pixel Dungeon: moves a window while its title bar is dragged, keeping it on screen.
	// afterMove is run after each move (to remember where the window is).
	public static class WindowMover extends PointerArea {

		private final Window wnd;
		private final Runnable afterMove;
		private PointF last;
		private float restX, restY; //movement smaller than a pixel, carried to the next move

		public WindowMover( Window wnd, float x, float y, float width, float height, Runnable afterMove ){
			super( x, y, width, height );
			this.wnd = wnd;
			this.afterMove = afterMove;
		}

		@Override
		protected void onPointerDown( PointerEvent event ) {
			last = new PointF( event.current.x, event.current.y );
			restX = restY = 0;
		}

		@Override
		protected void onDrag( PointerEvent event ) {
			if (last == null) return;
			float dx = (event.current.x - last.x) / wnd.camera.zoom + restX;
			float dy = (event.current.y - last.y) / wnd.camera.zoom + restY;
			last.set( event.current.x, event.current.y );
			int mx = (int)dx, my = (int)dy;
			restX = dx - mx;
			restY = dy - my;
			if (mx == 0 && my == 0) return;

			com.watabou.utils.Point o = wnd.getOffset();
			wnd.offset( o.x + mx, o.y + my );
			wnd.boundOffsetWithMargin( 2 );
			if (afterMove != null) afterMove.run();
		}

		@Override
		protected void onPointerUp( PointerEvent event ) {
			last = null;
		}
	}

	//Extract Pixel Dungeon: the carried-items window can be moved; it opens where it was last moved to
	private static com.watabou.utils.Point savedOffset;
	//and while the camp's storage is open beside it, somewhere else: the two stand in the middle as a pair
	private static com.watabou.utils.Point savedStorageOffset;

	//Extract Pixel Dungeon: the backpack whose window (WndPackView) is open, or null: one carried in the worn backpack,
	// or one lying in the open chest.
	// Kept while this window rebuilds itself; cleared when it is closed.
	// Or a vest (gear.Vest), worn, carried or in the chest: its plates and pockets.
	public static GridContainer openPack;

	//the grid inside this item that has a window of its own, or null
	static GridContainer boxOf( Item item ){
		if (item instanceof Rucksack) return ((Rucksack) item).onBody ? null : (Rucksack) item;
		return item instanceof Vest && ((Vest) item).opens() ? (Vest) item : null;
	}
	private static boolean rebuilding;
	private WndPackView packWnd;

	//the gun whose window stands open beside this one, or null
	public static com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun openGun;
	private WndGear gunWnd;

	//a click on an item: its window. A gun's stays open beside this one, and a second click closes it
	void look( Item item ){
		if (openChest instanceof Counter && openChest.contents().contains( item )){
			Game.scene().addToFront( WndInfoItem.about( item ) );
			return;
		}
		if (item instanceof TestGun && !item.hidden() && gridPack != null && selector == null) openGun = openGun == item ? null : (TestGun) item;
		else Game.scene().addToFront( WndUseItem.of( this, item ) );
	}

	//opens the inventory with the window of a carried backpack (its "open" action)
	public static void showPack( GridContainer bag ){
		if (!(INSTANCE instanceof WndBag) || INSTANCE.parent == null || ((WndBag) INSTANCE).gridPack == null){
			WndBag w = new WndBag( Dungeon.hero.belongings.backpack );
			openPack = bag;
			GameScene.show( w );
		} else {
			openPack = bag;
		}
	}

	//Extract Pixel Dungeon: the loot chest, or the camp's storage, whose window (a WndPackView) is open, or null.
	// Kept while this window rebuilds itself; cleared when it is closed or the chest is out of reach.
	public static OpenBox openChest;
	private WndPackView chestWnd;

	//opens the inventory with a loot chest's window next to it (once the hero has opened the chest)
	public static void showChest( OpenBox chest ){
		if (!(INSTANCE instanceof WndBag) || INSTANCE.parent == null || ((WndBag) INSTANCE).gridPack == null){
			WndBag w = new WndBag( Dungeon.hero.belongings.backpack );
			openPack = null;
			openChest = chest;
			GameScene.show( w );
			w.syncPackWindow();
		} else {
			openChest = chest;
		}
	}

	//(in the hideout) what is dealt with before somebody, with his store beside it
	public static void showCounter( Counter counter ){
		closeAll();
		WndBag w = new WndBag( Dungeon.hero.belongings.backpack );
		openChest = counter;
		openPack = counter.store;
		GameScene.show( w );
		w.syncPackWindow();
	}

	//is the backpack carried in the worn backpack's grid?
	private static boolean packCarried( Rucksack bag ){
		Belongings b = Dungeon.hero.belongings;
		return b.pack != null && b.backpack.items.contains( bag )
				&& bag.gridX >= 0 && bag.gridArea == Belongings.Backpack.PACK;
	}

	//are the container's items with the hero (a backpack carried in the worn one), or not (a chest, or a
	// backpack lying in one)? Items going from the hero to a container that is not with the hero leave the
	// hero (SPD's detach); items coming the other way are picked up.
	public static boolean withHero( GridContainer box ){
		return box != null && box == Dungeon.hero.belongings.pouch || box instanceof Rucksack && packCarried( (Rucksack) box ) || box instanceof Vest && Dungeon.hero.belongings.contains( (Vest) box );
	}

	//may the backpack's window stay open? While it is carried, or lies in the open chest.
	private static boolean packReachable( GridContainer bag ){
		if (withHero( bag )) return true;
		if (openChest == null) return false;
		if (openChest instanceof Counter){
			com.shatteredpixel.shatteredpixeldungeon.items.LootChest store = ((Counter) openChest).store;
			return bag == store || bag instanceof Item && store.contents().contains( (Item) bag );
		}
		//(or in the pack of the one he searches)
		for (Item i : openChest.contents()) if (i == bag || i instanceof Rucksack && ((Rucksack) i).contents().contains( (Item) bag )) return true;
		return false;
	}

	int chromeWidth(){
		return (int)chrome.width;
	}

	//drags that start in a side window (carried backpack or chest) are handled here too; what is worn as a vest shows only its plates there
	void dragPressed( PointerEvent event, WndPackView inWindow ){
		if (drag != null) drag.pressed( event, inWindow );
	}
	void dragMoved( PointerEvent event ){
		if (drag != null) drag.moved( event );
	}
	void dragReleased( PointerEvent event ){
		if (drag != null) drag.released( event );
	}
	boolean dragging(){
		return drag != null && drag.dragging();
	}
	void partPressed( PointerEvent event, TestGun gun, int place, Item part ){
		if (drag != null) drag.pressedPart( event, gun, place, part );
	}
	private float freshNext = 0;
	//something is just between two bags: the magazine that is being filled is not gone (Magazine.Job)
	public static volatile boolean moving = false;
	//where in a side window's coordinates an item is being held, or null
	PointF dragPoint( WndPackView w ){
		return dragging() ? drag.local( w, drag.lastScreen ) : null;
	}
	//works out again where the dragged item would go, after what lies under it has moved
	void dragAgain(){
		if (dragging()) drag.placeGhost( drag.lastScreen );
	}

	//(BayRaid: the time is up)
	public static void closeAll(){
		if (INSTANCE != null) INSTANCE.hide();
	}

	static boolean quickMoveHeld(){
		for (int key : KeyBindings.getKeyboardKeysForAction( SPDAction.QUICK_MOVE )){
			if (key < 256 && Gdx.input.isKeyPressed( key )) return true;
		}
		return Gdx.input.isKeyPressed( com.badlogic.gdx.Input.Keys.SHIFT_LEFT ) || Gdx.input.isKeyPressed( com.badlogic.gdx.Input.Keys.SHIFT_RIGHT );
	}

	//false if the click should do what it always does
	boolean quickMove( Item item, GridPane inWindow ){
		if (drag == null) return false;
		int start = inWindow != null ? GridDrag.BAG : item.isEquipped( Dungeon.hero ) ? GridDrag.EQUIP : GridDrag.GRID;
		return drag.quickMove( item, start, inWindow );
	}
	void rotateDrag(){
		if (drag != null) drag.rotate();
	}

	//Extract Pixel Dungeon: redraw the window when the equipment or the backpack contents change: after a drag
	// equips or unequips something, or after a choice window (e.g. which accessory to replace) closes.
	// Only while this window is in front, so it never covers such a choice window.
	private boolean rebuildPending;
	private Item[] shownState = currentState();

	//Extract Pixel Dungeon: something inside an item changed that the bag shows (a magazine's gauge): redraw it.
	// May be called from the actors' thread; the window picks it up in its own update.
	private static volatile int changes = 0;
	private int shownChanges = changes;

	public static synchronized void refreshSoon(){
		changes++;
	}

	private Item[] currentState(){
		Belongings b = Dungeon.hero.belongings;
		java.util.ArrayList<Item> state = new java.util.ArrayList<>();
		state.add( b.armor );
		state.add( b.vest );
		if (b.vest != null) state.addAll( b.vest.contents() );
		state.add( b.headset );
		state.add( b.helmet );
		state.addAll( java.util.Arrays.asList( b.guns ) );
		state.add( b.gunInHand() );
		state.add( b.pack );
		state.addAll( b.backpack.items );
		//null between the lists, so an item moving from the end of one to the start of the next still counts
		state.add( null );
		if (openPack != null){
			state.add( openPack instanceof Item ? (Item) openPack : null );
			state.addAll( openPack.contents() );
		}
		state.add( null );
		if (openChest != null){
			state.addAll( openChest.contents() );
		}
		return state.toArray( new Item[0] );
	}

	private static boolean sameItems( Item[] a, Item[] b ){
		if (a.length != b.length) return false;
		for (int i = 0; i < a.length; i++){
			if (a[i] != b[i]) return false;
		}
		return true;
	}

	@Override
	public void update() {
		super.update();
		//(what goes in or out of it changes it at once)
		if (loadText != null && (loadNext -= Game.elapsed) <= 0){
			loadNext = 0.2f;
			showLoad();
		}
		if (gridPack == null) return;
		updateScroll();
		if (shownChanges != changes){
			shownChanges = changes;
			rebuildPending = true;
		}

		if (drag != null && drag.dragging()){
			if ((freshNext -= Game.elapsed) <= 0){
				freshNext = 0.1f;
				drag.fresh();
			}
			return;
		}
		if (!(Game.scene() instanceof GameScene)) return;
		if (!GameScene.isTopWindow( this )
				&& !(gunWnd != null && GameScene.isTopWindow( gunWnd ))
				&& !(packWnd != null && GameScene.isTopWindow( packWnd ))
				&& !(chestWnd != null && GameScene.isTopWindow( chestWnd ))) return;

		//a chest's window only stays open while the chest is still there, next to the hero
		if (openChest != null && (selector != null || !openChest.inReach())){
			openChest = null;
		}
		//a backpack's window only while that backpack is still carried, or still in the open chest
		if (openPack != null && (selector != null || !packReachable( openPack ) || openPack == Dungeon.hero.belongings.vest && !hasPlates( (Item) openPack ))){
			openPack = null;
		}
		if (openChest instanceof Counter && openPack == null) openPack = ((Counter) openChest).store;

		if (openGun != null && (selector != null || !com.shatteredpixel.shatteredpixeldungeon.items.InBox.atHand( openGun ))) openGun = null;

		if (openChest instanceof com.shatteredpixel.shatteredpixeldungeon.items.LootChest) ((com.shatteredpixel.shatteredpixeldungeon.items.LootChest) openChest).follow();

		if (rebuildPending || !sameItems( shownState, currentState() )){
			rebuildPending = false;
			rebuilding = true;
			instant = true;
			WndBag rebuilt = new WndBag( lastBag, selector );
			GameScene.show( rebuilt );
			rebuilding = false;
			//the carried backpack's window is rebuilt in the same frame, so it never blinks out
			rebuilt.syncPackWindow();
			instant = false;
			return;
		}

		syncPackWindow();
	}

	private void moveTo( com.watabou.utils.Point place ){
		offset( place != null ? place : new com.watabou.utils.Point() );
		boundOffsetWithMargin( 2 );
	}

	//open / close the side windows to match openPack and openChest. Left to right: this window, the chest's,
	// the carried backpack's (which ends up in front).
	private void syncPackWindow(){
		WndPackView packBefore = packWnd, chestBefore = chestWnd;
		syncBoxes();
		//in front of them all
		if (gunWnd != null && (gunWnd.item != openGun || gunWnd.stale() || packWnd != null && packWnd != packBefore || chestWnd != null && chestWnd != chestBefore)){
			gunWnd.hide();
			gunWnd = null;
		}
		if (openGun != null && gunWnd == null && gridPack != null && selector == null){
			gunWnd = new WndGear( this, openGun, this );
			GameScene.show( gunWnd );
			gunWnd.settle();
		}
	}

	private void syncBoxes(){
		if (packWnd != null && packWnd.bag != openPack){
			packWnd.hide();
			packWnd = null;
			if (movedAside && chestWnd == null) moveBack();
		}
		if (chestWnd != null && chestWnd.bag != openChest){
			chestWnd.hide();
			if (chestWnd.bag instanceof CampStorage || movedAside) moveBack();
			chestWnd = null;
		}
		boolean canShow = gridPack != null && selector == null;
		if (openChest != null && chestWnd == null && canShow){
			//the backpack's window is opened again after the chest's, to its right
			if (packWnd != null){
				boolean before = instant;
				instant = true;
				packWnd.hide();
				instant = before;
				packWnd = null;
			}
			if (openChest instanceof CampStorage){
				moveTo( savedStorageOffset != null ? savedStorageOffset
						: new com.watabou.utils.Point( -(WndPackView.widthOf( openChest, slotWidth ) + chrome.marginHor() + 2) / 2, 0 ) );
				//on a screen too narrow for the pair the equipment goes over the edge, so that the belongings stay in sight
				if (savedStorageOffset == null && !WndPackView.wasMoved( openChest )){
					int over = (int)(camera.x / camera.zoom) + chromeWidth() + 2
							+ WndPackView.widthOf( openChest, slotWidth ) + chrome.marginHor() + 2 - PixelScene.uiCamera.width;
					if (over > 0) offset( getOffset().x - over, getOffset().y );
				}
			} else {
				makeRoom( openChest );
			}
			chestWnd = new WndPackView( this, openChest, slotWidth, slotHeight, getOffset(), chromeWidth() );
			GameScene.show( chestWnd );
		}
		if (openPack != null && packWnd == null && canShow){
			if (chestWnd != null){
				packWnd = new WndPackView( this, openPack, slotWidth, slotHeight, chestWnd.getOffset(), chestWnd.chromeWidth() );
			} else {
				makeRoom( openPack );
				packWnd = new WndPackView( this, openPack, slotWidth, slotHeight, getOffset(), chromeWidth() );
			}
			GameScene.show( packWnd );
		}
	}

	//on a small screen this window moves over as far as it must for the one that opens to its right, and back after
	private boolean movedAside;

	private void makeRoom( GridContainer box ){
		if (WndPackView.wasMoved( box )) return;
		int left = (int)(camera.x / camera.zoom);
		int over = left + chromeWidth() + 2 + spanWidth( box.packCols() ) + chrome.marginHor() + 2 - (int)PixelScene.uiCamera.width;
		over = Math.min( over, left - 2 );
		//(with the store beside it: the equipment goes over the edge as far as it must, and on a phone what is written left of the pockets too)
		if (box instanceof Counter){
			over = left + chromeWidth() + 8 + WndPackView.widthOf( box, slotWidth ) + WndPackView.widthOf( ((Counter) box).store, slotWidth ) + 2 * chrome.marginHor() - (int)PixelScene.uiCamera.width;
			over = Math.min( over, left - 2 + gearWidth + FRAME_GAP + LABEL_WIDTH );
		}
		if (over <= 0) return;
		offset( getOffset().x - over, getOffset().y );
		movedAside = true;
	}

	private void moveBack(){
		movedAside = false;
		moveTo( savedOffset );
	}

	private static class EquipTarget {
		static final int GUN1 = Belongings.GUN1, GUN2 = Belongings.GUN2, HOLSTER = Belongings.HOLSTER;
		static final int HEADSET = 3, HELMET = 4, VEST = 5, PACK = 6;

		final int kind;
		final InventorySlot slot;

		EquipTarget( int kind, InventorySlot slot ){
			this.kind = kind;
			this.slot = slot;
		}

		boolean accepts( Item item ){
			switch (kind){
				case GUN1: case GUN2: case HOLSTER: return Belongings.slotTakes( kind, item );
				case HEADSET: return item instanceof TestHeadset;
				case HELMET:  return item instanceof com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet;
				case VEST:    return item instanceof Vest || item instanceof Armor && Dungeon.hero.belongings.vest == null;
				case PACK:    return item instanceof Rucksack;
				default:      return false;
			}
		}

		//the equipped item, or null if the slot shows the empty placeholder
		Item equipped(){
			Item i = slot.item();
			return (i != null && i.name() != null) ? i : null;
		}
	}

	//Extract Pixel Dungeon: geometry of the carried-items window, in window coordinates
	protected static final int FRAME_GAP   = 12;  //from the inside of one frame to the inside of the other: both margins and a little air
	protected static final int GEAR_GAP    = 2;   //between the places of the equipment
	protected static final int MOST_PACK_COLS = 4; //the frame is always wide enough for the widest backpack
	protected static final int LABEL_WIDTH = 38;  //the column left of the grids: "pockets", and the backpack's place
	protected static final int PACK_AIR    = 7;   //between the pockets and the backpack's place and grid
	protected static final int PACK_WIDTH  = 36, PACK_HEIGHT = 58, NAME_ROOM = 26;
	protected static final int NO_PACK_COLS = 3; //space kept for the backpack grid while none is worn
	protected static final int NO_PACK_ROWS = 4;

	protected static final int SQUARE = 40, GUN_HEIGHT = 48, TOP_HEIGHT = 42, VEST_HEIGHT = 60; //all with 9 px for the name
	private int gearWidth, topHeight, vestHeight, gunHeight;

	private int gunWidth(){ return gearWidth - SQUARE - GEAR_GAP; }

	private void measureGear(){
		int spareW = (int)PixelScene.uiCamera.width - 12 - FRAME_GAP - (LABEL_WIDTH + MOST_PACK_COLS * (GRID_SLOT + SLOT_MARGIN) - SLOT_MARGIN);
		//the widest only where a box's window still fits next to both frames
		gearWidth = PixelScene.uiCamera.width >= 398 ? 132 : spareW >= 116 ? 116 : 100;
		int room = (int)PixelScene.uiCamera.height - chrome.marginVer() - TITLE_HEIGHT - 3*GEAR_GAP;
		gunHeight = Math.min( GUN_HEIGHT, Math.round( room * 0.235f ) );
		topHeight = Math.min( TOP_HEIGHT, Math.round( room * 0.205f ) );
		vestHeight = Math.min( VEST_HEIGHT, room - 2*gunHeight - topHeight );
	}

	private final int[] areaLeft = new int[2]; //per Belongings.Backpack area (POCKETS, PACK)
	private final int[] areaTop = new int[2];
	private Belongings.Backpack gridPack;
	private final java.util.ArrayList<InventorySlot> gridSlots = new java.util.ArrayList<>();
	private final java.util.ArrayList<EquipTarget> equipTargets = new java.util.ArrayList<>();
	private GridDrag drag;

	//distance from one cell to the next across an area (pockets are spaced out for their dividers)
	private int pitchX( int area ){
		return slotWidth + SLOT_MARGIN;
	}
	private int cellLeft( int area, int cx ){ return areaLeft[area] + cx * pitchX( area ); }
	private int cellTop( int area, int cy ){ return areaTop[area] + cy * (slotHeight + SLOT_MARGIN); }

	//size of the backpack grid shown: the worn backpack's, or the space kept for one
	private int packCols(){
		Rucksack worn = Dungeon.hero.belongings.pack;
		return worn != null ? worn.packCols() : NO_PACK_COLS;
	}
	private int packRows(){
		Rucksack worn = Dungeon.hero.belongings.pack;
		return worn != null ? worn.packRows() : NO_PACK_ROWS;
	}
	private int areaCols( int area ){ return area == Belongings.Backpack.POCKETS ? Belongings.Backpack.POCKET_COLS : packCols(); }
	private int areaRows( int area ){ return area == Belongings.Backpack.POCKETS ? Belongings.Backpack.POCKET_ROWS : packRows(); }
	private int areaWidth( int area ){ return (areaCols( area ) - 1) * pitchX( area ) + slotWidth; }
	private int areaHeight( int area ){ return spanHeight( areaRows( area ) ); }

	//size of the carried-items window
	private int carriedWidth(){
		return belongingsLeft() + LABEL_WIDTH + spanWidth( Math.max( MOST_PACK_COLS, packCols() ) );
	}
	private int pouchTop(){ return packTop() + packHeight() + PACK_AIR; }
	private int vestTop(){ return spanHeight( Belongings.Backpack.POCKET_ROWS ) + 2 + PACK_AIR; }
	private int packHeight(){ return Math.max( spanHeight( packRows() ), PACK_HEIGHT + (Dungeon.hero.belongings.pack != null ? NAME_ROOM : 0) ); }
	private int packTop(){
		Vest vest = pocketVest();
		return vestTop() + (vest == null ? 0 : spanHeight( vest.packRows() - vest.pocketsFrom() ) + 2 + PACK_AIR);
	}
	//of all he carries: the pockets, the vest's, the backpack's place with its name under it, and its grid
	private int contentHeight(){
		com.shatteredpixel.shatteredpixeldungeon.items.gear.Pouch pouch = Dungeon.hero.belongings.pouch;
		return packTop() + packHeight() + (pouch == null ? 0 : PACK_AIR + spanHeight( pouch.packRows() ) + 2);
	}
	private int carriedHeight(){
		int most = (int)PixelScene.uiCamera.height - chrome.marginVer() - TITLE_HEIGHT;
		return TITLE_HEIGHT + Math.max( topHeight + vestHeight + 2*gunHeight + 3*GEAR_GAP, Math.min( most, contentHeight() ) );
	}

	//only if he carries one of SPD's bags as well (seeds, scrolls, ...)
	private static boolean hasTabs(){
		return Dungeon.hero.belongings.getBags().size() > 1;
	}

	//the tabs hang from the belongings frame only
	@Override
	protected int tabsLeft() {
		return gridPack != null ? belongingsLeft() : 0;
	}
	private int spanWidth( int cells ){ return cells * slotWidth + (cells - 1) * SLOT_MARGIN; }
	private int spanHeight( int cells ){ return cells * slotHeight + (cells - 1) * SLOT_MARGIN; }

	private class GridDrag extends PointerArea {

		private static final float START_DISTANCE = 3; //pointer movement that turns a press into a drag
		private static final int FIT_COLOR = 0x6644DD66;
		private static final int BLOCKED_COLOR = 0x88FF3333;
		private static final int SWAP_COLOR = 0x77FFC040;

		//where the dragged item comes from / would go
		private static final int GRID  = 0; //pockets or worn backpack (this window)
		private static final int EQUIP = 1; //an equipment slot (this window)
		private static final int BAG   = 2; //a side window: the carried backpack's or the open chest's
		private static final int NONE  = 3;
		private static final int INTO  = 4; //onto a carried backpack's slot: into its first free spot
		private static final int SWAP  = 5; //changes places with the item(s) there
		private static final int STACK = 6;
		private static final int LOAD  = 7; //rounds onto a magazine (Magazine.fill), or a magazine onto a gun (MagGun.reload), that fit
		private static final int DROP  = 8; //outside the windows: onto the floor
		private static final int PART  = 9; //(from) a place of the gun whose window is open
		private TestGun partGun;
		private int partPlace;
		private RenderedTextBlock count; //rounds in the magazine he holds, while they go in

		private final Belongings.Backpack pack;

		private InventorySlot slot;      //slot pressed on, null if the press was not on an item
		private int from;
		private GridPane fromWnd;        //the side window, or the worn vest's pockets, the item comes from (from == BAG)
		private GridContainer fromBox;   //and what it shows
		private PointF downScreen;
		private boolean dragging;
		private boolean rotated;         //turn the item would have if dropped now
		private PointF grab = new PointF(); //pointer position inside the dragged item's box
		private PointF lastScreen = new PointF();

		private Image ghost;
		private ColorBlock marker;       //in this window: over what he wears
		private ColorBlock carriedMarker; //and over what he carries
		private float fingerY = -1;      //a finger that scrolls what he carries: where it was
		private ColorBlock packMarker;   //in the carried backpack's window
		private ColorBlock chestMarker;  //in the chest's window

		private int to = NONE;
		private boolean ok;
		private EquipTarget targetEquip;
		private int targetArea, targetX, targetY;
		private GridPane toWnd;          //for BAG
		private GridContainer targetBag; //for INTO
		private boolean wrongCalibre;    //rounds held over a magazine of another calibre
		private String refusal;          //why what he holds cannot go there, told when he lets go (Vest.refuses)
		private final java.util.ArrayList<Spot> swapPlan = new java.util.ArrayList<>(); //for SWAP: where everything goes, the dragged item first
		private Item swapWorn;           //for SWAP from an equipment slot: the item to put on instead
		private Item stackOn;          //for STACK: the pile under the dragged one
		private Magazine loadInto;       //for LOAD: the magazine under the dragged rounds
		private MagGun gunInto;          //for LOAD: the gun under the dragged magazine
		private TestGun fitInto;         //for LOAD: the gun under the dragged part (GunPart)

		GridDrag( Belongings.Backpack pack, int width, int height ){
			super( 0, 0, width, height );
			this.pack = pack;
			//never swallow presses: the slots and buttons underneath still get their clicks
			blockLevel = NEVER_BLOCK;
		}

		private PointF local( Window w, PointF screen ){
			return local( w.camera, screen );
		}

		private PointF local( Camera c, PointF screen ){
			return c.screenToCamera( (int)screen.x, (int)screen.y );
		}

		//a point of the screen, in what this slot is drawn in
		private PointF at( InventorySlot s, PointF screen ){
			return s.camera().screenToCamera( (int)screen.x, (int)screen.y );
		}

		//is the point of the screen on this slot, where it can be seen?
		private boolean hits( InventorySlot s, PointF screen ){
			return s.camera().hitTest( screen.x, screen.y ) && inside( s, at( s, screen ) );
		}

		private boolean overCarried( PointF screen ){
			return carried.camera.hitTest( screen.x, screen.y );
		}

		private boolean inside( InventorySlot s, PointF p ){
			return p.x >= s.left() && p.x < s.right() && p.y >= s.top() && p.y < s.bottom();
		}

		@Override
		protected void onPointerDown( PointerEvent event ) {
			pressed( event, null );
		}

		@Override
		protected void onDrag( PointerEvent event ) {
			moved( event );
		}

		@Override
		protected void onPointerUp( PointerEvent event ) {
			released( event );
		}

		void pressedPart( PointerEvent event, TestGun gun, int place, Item part ){
			if (dragging) return;
			fromWnd = null;
			fromBox = null;
			fingerY = -1;
			partGun = gun;
			partPlace = place;
			downScreen = new PointF( event.current.x, event.current.y );
			slot = new InventorySlot( part );
			slot.visible = slot.active = false;
			WndBag.this.add( slot );
			from = PART;
		}

		void pressed( PointerEvent event, WndPackView inWindow ){
			//(a second finger turns what the first one holds)
			if (dragging){
				rotate();
				return;
			}
			slot = null;
			fromWnd = null;
			fromBox = null;
			dragging = false;
			fingerY = -1;
			downScreen = new PointF( event.current.x, event.current.y );

			if (inWindow != null){
				if (inWindow != packWnd && inWindow != chestWnd) return;
				PointF p = local( inWindow, downScreen );
				if (!inWindow.overGrid( p )) return;
				p = inWindow.toGrid( p );
				for (InventorySlot s : inWindow.slots){
					if (inside( s, p )){
						//Extract Pixel Dungeon: what is still being searched for cannot be taken yet
						if (s.item() != null && s.item().hidden()) return;
						slot = s;
						from = BAG;
						fromWnd = inWindow;
						fromBox = inWindow.bag;
						return;
					}
				}
				return;
			}

			for (InventorySlot s : gridSlots){
				if (hits( s, downScreen )){
					slot = s;
					from = GRID;
					return;
				}
			}
			for (CarriedPane pane : new CarriedPane[]{ pouchPane, vestPane }) if (pane != null) for (InventorySlot s : pane.slots){
				if (hits( s, downScreen )){
					slot = s;
					from = BAG;
					fromWnd = pane;
					fromBox = pane.box;
					return;
				}
			}
			for (EquipTarget t : equipTargets){
				if (t.equipped() != null && hits( t.slot, downScreen )){
					slot = t.slot;
					from = EQUIP;
					return;
				}
			}
			if (maxScroll() > 0 && overCarried( downScreen )) fingerY = downScreen.y;
		}

		private void forgetClosed(){
			if (gunWnd != null && gunWnd.parent == null) gunWnd = null;
			if (packWnd != null && packWnd.parent == null) packWnd = null;
			if (chestWnd != null && chestWnd.parent == null) chestWnd = null;
		}

		void moved( PointerEvent event ){
			if (WndBag.this.parent == null || slot != null && slot.parent == null){
				slot = null;
				dragging = false;
				return;
			}
			forgetClosed();
			PointF screen = new PointF( event.current.x, event.current.y );
			if (slot == null){
				if (fingerY >= 0){
					scrollNow( scroll + (fingerY - screen.y) / camera.zoom );
					fingerY = screen.y;
				}
				return;
			}

			if (!dragging){
				if (PointF.distance( local( WndBag.this, screen ), local( WndBag.this, downScreen ) ) < START_DISTANCE) return;
				startDrag();
			}

			placeGhost( screen );
		}

		private void startDrag(){
			dragging = true;
			slot.cancelPress();

			Item item = slot.item();
			rotated = from == EQUIP || from == PART ? false : item.gridRotated;
			PointF d = at( slot, downScreen );
			grab.set( d.x - slot.left(), d.y - slot.top() );
			if (from == EQUIP || from == PART || Math.abs( slot.width() - boxWidth() ) > 1 || Math.abs( slot.height() - boxHeight() ) > 1){
				//the equipment slot (his, or a body's) is not the item's size; hold the picture by its middle
				grab.set( boxWidth() / 2f, boxHeight() / 2f );
			}

			marker = new ColorBlock( 1, 1, FIT_COLOR );
			marker.visible = false;
			WndBag.this.add( marker );
			carriedMarker = new ColorBlock( 1, 1, FIT_COLOR );
			carriedMarker.visible = false;
			carried.add( carriedMarker );
			if (packWnd != null){
				packMarker = new ColorBlock( 1, 1, FIT_COLOR );
				packMarker.visible = false;
				packWnd.addToGrid( packMarker );
			}
			if (chestWnd != null){
				chestMarker = new ColorBlock( 1, 1, FIT_COLOR );
				chestMarker.visible = false;
				chestWnd.addToGrid( chestMarker );
			}

			//the picture is drawn over all the windows, in screen-wide UI coordinates, so it goes in the
			// front one (the backpack's window is shown last)
			ghost = item.gridIcon();
			if (ghost == null) ghost = new ItemSprite( item );
			ghost.originToCenter();
			ghost.angle = rotated ? 90 : 0;
			ghost.camera = PixelScene.uiCamera;
			Window front = gunWnd != null ? gunWnd : packWnd != null ? packWnd : chestWnd != null ? chestWnd : WndBag.this;
			front.add( ghost );
			if (item instanceof Magazine){
				count = RimPatch.label( front, "", 0, 0, RimPatch.BRIGHT );
				count.camera = PixelScene.uiCamera;
			}

			slot.alpha( 0.4f );
		}

		//turns the dragged item by 90 degrees, keeping the pointer at the middle of the picture
		void rotate(){
			if (!dragging) return;
			forgetClosed();
			Item item = slot.item();
			if (item.gridW() == item.gridH()) return;
			rotated = !rotated;
			ghost.angle = rotated ? 90 : 0;
			grab.set( boxWidth() / 2f, boxHeight() / 2f );
			placeGhost( lastScreen );
		}

		boolean dragging(){
			return dragging;
		}

		void fresh(){
			for (InventorySlot s : gridSlots) s.refresh();
			for (WndPackView w : new WndPackView[]{ packWnd, chestWnd }) if (w != null && w.parent != null) for (InventorySlot s : w.slots) s.refresh();
			for (CarriedPane pane : new CarriedPane[]{ pouchPane, vestPane }) if (pane != null) for (InventorySlot s : pane.slots) s.refresh();
			placeCount();
		}

		private void placeCount(){
			if (count == null || ghost == null) return;
			Magazine m = (Magazine) slot.item();
			String s = m.rounds + "/" + m.capacity();
			if (!s.equals( count.text() )) count.text( s );
			count.setPos( ghost.x + (ghost.width - count.width()) / 2f, ghost.y + ghost.height / 2f + boxHeight() / 2f + 1 );
			PixelScene.align( count );
		}

		private int cellsWide(){ Item i = slot.item(); return rotated ? i.gridH() : i.gridW(); }
		private int cellsHigh(){ Item i = slot.item(); return rotated ? i.gridW() : i.gridH(); }
		private int boxWidth(){ return spanWidth( cellsWide() ); }
		private int boxHeight(){ return spanHeight( cellsHigh() ); }

		private void placeGhost( PointF screen ){
			lastScreen.set( screen );
			Item item = slot.item();
			boolean heroReady = Dungeon.hero.hands();

			//picture centred on the item's box, as if the box were drawn where the pointer holds it
			PointF u = PixelScene.uiCamera.screenToCamera( (int)screen.x, (int)screen.y );
			ghost.x = u.x - grab.x + (boxWidth() - ghost.width) / 2f;
			ghost.y = u.y - grab.y + (boxHeight() - ghost.height) / 2f;
			PixelScene.align( ghost );
			placeCount();

			marker.visible = carriedMarker.visible = false;
			if (packMarker != null) packMarker.visible = false;
			if (chestMarker != null) chestMarker.visible = false;
			to = NONE;
			ok = false;
			refusal = null;
			wrongCalibre = false;
			toWnd = null;
			ghost.alpha( 1f );

			//goods of the smuggler's: over his own things or anywhere else but there they are laid on the table
			if (from == BAG && fromBox instanceof Counter && ((Counter) fromBox).his( item )){
				if (chestWnd == null) return;
				boolean covered = packWnd != null && packWnd.overWindow( local( packWnd, screen ) );
				PointF there = local( chestWnd, screen );
				overCounter( (Counter) fromBox, !covered && chestWnd.overWindow( there ) ? chestWnd.toGrid( there ) : null );
				return;
			}

			//over the window of a gun: a part, a magazine or rounds go on it
			if (gunWnd != null){
				gunWnd.light( null, false );
				gunWnd.lifted( -1 );
				if (from == PART){
					if (gunWnd.over( gunWnd.camera.screenToCamera( (int)screen.x, (int)screen.y ) )) return;
					gunWnd.lifted( partPlace );
				}
				if (gunWnd.over( gunWnd.camera.screenToCamera( (int)screen.x, (int)screen.y ) )){
					com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun g = openGun;
					if (from != EQUIP && g != null && item != g){
						if (planLoad( item, null, g )){
							to = LOAD;
							ok = true;
						} else if (item instanceof com.shatteredpixel.shatteredpixeldungeon.items.guns.GunPart) refusal = g.refuses( (com.shatteredpixel.shatteredpixeldungeon.items.guns.GunPart) item );
						if (ok || refusal != null || item instanceof Magazine) gunWnd.light( item, ok );
					}
					return;
				}
			}

			//over a side window? They are in front, so they hide what is under them (the backpack's is frontmost).
			for (WndPackView w : new WndPackView[]{ packWnd, chestWnd }){
				if (w == null) continue;
				PointF p = local( w, screen );
				if (!w.overWindow( p )) continue;
				if (!w.overGrid( p )) return;
				p = w.toGrid( p );
				overPane( w, p, w == chestWnd ? chestMarker : packMarker );
				return;
			}

			PointF p = local( WndBag.this, screen );

			//outside the windows
			if (p.x < chrome.x || p.x >= chrome.x + chrome.width || p.y < chrome.y || p.y >= chrome.y + chrome.height){
				to = DROP;
				ok = (heroReady || from != EQUIP && Dungeon.hero.canHandleMag()) && !(openChest instanceof Counter);
				if (ok) ghost.alpha( 0.6f );
				return;
			}

			//over an equipment slot?
			targetEquip = null;
			for (EquipTarget t : equipTargets){
				if (hits( t.slot, screen )){
					targetEquip = t;
					break;
				}
			}
			if (targetEquip != null){
				//dropping an equipped item back on its own slot does nothing
				if (from == EQUIP && targetEquip.slot == slot) return;
				//a magazine onto the gun worn there goes into it
				if (from != EQUIP && planLoad( item, null, targetEquip.equipped() )){
					to = LOAD;
					ok = true;
				} else if (targetEquip.equipped() instanceof Vest && !(item instanceof Vest) && !(item instanceof Armor)){
					//onto the vest he wears: a plate into its place (the front first), other things into its pockets
					targetBag = (Vest) targetEquip.equipped();
					refusal = targetBag.refuses( item );
					to = INTO;
					ok = !(from == BAG && fromBox == targetBag) && targetBag.findSpotInside( item, false ) && (from != EQUIP || heroReady);
				} else {
					to = EQUIP;
					ok = heroReady && targetEquip.accepts( item ) && (from != EQUIP || gunsCanSwap());
				}
				showMarker( targetEquip.kind == EquipTarget.PACK ? carriedMarker : marker, targetEquip.slot.left(), targetEquip.slot.top(),
						targetEquip.slot.width(), targetEquip.slot.height(), ok );
				return;
			}

			//what he carries, scrolled
			if (!overCarried( screen )) return;
			p = local( carried.camera, screen );
			for (CarriedPane pane : new CarriedPane[]{ pouchPane, vestPane }) if (pane != null && pane.over( p )){
				overPane( pane, p, carriedMarker );
				return;
			}
			float boxX = p.x - grab.x;
			float boxY = p.y - grab.y;

			//over a backpack carried in the worn one? The item goes into its first free spot.
			for (InventorySlot s : gridSlots){
				if (s != slot && boxOf( s.item() ) != null && !(item instanceof Vest && s.item() instanceof Vest) && inside( s, p )){
					targetBag = boxOf( s.item() );
					refusal = targetBag.refuses( item );
					to = INTO;
					ok = !(from == BAG && fromBox == targetBag)
							&& targetBag.findSpotInside( item, false )
							&& (from != EQUIP || heroReady);
					showMarker( carriedMarker, s.left(), s.top(), s.width(), s.height(), ok );
					if (ok) return;
					carriedMarker.visible = false;
					break;
				}
			}

			//otherwise the area under the pointer (pockets or backpack), and in it the nearest cell
			// for the box's top-left corner
			targetArea = -1;
			for (int area : new int[]{ Belongings.Backpack.POCKETS, Belongings.Backpack.PACK }){
				if (!pack.areaOpen( area )) continue;
				float l = areaLeft[area] - SLOT_MARGIN, t = areaTop[area] - SLOT_MARGIN;
				float r = areaLeft[area] + areaWidth( area ) + SLOT_MARGIN;
				float b = areaTop[area] + areaHeight( area ) + SLOT_MARGIN;
				if (p.x >= l && p.x < r && p.y >= t && p.y < b){
					targetArea = area;
					break;
				}
			}
			if (targetArea < 0) return;

			to = GRID;
			targetX = Math.round( (boxX - areaLeft[targetArea]) / pitchX( targetArea ) );
			targetY = Math.round( (boxY - areaTop[targetArea]) / (slotHeight + SLOT_MARGIN) );
			//(the finger is on the grid: what sticks out over its edge is moved in)
			targetX = Math.max( 0, Math.min( pack.cols( targetArea ) - cellsWide(), targetX ) );
			targetY = Math.max( 0, Math.min( pack.rows( targetArea ) - cellsHigh(), targetY ) );
			ok = pack.fits( item, targetArea, targetX, targetY, rotated )
					&& (from != EQUIP || heroReady)
					//the worn backpack cannot go into its own grid (it is taken off from its item menu)
					&& item != Dungeon.hero.belongings.pack;
			if (planLoad( item, null, slotUnder( gridSlots, p ) )){
				ok = true;
				to = LOAD;
			} else if (!ok && planStack( item, null, targetArea, slotUnder( gridSlots, p ) )){
				ok = true;
				to = STACK;
			} else if (!ok && planSwap( item, null, targetArea, slotUnder( gridSlots, p ) )){
				ok = true;
				to = SWAP;
			}

			//light up the cells it would take (clipped to the area)
			int x0 = Math.max( 0, targetX );
			int y0 = Math.max( 0, targetY );
			int x1 = Math.min( pack.cols( targetArea ), targetX + cellsWide() );
			int y1 = Math.min( pack.rows( targetArea ), targetY + cellsHigh() );
			if (x1 > x0 && y1 > y0){
				showMarker( carriedMarker, cellLeft( targetArea, x0 ), cellTop( targetArea, y0 ),
						cellLeft( targetArea, x1 - 1 ) + slotWidth - cellLeft( targetArea, x0 ),
						spanHeight( y1 - y0 ), ok );
			}
		}

		//over the cells of a side window or of the worn vest's pockets, at p in their coordinates; m: the marker drawn among them
		private void overPane( GridPane w, PointF p, ColorBlock m ){
			if (w.box() instanceof Counter){
				overCounter( (Counter) w.box(), p );
				return;
			}
			Item item = slot.item();
			boolean heroReady = Dungeon.hero.hands();
			//over a backpack lying in the chest? The item goes into its first free spot.
			for (InventorySlot s : w.slots()){
				//(one still being searched for takes nothing; one that has no room may change places instead)
				if (s != slot && boxOf( s.item() ) != null && !(item instanceof Vest && s.item() instanceof Vest) && !s.item().hidden() && inside( s, p )){
					targetBag = boxOf( s.item() );
					refusal = targetBag.refuses( item );
					to = INTO;
					ok = !(from == BAG && fromBox == targetBag)
							&& targetBag.findSpotInside( item, false )
							&& (from != EQUIP || heroReady);
					if (m != null) showMarker( m, s.left(), s.top(), s.width(), s.height(), ok );
					if (ok) return;
					if (m != null) m.visible = false;
					break;
				}
			}
			//(on the pack of a body, not opened yet: into its cells there)
			GridContainer box = w.box();
			if (box instanceof LootChest) for (InventorySlot s : w.slots()) if (s != slot && s.item() instanceof Rucksack && inside( s, p )){
				com.watabou.utils.Point free = ((LootChest) box).spotInPack( item );
				if (free == null) break;
				targetX = free.x;
				targetY = free.y;
				rotated = free.x != -1 && ((LootChest) box).turnedIn;
				refusal = box.refuses( item );
				to = BAG;
				toWnd = w;
				ok = refusal == null && (from != EQUIP || heroReady);
				if (m != null) showMarker( m, s.left(), s.top(), s.width(), s.height(), ok );
				return;
			}
			float boxX = p.x - grab.x, boxY = p.y - grab.y;
			com.watabou.utils.Point at = w.cellAt( item, boxX, boxY );
			targetX = at.x;
			targetY = at.y;
			if (box instanceof Rucksack){
				targetX = Math.max( 0, Math.min( box.packCols() - cellsWide(), targetX ) );
				targetY = Math.max( 0, Math.min( box.packRows() - cellsHigh(), targetY ) );
			}
			refusal = box.refuses( item );
			to = BAG;
			toWnd = w;
			ok = box.fitsInside( item, targetX, targetY, rotated ) && (from != EQUIP || heroReady);
			if (planLoad( item, box, slotUnder( w.slots(), p ) )){
				ok = true;
				to = LOAD;
			} else if (!ok && planStack( item, box, -1, slotUnder( w.slots(), p ) )){
				ok = true;
				to = STACK;
			} else if (!ok && planSwap( item, box, -1, slotUnder( w.slots(), p ) )){
				ok = true;
				to = SWAP;
			}

			int x0 = Math.max( 0, targetX ), y0 = Math.max( 0, targetY );
			int x1 = Math.min( box.packCols(), targetX + cellsWide() );
			int y1 = Math.min( box.packRows(), targetY + cellsHigh() );
			if (x1 > x0 && y1 > y0 && m != null){
				showMarker( m, w.cellLeft( x0, y0 ), w.cellTop( y0 ),
						w.spanWidth( x1 - x0 ), w.spanHeight( y1 - y0 ), ok );
			}
		}

		//what is dealt with (Counter): to the nearest place there that takes it, turned if it has to be. p: a point of its cells, or null
		private void overCounter( Counter counter, PointF p ){
			Item item = slot.item();
			refusal = counter.refuses( item );
			if (refusal != null) return;
			to = BAG;
			toWnd = chestWnd;
			int[] at;
			if (p == null) at = counter.away( item );
			else {
				com.watabou.utils.Point c = chestWnd.cellAt( item, p.x - grab.x, p.y - grab.y );
				at = counter.near( item, c.x, c.y, rotated );
			}
			ok = at != null && (from != EQUIP || Dungeon.hero.hands());
			if (at == null){
				refusal = Messages.get( WndBag.class, "no_space" );
				return;
			}
			if (rotated != (at[2] == 1)){
				rotated = !rotated;
				ghost.angle = rotated ? 90 : 0;
			}
			targetX = at[0];
			targetY = at[1];
			if (chestMarker != null) showMarker( chestMarker, chestWnd.cellLeft( targetX, targetY ), chestWnd.cellTop( targetY ), chestWnd.spanWidth( cellsWide() ), chestWnd.spanHeight( cellsHigh() ), ok );
		}

		private void showMarker( ColorBlock m, float x, float y, float w, float h, boolean fits ){
			m.visible = true;
			m.x = x;
			m.y = y;
			m.size( w, h );
			m.texture( TextureCache.createSolid( !fits ? BLOCKED_COLOR : (to == SWAP || (to == LOAD && loadInto != null && slot != null && loadInto.otherKind( slot.item() )) || (to == EQUIP && from == EQUIP)) ? SWAP_COLOR : FIT_COLOR ) );
		}

		private boolean stillHere( GridPane w ){
			return w != null && (w == packWnd || w == chestWnd || w == vestPane || w == pouchPane);
		}

		void released( PointerEvent event ){
			fingerY = -1;
			if (dragging){
				Item item = slot.item();
				slot.alpha( 1f );
				ghost.killAndErase();
				if (gunWnd != null) gunWnd.light( null, false );
				marker.killAndErase();
				carriedMarker.killAndErase();
				if (packMarker != null) packMarker.killAndErase();
				if (chestMarker != null) chestMarker.killAndErase();
				if (count != null) count.killAndErase();
				count = null;
				ghost = null;
				marker = carriedMarker = packMarker = chestMarker = null;

				//a side window may have closed meanwhile
				if (from == BAG && !stillHere( fromWnd )) ok = false;
				//(the last of these rounds went into a magazine meanwhile)
				if (from == GRID && !pack.items.contains( item ) || from == BAG && !fromBox.contents().contains( item )) ok = false;
				if ((to == BAG || ((to == SWAP || to == STACK) && toWnd != null)) && !stillHere( toWnd )) ok = false;

				if (wrongCalibre && to != LOAD){
					ok = false;
					refusal = Messages.get( Magazine.class, "calibre" );
				}
				if (!ok && refusal != null) GLog.w( refusal );
				moving = true;
				if (from == PART){
					if (ok) partTo( item );
				} else if (ok){
					switch (to){
						case DROP:
							com.shatteredpixel.shatteredpixeldungeon.items.InBox.keep();
							if (Dungeon.hero.ready || from == EQUIP) item.execute( Dungeon.hero, Item.AC_DROP );
							else if (item.mustKeep()) GLog.w( Messages.get( Item.class, "must_keep" ) );
							else Dungeon.level.drop( item.detachAll( Dungeon.hero.belongings.backpack ), Dungeon.hero.pos ).sprite.drop( Dungeon.hero.pos );
							rebuildPending = true;
							break;
						case STACK:
							stack( item );
							break;
						case LOAD:
							load( item );
							break;
						case SWAP:
							if (from == EQUIP)      swapWithWorn();
							else                    swap( item );
							break;
						case EQUIP:
							if (from == EQUIP)      swapGuns();
							else                    equip( item );
							break;
						case GRID:
							if (from == EQUIP)      unequipTo( item, targetArea, targetX, targetY, rotated );
							else if (from == BAG)   boxToGrid( item );
							else                    moveInGrid( item );
							break;
						case BAG:
							if (from == EQUIP)      unequipToBox( item, toWnd.box(), false );
							else if (from == GRID)  gridToBox( item, toWnd.box(), false );
							else if (fromBox == toWnd.box()) moveInBag( item );
							else                    boxToBox( item, toWnd.box(), false );
							break;
						case INTO:
							if (from == EQUIP)      unequipToBox( item, targetBag, true );
							else if (from == GRID)  gridToBox( item, targetBag, true );
							else                    boxToBox( item, targetBag, true );
							break;
					}
				}
			}
			moving = false;
			dragging = false;
			if (from == PART && slot != null) slot.killAndErase();
			slot = null;
		}

		//a part or a magazine out of a gun, to where he let go of it
		private void partTo( Item item ){
			Hero hero = Dungeon.hero;
			com.shatteredpixel.shatteredpixeldungeon.items.InBox.keep();
			rebuildPending = true;
			if (!hero.hands() || !com.shatteredpixel.shatteredpixeldungeon.items.InBox.atHand( partGun )) return;
			if (item instanceof Magazine){
				if (((MagGun) partGun).mag != item || !partGun.actions( hero ).contains( MagGun.AC_UNLOAD )) return;
				partGun.execute( hero, MagGun.AC_UNLOAD );
				if (((MagGun) partGun).mag == item) return;
			} else {
				partGun.unfit( hero, partPlace );
				if (partGun.part( partPlace ) == item) return;
			}
			//it is in his bags now, or at his feet; from there
			com.shatteredpixel.shatteredpixeldungeon.items.Heap feet = Dungeon.level.heaps.get( hero.pos );
			if (feet != null && feet.items.contains( item )){
				if (to == DROP) return;
				feet.remove( item );
				from = PART;
			} else if (pack.items.contains( item )){
				from = GRID;
			} else {
				fromBox = com.shatteredpixel.shatteredpixeldungeon.items.InBox.where( item );
				if (fromBox == null) return;
				from = BAG;
			}
			GridContainer box = to == BAG && toWnd != null ? toWnd.box() : to == INTO ? targetBag : null;
			boolean fits = to == GRID ? pack.fits( item, targetArea, targetX, targetY, rotated )
					: to == BAG ? box.fitsInside( item, targetX, targetY, rotated ) : to == INTO && box.findSpotInside( item, false );
			if (from == PART){
				if (fits && to == GRID){
					moveInGrid( item );
					pack.items.add( item );
				} else if (fits && spotIn( box, item, to == INTO )) box.contents().add( item );
				else Dungeon.level.drop( item, hero.pos ).sprite.drop();
			} else if (to == DROP){
				Dungeon.level.drop( item.detachAll( pack ), hero.pos ).sprite.drop( hero.pos );
			} else if (to == LOAD){
				load( item );
			} else if (fits){
				if (to == GRID && from == GRID)      moveInGrid( item );
				else if (to == GRID)                 boxToGrid( item );
				else if (from == GRID)               gridToBox( item, box, to == INTO );
				else if (fromBox != box)             boxToBox( item, box, to == INTO );
				else if (to == BAG)                  moveInBag( item );
			}
			Item.updateQuickslot();
			from = PART;
		}

		private boolean planLoad( Item item, GridContainer box, Item under ){
			loadInto = null;
			gunInto = null;
			fitInto = null;
			if (under == null || under.hidden() || from == BAG && fromBox instanceof Counter) return false;
			if (item instanceof com.shatteredpixel.shatteredpixeldungeon.items.guns.GunPart && under instanceof TestGun && Dungeon.hero.hands()
					&& ((TestGun) under).refuses( (com.shatteredpixel.shatteredpixeldungeon.items.guns.GunPart) item ) == null){
				fitInto = (TestGun) under;
				return true;
			}
			if (item instanceof Ammo && (under instanceof Magazine && !((Magazine) under).ammo().isInstance( item )
					|| under instanceof com.shatteredpixel.shatteredpixeldungeon.items.guns.InnerGun && !((com.shatteredpixel.shatteredpixeldungeon.items.guns.InnerGun) under).calibre( item ))){
				wrongCalibre = true;
			}
			if (!Dungeon.hero.canHandleMag()) return false;
			if (item instanceof Ammo && under instanceof Magazine && ((Magazine) under).takes( item )){
				loadInto = (Magazine) under;
				return true;
			}
			if ((item instanceof Magazine || item instanceof Ammo) && under instanceof MagGun && ((MagGun) under).takes( item )){
				gunInto = (MagGun) under;
				return true;
			}
			return false;
		}

		private void load( Item item ){
			if (fitInto != null) fitInto.fit( Dungeon.hero, (com.shatteredpixel.shatteredpixeldungeon.items.guns.GunPart) item );
			else if (loadInto != null) loadInto.fill( Dungeon.hero, (Ammo) item );
			else if (gunInto != null && item instanceof Ammo) ((InnerGun) gunInto).push( Dungeon.hero, (Ammo) item );
			else if (gunInto != null) gunInto.reload( Dungeon.hero, (Magazine) item );
			rebuildPending = true;
		}


		//is there a pile at the target that this one can go onto? On success targetX/targetY are its cell.
		private boolean planStack( Item item, GridContainer box, int area, Item under ){
			stackOn = null;
			if (!item.stackable || from == EQUIP) return false;
			if (under == null || !item.pilesWith( under )){
				//the pointer may be just beside the pile the picture lies on
				under = null;
				for (Item i : box == null ? pack.items : box.contents()){
					if (i != item && item.pilesWith( i ) && i.gridX == targetX && i.gridY == targetY
							&& (box != null || i.gridArea == area)) under = i;
				}
			}
			if (under == null || under.hidden()) return false;
			//a full pile takes no more, so the two may change places instead; but coins out of a chest still
			// go to the hero, next to it
			if (under.quantity() >= (box == null ? item.pileMax() : box.most( item )) && !(fromChest() && heros( box ))) return false;
			stackOn = under;
			targetX = under.gridX;
			targetY = under.gridY;
			return true;
		}

		private boolean fromChest(){
			return from == BAG && !withHero( fromBox );
		}

		//what does not fit on the pile stays where it was; out of a chest it goes into the hero's bags
		// instead, and stays in the chest only if there is no room there
		private void stack( Item coins ){
			int most = toWnd == null || toWnd.box() == null ? coins.pileMax() : toWnd.box().most( coins );
			int move = Math.max( 0, Math.min( coins.quantity(), most - stackOn.quantity() ) );
			boolean all = move == coins.quantity();
			if (all){
				if (fromChest()) fromBox.contents().remove( coins );
				else             coins.detachAll( pack );
			} else {
				coins.quantity( coins.quantity() - move );
			}
			stackOn.quantity( stackOn.quantity() + move );

			if (!all && fromChest() && heros( toWnd == null ? null : toWnd.box() )){
				int x = coins.gridX, y = coins.gridY;
				fromBox.contents().remove( coins );
				if (!coins.collect( pack )){
					coins.gridX = x;
					coins.gridY = y;
					fromBox.contents().add( coins );
				}
			}
			rebuildPending = true;
		}


		//where an item ends up: an area of the hero's grid (box null) or a side window's container
		private class Spot {
			Item item;
			GridContainer box;
			int area, x, y;
			boolean turned;

			Spot( Item item, GridContainer box, int area, int x, int y, boolean turned ){
				this.item = item; this.box = box; this.area = area;
				this.x = x; this.y = y; this.turned = turned;
			}
			int w(){ return turned ? item.gridH() : item.gridW(); }
			int h(){ return turned ? item.gridW() : item.gridH(); }
			boolean covers( Spot o ){
				return box == o.box && area == o.area
						&& x < o.x + o.w() && o.x < x + w() && y < o.y + o.h() && o.y < y + h();
			}
			//free, leaving out items without a cell (the ones being moved) and clear of the spots already planned
			boolean free( java.util.List<Spot> planned ){
				for (Spot s : planned){
					if (covers( s )) return false;
					//never two backpacks in the worn one
					if (box == null && s.box == null && item instanceof Rucksack && s.item instanceof Rucksack) return false;
				}
				if (box == null) return pack.fits( item, area, x, y, turned );
				return box.fitsInside( item, x, y, turned );
			}
			void apply(){
				if (box == null) item.gridArea = area;
				item.gridX = x;
				item.gridY = y;
				item.gridRotated = turned;
			}
		}

		private Spot spotNow( Item i, GridContainer box ){
			return new Spot( i, box, box == null ? i.gridArea : -1, i.gridX, i.gridY, i.gridRotated );
		}

		private Item slotUnder( java.util.List<InventorySlot> slots, PointF p ){
			for (InventorySlot s : slots){
				if (s != slot && s.item() != null && inside( s, p )) return s.item();
			}
			return null;
		}

		//works out a swap of the dragged item with what lies at the target (box, or an area of the hero's grid)
		// into swapPlan; false if there is none. Tries the cells under the dragged item first, then the corner
		// of the item under the pointer. On success targetX/targetY are the cells the dragged item takes.
		private boolean planSwap( Item item, GridContainer box, int area, Item under ){
			swapPlan.clear();
			swapWorn = null;
			if (from == PART) return false;
			if (from == EQUIP) return planWorn( item, box, area, under );
			if (planSwapAt( item, box, area, targetX, targetY )) return true;
			if (under == null || !planSwapAt( item, box, area, under.gridX, under.gridY )) return false;
			targetX = under.gridX;
			targetY = under.gridY;
			return true;
		}

		private boolean planSwapAt( Item item, GridContainer box, int area, int x, int y ){
			Spot old = spotNow( item, from == BAG ? fromBox : null );
			Spot dest = new Spot( item, box, area, x, y, rotated );

			//what is in the way
			java.util.ArrayList<Spot> others = new java.util.ArrayList<>();
			for (Item i : box == null ? pack.items : box.contents()){
				if (i == item || !i.takesCells() || i.gridX < 0) continue;
				Spot s = spotNow( i, box );
				if (!s.covers( dest )) continue;
				//not found yet, or the same stackable thing: stays put
				if (i.hidden() || (item.stackable && item.isSimilar( i ))) return false;
				others.add( s );
			}
			if (others.isEmpty()) return false;

			//everything that moves is lifted off its cells while the new spots are looked for, then put back
			item.gridX = -1;
			for (Spot s : others) s.item.gridX = -1;

			java.util.ArrayList<Spot> plan = new java.util.ArrayList<>();
			boolean works = dest.free( plan );
			if (works) plan.add( dest );
			for (Spot s : others){
				if (!works) break;
				Spot found = spotFor( s, dest, old, plan );
				works = found != null;
				if (works) plan.add( found );
			}

			old.apply();
			for (Spot s : others) s.apply();

			if (!works) return false;
			swapPlan.addAll( plan );
			return true;
		}

		//a place for an item pushed away, where the dragged item was
		private Spot spotFor( Spot s, Spot dest, Spot old, java.util.List<Spot> plan ){
			//in the same arrangement as it lay under the dragged item
			if (old.turned == dest.turned){
				Spot t = new Spot( s.item, old.box, old.area, old.x + s.x - dest.x, old.y + s.y - dest.y, s.turned );
				if (t.covers( old ) && t.free( plan )) return t;
			}
			//else the dragged item's corner, else anywhere touching its cells; as it lies, or turned
			for (boolean turned : new boolean[]{ s.turned, !s.turned }){
				Spot t = new Spot( s.item, old.box, old.area, old.x, old.y, turned );
				if (t.free( plan )) return t;
			}
			for (boolean turned : new boolean[]{ s.turned, !s.turned }){
				Spot t = new Spot( s.item, old.box, old.area, 0, 0, turned );
				for (t.y = old.y - t.h() + 1; t.y < old.y + old.h(); t.y++){
					for (t.x = old.x - t.w() + 1; t.x < old.x + old.w(); t.x++){
						if (t.free( plan )) return t;
					}
				}
			}
			return null;
		}

		//an equipped item dropped on one that can be worn in its slot: that one is put on instead
		private boolean planWorn( Item item, GridContainer box, int area, Item under ){
			if (under == null || under.hidden() || !Dungeon.hero.hands() || item instanceof Rucksack) return false;
			EquipTarget worn = null;
			for (EquipTarget t : equipTargets) if (t.slot == slot) worn = t;
			if (worn == null || !worn.accepts( under )) return false;

			Spot spot = spotNow( under, box );
			under.gridX = -1;
			boolean works = false;
			for (boolean turned : new boolean[]{ false, true }){
				if (new Spot( item, box, area, spot.x, spot.y, turned ).free( swapPlan )){
					works = true;
					targetX = spot.x;
					targetY = spot.y;
					break;
				}
			}
			spot.apply();
			if (!works) return false;
			targetEquip = worn;
			swapWorn = under;
			return true;
		}

		private void swapWithWorn(){
			//the same as dragging the other item onto the equipment slot
			from = toWnd != null ? BAG : GRID;
			fromWnd = toWnd;
			fromBox = toWnd != null ? toWnd.box() : null;
			for (EquipTarget t : equipTargets) if (t.slot == slot) targetEquip = t;
			equip( swapWorn );
		}

		//the two long guns change places, or one goes to the other, empty place; what is in his hands stays there
		private boolean gunsCanSwap(){
			return Dungeon.hero.belongings.gunSlot( slot.item() ) >= 0;
		}

		private void swapGuns(){
			Dungeon.hero.belongings.swapGuns();
			rebuildPending = true;
		}

		private java.util.List<Item> listOf( GridContainer box ){
			return box == null ? pack.items : box.contents();
		}

		private boolean heros( GridContainer box ){
			return box == null || withHero( box );
		}

		private void swap( Item item ){
			GridContainer boxA = from == BAG ? fromBox : null; //where the dragged item was
			GridContainer boxB = swapPlan.get( 0 ).box;        //where the others were
			java.util.ArrayList<Spot> old = new java.util.ArrayList<>();
			for (Spot s : swapPlan) old.add( spotNow( s.item, s.item == item ? boxA : boxB ) );

			if (boxA != boxB){
				//first everything off its list, then everything onto its new one, so there is always room
				for (Spot s : old){
					if (heros( s.box ) && !heros( s.box == boxA ? boxB : boxA )) s.item.detachAll( pack );
					else                                                         listOf( s.box ).remove( s.item );
				}
				for (int i = 0; i < swapPlan.size(); i++){
					Spot s = swapPlan.get( i );
					s.apply();
					//out of a chest into the hero's grid: picked up, as SPD does it; its cell is set again below
					if (s.box != null || heros( old.get( i ).box ) || !s.item.collect( pack )){
						if (!listOf( s.box ).contains( s.item )) listOf( s.box ).add( s.item );
					}
					s.apply();
				}
			}
			for (Spot s : swapPlan) s.apply();
			rebuildPending = true;
		}

		private void moveInGrid( Item item ){
			item.gridArea = targetArea;
			item.gridX = targetX;
			item.gridY = targetY;
			item.gridRotated = rotated;
			rebuildPending = true;
		}
		private void moveInBag( Item item ){
			item.gridX = targetX;
			item.gridY = targetY;
			item.gridRotated = rotated;
			rebuildPending = true;
		}

		//--- moving items between the hero's grid, a carried backpack and an open chest ---
		// Items that stay with the hero move between the hero's lists directly, so quickslots stay.
		// Items going into a chest leave the hero (SPD's detach: quickslot cleared, the item's own detach
		// effects); items coming out of one are collected (SPD's pick-up bookkeeping), then put on the cell
		// they were dropped on.

		//sets the item's spot in a container: the target cell, or (anySpot) its first free spot
		private boolean spotIn( GridContainer box, Item item, boolean anySpot ){
			if (anySpot) return box.findSpotInside( item, true );
			item.gridX = targetX;
			item.gridY = targetY;
			item.gridRotated = rotated;
			return true;
		}

		//hero's grid -> a side window's container (carried backpack or chest)
		private void gridToBox( Item item, GridContainer box, boolean anySpot ){
			if (onlyPart( item, box )) return;
			if (box instanceof Counter) ((Counter) box).cameFrom( item );
			if (!spotIn( box, item, anySpot )) return;
			if (!withHero( box )) item.detachAll( pack );
			else                  pack.items.remove( item );
			box.contents().add( item );
			rebuildPending = true;
		}

		//side window -> hero's grid
		private void boxToGrid( Item item ){
			if (!withHero( fromBox )){
				int x = item.gridX, y = item.gridY;
				boolean turned = item.gridRotated;
				fromBox.contents().remove( item );
				if (!item.collect( pack )){
					item.gridX = x; item.gridY = y; item.gridRotated = turned;
					fromBox.contents().add( item );
					rebuildPending = true;
					return;
				}
				//collect() put it in the first free cell (or onto a stack of the same items)
				if (pack.items.contains( item ) && pack.fits( item, targetArea, targetX, targetY, rotated )){
					item.gridArea = targetArea;
					item.gridX = targetX;
					item.gridY = targetY;
					item.gridRotated = rotated;
				}
			} else {
				fromBox.contents().remove( item );
				item.gridArea = targetArea;
				item.gridX = targetX;
				item.gridY = targetY;
				item.gridRotated = rotated;
				pack.items.add( item );
			}
			rebuildPending = true;
		}

		//one side window -> the other (carried backpack <-> chest), or onto a carried backpack's slot
		private void boxToBox( Item item, GridContainer box, boolean anySpot ){
			if (onlyPart( item, box )) return;
			if (box instanceof Counter) ((Counter) box).cameFrom( item );
			int x = item.gridX, y = item.gridY;
			boolean turned = item.gridRotated;
			if (!spotIn( box, item, anySpot )){
				item.gridX = x; item.gridY = y; item.gridRotated = turned;
				return;
			}
			if (withHero( fromBox ) && !withHero( box )) item.detachAll( pack ); //leaves the hero
			else                                         fromBox.contents().remove( item );
			box.contents().add( item );
			rebuildPending = true;
		}

		//--- quick move: clicking an item with the quick move key held (Ctrl) sends it to the other side ---
		// Something is open beside the inventory: between the hero and it (a chest or the storage first, then an open
		// carried backpack). Only the inventory is open: between the pockets and the backpack, and worn things are taken off.

		//start: GRID, EQUIP or BAG (then inWindow is the side window)
		boolean quickMove( Item item, int start, GridPane inWindow ){
			if (dragging || item == null || item.hidden() || item == Dungeon.hero.belongings.pack) return false;
			if (start == EQUIP && !Dungeon.hero.hands()) return false;
			from = start;
			fromWnd = inWindow;
			fromBox = inWindow == null ? null : inWindow.box();
			toWnd = null;

			//before somebody: up on the table, or back
			if (openChest instanceof Counter){
				Counter c = (Counter) openChest;
				String no = fromBox == c ? null : c.refuses( item );
				if (fromBox != c){
					if (no != null || !quickTo( item, c )) GLog.w( no != null ? no : Messages.get( WndBag.class, "no_space" ) );
				} else if (c.his( item )) ((com.shatteredpixel.shatteredpixeldungeon.items.Trade) c).toggle( item );
				else c.giveBack( item );
				rebuildPending = true;
				return true;
			}

			GridContainer box = null; //null: into the hero's own grid
			if (from != BAG || withHero( fromBox )){
				if (openChest != null)                               box = openChest;
				//(his pockets are full or too small: into the pack on him)
				if (box instanceof LootChest && openPack != null && ((LootChest) box).packIs( openPack ) && (openPack.findSpotInside( item, false ) || !box.findSpotInside( item, false ))) box = openPack;
				else if (from != BAG && openPack != null && withHero( openPack )) box = openPack;
			}

			if (box == null && from != EQUIP && Dungeon.hero.hands() && !(item instanceof TestGun) && (Belongings.hasPlace( item ) || item instanceof Rucksack)){
				for (EquipTarget t : equipTargets) if (t.equipped() == null && t.accepts( item )){
					targetEquip = t;
					equip( item );
					return true;
				}
			}
			if (box == null && from != EQUIP && Dungeon.hero.hands() && Dungeon.hero.belongings.freeGunSlot( item ) >= 0){
				int free = Dungeon.hero.belongings.freeGunSlot( item );
				for (EquipTarget t : equipTargets) if (t.kind == free) targetEquip = t;
				equip( item );
				return true;
			}

			boolean moved;
			if (item.stackable && from != EQUIP){
				moved = quickCoins( item, box );
			} else {
				moved = quickTo( item, box );
			}
			if (!moved) GLog.w( Messages.get( WndBag.class, "no_space" ) );
			else        rebuildPending = true;
			return true;
		}

		private boolean onlyPart( Item item, GridContainer box ){
			int most = box.most( item );
			if (item.quantity() <= most) return false;
			Item part = item.split( most );
			if (part == null) return false;
			part.gridX = -1;
			if (box instanceof Counter) ((Counter) box).splitFrom( part, item );
			if (box.findSpotInside( part, true )) box.contents().add( part );
			else item.quantity( item.quantity() + part.quantity() );
			Item.updateQuickslot();
			rebuildPending = true;
			return true;
		}

		private boolean quickTo( Item item, GridContainer box ){
			if (box != null){
				if (!box.findSpotInside( item, false )) return false;
				if (from == EQUIP)     unequipToBox( item, box, true );
				else if (from == GRID) gridToBox( item, box, true );
				else                   boxToBox( item, box, true );
				return true;
			}
			if (from == BAG && !withHero( fromBox )){
				//picked up as SPD does it; a full pack leaves it where it was
				int x = item.gridX, y = item.gridY;
				boolean turned = item.gridRotated;
				fromBox.contents().remove( item );
				if (item.collect( pack )) return true;
				item.gridX = x; item.gridY = y; item.gridRotated = turned;
				fromBox.contents().add( item );
				return false;
			}
			int[] areas = { Belongings.Backpack.PACK, Belongings.Backpack.POCKETS };
			if (from == GRID) areas = new int[]{ item.gridArea == Belongings.Backpack.PACK ? Belongings.Backpack.POCKETS : Belongings.Backpack.PACK };
			for (int area : areas){
				if (!findCell( item, area )) continue;
				if (from == EQUIP)    unequipTo( item, targetArea, targetX, targetY, rotated );
				else if (from == BAG) boxToGrid( item );
				else                  moveInGrid( item );
				return true;
			}
			//else into the pockets of the vest he wears
			Vest vest = pocketVest();
			if (vest != null && from != BAG && !(item instanceof com.shatteredpixel.shatteredpixeldungeon.items.gear.Plate) && vest.findSpotInside( item, false )) return quickTo( item, vest );
			return false;
		}

		//the first free place in an area of the hero's grid, into targetArea, targetX, targetY and rotated
		private boolean findCell( Item item, int area ){
			if (!pack.areaOpen( area )) return false;
			for (boolean turned : new boolean[]{ false, true }){
				for (int y = 0; y < pack.rows( area ); y++){
					for (int x = 0; x < pack.cols( area ); x++){
						if (pack.fits( item, area, x, y, turned )){
							targetArea = area;
							targetX = x;
							targetY = y;
							rotated = turned;
							return true;
						}
					}
				}
			}
			return false;
		}

		private boolean quickCoins( Item coins, GridContainer box ){
			boolean any = false;
			java.util.ArrayList<Item> there = new java.util.ArrayList<>( listOf( box ) );
			//also in the pockets of his vest; between his pockets and his backpack only the piles on the other side
			if (box == null && pocketVest() != null && pocketVest() != fromBox) there.addAll( pocketVest().contents() );
			for (Item i : there){
				if (i == coins || !coins.pilesWith( i ) || i.hidden()) continue;
				if (box == null && from == GRID && listOf( null ).contains( i ) && i.gridArea == coins.gridArea) continue;
				int move = Math.min( coins.quantity(), (box == null ? coins.pileMax() : box.most( coins )) - i.quantity() );
				if (move <= 0) continue;
				any = true;
				i.quantity( i.quantity() + move );
				if (move == coins.quantity()){
					if (fromChest()) fromBox.contents().remove( coins );
					else             coins.detachAll( pack );
					return true;
				}
				coins.quantity( coins.quantity() - move );
			}
			return quickTo( coins, box ) || any;
		}

		//item -> equipment slot. Whatever was equipped there goes back to where the new item was,
		// if it fits there (into the carried backpack or the chest too, if the item came from it).
		private void equip( Item item ){
			Hero hero = Dungeon.hero;
			boolean fromChest = from == BAG && !withHero( fromBox );
			int oldArea = item.gridArea, oldX = item.gridX, oldY = item.gridY;
			boolean oldTurn = item.gridRotated;

			//guns and headsets are only put in their places; what was there goes back to where the new one was, else into the
			// bags, else at his feet
			if (Belongings.hasPlace( item )){
				listOf( from == BAG ? fromBox : null ).remove( item );
				Item old = takeOff( targetEquip.equipped() );
				if (item instanceof TestGun) hero.belongings.putGun( targetEquip.kind, (TestGun) item );
				if (old != null){
					boolean placed = false;
					for (boolean turned : new boolean[]{ false, true }){
						Spot s = new Spot( old, from == BAG ? fromBox : null, oldArea, oldX, oldY, turned );
						if (placed || !s.free( new java.util.ArrayList<>() )) continue;
						s.apply();
						listOf( s.box ).add( old );
						placed = true;
					}
					if (!placed && !old.collect( pack )) Dungeon.level.drop( old, hero.pos ).sprite.drop();
					else if (fromChest && placed) Dungeon.quickslot.clearItem( old );
				}
				if (item instanceof TestHeadset) TestHeadset.change( hero, (TestHeadset) item );
				else if (item instanceof com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet) com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet.wear( hero, (com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet) item );
				else if (item instanceof Vest)   Vest.wear( hero, (Vest) item );
				else                             Sample.INSTANCE.play( Assets.Sounds.UNLOCK, 0.8f, 1f );
				Item.updateQuickslot();
				rebuildPending = true;
				return;
			}

			//an item in a chest is handed to the hero first, as SPD's equipping expects
			if (fromChest){
				fromBox.contents().remove( item );
				pack.items.add( item );
			}

			//backpacks handle the one taken off themselves
			if (item instanceof Rucksack){
				Rucksack old = hero.belongings.pack;
				if (((Rucksack) item).doEquip( hero )){
					//the backpack taken off goes into the chest where the new one was, if it fits there
					if (fromChest && old != null && pack.items.contains( old )){
						for (boolean turned : new boolean[]{ false, true }){
							if (fromBox.fitsInside( old, oldX, oldY, turned )){
								old.detachAll( pack );
								old.gridX = oldX; old.gridY = oldY; old.gridRotated = turned;
								fromBox.contents().add( old );
								break;
							}
						}
					}
				} else if (fromChest && pack.items.remove( item )){
					item.gridX = oldX; item.gridY = oldY; item.gridRotated = oldTurn;
					fromBox.contents().add( item );
				}
				rebuildPending = true;
				return;
			}

			Item previous = targetEquip.equipped();

			if (((EquipableItem) item).doEquip( hero )){
				if (previous != null && pack.items.contains( previous )){
					for (boolean turned : new boolean[]{ false, true }){
						if (from == BAG){
							if (fromBox.fitsInside( previous, oldX, oldY, turned )){
								if (fromChest) previous.detachAll( pack );
								else           pack.items.remove( previous );
								previous.gridX = oldX;
								previous.gridY = oldY;
								previous.gridRotated = turned;
								fromBox.contents().add( previous );
								break;
							}
						} else if (pack.fits( previous, oldArea, oldX, oldY, turned )){
							previous.gridArea = oldArea;
							previous.gridX = oldX;
							previous.gridY = oldY;
							previous.gridRotated = turned;
							break;
						}
					}
				}
				//the item now lives in the equipment slot, not in a grid
				item.gridX = item.gridY = -1;
				item.gridRotated = false;
			} else if (fromChest && pack.items.remove( item )){
				//could not be put on (e.g. a cursed item in the slot): back into the chest
				item.gridX = oldX; item.gridY = oldY; item.gridRotated = oldTurn;
				fromBox.contents().add( item );
			}
			rebuildPending = true;
		}

		//a gun or a headset out of its place, not yet anywhere else
		private Item takeOff( Item item ){
			Belongings b = Dungeon.hero.belongings;
			if (item instanceof TestGun)          b.takeGun( b.gunSlot( item ) );
			else if (item instanceof TestHeadset) b.headset = null;
			else if (item instanceof com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet) b.helmet = null;
			else if (item instanceof Vest)        b.vest = null;
			return item;
		}

		//equipment slot -> cell (x, y) of an area (pockets or backpack)
		private void unequipTo( Item item, int area, int x, int y, boolean turned ){
			if (Belongings.hasPlace( item )){
				takeOff( item );
				new Spot( item, null, area, x, y, turned ).apply();
				pack.items.add( item );
				if (item instanceof TestHeadset) TestHeadset.change( Dungeon.hero, null );
				else if (item instanceof com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet) com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet.wear( Dungeon.hero, null );
				else if (item instanceof Vest)   Vest.wear( Dungeon.hero, null );
				Item.updateQuickslot();
				rebuildPending = true;
				return;
			}
			if (((EquipableItem) item).doUnequip( Dungeon.hero, true, true )){
				if (pack.contains( item ) && pack.fits( item, area, x, y, turned )){
					item.gridArea = area;
					item.gridX = x;
					item.gridY = y;
					item.gridRotated = turned;
				}
			}
			rebuildPending = true;
		}

		//equipment slot -> a side window's container: on the target cell, or (anySpot) its first free spot
		private void unequipToBox( Item item, GridContainer box, boolean anySpot ){
			int quickslot = Dungeon.quickslot.getSlot( item );
			//the spot is worked out before taking it off, so a cursed or failed unequip changes nothing
			int x = targetX, y = targetY;
			boolean turned = rotated;
			if (anySpot){
				if (!box.findSpotInside( item, true )) return;
				x = item.gridX; y = item.gridY; turned = item.gridRotated;
			}
			if (Belongings.hasPlace( item )){
				takeOff( item );
				new Spot( item, box, -1, x, y, turned ).apply();
				box.contents().add( item );
				if (!withHero( box )) Dungeon.quickslot.clearItem( item );
				if (item instanceof TestHeadset) TestHeadset.change( Dungeon.hero, null );
				else if (item instanceof com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet) com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet.wear( Dungeon.hero, null );
				else if (item instanceof Vest)   Vest.wear( Dungeon.hero, null );
				Item.updateQuickslot();
				rebuildPending = true;
				return;
			}
			if (item instanceof Rucksack){
				//the worn backpack comes off from its item menu
				return;
			}
			if (((EquipableItem) item).doUnequip( Dungeon.hero, false, true )){
				item.gridX = x;
				item.gridY = y;
				item.gridRotated = turned;
				box.contents().add( item );
				//it stays with the hero in a carried backpack, but not in a chest
				if (!withHero( box ))         Dungeon.quickslot.clearItem( item );
				else if (quickslot != -1)      Dungeon.quickslot.setSlot( quickslot, item );
			}
			rebuildPending = true;
		}
	}

	@Override
	public boolean onSignal(KeyEvent event) {
		//Extract Pixel Dungeon: R turns the item being dragged
		if (drag != null && drag.dragging() && event.code == Input.Keys.R) {
			if (event.pressed) drag.rotate();
			return true;
		}
		if (event.pressed && KeyBindings.getActionForKey( event ) == SPDAction.INVENTORY) {
			onBackPressed();
			return true;
		} else {
			return super.onSignal(event);
		}
	}
	
	@Override
	public void onBackPressed() {
		if (selector != null) {
			selector.onSelect( null );
		}
		super.onBackPressed();
	}
	
	@Override
	protected void onClick( Tab tab ) {
		instant = true;
		hide();
		Window w = new WndBag(((BagTab) tab).bag, selector);
		if (Game.scene() instanceof GameScene){
			GameScene.show(w);
		} else {
			Game.scene().addToFront(w);
		}
		instant = false;
	}
	
	@Override
	public void hide() {
		super.hide();
		if (INSTANCE == this){
			INSTANCE = null;
		}
		//Extract Pixel Dungeon: the carried backpack's window goes with this one. It reopens after a rebuild,
		// but not after the inventory is closed.
		if (packWnd != null){
			packWnd.hide();
			packWnd = null;
		}
		if (chestWnd != null){
			chestWnd.hide();
			chestWnd = null;
		}
		if (gunWnd != null){
			gunWnd.hide();
			gunWnd = null;
		}
		if (!rebuilding){
			openGun = null;
			openPack = null;
			openChest = null;
		}
	}
	
	@Override
	protected int tabHeight() {
		return hasTabs() ? 20 : chrome.marginBottom();
	}
	
	private Image icon( Bag bag ) {
		if (bag instanceof VelvetPouch) {
			return Icons.get( Icons.SEED_POUCH );
		} else if (bag instanceof ScrollHolder) {
			return Icons.get( Icons.SCROLL_HOLDER );
		} else if (bag instanceof MagicalHolster) {
			return Icons.get( Icons.WAND_HOLSTER );
		} else if (bag instanceof PotionBandolier) {
			return Icons.get( Icons.POTION_BANDOLIER );
		} else {
			return Icons.get( Icons.BACKPACK );
		}
	}
	
	private class BagTab extends IconTab {

		private Bag bag;
		private int index;
		
		public BagTab( Bag bag, int index ) {
			super( icon(bag) );
			
			this.bag = bag;
			this.index = index;
		}

		@Override
		public GameAction keyAction() {
			switch (index){
				case 1: default:
					return SPDAction.BAG_1;
				case 2:
					return SPDAction.BAG_2;
				case 3:
					return SPDAction.BAG_3;
				case 4:
					return SPDAction.BAG_4;
				case 5:
					return SPDAction.BAG_5;
			}
		}

		@Override
		protected String hoverText() {
			return Messages.titleCase(bag.name());
		}
	}
	
	public static class Placeholder extends Item {

		public Placeholder(int image ) {
			this.image = image;
		}

		@Override
		public String name() {
			return null;
		}

		@Override
		public boolean isIdentified() {
			return true;
		}
		
		@Override
		public boolean isEquipped( Hero hero ) {
			return true;
		}
	}

	public abstract static class ItemSelector {
		public abstract String textPrompt();
		public Class<?extends Bag> preferredBag(){
			return null; //defaults to last bag opened
		}
		public boolean hideAfterSelecting(){
			return true; //defaults to hiding the window when an item is picked
		}
		public abstract boolean itemSelectable( Item item );
		public abstract void onSelect( Item item );
	}
}
