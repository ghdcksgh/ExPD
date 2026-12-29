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
package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Quests;
import com.shatteredpixel.shatteredpixeldungeon.Quests.Quest;
import com.shatteredpixel.shatteredpixeldungeon.Quests.State;
import com.shatteredpixel.shatteredpixeldungeon.Quests.Step;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.HideoutLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.GearSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.RimPatch;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

//Extract Pixel Dungeon: what he has been asked to do (Quests): all of it, or one: what is to be done and where, what he is given for it. Opened by the journal's button, and after somebody has asked
public class WndQuests extends WndPage {

	private final Quest one;
	private final boolean offer;
	private final List<Item> got;

	public WndQuests(){
		this( null, false, null );
	}

	public WndQuests( Quest one, boolean offer ){
		this( one, offer, null );
	}

	//what he has been given for one that is done
	public static WndQuests reward( Quest q, List<Item> got ){ return new WndQuests( q, false, got ); }

	private WndQuests( Quest one, boolean offer, List<Item> got ){
		super();
		this.one = one;
		this.offer = offer;
		this.got = got;
		if (one == null) open( Messages.get( this, "all" ), 0 );
		else if (offer) open( one.title(), 0, Messages.get( this, "later" ), (Runnable) this::hide, Messages.get( this, "accept" ), (Runnable) () -> {
			hide();
			Quests.accept( one );
		} );
		else if (got != null) open( one.title(), 0, Messages.get( this, "ok" ), (Runnable) this::hide );
		else open( one.title(), 0, Messages.get( this, "all" ), (Runnable) () -> {
			hide();
			GameScene.show( new WndQuests() );
		} );
	}

	@Override
	protected void page(){
		if (one == null) list();
		else if (got != null){
			words( Messages.get( this, "thanks" ), RimPatch.LABEL );
			y += 1;
			items( got );
			allows( one );
			if (one.id.equals( "M7" )) words( Messages.get( this, "port" ), GearSheet.BETTER );
			if (one.id.equals( "M4" ) || one.id.equals( "M7" ) || one.id.equals( "M16" )) words( Messages.get( this, "pouch", Dungeon.hero.belongings.pouch == null ? 4 : Dungeon.hero.belongings.pouch.packCols() * Dungeon.hero.belongings.pouch.packRows() ), GearSheet.BETTER );
			if (one.id.charAt( 0 ) == 'D') words( Messages.get( this, "trust" ), GearSheet.BETTER );
			if (!Quests.owed().isEmpty()) words( Messages.get( this, "owed" ), GearSheet.WORSE );
		} else quest();
	}

	private void list(){
		List<State> all = Quests.active();
		if (all.isEmpty()) words( Messages.get( this, Dungeon.level instanceof HideoutLevel ? "none" : "none_out" ), RimPatch.LABEL );
		for (boolean main : new boolean[]{ true, false }) for (State s : all) if (s.quest.main() == main){
			float top = y;
			com.watabou.noosa.Group g = new com.watabou.noosa.Group();
			y += 4;
			y = text( g, s.quest.title(), 5, y, w - 60, main ? 0xF6C27E : RimPatch.TEXT ) + 3;
			boolean told = false;
			for (int i = 0; i < s.done.length; i++) if (s.open( i )){
				y = text( g, line( s, i ), 5, y + 1, w - 10, RimPatch.TEXT ) + 2;
				y = text( g, s.quest.text( "where" + i ), 5, y, w - 10, RimPatch.LABEL ) + 2;
				String h = Quests.hint( s.quest.steps[i] );
				if (h != null) y = text( g, h, 5, y, w - 10, 0x9FD0FF ) + 1;
				told = true;
			}
			if (!told) y = text( g, Messages.get( this, "back", Quests.nameOf( s.quest.who ) ), 5, y, w - 10, GearSheet.BETTER ) + 1;
			y += 3;
			GearSheet.box( in, 0, top, w, y - top, RimPatch.EDGE_DIM, 0xFF16181A );
			in.add( g );
			RenderedTextBlock n = RimPatch.label( in, Quests.nameOf( s.quest.who ), 0, 0, DIM );
			GearSheet.at( n, w - 5 - n.width(), top + 4 );
			tap( 0, top, w, y - top, () -> {
				hide();
				GameScene.show( new WndQuests( s.quest, false ) );
			} );
			y += 2;
		}
		if (!Quests.owed().isEmpty() && Dungeon.level instanceof HideoutLevel){
			y += 2;
			button( Messages.get( this, "deliver", Quests.owed().size() ), 0, y, w, true, () -> {
				Quests.deliver();
				hide();
				GameScene.show( new WndQuests() );
			} );
			y += BUTTON_H + 2;
		}
		List<String> done = Quests.finished();
		if (done.isEmpty()) return;
		head( Messages.get( this, "done" ) );
		StringBuilder s = new StringBuilder();
		for (String id : done) if (Quests.get( id ) != null) s.append( s.length() == 0 ? "" : ", " ).append( Quests.get( id ).title() );
		words( s.toString(), DIM );
	}

	private static String line( State s, int i ){
		Step p = s.quest.steps[i];
		String t = s.quest.text( "step" + i );
		if (s.done[i]) return t;
		if (p.what == Quests.Do.ROOMS || p.what == Quests.Do.SEE) return t + " (" + Integer.bitCount( s.count[i] ) + "/" + p.n + ")";
		if (p.what == Quests.Do.SELL) return t + " (" + Math.min( s.count[i], p.n ) + "/" + p.n + ")";
		return t;
	}

	private void quest(){
		State s = Quests.state( one.id );
		for (int i = 0; i < one.steps.length; i++){
			//(what comes later is not told before)
			if (s != null && !s.done[i] && !s.open( i ) || s == null && i > 0 && !one.text( "step" + i ).isEmpty() && !one.anyOrder()) continue;
			boolean done = s != null && s.done[i];
			RimPatch.block( in, 0, y + 1, 4, 4, done ? 0xFF8CC26E : 0xFFB9B49A );
			if (!done) RimPatch.block( in, 1, y + 2, 2, 2, 0xFF16181A );
			y = text( in, s == null ? one.text( "step" + i ) : line( s, i ), 8, y, w - 8, done ? DIM : RimPatch.TEXT ) + 2;
			if (!done){
				y = text( in, one.text( "where" + i ), 8, y, w - 8, RimPatch.LABEL ) + 2;
				String h = Quests.hint( one.steps[i] );
				if (s != null && h != null) y = text( in, h, 8, y, w - 8, 0x9FD0FF ) + 2;
				for (Map.Entry<Object, Integer> e : one.steps[i].takes.entrySet()){
					int has = Quests.has( e.getKey() );
					y = text( in, Quests.needed( e.getKey() ) + " " + Math.min( has, 99 ) + "/" + e.getValue(), 8, y, w - 8, has >= e.getValue() ? GearSheet.BETTER : GearSheet.WORSE ) + 1;
				}
			}
			y += 3;
		}
		List<Item> given = one.given();
		if (offer && !given.isEmpty()){
			head( Messages.get( this, "given" ) );
			items( given );
		}
		head( Messages.get( this, "gain" ) );
		items( one.gain() );
		allows( one );
	}

	//what he may build in the hideout for it
	private void allows( Quest q ){
		String s = com.shatteredpixel.shatteredpixeldungeon.Hideout.allows( q.id );
		if (!s.isEmpty()) words( Messages.get( this, "allows", s ), GearSheet.BETTER );
	}


	//in rows: a picture and a name; a tap tells about it. The same ones are one row
	private void items( List<Item> all ){
		ArrayList<Item> rows = new ArrayList<>();
		ArrayList<Integer> n = new ArrayList<>();
		for (Item i : all){
			int k = -1;
			for (int j = 0; j < rows.size(); j++) if (rows.get( j ).getClass() == i.getClass() && rows.get( j ).name().equals( i.name() )) k = j;
			if (k == -1){
				rows.add( i );
				n.add( i.quantity() );
			} else n.set( k, n.get( k ) + i.quantity() );
		}
		for (int j = 0; j < rows.size(); j++){
			Item i = rows.get( j );
			GearSheet.box( in, 0, y, w, 18, RimPatch.EDGE_DIM, 0xFF16181A );
			picture( in, i, 2, y + 1, 34, 16 );
			text( in, i.name() + (n.get( j ) > 1 ? " ×" + n.get( j ) : ""), 40, y + 6, w - 44, RimPatch.TEXT );
			tap( 0, y, w, 18, () -> GameScene.show( new WndInfoItem( i ) ) );
			y += 19;
		}
		y += 2;
	}
}
