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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.GearSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.RimPatch;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;

//Extract Pixel Dungeon: a window with a title, a page that scrolls if it is longer than the screen, and up to two buttons under it, in the look of WndFacility.
// A subclass lays its page out in page(), from `y` down; WndQuests and WndTrade are such
public abstract class WndPage extends Window {

	protected static final int WIDE = 160, LINE = 9, BUTTON_H = 15;
	protected static final int DIM = 0x6F7577;

	private static class Hot {
		float x, y, w, h;
		Runnable does;
	}

	private final ArrayList<Hot> hot = new ArrayList<>();
	protected Component in;
	private ScrollPane pane;
	protected int w;
	protected float y;

	protected abstract void page();

	//feet: texts and what they do, by twos; the last one is the strong one
	protected void open( String title, float scrolled, Object... feet ){
		int all = w = Math.min( WIDE, (int) PixelScene.uiCamera.width - 18 );
		RenderedTextBlock t = PixelScene.renderTextBlock( title, 9 );
		t.hardlight( RimPatch.BRIGHT );
		t.setPos( 0, 0 );
		PixelScene.align( t );
		add( t );
		WndBag.placeClose( this, w - 9, -2 );
		int top = 13, foot = feet.length == 0 ? 0 : GearSheet.FLAT_H + 4, most = (int) PixelScene.uiCamera.height - 26 - top - foot;
		fill();
		if (y > most){
			w -= 5;
			in.destroy();
			fill();
			w = all;
		}
		in.setSize( w, y );
		int h = Math.min( most, (int) Math.ceil( y ) );
		pane = new ScrollPane( in ){
			@Override
			public void onClick( float x, float y ) {
				for (Hot b : new ArrayList<>( hot )) if (x >= b.x && x < b.x + b.w && y >= b.y && y < b.y + b.h){
					b.does.run();
					return;
				}
			}
		};
		add( pane );
		resize( w, top + h + foot );
		pane.setRect( 0, top, w, h );
		if (scrolled > 0) pane.scrollTo( 0, scrolled );
		int n = feet.length / 2;
		for (int i = 0; i < n; i++){
			Runnable does = (Runnable) feet[i * 2 + 1];
			GearSheet.Flat f = new GearSheet.Flat( (String) feet[i * 2], i == n - 1, does );
			float each = (w - (n - 1) * 3) / (float) n;
			f.setRect( Math.round( i * (each + 3) ), top + h + 4, Math.round( each ), GearSheet.FLAT_H );
			add( f );
		}
	}

	private void fill(){
		in = new Component();
		hot.clear();
		y = 1;
		page();
	}

	protected float scrolled(){ return in.camera == null ? 0 : in.camera.scroll.y; }

	@Override
	public void offset( int xOffset, int yOffset ) {
		super.offset( xOffset, yOffset );
		if (pane != null) pane.setPos( pane.left(), pane.top() );
	}

	protected void head( String s ){
		if (y > 2){
			y += 4;
			RimPatch.block( in, 0, y, w, 1, RimPatch.EDGE_DIM );
			y += 5;
		}
		RimPatch.label( in, s, 0, y, RimPatch.BRIGHT );
		y += LINE + 2;
	}

	protected void words( String s, int color ){ y = text( in, s, 0, y, w, color ) + 3; }

	protected static float text( Group g, String s, float x, float y, float room, int color ){
		RenderedTextBlock t = PixelScene.renderTextBlock( 6 );
		t.setHightlighting( false );
		t.text( s, (int) room );
		t.hardlight( color );
		t.setPos( x, y );
		PixelScene.align( t );
		g.add( t );
		return t.bottom();
	}

	protected void button( String s, float x, float y, float bw, boolean ready, Runnable does ){
		GearSheet.box( in, x, y, bw, BUTTON_H, ready ? 0xFFB9B49A : RimPatch.EDGE_DIM, ready ? 0xFF454C4B : 0xFF1A1C1D );
		RenderedTextBlock t = RimPatch.label( in, s, 0, 0, ready ? RimPatch.BRIGHT : DIM );
		GearSheet.at( t, x + (bw - t.width()) / 2f, y + (BUTTON_H - t.height()) / 2f );
		if (ready) tap( x, y, bw, BUTTON_H, () -> {
			Sample.INSTANCE.play( Assets.Sounds.CLICK );
			does.run();
		} );
	}

	protected void tap( float x, float y, float w, float h, Runnable does ){
		Hot b = new Hot();
		b.x = x;
		b.y = y;
		b.w = w;
		b.h = h;
		b.does = does;
		hot.add( b );
	}

	//its picture in a place of that size
	protected static void picture( Group g, Item item, float x, float y, float w, float h ){
		Image i = item.gridIcon();
		if (i == null) i = new ItemSprite( item.image() );
		GearSheet.enlarge( i, w, h, 1 );
		//(a long gun is wider than the place: made to fit)
		if (i.width() > w || i.height() > h) i.scale.set( i.scale.x * Math.min( w / i.width(), h / i.height() ) );
		GearSheet.middle( g, i, x, y, w, h );
	}

	//its name, and how many
	protected static String many( Item i ){ return i.quantity() > 1 ? i.name() + " ×" + i.quantity() : i.name(); }
}
