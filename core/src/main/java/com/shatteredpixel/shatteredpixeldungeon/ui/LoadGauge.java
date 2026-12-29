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

package com.shatteredpixel.shatteredpixeldungeon.ui;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Load;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.ui.Component;

import java.util.Locale;

//Extract Pixel Dungeon: beside the health: what he carries in kg, coloured by its step (Load.Step), and while he is light three dots that fill as he walks: all three lit, the next cell is free
public class LoadGauge extends Component {

	//white, white, yellow, red
	private static final int[] COLOURS = { 0xD9D6C6, 0xD9D6C6, 0xF2C14E, 0xE0533D };
	private static final int LIT = 0xFF8FD16A, DIM = 0xFF4A4E50, RIM = 0xFF17191D;

	private RenderedTextBlock text;
	private ColorBlock[] rims, dots;
	private String shown = "";
	private int lit = -2;
	private float next = 0;

	public static int colour( Load.Step step ){ return COLOURS[step.ordinal()]; }

	public static String kg( float kg ){ return String.format( Locale.ENGLISH, "%.1f", kg ); }
	public static String limit( float kg ){ return kg == Math.round( kg ) ? Integer.toString( Math.round( kg ) ) : kg( kg ); }

	@Override
	protected void createChildren() {
		text = RimPatch.label( this, "", 0, 0, 0xFFFFFF );
		rims = new ColorBlock[Load.RUN];
		dots = new ColorBlock[Load.RUN];
		for (int i = 0; i < Load.RUN; i++){
			add( rims[i] = new ColorBlock( 5, 5, RIM ) );
			add( dots[i] = new ColorBlock( 3, 3, DIM ) );
		}
	}

	@Override
	protected void layout() {
		text.setPos( x, y );
		PixelScene.align( text );
		for (int i = 0; i < Load.RUN; i++){
			rims[i].x = x + i * 6;
			rims[i].y = y + 9;
			PixelScene.align( rims[i] );
			dots[i].x = rims[i].x + 1;
			dots[i].y = rims[i].y + 1;
		}
	}

	@Override
	public void update() {
		super.update();
		if ((next -= Game.elapsed) > 0) return;
		next = 0.1f;
		Hero hero = Dungeon.hero;
		visible = hero != null && hero.isAlive() && Load.on();
		if (!visible) return;
		float kg = Load.kg( hero );
		Load.Step step = Load.step( hero );
		String s = kg( kg ) + "kg";
		if (!s.equals( shown )){
			text.text( shown = s );
			layout();
		}
		text.hardlight( colour( step ) );
		int now = step == Load.Step.LIGHT ? Load.run( hero ) : -1;
		if (now == lit) return;
		lit = now;
		for (int i = 0; i < Load.RUN; i++){
			rims[i].visible = dots[i].visible = now >= 0;
			dots[i].color( i < now ? LIT : DIM );
		}
	}
}
