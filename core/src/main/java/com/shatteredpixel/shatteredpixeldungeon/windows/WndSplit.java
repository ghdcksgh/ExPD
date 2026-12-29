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
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.items.GridContainer;
import com.shatteredpixel.shatteredpixeldungeon.items.InBox;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.GearSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.RimPatch;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import java.util.ArrayList;

//Extract Pixel Dungeon: part of a pile into a cell of its own: how many is set with four buttons (by hand of a taxi driver no more than he asks: items.TaxiFare)
public class WndSplit extends Window {

	private static final int WIDTH = 116;
	private final Item pile;
	private int n;
	private final RenderedTextBlock number;

	public WndSplit( Item pile ){
		super();
		this.pile = pile;
		n = pile.quantity() / 2;
		RenderedTextBlock name = PixelScene.renderTextBlock( pile.name(), 7 );
		name.hardlight( RimPatch.BRIGHT );
		name.setPos( (WIDTH - name.width()) / 2f, 0 );
		PixelScene.align( name );
		add( name );
		number = PixelScene.renderTextBlock( 9 );
		add( number );
		int[] steps = { -10, -1, 1, 10 };
		float w = (WIDTH - 6) / 4f, y = name.bottom() + 20;
		for (int i = 0; i < 4; i++){
			final int by = steps[i];
			GearSheet.Flat b = new GearSheet.Flat( (by > 0 ? "+" : "-") + Math.abs( by ), false, () -> set( n + by ) );
			b.setRect( Math.round( i * (w + 2) ), y, (int) w, GearSheet.FLAT_H );
			add( b );
		}
		y += GearSheet.FLAT_H + 3;
		GearSheet.Flat go = new GearSheet.Flat( Messages.get( this, "go" ), true, this::split );
		go.setRect( 0, y, WIDTH, GearSheet.FLAT_H );
		add( go );
		resize( WIDTH, (int) Math.ceil( y + GearSheet.FLAT_H ) );
		top = name.bottom() + 5;
		set( n );
	}

	private final float top;

	private void set( int to ){
		n = Math.max( 1, Math.min( pile.quantity() - 1, to ) );
		number.text( n + " / " + pile.quantity() );
		number.setPos( (WIDTH - number.width()) / 2f, top );
		PixelScene.align( number );
	}

	private void split(){
		hide();
		if (!InBox.atHand( pile ) || pile.quantity() < 2) return;
		n = Math.min( n, pile.quantity() - 1 );
		Item part = pile.split( n );
		if (part == null) return;
		GridContainer in = InBox.where( pile );
		Belongings.Backpack pack = Dungeon.hero.belongings.backpack;
		part.gridX = -1;
		if (in != null && in.findSpotInside( part, true )) in.contents().add( part );
		else if (pack.place( part )) pack.items.add( part );
		else {
			pile.quantity( pile.quantity() + n );
			GLog.w( Messages.get( WndBag.class, "no_space" ) );
		}
		Item.updateQuickslot();
		WndBag.refreshSoon();
	}
}
