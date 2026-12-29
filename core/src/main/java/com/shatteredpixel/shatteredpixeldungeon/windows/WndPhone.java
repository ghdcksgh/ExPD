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

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.PointerArea;

public class WndPhone extends Window {

	private static final String ART = "interfaces/phone.png";
	private static final int W = 122, H = 236;
	//the message's card, and the text on it
	private static final int CARD_X = 9, CARD_Y = 74, CARD_W = 104, CAP = 8, TEXT_X = 16, TEXT_W = 90;

	public WndPhone(){
		super( 0, 0, new NinePatch( ART, 500, 500, 1, 1, 0 ) );
		chrome.visible = shadow.visible = false;

		int seen = Math.min( H, (int) PixelScene.uiCamera.height - 6 );
		part( 0, 0, W, seen, 0, 0 );

		RenderedTextBlock none = text( "no_signal", 5, 0xD5DCE3 );
		none.setPos( 17, 10 );
		RenderedTextBlock clock = text( "time", 20, 0xFFFFFF );
		clock.setPos( (W - clock.width()) / 2f, 37 );

		//the card is as long as its text: the texts are measured first and brought in front of it
		RenderedTextBlock head = text( "head", 6, 0xF6C27E );
		head.setPos( TEXT_X + 14, CARD_Y + 7 );
		RenderedTextBlock when = text( "when", 5, 0x9AA4AF );
		when.setPos( CARD_X + CARD_W - 7 - when.width(), CARD_Y + 7.5f );
		RenderedTextBlock body = text( "body", 6, 0xFFFFFF );
		body.maxWidth( TEXT_W );
		body.setPos( TEXT_X, CARD_Y + 21 );
		RenderedTextBlock where = text( "where", 6, 0xF6C27E );
		where.maxWidth( TEXT_W );
		where.setPos( TEXT_X, body.bottom() + 5 );

		float middle = where.bottom() + 7 - CARD_Y - 2 * CAP;
		part( 250, 0, CARD_W, CAP, CARD_X, CARD_Y );
		part( 250, 16, CARD_W, 1, CARD_X, CARD_Y + CAP ).scale.y = middle / 2;
		part( 250, 18, CARD_W, CAP, CARD_X, CARD_Y + CAP + middle );
		part( 470, 0, 10, 10, TEXT_X, CARD_Y + 5.5f );
		for (RenderedTextBlock t : new RenderedTextBlock[]{ head, when, body, where }) bringToFront( t );

		RenderedTextBlock away = text( "close", 5, 0xD5DCE3 );
		away.setPos( (W - away.width()) / 2f, Math.min( 213, seen - 14 ) );

		//a tap on the phone itself; one beside it is the window's own
		add( new PointerArea( 0, 0, W, seen ) {
			@Override
			protected void onClick( PointerEvent event ) {
				hide();
			}
		} );

		resize( W, seen );
		openSoftly();
	}

	private Image part( int left, int top, int w, int h, float x, float y ){
		Image i = new Image( ART, left, top, w * 2, h * 2 );
		i.scale.set( 0.5f );
		i.x = x;
		i.y = y;
		add( i );
		return i;
	}

	private RenderedTextBlock text( String key, int size, int color ){
		RenderedTextBlock t = PixelScene.renderTextBlock( Messages.get( this, key ), size );
		t.hardlight( color );
		add( t );
		return t;
	}
}
