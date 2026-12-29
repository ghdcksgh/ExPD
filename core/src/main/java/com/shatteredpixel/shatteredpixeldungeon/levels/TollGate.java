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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.Tilemap;

import java.util.Arrays;

public class TollGate extends CustomTilemap {

	public static final String TEX = "environment/toll_gate.png";
	public static final int W = 48, H = 32;

	public TollGate(){
		texture = TEX;
	}

	public TollGate( int tileX, int tileY ){
		this();
		setRect( tileX, tileY, 3, 1 );
	}

	//draws nothing itself: the gate is taller than its cells, so it is a visual of its own (see Arch)
	@Override
	public Tilemap create() {
		Tilemap v = super.create();
		int[] none = new int[tileW * tileH];
		Arrays.fill( none, -1 );
		v.map( none, tileW );
		return v;
	}

	private static VillageLevel level(){
		return Dungeon.level instanceof VillageLevel ? (VillageLevel) Dungeon.level : null;
	}

	//which picture fits the gate's state
	private static int frameNow(){
		//the one in the start room is always open and leads to the camp (TEMPORARY)
		if (Dungeon.level instanceof StartLevel) return 4 + (int)(Game.timeTotal * 6) % 4;
		VillageLevel l = level();
		if (l == null || !l.gatePaid()) return 0;
		if (l.gateOpen()) return 4 + (int)(Game.timeTotal * 6) % 4;
		return 1 + Math.min( 2, l.gateCharge() * 3 / VillageLevel.GATE_TURNS );
	}

	//0 asleep, 1 to 3 waking, 4 open: how far its light reaches
	static int stage(){
		return Math.min( 4, frameNow() );
	}

	public static Image icon(){
		return new Image( TEX, frameNow() * W, 0, W, H );
	}

	public static Image openIcon(){
		return new Image( TEX, 4 * W, 0, W, H );
	}

	@Override
	public Image image( int tileX, int tileY ) {
		return icon();
	}

	@Override
	public String name( int tileX, int tileY ) {
		return Messages.get( this, "name" );
	}

	@Override
	public String desc( int tileX, int tileY ) {
		if (Dungeon.level instanceof StartLevel) return Messages.get( this, "desc_show" );
		VillageLevel l = level();
		if (l == null || !l.gatePaid()) return Messages.get( this, "desc_asleep", VillageLevel.GATE_PRICE );
		return Messages.get( this, l.gateOpen() ? "desc_open" : "desc_waking" );
	}

	//the gate. Its whole picture lies under characters; its upper half is drawn once more over them, so that whoever
	// walks behind it is hidden by it, except while someone stands in it, in front of the portal
	public static class Arch extends Image {

		private final int cell;
		private final boolean upper;
		private int shown = -1;

		public Arch( int cell, int width, boolean upper ){
			super( TEX );
			this.cell = cell;
			this.upper = upper;
			x = (cell % width - 1) * SIZE;
			y = (cell / width - 1) * SIZE;
			show( frameNow() );
		}

		private void show( int f ){
			if (f == shown) return;
			shown = f;
			frame( f * W, 0, W, upper ? SIZE : H );
		}

		@Override
		public void update() {
			super.update();
			show( frameNow() );
			if (upper) visible = Actor.findChar( cell ) == null;
		}
	}
}
