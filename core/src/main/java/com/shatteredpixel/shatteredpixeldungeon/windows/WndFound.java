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
import com.shatteredpixel.shatteredpixeldungeon.ui.GearSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.RimPatch;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;

//Extract Pixel Dungeon: what he has read, seen or been told at a place somebody sent him to (Quests); through a glass, first what he sees (QuestView)
public class WndFound extends Window {

	private final Runnable after;

	public WndFound( String title, String text, String view, Runnable after ){
		super();
		this.after = after;
		int w = Math.min( 170, (int) PixelScene.uiCamera.width - 18 );
		RenderedTextBlock t = PixelScene.renderTextBlock( title, 9 );
		t.hardlight( RimPatch.BRIGHT );
		t.setPos( 0, 0 );
		PixelScene.align( t );
		add( t );
		float y = 14;
		if (view != null){
			QuestView v = new QuestView( view, w );
			v.place( (w - v.wide()) / 2f, y );
			add( v );
			y += v.high() + 5;
		}
		RenderedTextBlock s = PixelScene.renderTextBlock( 6 );
		s.setHightlighting( false );
		s.text( text, w );
		s.hardlight( RimPatch.TEXT );
		s.setPos( 0, y );
		PixelScene.align( s );
		add( s );
		GearSheet.Flat ok = new GearSheet.Flat( Messages.get( this, "ok" ), true, this::hide );
		ok.setRect( 0, s.bottom() + 6, w, GearSheet.FLAT_H );
		add( ok );
		resize( w, (int) Math.ceil( ok.bottom() ) );
	}

	@Override
	public void hide() {
		super.hide();
		if (after != null) after.run();
	}
}
