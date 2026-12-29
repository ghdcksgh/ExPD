/*
 * Extract Pixel Dungeon, based on Shattered Pixel Dungeon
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
 */

package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;

import java.util.ArrayList;

public class InBox {

	//the box something was last done from: its window may be closed by the time that is finished (a throw, an operation, a magazine being
	// filled); it counts as long as he stands by it
	private static OpenBox kept = null;

	//(before somebody of the hideout it is his store that is open; what lies on the Counter is only looked at)
	private static OpenBox open(){
		return WndBag.openChest instanceof Counter ? ((Counter) WndBag.openChest).store : WndBag.openChest;
	}

	//before something is done with what may lie in the open box
	public static void keep(){
		if (WndBag.openChest != null) kept = open();
	}

	private static OpenBox box(){
		return WndBag.openChest != null ? open() : kept != null && kept.inReach() ? kept : null;
	}

	//what it lies in: the box, or a backpack or vest in it. null if it does not
	private static GridContainer around( GridContainer in, Item item ){
		if (in == null) return null;
		for (Item i : in.contents()){
			if (i == item) return in;
			if (i instanceof GridContainer){
				GridContainer deeper = around( (GridContainer) i, item );
				if (deeper != null) return deeper;
			}
		}
		return null;
	}

	//what an item lies in: what he carries, or the box he has open; null: worn, or on the ground
	public static GridContainer where( Item item ){
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings b = Dungeon.hero.belongings;
		GridContainer in = b.vest == null ? null : around( b.vest, item );
		if (in == null && b.pouch != null) in = around( b.pouch, item );
		for (Item i : b.backpack.items) if (in == null && i instanceof GridContainer) in = around( (GridContainer) i, item );
		return in != null ? in : around( box(), item );
	}

	public static boolean holds( Item item ){
		return item != null && !item.hidden() && around( box(), item ) != null;
	}

	//with him, or in the box
	public static boolean atHand( Item item ){
		return Dungeon.hero.belongings.contains( item ) || holds( item );
	}

	//out of the box, if it is there
	static void takeOut( Item item ){
		GridContainer in = around( box(), item );
		if (in != null) in.contents().remove( item );
	}

	//all of a kind that he can see in the open windows and does not carry
	public static <T extends Item> ArrayList<T> all( Class<T> kind ){
		ArrayList<T> found = new ArrayList<>();
		if (WndBag.openChest == null) return found;
		add( found, open(), kind );
		if (WndBag.openPack != null && WndBag.openPack != open() && !WndBag.withHero( WndBag.openPack )) add( found, WndBag.openPack, kind );
		return found;
	}

	private static <T extends Item> void add( ArrayList<T> found, GridContainer box, Class<T> kind ){
		for (Item i : box.contents()) if (kind.isInstance( i ) && !i.hidden()) found.add( kind.cast( i ) );
	}
}
