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
package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Quests;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.levels.HideoutLevel;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;

public abstract class Counter implements OpenBox {

	//the one that is open
	public static Counter now = null;

	protected final HideoutLevel level;
	public final LootChest store;
	protected final ArrayList<Item> things = new ArrayList<>();
	//given for good, only not taken away yet (HandOver): it is not to go back by itself
	protected boolean over = false;

	//where each of his lay before
	private static class Home {
		GridContainer box = null; //null: his own grid
		int area, x, y;
		boolean turned;
		Item pile = null; //what it was split from
	}
	private final IdentityHashMap<Item, Home> homes = new IdentityHashMap<>();

	protected Counter( HideoutLevel level ){
		this.level = level;
		store = new LootChest( level.store() );
	}

	//its window, his inventory and his store
	public void open(){
		if (now != null) now.close();
		now = this;
		WndBag.showCounter( this );
		Game.scene().add( new Gizmo(){
			@Override
			public void update() {
				super.update();
				if (now != Counter.this) killAndErase();
				else if (!over && WndBag.openChest != Counter.this) close();
			}
			//(the scene is gone, with the window)
			@Override
			public void destroy() {
				super.destroy();
				if (now == Counter.this) close();
			}
		} );
	}

	//everything of his that lies on it goes back
	public void close(){
		for (Item i : mine()) giveBack( i );
		things.clear();
		if (now == this) now = null;
	}

	//is this one not his, but the other's?
	public boolean his( Item item ){ return false; }

	//what of his lies on it. (Saved with what he is still owed: Quests.storeInBundle)
	public List<Item> mine(){
		ArrayList<Item> all = new ArrayList<>();
		for (Item i : things) if (!his( i )) all.add( i );
		return all;
	}

	//--- what comes and goes

	private boolean has( GridContainer box, Item item ){ return box.contents().contains( item ); }

	//(before it leaves the place where it lies)
	public void cameFrom( Item item ){
		if (his( item )) return;
		Belongings.Backpack pack = Dungeon.hero.belongings.backpack;
		Home h = new Home();
		if (!pack.items.contains( item )){
			h.box = has( store, item ) ? store : InBox.where( item );
			if (h.box == null) return;
		}
		h.area = item.gridArea;
		h.x = item.gridX;
		h.y = item.gridY;
		h.turned = item.gridRotated;
		homes.put( item, h );
	}

	public void splitFrom( Item part, Item pile ){
		cameFrom( pile );
		Home h = homes.remove( pile );
		if (h == null) return;
		h.pile = pile;
		homes.put( part, h );
	}

	public void giveBack( Item item ){
		if (!things.remove( item )) return;
		Home h = homes.remove( item );
		Belongings.Backpack pack = Dungeon.hero.belongings.backpack;
		if (h != null){
			boolean own = h.box == null;
			if (h.pile != null && (own ? pack.items.contains( h.pile ) : has( h.box, h.pile )) && h.pile.quantity() + item.quantity() <= h.pile.pileMax()){
				h.pile.quantity( h.pile.quantity() + item.quantity() );
				Item.updateQuickslot();
				return;
			}
			if (own ? pack.fits( item, h.area, h.x, h.y, h.turned ) : h.box.fitsInside( item, h.x, h.y, h.turned )){
				item.gridArea = h.area;
				item.gridX = h.x;
				item.gridY = h.y;
				item.gridRotated = h.turned;
				(own ? pack.items : h.box.contents()).add( item );
				Item.updateQuickslot();
				return;
			}
		}
		Quests.hand( item );
	}

	//--- its cells

	//the rows {first, how many} it may lie in when it is held over this row (-1: none in particular), or null
	protected abstract int[] rowsFor( Item item, int over );

	//the window is made anew after every change
	public void settle(){}

	private boolean free( Item item, int x, int y, boolean turned ){
		int w = turned ? item.gridH() : item.gridW(), h = turned ? item.gridW() : item.gridH();
		if (x < 0 || y < 0 || x + w > packCols() || y + h > packRows()) return false;
		for (Item i : things) if (i != item && i.gridX >= 0 && i.gridX < x + w && x < i.gridX + i.gridWidth() && i.gridY < y + h && y < i.gridY + i.gridHeight()) return false;
		return true;
	}

	//the free place nearest to that one, {x, y, turned}, as it is held if that is possible; null: none
	public int[] near( Item item, int x, int y, boolean turned ){
		int[] rows = rowsFor( item, y );
		if (rows == null) return null;
		for (boolean t : new boolean[]{ turned, !turned }){
			int[] best = null;
			int least = Integer.MAX_VALUE;
			int high = t ? item.gridW() : item.gridH();
			for (int cy = rows[0]; cy + high <= rows[0] + rows[1]; cy++) for (int cx = 0; cx < packCols(); cx++){
				int far = Math.abs( cx - x ) + Math.abs( cy - y ) * 2;
				if (far >= least || !free( item, cx, cy, t )) continue;
				least = far;
				best = new int[]{ cx, cy, t ? 1 : 0 };
			}
			if (best != null) return best;
		}
		return null;
	}

	//let go of over his own things: where it goes here
	public int[] away( Item item ){ return near( item, 0, -1, false ); }

	@Override
	public boolean inReach(){ return !over && now == this && Dungeon.level == level; }

	@Override
	public List<Item> contents(){ return things; }

	@Override
	public boolean fitsInside( Item item, int x, int y, boolean rotated ){
		int[] rows = refuses( item ) != null ? null : rowsFor( item, y );
		int high = rotated ? item.gridW() : item.gridH();
		return rows != null && y >= rows[0] && y + high <= rows[0] + rows[1] && free( item, x, y, rotated );
	}

	@Override
	public boolean findSpotInside( Item item, boolean apply ){
		int[] at = refuses( item ) != null ? null : near( item, 0, -1, false );
		if (at == null) return false;
		if (apply) lay( item, at );
		return true;
	}

	protected static void lay( Item item, int[] at ){
		item.gridX = at[0];
		item.gridY = at[1];
		item.gridRotated = at[2] == 1;
	}
}
