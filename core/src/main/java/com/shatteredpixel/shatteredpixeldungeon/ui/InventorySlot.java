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

package com.shatteredpixel.shatteredpixeldungeon.ui;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.items.LootChest;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;

public class InventorySlot extends ItemSlot {

	private static final int NORMAL		= 0xE023282A;
	private static final int ITEM_EDGE	= 0xFF4B5254;
	public static final int EMPTY_BG    = 0xA0131415;
	public static final int EMPTY_EDGE  = 0xFF2A2D2F;
	private static final float GRADE_BG = 0.34f, GRADE_EDGE = 0.75f;

	private static int mix( int a, int b, float t ){
		int r = Math.round( ((a >> 16) & 0xFF) * (1-t) + ((b >> 16) & 0xFF) * t );
		int g = Math.round( ((a >> 8) & 0xFF) * (1-t) + ((b >> 8) & 0xFF) * t );
		int bl = Math.round( (a & 0xFF) * (1-t) + (b & 0xFF) * t );
		return (a & 0xFF000000) | (r << 16) | (g << 8) | bl;
	}

	//Extract Pixel Dungeon: an item's slot shows its grade colours, a border around a background
	private static final int BORDER_WIDTH = 1;

	private Frame border;
	private ColorBlock bg;
	private ItemGrade grade; //null for an empty slot

	public InventorySlot( Item item ) {

		super( item );
		//numbers stay off the edge
		setMargins( 2, 2, 2, 2 );
	}

	@Override
	protected void createChildren() {
		border = new Frame();
		add( border );

		bg = new ColorBlock( 1, 1, NORMAL );
		add( bg );

		super.createChildren();

		gaugeTrack = new ColorBlock( 1, 1, GAUGE_TRACK );
		gaugeTrack.visible = false;
		add( gaugeTrack );
		gaugeFill = new ColorBlock( 1, 1, GAUGE_FILL );
		gaugeFill.visible = false;
		add( gaugeFill );

		pips = new ColorBlock[3];
		for (int i = 0; i < pips.length; i++){
			pips[i] = new ColorBlock( 1, 1, 0xFFFFFFFF );
			pips[i].visible = false;
			add( pips[i] );
		}
	}

	//Extract Pixel Dungeon: how full a magazine is (Item.fillLevel), three pieces along the bottom of its cell,
	// seen at a glance: 3 green plenty, 2 yellow about half, 1 red almost empty, all dark empty.
	// No initial value: see wasHidden below.
	private ColorBlock[] pips;
	private static final int[] PIP_COLOR = { 0xFF2C2F31, 0xFFB5493C, 0xFFB8A04A, 0xFF7F9A55 };
	private static final int WORN_PIPS = 30; //their width in a place of the equipment
	private static final int PIP_GAP = 1;

	//what has changed in it while its window stays as it is
	public void refresh(){
		if (item == null || item.hidden()) return;
		updateText();
		placePips();
	}

	private void placePips(){
		if (pips == null) return;
		int level = item == null || item.hidden() ? -1 : item.fillLevel();
		//across the cell; in a place of the equipment short, at the bottom right
		float all = worn ? Math.min( WORN_PIPS, width - 6 ) : width - 2*GAUGE_INSET;
		float w = (all - (pips.length - 1) * PIP_GAP) / (float)pips.length;
		float left = worn ? x + width - 3 - all : x + GAUGE_INSET;
		for (int i = 0; i < pips.length; i++){
			ColorBlock p = pips[i];
			p.visible = level >= 0;
			if (!p.visible) continue;
			p.texture( TextureCache.createSolid( i < level ? PIP_COLOR[level] : GAUGE_TRACK ) );
			p.size( (int)w, GAUGE_HEIGHT );
			p.x = left + i * ((int)w + PIP_GAP);
			p.y = y + height - (worn ? 3 : GAUGE_INSET) - GAUGE_HEIGHT;
			PixelScene.align( p );
			bringToFront( p );
		}
	}

	@Override
	protected void layout() {
		border.place( x, y, width, height, BORDER_WIDTH );

		int inset = border.visible ? BORDER_WIDTH : 0;
		bg.size(width - 2*inset, height - 2*inset);
		bg.x = x + inset;
		bg.y = y + inset;

		super.layout();

		//centred on the slot; a rotated icon turns around its own centre, so the same position works
		if (gridIcon != null){
			gridIcon.x = x + (width - gridIcon.width()) / 2f;
			gridIcon.y = y + (height - gridIcon.height()) / 2f;
			//in a place of the equipment its name is above it
			if (worn) gridIcon.y = y + PLACE_HEAD + (height - PLACE_HEAD - foot() - gridIcon.height()) / 2f;
			PixelScene.align(gridIcon);
		}
		if (worn && placeName != null){
			placeName.setPos( x + 3, y + 3 );
			PixelScene.align( placeName );
		}
		if (worn && itemName != null){
			itemName.setPos( x + 3, y + height - 3 - itemName.height() );
			PixelScene.align( itemName );
		}
		if (cost != null){
			cost.x = x + 2;
			cost.y = y + 2;
			PixelScene.align( cost );
			bringToFront( cost );
		}
		placePips();
		//a number stands above the pips
		if (pips != null && pips[0].visible && status != null) status.y -= GAUGE_HEIGHT + 1;
	}

	//Extract Pixel Dungeon: an item found in a chest but not yet known shows only how many cells it takes: a plain box
	// with a gauge along its bottom. The gauge fills with each turn of rummaging (LootChest.searchTick),
	// and when it is full the item comes to light.
	private static final int HIDDEN_BG     = 0xE02B2D2E;
	private static final int HIDDEN_BORDER = 0xFF5A5F61;
	private static final int GAUGE_TRACK   = 0xFF0B0C0C;
	private static final int GAUGE_FILL    = 0xFFC9C7B8;
	private static final int GAUGE_INSET   = 2;
	private static final int GAUGE_HEIGHT  = 2;

	//no initial values here: ItemSlot's constructor calls item() before this class's field initializers run, and an
	// initializer would then wipe what item() set (a chest item stayed in its hidden look after it was found)
	private boolean wasHidden;
	private ColorBlock gaugeTrack;
	private ColorBlock gaugeFill;

	private float shown; //set in item(); no initial value, see above

	private float searchDone(){
		return item.searchTotal <= 0 ? 1f : (item.searchTotal - item.searchLeft) / (float)item.searchTotal;
	}

	//how far the gauge may go now
	private float gaugeGoal(){
		if (!item.hidden() || item.searchTotal <= 0) return 1f;
		float done = item.searchTotal - item.searchLeft;
		if (searchedNow()) done += 1;
		return Math.min( 1f, done / item.searchTotal );
	}

	private void advanceGauge(){
		float goal = gaugeGoal();
		if (shown >= goal) return;
		float perTurn = item.searchTotal <= 0 ? 1f : 1f / item.searchTotal;
		float speed = perTurn / LootChest.SEARCH_DELAY;
		//far behind (the window was just opened on a part-searched item, or the turns ran ahead): catch up quicker
		if (goal - shown > 1.5f * perTurn) speed *= 3f;
		shown = Math.min( goal, shown + speed * Game.elapsed );
		item.searchShown = shown;
	}

	private boolean searchedNow(){
		return Dungeon.hero != null && Dungeon.hero.searchChest != null && Dungeon.hero.magJob == null && Dungeon.hero.searchChest.searching() == item;
	}

	//the gauge shows on the item being searched now, on any that were partly searched before, and on one just found
	private boolean showsGauge(){
		return !item.hidden() || item.searchLeft < item.searchTotal || searchedNow() || shown > 0;
	}

	private void showSearch(){
		//the picture stays out of sight; ItemSprite turns itself visible again every frame, so this runs each update
		if (sprite != null) sprite.visible( false );
		if (gridIcon != null) gridIcon.visible = false;

		boolean gauge = showsGauge();
		gaugeTrack.visible = gaugeFill.visible = gauge;
		if (!gauge) return;
		float w = width - 2*GAUGE_INSET;
		gaugeTrack.size( w, GAUGE_HEIGHT );
		gaugeTrack.x = x + GAUGE_INSET;
		gaugeTrack.y = y + height - GAUGE_INSET - GAUGE_HEIGHT;
		gaugeFill.size( Math.round( w * shown ), GAUGE_HEIGHT );
		gaugeFill.x = gaugeTrack.x;
		gaugeFill.y = gaugeTrack.y;
		gaugeFill.visible = gaugeFill.width > 0;
	}

	private void hideGauge(){
		if (gaugeTrack != null) gaugeTrack.visible = false;
		if (gaugeFill != null) gaugeFill.visible = false;
	}

	//Extract Pixel Dungeon: picture used in the backpack grid for an item that covers several cells
	private Image gridIcon;
	private int gridLook; //the item's picture when it was made: some change with what is left in them (ClipSks)

	//what it costs, or what is paid for it, in its corner (Trade)
	private com.watabou.noosa.BitmapText cost;

	public void price( int notes ){
		if (notes <= 0 || item == null || item.hidden()) return;
		cost = new com.watabou.noosa.BitmapText( Integer.toString( notes ), PixelScene.pixelFont );
		cost.hardlight( 0x9CC486 );
		cost.measure();
		add( cost );
		layout();
	}

	//called by the backpack grid; swaps the 16x16 sprite for the item's grid picture, if it has one
	// Calling it again (after the item was moved or turned) only updates the turn.
	public void showGridIcon(){
		if (item == null) return;
		if (gridIcon == null) {
			Image icon = item.gridIcon();
			if (icon == null) return;

			gridIcon = icon;
			gridLook = item.gridLook();
			gridIcon.originToCenter();
			gridIcon.alpha( sprite.alpha() );
			add( gridIcon );
			//take the 16x16 sprite out of the slot: hiding it is not enough, because ItemSprite.update()
			// turns an item sprite without a heap visible again every frame
			remove( sprite );
			//how many uses are left stays readable over it
			bringToFront( status );
			bringToFront( extra );
			bringToFront( level );
		}
		gridIcon.angle = item.gridRotated ? 90 : 0;
		if (item.hidden()) showSearch();
		layout();
	}

	public void showInVest( boolean numbers ){
		showGridIcon();
		if (gridIcon == null) return;
		int zoom = Math.round( PixelScene.uiCamera.zoom );
		gridIcon.origin.set( 0, 0 );
		gridIcon.scale.set( Math.max( 1, Math.round( IN_VEST * zoom ) ) / (float)zoom );
		if (!numbers) remove( status );
		layout();
	}
	private static final float IN_VEST = 0.6f; //(vests_worn.png against armor_inventory.png: 46 to 81)

	private static final int PLACE_BG = 0xD817191A, PLACE_FULL = 0xE0222627;
	private static final int PLACE_EDGE = 0xFF3C4042, PLACE_IN_HAND = 0xFFC9C7B8;
	private static final int PLACE_HEAD = 9, PLACE_FOOT = 5; //kept free of the picture: the name, the pips

	//no initial values: see wasHidden
	private boolean worn;
	private RenderedTextBlock placeName;
	private RenderedTextBlock itemName; //only where there is room for it, next to the pips

	//the pips of a gun, or of what is left of a vest
	//(a backpack has none)
	private float foot(){ return item instanceof com.shatteredpixel.shatteredpixeldungeon.items.gear.Rucksack ? 2 : PLACE_FOOT; }

	//the picture is up to this much larger than its own size, as far as its place has room. Each of its pixels must cover the
	// same whole number of screen pixels or it looks broken, so the scale goes in steps of the screen's zoom
	private float wornScale( Image icon, float most ){
		int zoom = Math.round( PixelScene.uiCamera.zoom );
		float fit = Math.min( (width - 4) / icon.width, (height - PLACE_HEAD - foot()) / icon.height );
		return Math.max( 1, (int)(Math.min( fit, most ) * zoom + 0.01f) ) / (float)zoom;
	}

	//its size must be set before
	public void showWorn( String name, Image outline, boolean inHand ){
		worn = true;
		boolean full = item != null && item.name() != null;
		Image icon = full ? item.wornIcon() : outline;
		if (icon != null){
			if (gridIcon != null) remove( gridIcon );
			gridIcon = icon;
			gridIcon.scale.set( wornScale( icon, 1.67f ) );
			add( gridIcon );
			remove( sprite );
		}
		//no numbers here: the name and the pips say it
		remove( status );
		remove( extra );
		remove( level );
		placeName = RimPatch.label( this, name, x, y, RimPatch.LABEL );
		if (full && width > 58) itemName = RimPatch.label( this, com.shatteredpixel.shatteredpixeldungeon.messages.Messages.titleCase( item.name() ), x, y, RimPatch.TEXT );
		//its edge does not cycle through the colours as in the backpack
		grade = null;
		bg.visible = border.visible = true;
		bg.texture( TextureCache.createSolid( full ? PLACE_FULL : PLACE_BG ) );
		bg.resetColor();
		border.texture( TextureCache.createSolid( inHand ? PLACE_IN_HAND : PLACE_EDGE ) );
		border.resetColor();
		layout();
	}

	@Override
	public void enable( boolean value ) {
		super.enable( value );
		if (gridIcon != null) gridIcon.alpha( sprite.alpha() );
	}

	//Extract Pixel Dungeon: stops the press that began on this slot (used when it turns into a drag),
	// so no click or long click fires when the pointer is released
	public void cancelPress(){
		hotArea.reset();
		if (pressedButton == this) pressedButton = null;
		clickReady = false;
		onPointerUp();
	}

	@Override
	public void update() {
		super.update();
		if (gridIcon != null && !worn && item != null && !item.hidden() && item.gridLook() != gridLook){
			remove( gridIcon );
			gridIcon = null;
			showGridIcon();
		}
		if (item != null && (wasHidden || item.hidden())){
			advanceGauge();
			if (!item.hidden() && shown >= 1f){
				//just found and the gauge is full: picture, full colours, grade and numbers
				hideGauge();
				if (gridIcon != null) gridIcon.visible = true;
				item( item );
			} else {
				showSearch();
			}
		}
		if (grade == ItemGrade.WONHYANG && border.visible){
			border.texture( TextureCache.createSolid( gradeEdge() ) );
		}
	}

	private int gradeEdge(){
		return mix( ITEM_EDGE, grade == ItemGrade.WONHYANG ? grade.border( Game.timeTotal ) : grade.border, GRADE_EDGE );
	}

	@Override
	public void alpha(float value) {
		super.alpha(value);
		border.alpha(value);
		bg.alpha(value);
		if (gaugeTrack != null) gaugeTrack.alpha(value);
		if (gaugeFill != null) gaugeFill.alpha(value);
		if (gridIcon != null) gridIcon.alpha(value);
	}

	@Override
	public void item( Item item ) {

		super.item( item );

		bg.visible = !(item instanceof Gold || (item instanceof Bag && !item.takesCells()));

		//placeholders for empty equipment slots have no name: they look like empty slots
		grade = (item != null && item.name() != null) ? item.grade() : null;
		//an item still being searched for keeps its grade to itself
		if (item != null && item.hidden()) grade = null;
		wasHidden = item != null && item.hidden();
		//a rebuilt window carries on from where the gauge was, not from the last finished turn
		if (wasHidden) shown = Math.max( searchDone(), Math.min( item.searchShown, gaugeGoal() ) );
		border.visible = bg.visible;
		if (!wasHidden) hideGauge();

		if (grade != null) {

			//Extract Pixel Dungeon: the grade colours replace SPD's equipped / unidentified tints,
			// since grade is always visible and must not change with identification
			border.texture( TextureCache.createSolid( gradeEdge() ) );
			border.resetColor();
			bg.texture( TextureCache.createSolid( mix( NORMAL, grade.border, GRADE_BG ) ) );
			bg.resetColor();
			if (item.cursed && item.cursedKnown) {
				bg.ra = +0.3f;
				bg.ga = -0.15f;
				bg.ba = -0.15f;
			}
		} else {
			border.texture( TextureCache.createSolid( ITEM_EDGE ) );
			border.resetColor();
		}

		if (item != null) {

			if (item.hidden()) {
				//a plain framed box the size of the item's cells, so only its size shows
				border.texture( TextureCache.createSolid( HIDDEN_BORDER ) );
				border.resetColor();
				bg.texture( TextureCache.createSolid( HIDDEN_BG ) );
				bg.resetColor();
				if (status != null) status.visible = false;
				if (extra != null) extra.visible = false;
				if (level != null) level.visible = false;
				if (itemIcon != null) itemIcon.visible = false;
				showSearch();
			} else if (grade == null) {
				//SPD's original look, for items without a grade (everything not made for Extract Pixel Dungeon yet)
				bg.texture( TextureCache.createSolid( NORMAL ) );
				bg.resetColor();
				if (item.cursed && item.cursedKnown) {
					bg.ra = +0.3f;
					bg.ga = -0.15f;
					bg.ba = -0.15f;
				} else if (!item.isIdentified()) {
					if ((item instanceof EquipableItem || item instanceof Wand) && item.cursedKnown){
						bg.ba = +0.3f;
						bg.ra = -0.1f;
					} else {
						bg.ra = +0.35f;
						bg.ba = +0.35f;
					}
				}
			}

			if (item.name() == null) {
				enable( false );
				//the picture of an empty equipment slot has to show on its dark cell
				if (!item.hidden()) sprite.alpha( 0.7f );
			} else if (Dungeon.hero.belongings.lostInventory()
					&& !item.keptThroughLostInventory()){
				enable(false);
			}
		}

		//empty cells, and equipment slots with nothing in them (a placeholder has no name)
		if (item == null || (item.name() == null && !item.hidden())) {
			border.visible = bg.visible;
			border.texture( TextureCache.createSolid( EMPTY_EDGE ) );
			border.resetColor();
			bg.texture( TextureCache.createSolid( EMPTY_BG ) );
			bg.resetColor();
		}

		layout();
	}

	//four thin blocks around a slot
	private static class Frame extends Group {
		private final ColorBlock[] sides = new ColorBlock[4];

		Frame(){
			for (int i = 0; i < sides.length; i++){
				sides[i] = new ColorBlock( 1, 1, NORMAL );
				add( sides[i] );
			}
		}

		void place( float x, float y, float w, float h, int t ){
			//0 top, 1 left, 2 bottom, 3 right
			sides[0].size( w, t );         sides[0].x = x;         sides[0].y = y;
			sides[1].size( t, h - t );     sides[1].x = x;         sides[1].y = y + t;
			sides[2].size( w - t, t );     sides[2].x = x + t;     sides[2].y = y + h - t;
			sides[3].size( t, h - 2*t );   sides[3].x = x + w - t; sides[3].y = y + t;
		}

		void texture( Object tx ){ for (ColorBlock s : sides) s.texture( tx ); }

		void resetColor(){ for (ColorBlock s : sides) s.resetColor(); }
		void alpha( float a ){ for (ColorBlock s : sides) s.alpha( a ); }
	}

	public Item item(){
		return item;
	}

	//Extract Pixel Dungeon: no name for what has not been found out yet
	@Override
	protected String hoverText() {
		if (item != null && item.hidden()) return Messages.get( InventorySlot.class, "unknown" );
		return super.hoverText();
	}

	@Override
	protected void onPointerDown() {
		bg.brightness( 1.5f );
		Sample.INSTANCE.play( Assets.Sounds.CLICK, 0.7f, 0.7f, 1.2f );
	}

	protected void onPointerUp() {
		bg.brightness( 1.0f );
	}

}
