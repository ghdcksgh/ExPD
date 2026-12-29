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
package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.badlogic.gdx.graphics.Pixmap;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.glwrap.Texture;
import com.watabou.noosa.Image;

public class LiftDisplay extends Image {

	//the arrow: unlit pointing up / lit up / lit down / unlit pointing down
	public static final int OFF_UP = 0, UP = 1, DOWN = 2, OFF_DOWN = 3;

	private static final int FW = 12, FH = 5;
	private static final String KEY = "lift_floor_display";

	//4-row digits, 3 wide ('1' is one column wide)
	private static final String[][] DIGITS = {
			{ "111", "101", "101", "111" }, { "1", "1", "1", "1" }, { "111", "011", "100", "111" },
			{ "111", "011", "001", "111" }, { "101", "101", "111", "001" }, { "111", "110", "001", "111" },
			{ "100", "111", "101", "111" }, { "111", "001", "010", "010" }, { "111", "111", "101", "111" },
			{ "111", "101", "111", "001" } };

	private static final int BOX = 0x0E0F13FF, RIM = 0x2A2C33FF, LIT = 0xFF5A4AFF, DIM = 0x7A2A24FF;

	private int shown = -1;

	//x, y: the top left of the lift's face in the picture (one row of the wall above the lift: Y = cell top - 8)
	public LiftDisplay( float x, float y ){
		super( texture() );
		this.x = x + 10;
		this.y = y + 3;
		frame( 0, 0, FW, FH );
	}

	private static SmartTexture texture(){
		if (TextureCache.contains( KEY )) return TextureCache.get( KEY );
		SmartTexture tx = TextureCache.create( KEY, FW * 10, FH * 4 );
		tx.filter( Texture.NEAREST, Texture.NEAREST );
		Pixmap pm = tx.bitmap;
		pm.setBlending( Pixmap.Blending.None );
		for (int arrow = 0; arrow < 4; arrow++){
			for (int floor = 1; floor <= 10; floor++){
				int ox = (floor - 1) * FW, oy = arrow * FH;
				for (int y = 0; y < FH; y++) for (int x = 0; x < FW; x++) pm.drawPixel( ox + x, oy + y, y == 0 ? RIM : BOX );
				if (floor == 10){
					digit( pm, ox + 2, oy + 1, 1 );
					digit( pm, ox + 4, oy + 1, 0 );
				} else {
					digit( pm, ox + (floor == 1 ? 4 : 3), oy + 1, floor );
				}
				int c = arrow == UP || arrow == DOWN ? LIT : DIM;
				if (arrow >= DOWN){
					for (int i = 0; i < 3; i++) pm.drawPixel( ox + 8 + i, oy + 2, c );
					pm.drawPixel( ox + 9, oy + 3, c );
				} else {
					pm.drawPixel( ox + 9, oy + 2, c );
					for (int i = 0; i < 3; i++) pm.drawPixel( ox + 8 + i, oy + 3, c );
				}
			}
		}
		return tx;
	}

	private static void digit( Pixmap pm, int x, int y, int d ){
		String[] rows = DIGITS[d];
		for (int r = 0; r < rows.length; r++)
			for (int c = 0; c < rows[r].length(); c++)
				if (rows[r].charAt( c ) == '1') pm.drawPixel( x + c, y + r, LIT );
	}

	@Override
	public void update() {
		super.update();
		if (!(Dungeon.level instanceof LiftLevel)) return;
		LiftLevel l = (LiftLevel) Dungeon.level;
		int floor = Math.max( 1, Math.min( 10, l.liftFloor() ) );
		int row = l.liftArrow();
		int s = row * 100 + floor;
		if (s != shown){
			shown = s;
			frame( (floor - 1) * FW, row * FH, FW, FH );
		}
	}
}
