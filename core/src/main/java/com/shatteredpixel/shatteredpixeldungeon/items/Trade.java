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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Quests;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.gear.Pouch;
import com.shatteredpixel.shatteredpixeldungeon.levels.HideoutLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;
import java.util.List;

public class Trade extends Counter {

	private static final int COLS = 6, SPARE = 3;
	//(low screens: more of his goods in sight)
	private final int TABLE = PixelScene.uiCamera.height < 240 ? 3 : 4;

	private final ArrayList<Item> goods = new ArrayList<>( Quests.shop() );
	private int table = TABLE, shelf = 0;

	public Trade( HideoutLevel level ){
		super( level );
		shelf = 100;
		int end = 3;
		for (Item i : goods){
			int[] at = near( i, 0, table, false );
			lay( i, at );
			things.add( i );
			end = Math.max( end, i.gridY - table + i.gridHeight() );
		}
		shelf = end;
	}

	@Override
	public boolean his( Item item ){ return goods.contains( item ); }

	private boolean onTable( Item item ){ return things.contains( item ) && item.gridY < table; }

	private List<Item> bought(){
		ArrayList<Item> all = new ArrayList<>();
		for (Item i : goods) if (onTable( i )) all.add( i );
		return all;
	}

	//(there is always some room left on the table)
	@Override
	public void settle(){
		int end = 0;
		for (Item i : things) if (onTable( i )) end = Math.max( end, i.gridY + i.gridHeight() );
		int rows = Math.max( TABLE, end + SPARE );
		if (rows == table) return;
		for (Item i : goods) if (!onTable( i )) i.gridY += rows - table;
		table = rows;
	}

	@Override
	protected int[] rowsFor( Item item, int over ){
		return his( item ) && over >= table ? new int[]{ table, shelf } : new int[]{ 0, table };
	}

	//his goods over the hero's own things: they are laid on the table
	@Override
	public int[] away( Item item ){
		if (his( item ) && onTable( item )) return new int[]{ item.gridX, item.gridY, item.gridRotated ? 1 : 0 };
		return super.away( item );
	}

	//(a click with the quick move key on one of his goods: up or down)
	public void toggle( Item item ){
		int[] at = near( item, 0, onTable( item ) ? table : 0, false );
		if (at != null) lay( item, at );
	}

	@Override
	public String refuses( Item item ){
		if (his( item )) return null;
		if (item instanceof Banknotes) return Messages.get( Trade.class, "notes" );
		if (item instanceof Bag && !((Bag) item).items.isEmpty()) return Messages.get( Trade.class, "filled" );
		if (item == Dungeon.hero.belongings.pack) return Messages.get( Trade.class, "worn" );
		if (Quests.neededNow( item )) return Messages.get( Trade.class, "needed" );
		if (item instanceof Pouch || Quests.pays( item ) <= 0) return Messages.get( Trade.class, "worthless" );
		return null;
	}

	//what stands in the corner of a cell: his price here, what he pays for the hero's things here and in the store
	public int price( Item item ){ return his( item ) ? Quests.asks( item ) : item instanceof Banknotes ? 0 : Quests.pays( item ); }

	//what he has to pay, less what he gets
	private int sum(){
		int n = 0;
		for (Item i : bought()) n += Quests.asks( i );
		for (Item i : mine()) n -= Quests.pays( i );
		return n;
	}

	@Override
	public int packCols(){ return COLS; }

	@Override
	public int packRows(){ return table + shelf; }

	@Override
	public int[][] places(){ return new int[][]{ { 0, 0, COLS, table }, { 0, table, COLS, shelf } }; }

	@Override
	public int gapAbove( int y ){ return header( y ) != null ? 12 : 0; }

	@Override
	public String header( int y ){ return y == 0 ? Messages.get( Trade.class, "table" ) : y == table ? Messages.get( Trade.class, goods.isEmpty() ? "sold_out" : "goods" ) : null; }

	@Override
	public String containerName(){ return Messages.get( Trade.class, "name" ); }

	@Override
	public String note(){
		int n = sum(), has = Quests.notes();
		return n > has ? Messages.get( Trade.class, "short", n, has ) : n > 0 ? Messages.get( Trade.class, "pay", n, has ) : n < 0 ? Messages.get( Trade.class, "get", -n, has ) : Messages.get( Trade.class, "has", has );
	}

	@Override
	public String action(){ return Messages.get( Trade.class, "deal" ); }

	@Override
	public boolean ready(){ return sum() <= Quests.notes() && !(bought().isEmpty() && mine().isEmpty()); }

	@Override
	public void act(){
		if (!inReach() || !ready()) return;
		List<Item> sold = mine(), bought = bought();
		things.removeAll( sold );
		things.removeAll( bought );
		goods.removeAll( bought );
		Quests.deal( sold, bought );
		Sample.INSTANCE.play( Assets.Sounds.GOLD, 0.7f ); //his own
		WndBag.refreshSoon();
	}
}
