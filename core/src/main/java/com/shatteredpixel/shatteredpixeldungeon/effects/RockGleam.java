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
import com.watabou.utils.GameMath;

public class RockGleam extends Image {

	private static final int SIZE = 16;
	private static final float ALPHA = 0.6f, ALPHA_DARK = 0.85f;

	private final Knocker owner;
	//on the face of a wall the hero stands in front of it; rock without a face lies under the dark
	private final boolean face;
	private float light = 0;

	private RockGleam( Knocker owner, boolean face ){
		super( Assets.Effects.KNOCK_LIGHT );
		this.owner = owner;
		this.face = face;
		frame( (face ? 2 : 3)*SIZE, 0, SIZE, SIZE );
		x = toX();
		y = toY();
		alpha( 0 );
	}

	public static void of( Knocker owner ){
		GameScene.onGround( new RockGleam( owner, true ) );
		GameScene.effectOverFog( new RockGleam( owner, false ) );
	}

	private float toX(){
		return owner.pos % Dungeon.level.width() * SIZE;
	}

	private float toY(){
		return owner.pos / Dungeon.level.width() * SIZE - (face ? 0 : KnockLight.UP);
	}

	@Override
	public void update() {
		super.update();
		if (!owner.isAlive() || !Dungeon.level.mobs.contains( owner )){
			killAndErase();
			return;
		}
		int pos = owner.pos;
		boolean on = owner.hidden() && !owner.knocking() && Dungeon.level.heroFOV[pos]
				&& face != Knocker.isRock( Dungeon.level, pos + Dungeon.level.width() );
		float step = Game.elapsed * 1.8f;
		light = GameMath.gate( 0, light + (on ? step : -step), 1 );
		alpha( (face ? ALPHA : ALPHA_DARK) * light );
		if (light == 0){
			x = toX();
			y = toY();
		} else {
			float f = Math.min( 1, Game.elapsed * 5 );
			x += (toX() - x) * f;
			y += (toY() - y) * f;
		}
	}
}
