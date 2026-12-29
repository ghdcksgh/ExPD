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

import com.shatteredpixel.shatteredpixeldungeon.Raid;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;

//Extract Pixel Dungeon: the hero died in a raid. What killed them, what was lost, and the way back to the camp
public class WndFallen extends WndTitledMessage {

	private static final int BTN_HEIGHT = 18;

	public WndFallen( String text ) {
		super( Icons.get( Icons.SKULL ), Messages.get( Raid.class, "fallen_title" ), text );

		RedButton back = new RedButton( Messages.get( Raid.class, "to_camp" ), TEXT_SIZE ){
			@Override
			protected void onClick() {
				toCamp();
			}
		};
		back.strong();
		back.setRect( 0, height + 4, width, BTN_HEIGHT );
		add( back );

		resize( width, (int)back.bottom() );
	}

	//the save already holds the camp, so going there is the same as opening that save again
	public static void toCamp(){
		InterlevelScene.mode = InterlevelScene.Mode.CONTINUE;
		ShatteredPixelDungeon.switchScene( InterlevelScene.class );
	}
}
