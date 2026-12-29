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
import com.shatteredpixel.shatteredpixeldungeon.Quests;
import com.shatteredpixel.shatteredpixeldungeon.levels.HideoutLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;
import java.util.Map;

public class HandOver extends Counter {

	private static final int COLS = 5;

	private final Object[] kinds;
	private final int[] n, rows, from;
	private final Runnable then;

	public HandOver( HideoutLevel level, Map<Object, Integer> asked, Runnable then ){
		super( level );
		this.then = then;
		kinds = asked.keySet().toArray();
		n = new int[kinds.length];
		rows = new int[kinds.length];
		from = new int[kinds.length];
		for (int k = 0; k < kinds.length; k++){
			n[k] = asked.get( kinds[k] );
			from[k] = k == 0 ? 0 : from[k - 1] + rows[k - 1];
			int end = room( kinds[k], n[k] );
			Item like = Quests.sample( kinds[k] );
			if (like != null && !like.stackable) end = Math.max( end, (n[k] * like.gridW() * like.gridH() + COLS - 1) / COLS );
			rows[k] = end;
		}
	}

	//as many rows as those he has take
	private static int room( Object kind, int n ){
		boolean[][] taken = new boolean[COLS][60];
		int end = 1;
		for (Item i : Quests.his()){
			if (n <= 0) break;
			if (!Quests.is( i, kind )) continue;
			n -= i.quantity();
			int w = i.gridW(), h = i.gridH();
			boolean laid = false;
			for (int t = 0; t < 2 && !laid; t++) for (int y = 0; y < 50 && !laid; y++) for (int x = 0; x < COLS && !laid; x++){
				int iw = t == 0 ? w : h, ih = t == 0 ? h : w;
				boolean free = x + iw <= COLS;
				for (int cx = x; free && cx < x + iw; cx++) for (int cy = y; cy < y + ih; cy++) if (taken[cx][cy]) free = false;
				if (!free) continue;
				laid = true;
				end = Math.max( end, y + ih );
				for (int cx = x; cx < x + iw; cx++) for (int cy = y; cy < y + ih; cy++) taken[cx][cy] = true;
			}
		}
		return end;
	}

	private int kind( Item item ){
		for (int k = 0; k < kinds.length; k++) if (Quests.is( item, kinds[k] )) return k;
		return -1;
	}

	private int in( int k ){
		int all = 0;
		for (Item i : things) if (kind( i ) == k) all += i.quantity();
		return all;
	}

	private boolean full(){
		for (int k = 0; k < kinds.length; k++) if (in( k ) < n[k]) return false;
		return true;
	}

	//from the store first, then from what he has on him
	private void fill( int k ){
		for (Item i : Quests.his()){
			int left = n[k] - in( k );
			if (left <= 0) return;
			if (things.contains( i ) || kind( i ) != k) continue;
			Item part = i;
			if (i.quantity() > left){
				part = i.split( left );
				if (part == null) continue;
				splitFrom( part, i );
			} else {
				cameFrom( i );
				Quests.less( i, i.quantity() );
			}
			part.gridX = -1;
			int[] at = near( part, 0, from[k], false );
			things.add( part );
			if (at == null){
				giveBack( part );
				return;
			}
			lay( part, at );
		}
	}

	@Override
	protected int[] rowsFor( Item item, int over ){
		int k = kind( item );
		return k == -1 || !things.contains( item ) && in( k ) >= n[k] ? null : new int[]{ from[k], rows[k] };
	}

	@Override
	public String refuses( Item item ){
		int k = kind( item );
		return k == -1 ? Messages.get( HandOver.class, "other" ) : !things.contains( item ) && in( k ) >= n[k] ? Messages.get( HandOver.class, "enough" ) : null;
	}

	@Override
	public int most( Item item ){
		int k = kind( item );
		return k == -1 ? item.pileMax() : Math.min( item.pileMax(), n[k] - in( k ) );
	}

	@Override
	public int packCols(){ return COLS; }

	@Override
	public int packRows(){ return from[kinds.length - 1] + rows[kinds.length - 1]; }

	@Override
	public int[][] places(){
		int[][] all = new int[kinds.length][];
		for (int k = 0; k < all.length; k++) all[k] = new int[]{ 0, from[k], COLS, rows[k] };
		return all;
	}

	@Override
	public int gapAbove( int y ){ return header( y ) != null ? 12 : 0; }

	@Override
	public String header( int y ){
		for (int k = 0; k < kinds.length; k++) if (from[k] == y) return Quests.needed( kinds[k] ) + " " + in( k ) + "/" + n[k];
		return null;
	}

	@Override
	public String containerName(){ return Messages.get( HandOver.class, "name" ); }

	@Override
	public String note(){ return ""; }

	@Override
	public String action(){ return Messages.get( HandOver.class, full() ? "give" : "all" ); }

	@Override
	public boolean ready(){ return true; }

	@Override
	public void act(){
		if (!inReach()) return;
		if (!full()){
			for (Item i : mine()) giveBack( i );
			for (int k = 0; k < kinds.length; k++) fill( k );
			Sample.INSTANCE.play( Assets.Sounds.ITEM, 0.7f ); //his own
			WndBag.refreshSoon();
			return;
		}
		//(his until the other has said what there is to say: Quests.finish takes them)
		over = true;
		WndBag.closeAll();
		then.run();
	}

	//they are the other's now
	public void taken(){
		things.clear();
		close();
	}
}
