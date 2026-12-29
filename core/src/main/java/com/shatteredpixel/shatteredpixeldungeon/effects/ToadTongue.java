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
package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;

//Extract Pixel Dungeon: the tongue of the stone toad, shooting out and back. Built of whole pixels, so it stays sharp at any angle
public class ToadTongue extends Group {

	private static final float OUT = 0.10f, BACK = 0.18f;

	private final int length;
	private final ColorBlock[][] layers;
	private final ColorBlock tipEdge, tip;
	private final PointF from;
	private final float dx, dy;
	private float time = 0;
	//called when it is all the way out
	private Callback touch;

	public ToadTongue( PointF from, PointF to, Callback touch ){
		this.touch = touch;
		this.from = from;
		length = Math.max( 1, Math.round( Math.max( Math.abs( to.x - from.x ), Math.abs( to.y - from.y ) ) ) );
		dx = (to.x - from.x) / length;
		dy = (to.y - from.y) / length;
		layers = new ColorBlock[3][];
		int[] colors = { 0xFF1C1A22, 0xFFA66E68, 0xFFC98F84 };
		for (int l = 0; l < 3; l++){
			layers[l] = new ColorBlock[length + 1];
			for (int i = 0; i <= length; i++){
				ColorBlock c = new ColorBlock( l == 0 ? 4 : 2, l == 0 ? 4 : l == 1 ? 2 : 1, colors[l] );
				place( c, i, l == 0 ? 2 : 1 );
				add( layers[l][i] = c );
			}
		}
		add( tipEdge = new ColorBlock( 6, 6, colors[0] ) );
		add( tip = new ColorBlock( 4, 4, colors[2] ) );
		show( 0 );
	}

	private void place( ColorBlock c, int i, int half ){
		c.x = Math.round( from.x + dx*i ) - half;
		c.y = Math.round( from.y + dy*i ) - half;
	}

	private void show( int upTo ){
		for (ColorBlock[] l : layers) for (int i = 0; i <= length; i++) l[i].visible = i <= upTo;
		place( tipEdge, upTo, 3 );
		place( tip, upTo, 2 );
	}

	@Override
	public void update() {
		super.update();
		time += Game.elapsed;
		if (time >= OUT && touch != null){
			Callback c = touch;
			touch = null;
			c.call();
		}
		if (time >= OUT + BACK){
			killAndErase();
			return;
		}
		show( Math.round( length * (time < OUT ? time/OUT : 1 - (time-OUT)/BACK) ) );
	}
}
