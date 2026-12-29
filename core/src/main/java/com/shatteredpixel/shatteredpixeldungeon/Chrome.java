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

package com.shatteredpixel.shatteredpixeldungeon;

import com.shatteredpixel.shatteredpixeldungeon.ui.RimPatch;
import com.watabou.noosa.NinePatch;

public class Chrome {

	public enum  Type {
		TOAST,
		TOAST_TR,
		TOAST_TR_HEAVY,
		TOAST_WHITE,
		WINDOW,
		ITEM_WINDOW,   //Extract Pixel Dungeon: windows items are moved in, a little see-through
		WINDOW_SILVER,
		RED_BUTTON,
		STRONG_BUTTON, //Extract Pixel Dungeon: the choice that stands out
		GREY_BUTTON,
		GREY_BUTTON_TR,
		TAG,
		GEM,
		SCROLL,
		TAB_SET,
		TAB_SELECTED,
		TAB_UNSELECTED,
		BLANK
	}
	
	public static NinePatch get( Type type ) {
		String Asset = Assets.Interfaces.CHROME;
		switch (type) {
		//Extract Pixel Dungeon: the game's own frames and buttons (see RimPatch)
		case WINDOW:
		case TAB_SET:
			return RimPatch.window();
		case ITEM_WINDOW:
			return RimPatch.itemWindow();
		case WINDOW_SILVER:
			return new NinePatch( Asset, 86, 0, 22, 22, 7 );
		case TOAST:
			return new NinePatch( Asset, 20, 0, 9, 9, 4 );
		case TOAST_TR:
			return new NinePatch( Asset, 20, 9, 9, 9, 4 );
		case TOAST_TR_HEAVY:
			return new NinePatch( Asset, 29, 9, 9, 9, 4 );
		case TOAST_WHITE:
			return new NinePatch( Asset, 29, 0, 9, 9, 4 );
		case RED_BUTTON:
		case GREY_BUTTON:
		case GREY_BUTTON_TR:
			return RimPatch.button();
		case STRONG_BUTTON:
			return RimPatch.strongButton();
		case TAG:
			return new NinePatch( Asset, 22, 18, 16, 14, 3 );
		case GEM:
			return new NinePatch( Asset, 0, 32, 32, 32, 13 );
		case SCROLL:
			return new NinePatch( Asset, 32, 32, 32, 32, 5, 11, 5, 11 );
		case TAB_SELECTED:
			return RimPatch.openTab();
		case TAB_UNSELECTED:
			NinePatch tab = RimPatch.button();
			tab.brightness( 0.7f );
			return tab;
		case BLANK:
			return new NinePatch( Asset, 45, 0, 1, 1, 0, 0, 0, 0 );
		default:
			return null;
		}
	}
}
