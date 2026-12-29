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
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Image;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.Random;

//Extract Pixel Dungeon: a pane of glass coming down (Level.breakGlass), and the picture of what is left of it
public class GlassChips {

	private static final Emitter.Factory CHIPS = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			((Chip)emitter.recycle( Chip.class )).reset( x, y );
		}
	};

	public static void fall( int cell ){
		Emitter e = GameScene.emitter();
		if (e == null) return;
		int w = Dungeon.level.width();
		e.pos( cell % w * DungeonTilemap.SIZE + 1, cell / w * DungeonTilemap.SIZE + 2, 14, 9 );
		e.burst( CHIPS, 9 );
	}

	public static class Chip extends PixelParticle {
		public void reset( float x, float y ){
			revive();
			this.x = x;
			this.y = y;
			color( Random.Int( 3 ) == 0 ? 0xD6E6F0 : 0x9DB8C8 );
			am = 0.85f;
			size( Random.Float( 0.7f, 1.4f ) );
			left = lifespan = Random.Float( 0.25f, 0.45f );
			speed.set( Random.Float( -16, 16 ), Random.Float( -8, 10 ) );
			acc.set( 0, 160 );
		}
	}

	//a piece of a picture lying over the map's own, there only once the pane in `cell` is broken
	public static class Pane extends Image {
		private final int cell;

		public Pane( String tex, int left, int top, int w, int h, float x, float y, int cell ){
			super( tex, left, top, w, h );
			this.x = x;
			this.y = y;
			this.cell = cell;
			look();
		}

		private void look(){
			visible = Dungeon.level != null && Dungeon.level.glassBroken( cell );
		}

		@Override
		public void update() {
			super.update();
			look();
		}
	}
}
