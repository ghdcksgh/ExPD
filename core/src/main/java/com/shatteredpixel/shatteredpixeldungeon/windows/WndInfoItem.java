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

import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;

import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.ItemSlot;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.RimPatch;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;

public class WndInfoItem extends Window {
	
	private static final float GAP	= 2;

	private static final int WIDTH_MIN = 150;
	private static final int WIDTH_MAX = 260;

	//only one WndInfoItem can appear at a time
	private static WndInfoItem INSTANCE;

	public WndInfoItem( Heap heap ) {

		super();

		if (INSTANCE != null){
			INSTANCE.hide();
		}
		INSTANCE = this;

		if (heap.type == Heap.Type.HEAP) {
			fillFields( heap.peek() );

		} else {
			fillFields( heap );

		}
	}
	
	//nothing in it yet: WndGear fills it itself
	protected WndInfoItem() {
		super();

		if (INSTANCE != null){
			INSTANCE.hide();
		}
		INSTANCE = this;
	}

	//what tells about this item: guns and vests have a window of their own
	public static WndInfoItem about( Item item ){
		return WndGear.shows( item ) ? new WndGear( null, item ) : new WndInfoItem( item );
	}

	public WndInfoItem( Item item ) {
		super();

		if (INSTANCE != null){
			INSTANCE.hide();
		}
		INSTANCE = this;
		
		fillFields( item );
	}

	@Override
	public void hide() {
		super.hide();
		if (INSTANCE == this){
			INSTANCE = null;
		}
	}

	private void fillFields(Heap heap ) {
		
		IconTitle titlebar = new IconTitle( heap );
		titlebar.color( TITLE_COLOR );
		
		RenderedTextBlock txtInfo = PixelScene.renderTextBlock( heap.info(), TEXT_SIZE );

		layoutFields(titlebar, txtInfo);
	}
	
	private void fillFields( Item item ) {
		
		int color = TITLE_COLOR;
		if (item.levelKnown && item.level() > 0) {
			color = ItemSlot.UPGRADED;
		} else if (item.levelKnown && item.level() < 0) {
			color = ItemSlot.DEGRADED;
		}

		layoutItem( item, color );
	}

	private static final int STRIP = 12, MARGIN = 7;
	protected static final int PICTURE_TOP = STRIP - MARGIN + 4;

	private ScrollPane pane;
	private float paneTop, paneHeight;

	//height kept free under the text; the windows built on this one add their buttons there
	protected int roomBelow( Item item ){
		return getClass() == WndInfoItem.class ? 0 : 60;
	}

	private void layoutItem( Item item, int color ){
		boolean small = PixelScene.uiCamera.height < 200;
		int boxW = 56, boxH = small ? 26 : 38;
		//the large picture of the equipment frame, or else the one of the bag; the box is as high as a tall one (a backpack) needs
		Image picture = item.wornIcon();
		if (picture == null){
			ItemSprite sprite = new ItemSprite();
			sprite.view( item );
			picture = new Image();
			picture.copy( sprite );
		}
		boxH = Math.max( boxH, (int)Math.ceil( picture.height ) + 4 );
		int textTop = PICTURE_TOP + boxH + 5;
		int most = PixelScene.uiCamera.height - 2*MARGIN - 4 - roomBelow( item ) - textTop - 2;
		int widest = Math.min( WIDTH_MAX, PixelScene.uiCamera.width - 2*MARGIN - 4 );

		int width = Math.min( WIDTH_MIN, widest );
		RenderedTextBlock info = PixelScene.renderTextBlock( item.info(), TEXT_SIZE );
		String[][] stats = item.stats();
		int columns = PixelScene.uiCamera.height < 240 ? 2 : 1;
		int statLine = small ? 8 : 9, statGap = small ? 4 : 6;
		//one too long to stand in its column (the guns a part goes on) gets the whole width under the others, over as many lines as it needs
		java.util.ArrayList<String[]> brief = new java.util.ArrayList<>();
		java.util.ArrayList<RenderedTextBlock[]> wordy = new java.util.ArrayList<>();
		int wordyH = 0;
		for (String[] s : stats){
			RenderedTextBlock label = PixelScene.renderTextBlock( s[0], 6 ), value = PixelScene.renderTextBlock( s[1], 6 );
			if (label.width() + 6 + value.width() <= (width - (columns - 1) * 10) / columns){
				brief.add( s );
				continue;
			}
			value.maxWidth( (int)(width - label.width() - 6) );
			label.hardlight( RimPatch.LABEL );
			value.hardlight( RimPatch.TEXT );
			wordy.add( new RenderedTextBlock[]{ label, value } );
			wordyH += Math.max( statLine, (int)Math.ceil( value.height() ) + 2 );
		}
		stats = brief.toArray( new String[0][] );
		int statsH = stats.length == 0 && wordy.isEmpty() ? 0 : statGap + (stats.length + columns - 1) / columns * statLine + wordyH;
		most -= statsH; //the numbers stay in sight, only the text scrolls
		info.maxWidth( width );
		while (PixelScene.landscape() && info.height() > Math.min( 100, Math.max( 24, most ) ) && width < widest){
			width = Math.min( width + 20, widest );
			info.maxWidth( width );
		}

		RimPatch.block( this, 1 - MARGIN, 1 - MARGIN, width + 2*MARGIN - 2, STRIP, RimPatch.HEAD );
		RimPatch.block( this, 1 - MARGIN, 1 - MARGIN + STRIP, width + 2*MARGIN - 2, 1, RimPatch.EDGE_DIM );
		RenderedTextBlock name = RimPatch.label( this, Messages.titleCase( item.title() ), 0, 0, color );
		name.setPos( 0, 1 - MARGIN + (STRIP - name.height()) / 2f );
		PixelScene.align( name );
		WndBag.placeClose( this, width + MARGIN - 1 - 12, 1 - MARGIN );

		RimPatch.block( this, 0, PICTURE_TOP, boxW, boxH, RimPatch.EDGE );
		RimPatch.block( this, 1, PICTURE_TOP + 1, boxW - 2, boxH - 2, RimPatch.TROUGH );
		if (picture.width * 2 <= boxW - 4 && picture.height * 2 <= boxH - 4) picture.scale.set( 2 );
		picture.x = (boxW - picture.width()) / 2f;
		picture.y = PICTURE_TOP + (boxH - picture.height()) / 2f;
		PixelScene.align( picture );
		add( picture );

		String[] lines = {
				item instanceof com.shatteredpixel.shatteredpixeldungeon.items.guns.MagGun ? item.kindName() + " · " + ((com.shatteredpixel.shatteredpixeldungeon.items.guns.MagGun) item).calibreName() : item.kindName(),
				item.magazineLook() == null ? null : Messages.get( WndInfoItem.class, "magazine", item.magazineLook() ),
				item.takesCells() ? Messages.get( WndInfoItem.class, "cells", item.gridW(), item.gridH() ) : null };
		float y = PICTURE_TOP;
		boolean first = true;
		for (String line : lines){
			if (line == null) continue;
			RenderedTextBlock t = RimPatch.label( this, line, boxW + 5, y, first ? RimPatch.TEXT : RimPatch.LABEL );
			y = t.bottom() + (small ? 0 : 2);
			first = false;
		}
		//(a graphics card has no words: no line either)
		if (!item.info().isEmpty() || statsH > 0) RimPatch.block( this, 0, textTop - 3, width, 1, RimPatch.EDGE_DIM );

		paneTop = textTop;
		if (info.height() <= Math.max( 24, most )){
			info.setPos( 0, textTop );
			add( info );
			paneHeight = info.height();
		} else {
			//room for the bar at the right
			info.maxWidth( width - 5 );
			Component content = new Component();
			content.add( info );
			info.setPos( 0, 0 );
			content.setSize( width, info.height() + 2 );
			paneHeight = Math.max( 24, most );
			pane = new ScrollPane( content );
			add( pane );
		}
		float statY = paneTop + paneHeight + statGap;
		int columnW = (width - (columns - 1) * 10) / columns;
		for (int i = 0; i < stats.length; i++){
			int left = i % columns * (columnW + 10);
			RimPatch.label( this, stats[i][0], left, statY, RimPatch.LABEL );
			RenderedTextBlock value = RimPatch.label( this, stats[i][1], left, statY, RimPatch.TEXT );
			value.setPos( left + columnW - value.width(), statY );
			PixelScene.align( value );
			if (i % columns == columns - 1) statY += statLine;
		}
		if (stats.length % columns != 0) statY += statLine;
		for (RenderedTextBlock[] t : wordy){
			t[0].setPos( 0, statY );
			t[1].setPos( t[0].width() + 6, statY );
			PixelScene.align( t[0] );
			PixelScene.align( t[1] );
			add( t[0] );
			add( t[1] );
			statY += Math.max( statLine, (int)Math.ceil( t[1].height() ) + 2 );
		}
		resize( width, (int)(paneTop + paneHeight + statsH + 2) );
	}

	//the scrolling text has a camera of its own, which must follow the window
	private void placePane(){
		if (pane != null) pane.setRect( 0, paneTop, width, paneHeight );
	}

	@Override
	public void resize( int w, int h ) {
		super.resize( w, h );
		placePane();
	}

	@Override
	public void offset( int xOffset, int yOffset ) {
		super.offset( xOffset, yOffset );
		placePane();
	}

	private void layoutFields(IconTitle title, RenderedTextBlock info){
		int width = WIDTH_MIN;

		info.maxWidth(width);

		//window can go out of the screen on landscape, so widen it as appropriate
		while (PixelScene.landscape()
				&& info.height() > 100
				&& width < WIDTH_MAX){
			width += 20;
			info.maxWidth(width);
		}

		title.setRect( 0, 0, width, 0 );
		add( title );

		info.setPos(title.left(), title.bottom() + GAP);
		add( info );

		resize( width, (int)(info.bottom() + 2) );
	}
}
