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
package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;

public class WarnedCells extends Group {

	public interface Source {
		//the cells, or null. Never changed, only replaced: the drawing runs beside the rules
		int[] warnedCells();
		//filled with red?
		boolean strongWarning();
		//hits on its next turn?
		boolean hitsNext();
	}

	private static final float CORNER = 4;

	private final Char owner;
	private final Source source;
	private int[] shown;
	private ColorBlock[] fills;
	private Group[] marks;
	private float time;

	private WarnedCells( Char owner ){
		this.owner = owner;
		source = (Source) owner;
		show();
	}

	//for the sprite of the monster, as soon as it has one
	public static void of( Char owner ){
		GameScene.onGround( new WarnedCells( owner ) );
	}

	private void show(){
		int[] cells = owner.isAlive() ? source.warnedCells() : null;
		if (cells == shown) return;
		shown = cells;
		for (Object o : members.toArray()) if (o != null) ((Group) o).destroy();
		clear();
		if (cells == null) return;

		boolean strong = source.strongWarning();
		int line = strong ? 0xE6FF966E : 0xBFFFE296;
		fills = new ColorBlock[cells.length];
		marks = new Group[cells.length];
		time = 0;
		for (int i = 0; i < cells.length; i++){
			float x = cells[i] % Dungeon.level.width() * DungeonTilemap.SIZE, y = cells[i] / Dungeon.level.width() * DungeonTilemap.SIZE;
			float a = 1, b = DungeonTilemap.SIZE - 1;
			Group g = marks[i] = new Group();
			fills[i] = block( g, x+a, y+a, b-a, b-a, strong ? 0xFFCE3E2C : 0xFFFFE296 );
			for (int k = 0; k < 4; k++){
				boolean right = k % 2 == 1, low = k > 1;
				block( g, x + (right ? b-CORNER : a), y + (low ? b-1 : a), CORNER, 1, line );
				block( g, x + (right ? b-1 : a), y + (low ? b-CORNER : a+1), 1, CORNER-1, line );
			}
			add( g );
		}
		shade();
	}

	private static ColorBlock block( Group g, float x, float y, float w, float h, int color ){
		ColorBlock c = new ColorBlock( w, h, color );
		c.x = x;
		c.y = y;
		g.add( c );
		return c;
	}

	private void shade(){
		float a = !source.strongWarning() ? 0.10f
				: !source.hitsNext() ? 0.38f
				: 0.50f + 0.14f * (float) Math.sin( time * 9 ); //about to come down
		for (int i = 0; i < shown.length; i++){
			fills[i].alpha( a );
			marks[i].visible = shown[i] < Dungeon.level.heroFOV.length && Dungeon.level.heroFOV[shown[i]];
		}
	}

	@Override
	public void update() {
		super.update();
		show();
		if (shown != null){
			time += Game.elapsed;
			shade();
		} else if (!owner.isAlive() || !Dungeon.level.mobs.contains( owner )){
			killAndErase();
		}
	}
}
