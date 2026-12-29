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

import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;

public class RimPatch extends NinePatch {

	public static final String PICTURE = "interfaces/modern.png";

	//colours of the interface that are drawn in code
	public static final int LABEL = 0xA3A8AA, TEXT = 0xDEDCCD, BRIGHT = 0xE9E6D6;
	public static final int EDGE = 0xFF4A4E50, EDGE_DIM = 0xFF2C2F31, HEAD = 0xE01D1F20, TROUGH = 0xFF0B0C0C;

	//a window things are moved in keeps its insides close to the edge; the title strip fills this margin
	private static final int ITEM_MARGIN = 4, WINDOW_MARGIN = 7, BUTTON_MARGIN = 3;

	private RimPatch( int x, int y, int w, int h, int margin ){
		super( PICTURE, x, y, w, h, margin );
	}

	public static RimPatch itemWindow(){
		return new RimPatch( 0, 0, 24, 24, ITEM_MARGIN );
	}

	//a window to read in: nearly solid
	public static RimPatch window(){
		return new RimPatch( 24, 0, 24, 24, WINDOW_MARGIN );
	}

	public static RimPatch button(){
		return new RimPatch( 48, 0, 16, 16, BUTTON_MARGIN );
	}

	public static RimPatch strongButton(){
		return new RimPatch( 64, 0, 16, 16, BUTTON_MARGIN );
	}

	//the tab that is open
	public static RimPatch openTab(){
		return new RimPatch( 80, 0, 16, 16, BUTTON_MARGIN );
	}

	//the strip behind the title of an itemWindow() whose inside goes from left to right: into the frame's margin, up to its edge
	public static void titleStrip( Group window, int left, int right ){
		block( window, left - ITEM_MARGIN + 1, -ITEM_MARGIN + 1, right - left + 2*ITEM_MARGIN - 2, 12, HEAD );
		block( window, left - ITEM_MARGIN + 1, -ITEM_MARGIN + 13, right - left + 2*ITEM_MARGIN - 2, 1, EDGE_DIM );
	}

	public static ColorBlock block( Group window, float x, float y, float w, float h, int argb ){
		ColorBlock b = new ColorBlock( w, h, argb );
		b.x = x;
		b.y = y;
		window.add( b );
		return b;
	}

	//small text of the interface; its colour is one of those above
	public static RenderedTextBlock label( Group window, String text, float x, float y, int color ){
		RenderedTextBlock t = PixelScene.renderTextBlock( text, 6 );
		t.setHightlighting( false );
		t.hardlight( color );
		t.setPos( x, y );
		PixelScene.align( t );
		window.add( t );
		return t;
	}

	public static Image closeSign(){ return sign( 100, 2, 5, 5 ); }

	private static final String SIGNS = "interfaces/signs.png";
	public static Image longGun(){ return new Image( SIGNS, 0, 0, 78, 22 ); }
	public static Image pistol(){  return new Image( SIGNS, 80, 0, 30, 20 ); }
	public static Image vest(){    return new Image( SIGNS, 0, 24, 30, 36 ); }
	public static Image helmet(){  return new Image( SIGNS, 32, 24, 30, 24 ); }
	public static Image headset(){ return new Image( SIGNS, 64, 24, 28, 24 ); }
	public static Image pack(){    return new Image( SIGNS, 94, 24, 24, 28 ); }

	private static Image sign( int x, int y, int w, int h ){
		return new Image( PICTURE, x, y, w, h );
	}
}
