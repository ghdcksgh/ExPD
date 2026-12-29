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
package com.shatteredpixel.shatteredpixeldungeon.scenes;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.ShelterPerson;
import com.shatteredpixel.shatteredpixeldungeon.levels.PrintlaneLevel;
import com.watabou.noosa.Game;

import java.io.IOException;

public class PrintlaneStory extends ShelterPlay {

	public enum Part { COME, END }

	private static final String MAN = PrintlaneLevel.MAN;

	//up from the south, round the corner (past the pole and the paper) to the cellar door. The hero comes two behind and stops beside him
	private static final int[] WAY = { 6,20, 6,19, 6,18, 6,17, 6,16, 6,15, 6,14, 6,13, 7,12, 8,12, 9,12, 10,12, 11,12, 12,12, 13,12, 14,12, 15,13 };
	private static final int[] STANDS = { 16,12 }, HE_STANDS = { 16,13, 17,13 };
	private static final int DOOR_X = 17, DOOR_Y = 11;

	private final PrintlaneLevel level;
	private final Part part;

	public PrintlaneStory( PrintlaneLevel level, Part part ){
		super( level );
		this.level = level;
		this.part = part;
	}

	@Override
	protected Class<?> texts() {
		return PrintlaneLevel.class;
	}

	private static int[] cells( int[]... parts ){
		int n = 0, k = 0;
		for (int[] p : parts) n += p.length / 2;
		int[] all = new int[n];
		for (int[] p : parts) for (int i = 0; i < p.length; i += 2) all[k++] = PrintlaneLevel.cellOf( p[i], p[i + 1] );
		return all;
	}

	private final int[] his = cells( WAY, STANDS ), mine = cells( WAY, HE_STANDS );
	private int m = 2, h = 0;

	//both a step further; true: they are there
	private boolean led(){
		Hero hero = Dungeon.hero;
		ShelterPerson man = person( MAN );
		if (man == null || man.sprite == null) return true;
		if (h + 1 < mine.length && hero.pos == mine[h + 1]) h++;
		boolean there = h == mine.length - 1;
		if (!there && hero.ready && !hero.sprite.isMoving && (h + 1 < m || m == his.length - 1) && hero.handle( mine[h + 1] )) hero.next();
		if (!man.sprite.isMoving){
			if (m < his.length - 1){
				if (m - h <= 3) man.stepTo( his[++m] );
			} else man.sprite.idle();
		}
		return there && !hero.sprite.isMoving && m == his.length - 1 && !man.sprite.isMoving;
	}

	@Override
	protected void script() {
		dark();
		if (part == Part.COME){
			act( level::begins );
			page( "further" );
			pause( 0.4f );
			fade( false );
			until( this::led );
			pause( 0.2f );
			say( MAN, "here" );
			say( null, "how_many" );
			say( MAN, "a_few" );
			//the man first, down the steps
			walk( MAN, DOOR_X, DOOR_Y );
			act( () -> goesOut( MAN ) );
			walk( DOOR_X, DOOR_Y + 1 );
			fade( true );
		}
		act( level::inside );
	}

	@Override
	protected void played() {
		Dungeon.hero.interrupt();
		com.shatteredpixel.shatteredpixeldungeon.levels.HideoutLevel.home( level, Dungeon.hero );
	}
}
