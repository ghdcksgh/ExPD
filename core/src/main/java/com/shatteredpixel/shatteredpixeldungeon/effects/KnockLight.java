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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Knocker;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;

//Extract Pixel Dungeon: the light in the wall where something knocks from inside: two knocks, then a glow until it leaps out
public class KnockLight extends Image {

	private static final int SIZE = 16;
	static final int UP = 5;

	private final Knocker owner;
	private float time = 0;

	private KnockLight( Knocker owner ){
		super( Assets.Effects.KNOCK_LIGHT );
		this.owner = owner;
		x = owner.pos % Dungeon.level.width() * SIZE;
		y = owner.pos / Dungeon.level.width() * SIZE;
		show();
	}

	public static void of( Knocker owner ){
		//on the face of a wall whoever stands in front of it covers the light; rock without a face lies in the dark
		KnockLight light = new KnockLight( owner );
		if (Knocker.isRock( Dungeon.level, owner.pos + Dungeon.level.width() )){
			light.y -= UP;
			GameScene.effectOverFog( light );
		}
		else GameScene.onGround( light );
	}

	private void show(){
		int k = time < .12f ? 3 : time < .22f ? 2 : time < .3f ? 1 : time < .42f ? 3 : time < .6f ? 2 : (int)(time*2.5f) % 3 == 0 ? 2 : 1;
		frame( k*SIZE, 0, SIZE, SIZE );
		visible = Dungeon.level.heroFOV[owner.pos];
	}

	@Override
	public void update() {
		super.update();
		time += Game.elapsed;
		if (!owner.isAlive() || !owner.knocking()) killAndErase();
		else show();
	}
}
