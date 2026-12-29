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

package com.shatteredpixel.shatteredpixeldungeon.scenes;

import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Group;

//Extract Pixel Dungeon: small coloured blocks laid out anew for every picture (the sight, the path of a grenade, the marks for cover). The blocks of the
// picture before are used again: a new one for each dot, sixty times a second, made aiming slow and was never given back (Vertexbuffer)
public class Dots extends Group {

	private int used = 0;

	//all gone, until they are laid out again
	@Override
	public synchronized void clear() {
		for (int i = 0; i < used; i++) members.get( i ).visible = false;
		used = 0;
	}

	//its upper left corner and size
	protected synchronized void block( float x, float y, float w, float h, int color, float alpha ){
		ColorBlock b;
		if (used < length) b = (ColorBlock) members.get( used );
		else add( b = new ColorBlock( w, h, 0xFFFFFFFF ) );
		used++;
		b.size( w, h );
		b.x = x;
		b.y = y;
		b.hardlight( color & 0xFFFFFF );
		b.alpha( alpha );
		b.visible = true;
	}
}
