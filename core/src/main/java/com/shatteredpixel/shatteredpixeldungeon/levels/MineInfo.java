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
import com.shatteredpixel.shatteredpixeldungeon.levels.MineArt.Thing;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.watabou.noosa.Image;
import com.watabou.noosa.Tilemap;
import com.watabou.utils.Bundle;

import java.util.Arrays;
import java.util.Locale;

//Extract Pixel Dungeon: names and describes what stands in the mine when it is examined. Draws nothing (MineArt, MineLevel do).
public class MineInfo extends CustomTilemap {

	public MineInfo(){
		texture = MineArt.THINGS;
	}

	public MineInfo( int w, int h ){
		this();
		setRect( 0, 0, w, h );
	}

	@Override
	public Tilemap create() {
		Tilemap v = super.create();
		int[] none = new int[tileW * tileH];
		Arrays.fill( none, -1 );
		v.map( none, tileW );
		return v;
	}

	private static MineLayout layout(){
		return Dungeon.level instanceof ShaftBottomLevel ? ((ShaftBottomLevel) Dungeon.level).layout() : level() == null ? null : level().layout();
	}

	private static MineLevel level(){
		return Dungeon.level instanceof MineLevel ? (MineLevel) Dungeon.level : null;
	}

	//what is on this cell: a key of the texts, or null
	private static String what( int cell ){
		MineLevel l = level();
		if (layout() == null) return null;
		if (l == null){
			if (cell == layout().down && Dungeon.level.map[cell] == Terrain.LOCKED_DOOR) return "barred_door";
			Thing t = thing( cell );
			if (layout() instanceof VeinLayout){
				int k = layout().K[cell / MineLayout.N][cell % MineLayout.N];
				if (t == null) return k == MineLayout.SHARDS ? "shards" : k == MineLayout.SPRING ? (((VeinLevel) Dungeon.level).spring().drunk() ? "spring_dim" : "spring") : k == MineLayout.OLD ? "old_way" : null;
				if (t == Thing.BUD_A || t == Thing.BUD_B) return "crystal";
				if (t == Thing.LODE_A || t == Thing.LODE_B) return "lode";
			}
			return t == null ? null : t == Thing.LADDER ? "ladder_deep" : t == Thing.BURIED ? "buried_deep"
					: t == Thing.CRYSTAL_S ? "crystal" : t.name().toLowerCase( Locale.ENGLISH );
		}
		if (cell == l.cartDoor()) return l.map[cell] == Terrain.LOCKED_DOOR ? "rail_door" : "broken_door";
		if (cell == l.cartCell() && !l.cartRuns()) return l.cartCrashed() ? "wreck" : "waiting_cart";
		if (l.falls().fallen( cell )) return "fallen";
		if (l.falls().cracked( cell )) return "support";
		if (l.wayOutAt( cell ) != null) return "way_" + l.wayOutAt( cell );
		String in = l.oil().what( cell );
		if (in == null) in = l.eyes().what( cell );
		if (in != null) return in;
		Thing t = thing( cell );
		if (t == Thing.SUPPORT) t = null;
		if (t == null) return l.layout().RAIL[cell / MineLayout.N][cell % MineLayout.N] ? "rails" : null;
		switch (t){
			case BED_GREEN: case BED_RED: return "bed";
			case CRYSTAL_S: return "crystal";
			case CART_END:  return "cart_empty";
			case LIFT:      return l.lift().here() ? "lift_here" : "lift";
			case LEVER:     return l.cartRuns() || l.cartCrashed() ? "lever_pulled" : "lever";
			default:        return t.name().toLowerCase( Locale.ENGLISH );
		}
	}

	private static Thing thing( int cell ){
		int i = layout().info[cell / MineLayout.N][cell % MineLayout.N];
		return i < 0 ? null : Thing.values()[i];
	}

	@Override
	public Image image( int tileX, int tileY ) {
		MineLevel l = level();
		if (layout() == null) return null;
		int cell = tileX + tileW*tileY;
		String what = what( cell );
		if (what == null){
			int t = Dungeon.level.map[cell];
			int look = t == Terrain.DOOR ? 0 : t == Terrain.LOCKED_DOOR ? 1 : t == Terrain.OPEN_DOOR ? 2 : -1;
			if (look == -1) return MineArt.cell( layout(), cell );
			int[] d = (layout().ST[tileY][tileX] == MineLayout.L_STONE ? MineArt.DOOR_SLUICE : l == null ? MineArt.DOOR_RAIL : MineArt.DOOR_PIT)[look];
			return new Image( MineArt.THINGS, d[0], d[1], 14, 15 );
		}
		switch (what){
			case "rail_door": case "barred_door": return new Image( MineArt.THINGS, MineArt.DOOR_RAIL[1][0], MineArt.DOOR_RAIL[1][1], 14, 15 );
			case "broken_door":  return Thing.DOOR_BROKEN.image();
			case "wreck":        return Thing.CART_WRECK.image();
			case "lever_pulled": return Thing.LEVER.image( 1 );
			case "waiting_cart": return Thing.CART_EMPTY.image();
			case "support":      return Thing.STRIKE.image();
			case "fallen":       return MineFalls.look( cell ).image();
			case "lantern":      return Thing.LANTERN.image();
			case "pile":         return Thing.PILE_A.image();
			case "drum":         return Thing.DRUM.image();
			case "eye":          return Thing.LENS.image( 1 );
			case "heart": case "heart_cracked": return l.eyes().heart();
			case "spilled": case "burnt": return MineArt.cell( l.layout(), cell );
			case "lift_here":    return Thing.LIFT_CAGE.image();
			case "way_sewer": case "rails": case "shaft": case "buried":
			case "shards": case "spring": case "spring_dim": case "old_way": case "buried_deep": case "fence": case "gap": return MineArt.cell( layout(), cell );
			default:             return thing( cell ).image();
		}
	}

	@Override
	public String name( int tileX, int tileY ) {
		String what = what( tileX + tileW*tileY );
		return what == null ? null : Messages.get( this, what + "_name" );
	}

	@Override
	public String desc( int tileX, int tileY ) {
		String what = what( tileX + tileW*tileY );
		return what == null ? null : Messages.get( this, what + "_desc" );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		texture = MineArt.THINGS;
	}
}
