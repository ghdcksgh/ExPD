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

import com.shatteredpixel.shatteredpixeldungeon.Hideout;
import com.shatteredpixel.shatteredpixeldungeon.Hideout.Facility;
import com.shatteredpixel.shatteredpixeldungeon.Hideout.Recipe;
import com.shatteredpixel.shatteredpixeldungeon.Hideout.Study;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.CityMaterial;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.GearSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.RimPatch;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;
import java.util.Map;

public class WndFacility extends Window {

	private static final int WIDE = 160, PAD = 5, LINE = 9, BUTTON_H = 15, SMALL_W = 34;
	private static final int GOOD = RimPatch.TEXT, BAD = GearSheet.WORSE, DIM = 0x6F7577;

	private final Facility at;
	private final ArrayList<Hot> hot = new ArrayList<>();
	private Component in;
	private ScrollPane pane;
	private int w;
	private float y;

	//a place on the scrolled page that does something
	private static class Hot {
		float x, y, w, h;
		Runnable does;
	}

	public WndFacility( Facility at ){
		this( at, 0 );
	}

	private WndFacility( Facility at, float scrolled ){
		super();
		this.at = at;
		w = Math.min( WIDE, (int) PixelScene.uiCamera.width - 18 );

		String title = at == null ? Messages.get( this, "all" ) : at.title();
		RenderedTextBlock t = PixelScene.renderTextBlock( title, 9 );
		t.hardlight( RimPatch.BRIGHT );
		t.setPos( 0, 0 );
		add( t );
		if (at != null) pips( this, at, t.right() + 6, 2 );
		WndBag.placeClose( this, w - 9, -2 );

		int foot = at == null ? 0 : GearSheet.FLAT_H + 4, top = 13, all = w;
		int most = (int) PixelScene.uiCamera.height - 26 - top - foot;
		fill();
		//(longer than the screen: room for the bar that shows it)
		if (y > most){
			w -= 5;
			in.destroy();
			fill();
			w = all;
		}
		in.setSize( w, y );

		int h = Math.min( most, (int) Math.ceil( y ) );
		pane = new ScrollPane( in ){
			@Override
			public void onClick( float x, float y ) {
				for (Hot b : new ArrayList<>( hot )) if (x >= b.x && x < b.x + b.w && y >= b.y && y < b.y + b.h){
					b.does.run();
					return;
				}
			}
		};
		add( pane );
		resize( w, top + h + foot );
		pane.setRect( 0, top, w, h );
		if (scrolled > 0) pane.scrollTo( 0, scrolled );
		if (at != null){
			GearSheet.Flat others = new GearSheet.Flat( Messages.get( this, "all" ), false, () -> go( null ) );
			others.setRect( 0, top + h + 4, w, GearSheet.FLAT_H );
			add( others );
		}
	}

	private void fill(){
		in = new Component();
		hot.clear();
		y = 0;
		if (at == null) list(); else facility();
	}

	@Override
	public void offset( int xOffset, int yOffset ) {
		super.offset( xOffset, yOffset );
		if (pane != null) pane.setPos( pane.left(), pane.top() );
	}

	//--- all of them

	private void list(){
		for (Facility f : Facility.values()){
			if (f == Facility.DOOR && Hideout.level( f ) > 0) continue;
			GearSheet.box( in, 0, y, w, 16, RimPatch.EDGE_DIM, 0xFF16181A );
			RenderedTextBlock n = RimPatch.label( in, f.title(), 5, y + 5, Hideout.level( f ) > 0 ? RimPatch.TEXT : RimPatch.LABEL );
			pips( in, f, w < 140 ? 48 : 62, y + 6 );
			String s = Hideout.making( f ) != null && Hideout.madeIn( f ) > 0 ? Messages.get( this, "busy" )
					: Hideout.ready( f ) ? Messages.get( this, Hideout.level( f ) > 0 ? "can_raise" : "can" ) : "";
			RenderedTextBlock r = RimPatch.label( in, s, 0, 0, Hideout.ready( f ) ? GearSheet.BETTER : RimPatch.LABEL );
			GearSheet.at( r, w - 5 - r.width(), y + 5 );
			tap( 0, y, w, 16, () -> go( f ) );
			y += 18;
		}
		y -= 2;
	}

	private static void pips( com.watabou.noosa.Group g, Facility f, float x, float y ){
		for (int i = 0; i < f.most; i++) RimPatch.block( g, Math.round( x ) + i * 7, y, 6, 4, i < Hideout.level( f ) ? 0xFFC9C3A4 : 0xFF2C2F31 );
	}

	//--- one

	private void facility(){
		int level = Hideout.level( at );
		y = 2;
		if (level > 0) words( Messages.get( this, at.key() + "_" + level ), RimPatch.LABEL );
		else words( Messages.get( this, at.key() + "_none" ), RimPatch.LABEL );

		if (at == Facility.GEN && level > 0) fuel();
		if (at == Facility.LAB && level > 0){
			head( Messages.get( this, "research" ) );
			for (Study s : Study.values()) study( s );
		}
		boolean first = true;
		for (Recipe r : Recipe.values()) if (r.at == at && level > 0){
			//(one level ahead shows what will be possible)
			if (r.level > level + 1) continue;
			if (first) head( Messages.get( this, "make" ) );
			first = false;
			recipe( r );
		}
		next();
	}

	private void fuel(){
		y += 3;
		boolean on = Hideout.switchedOn();
		RimPatch.label( in, Messages.get( this, "fuel", Hideout.fuel(), Hideout.tank() ), 0, y, RimPatch.TEXT );
		RenderedTextBlock p = RimPatch.label( in, Messages.get( this, Hideout.power() ? "power" : on ? "empty" : "off" ), 0, 0, Hideout.power() ? GearSheet.BETTER : BAD );
		GearSheet.at( p, w - p.width(), y );
		y += LINE;
		int n = Math.max( 1, Hideout.tank() ), each = (w - (n - 1)) / n;
		for (int i = 0; i < n; i++) RimPatch.block( in, i * (each + 1), y, each, 4, i < Hideout.fuel() ? 0xFFC8963C : RimPatch.TROUGH );
		y += 8;
		int half = (w - 3) / 2;
		button( Messages.get( this, "fill", Hideout.has( CityMaterial.Kind.DIESEL_CAN ) ), 0, y, half, Hideout.canFill(), () -> {
			Hideout.fill();
			again();
		} );
		button( Messages.get( this, on ? "turn_off" : "turn_on" ), half + 3, y, w - half - 3, true, () -> {
			Hideout.turn( !on );
			again();
		} );
		y += BUTTON_H + 4;
	}

	private void recipe( Recipe r ){
		Recipe now = Hideout.making( at );
		boolean open = Hideout.level( at ) >= r.level;
		String title = r.title() + (r.power ? " " + Messages.get( this, "electric" ) : "");
		String state = now == r ? Hideout.madeIn( at ) > 0 ? Messages.get( this, "raids_left", Hideout.madeIn( at ) ) : Messages.get( this, "waits" ) : !open ? Messages.get( this, "from", r.level )
				: Hideout.printed( r ) ? Messages.get( this, "done" ) : null;
		String more = r == Recipe.HOT_NOODLES || r == Recipe.HOT_TUNA || r == Recipe.FRIED_HAM || r == Recipe.HEARTY ? Hideout.meal( r ) : r.map() ? Messages.get( this, "bay_map" ) : r.raids > 0 ? Messages.get( this, "takes", r.raids ) : null;
		entry( r.sample(), title, more, r.takes, open, state, Messages.get( this, r.gives() == null && !r.map() ? "eat" : "do" ), Hideout.ready( r ), () -> {
			String said = Hideout.make( r );
			if (said != null) GLog.p( said );
			again();
		} );
	}

	private void study( Study s ){
		boolean open = Hideout.level( at ) >= s.level;
		if (s.level > Hideout.level( at ) + 1) return;
		String state = Hideout.known( s ) ? Messages.get( this, "known" ) : Hideout.studying() == s ? Messages.get( this, "raids_left", Hideout.studiedIn() ) : !open ? Messages.get( this, "from", s.level ) : null;
		entry( null, s.title(), Messages.get( Hideout.class, s.key() + "_desc" ) + (Hideout.known( s ) ? "" : "\n" + Messages.get( this, "takes", s.raids )), Hideout.known( s ) ? null : s.takes, open, state, Messages.get( this, "study" ), Hideout.ready( s ), () -> {
			Hideout.study( s );
			again();
		} );
	}

	//a picture, a name, a line about it, what it takes, and a button or how it stands
	private void entry( Item shown, String title, String more, Map<Object, Integer> takes, boolean open, String state, String button, boolean ready, Runnable does ){
		float top = y, left = shown == null ? 5 : 24;
		com.watabou.noosa.Group g = new com.watabou.noosa.Group();
		y += 4;
		float room = w - left - 5 - (state == null ? SMALL_W + 3 : 0);
		y = text( g, title, left, y, room, open ? RimPatch.TEXT : DIM ) + 2;
		if (more != null) y = text( g, more, left, y, room, open ? RimPatch.LABEL : DIM ) + 2;
		if (takes != null) y = needs( g, takes, left, y, room, open ) + 1;
		y = Math.max( y + 2, top + (state == null ? BUTTON_H + 7 : 21) );
		GearSheet.box( in, 0, top, w, y - top, RimPatch.EDGE_DIM, 0xFF16181A );
		if (shown != null){
			ItemSprite i = new ItemSprite( shown.image() );
			GearSheet.enlarge( i, 18, 18, 1 );
			if (!open) i.alpha( .4f );
			GearSheet.middle( in, i, 3, top + 2, 18, 18 );
		}
		in.add( g );
		if (state == null) button( button, w - SMALL_W - 3, top + 3, SMALL_W, ready, does );
		else {
			RenderedTextBlock s = RimPatch.label( in, state, 0, 0, open ? GearSheet.BETTER : DIM );
			GearSheet.at( s, w - 5 - s.width(), top + 4 );
		}
		y += 2;
	}

	private float needs( com.watabou.noosa.Group g, Map<Object, Integer> takes, float left, float y, float room, boolean open ){
		float x = left;
		for (Map.Entry<Object, Integer> e : takes.entrySet()){
			int has = Hideout.has( e.getKey() );
			RenderedTextBlock t = RimPatch.label( g, Hideout.one( e.getKey() ).name() + " " + Math.min( has, 99 ) + "/" + e.getValue(), 0, 0, !open ? DIM : has >= e.getValue() ? GOOD : BAD );
			if (x > left && x + t.width() > left + room){
				x = left;
				y += LINE;
			}
			GearSheet.at( t, x, y );
			x += t.width() + 7;
		}
		return y + LINE;
	}

	//what the next level takes
	private void next(){
		Hideout.Plan p = Hideout.next( at );
		int to = Hideout.level( at ) + 1;
		if (p == null){
			y += 4;
			if (at != Facility.DOOR) words( Messages.get( this, "highest" ), DIM );
			return;
		}
		head( at == Facility.DOOR ? Messages.get( this, "open_door" ) : Messages.get( this, Hideout.level( at ) == 0 ? "build_head" : "raise_head", to ) );
		words( Messages.get( this, at.key() + "_" + to ), RimPatch.LABEL );
		y += 2;
		//what has to be done for somebody first: a tap tells about it, if he has been asked
		String quest = Hideout.questFor( at, to );
		if (quest != null){
			com.shatteredpixel.shatteredpixeldungeon.Quests.Quest q = com.shatteredpixel.shatteredpixeldungeon.Quests.get( quest );
			boolean done = Hideout.allowed( at, to );
			float top = y;
			com.watabou.noosa.Group g = new com.watabou.noosa.Group();
			y = text( g, Messages.get( this, done ? "quest_done" : "quest", q.title(), com.shatteredpixel.shatteredpixeldungeon.Quests.nameOf( q.who ) ), 5, y + 3, w - 10, done ? GOOD : BAD ) + 3;
			GearSheet.box( in, 0, top, w, y - top, done ? RimPatch.EDGE_DIM : 0xFF7A453D, 0xFF16181A );
			in.add( g );
			if (com.shatteredpixel.shatteredpixeldungeon.Quests.state( quest ) != null) tap( 0, top, w, y - top, () -> GameScene.show( new WndQuests( q, false ) ) );
			y += 4;
		}
		//facilities first: a tap leads there
		float x = 0;
		for (Map.Entry<Facility, Integer> e : p.first.entrySet()){
			Facility f = e.getKey();
			boolean there = Hideout.level( f ) >= e.getValue();
			RenderedTextBlock t = RimPatch.label( in, f == Facility.DOOR ? Messages.get( this, "door_open" ) : f.title() + " " + e.getValue(), 0, 0, there ? GOOD : BAD );
			float bw = t.width() + 9;
			if (x > 0 && x + bw > w){
				x = 0;
				y += 14;
			}
			in.remove( t );
			GearSheet.box( in, x, y, bw, 12, there ? RimPatch.EDGE_DIM : 0xFF7A453D, 0xFF16181A );
			in.add( t );
			GearSheet.at( t, x + 5, y + 3 );
			if (!there) tap( x, y, bw, 12, () -> go( f ) );
			x += bw + 3;
		}
		if (!p.first.isEmpty()) y += 16;

		//the materials in two columns: name, and how many he has of how many
		int cols = w >= 140 ? 2 : 1, i = 0;
		float cw = (w - (cols - 1) * 8) / (float) cols;
		for (Map.Entry<Object, Integer> e : p.cost.entrySet()){
			int has = Hideout.has( e.getKey() );
			Item one = Hideout.one( e.getKey() );
			float cx = Math.round( i % cols * (cw + 8) ), cy = y + i / cols * 11;
			int color = has >= e.getValue() ? GOOD : BAD;
			RimPatch.label( in, one.name(), cx, cy, color );
			RenderedTextBlock n = RimPatch.label( in, Math.min( has, 99 ) + "/" + e.getValue(), 0, 0, color );
			GearSheet.at( n, cx + cw - n.width(), cy );
			tap( cx, cy - 2, cw, 11, () -> GameScene.show( new WndInfoItem( one ) ) );
			i++;
		}
		y += (i + cols - 1) / cols * 11 + 3;

		ArrayList<String> opens = Hideout.opens( at, to );
		if (!opens.isEmpty()) words( Messages.get( this, "opens", String.join( ", ", opens ) ), DIM );
		y += 2;
		String b = Messages.get( this, at == Facility.DOOR ? "do_open" : Hideout.level( at ) == 0 ? "do_build" : "do_raise" );
		button( b, 0, y, w, Hideout.ready( at ), () -> {
			Hideout.build( at );
			Sample.INSTANCE.play( com.shatteredpixel.shatteredpixeldungeon.Assets.Sounds.UNLOCK, 0.6f ); //his own
			again();
		} );
		y += BUTTON_H + 1;
	}

	//--- pieces

	private void head( String s ){
		y += 5;
		RimPatch.block( in, 0, y, w, 1, RimPatch.EDGE_DIM );
		y += 5;
		RimPatch.label( in, s, 0, y, RimPatch.BRIGHT );
		y += LINE + 2;
	}

	private void words( String s, int color ){
		y = text( in, s, 0, y, w, color ) + 3;
	}

	private static float text( com.watabou.noosa.Group g, String s, float x, float y, float room, int color ){
		RenderedTextBlock t = PixelScene.renderTextBlock( 6 );
		t.setHightlighting( false );
		t.text( s, (int) room );
		t.hardlight( color );
		t.setPos( x, y );
		PixelScene.align( t );
		g.add( t );
		return t.bottom();
	}

	private void button( String s, float x, float y, float bw, boolean ready, Runnable does ){
		GearSheet.box( in, x, y, bw, BUTTON_H, ready ? 0xFFB9B49A : RimPatch.EDGE_DIM, ready ? 0xFF454C4B : 0xFF1A1C1D );
		RenderedTextBlock t = RimPatch.label( in, s, 0, 0, ready ? RimPatch.BRIGHT : DIM );
		GearSheet.at( t, x + (bw - t.width()) / 2f, y + (BUTTON_H - t.height()) / 2f );
		if (ready) tap( x, y, bw, BUTTON_H, () -> {
			Sample.INSTANCE.play( com.shatteredpixel.shatteredpixeldungeon.Assets.Sounds.CLICK );
			does.run();
		} );
	}

	private void tap( float x, float y, float w, float h, Runnable does ){
		Hot b = new Hot();
		b.x = x;
		b.y = y;
		b.w = w;
		b.h = h;
		b.does = does;
		hot.add( b );
	}

	private void go( Facility f ){
		hide();
		GameScene.show( new WndFacility( f ) );
	}

	//the same one, as it is now
	private void again(){
		float s = in.camera.scroll.y;
		hide();
		GameScene.show( new WndFacility( at, s ) );
	}
}
