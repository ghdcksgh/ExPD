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

import com.shatteredpixel.shatteredpixeldungeon.levels.ShelterLevel;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;

public class ShelterRest extends InputHold {

	//his words first
	private static final float SAID = 1.6f, FADE = 0.8f, DARK = 1.4f;

	private final ShelterLevel level;
	private final ColorBlock dark;
	private float t = 0;
	private boolean done = false;

	public ShelterRest( ShelterLevel level ){
		this.level = level;
		dark = new ColorBlock( camera.width, camera.height, 0xFF000000 );
		dark.camera = camera;
		dark.alpha( 0 );
		Game.scene().add( dark );
	}

	@Override
	protected boolean over() {
		return t >= SAID + FADE + DARK + FADE;
	}

	@Override
	public void update() {
		GameScene.hideInterface( true );
		t += Game.elapsed;
		float in = (t - SAID) / FADE, out = (t - SAID - FADE - DARK) / FADE;
		dark.alpha( Math.max( 0, Math.min( 1, Math.min( in, 1 - out ) ) ) );
		if (in >= 1 && !done){
			done = true;
			level.rested();
		}
		super.update();
	}

	@Override
	public void destroy() {
		super.destroy();
		dark.killAndErase();
		GameScene.hideInterface( false );
	}
}
