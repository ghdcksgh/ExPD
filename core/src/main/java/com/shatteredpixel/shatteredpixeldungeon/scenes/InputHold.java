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
import com.watabou.input.KeyEvent;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.Game;
import com.watabou.noosa.ScrollArea;
import com.watabou.utils.Signal;

public class InputHold extends ScrollArea {

	//should the window never come, he must not be stuck
	private static final float LONGEST = 12f;

	private static InputHold current = null;
	private float t = 0;

	private final Signal.Listener<KeyEvent> keys = event -> event != null && event.pressed;

	public InputHold(){
		super( 0, 0, PixelScene.uiCamera.width, PixelScene.uiCamera.height );
		camera = PixelScene.uiCamera;
		KeyEvent.addKeyListener( keys );
		current = this;
	}

	public static boolean on(){
		return current != null;
	}

	//(a finger already down is let go of)
	@Override
	public boolean onSignal( PointerEvent event ) {
		return event != null && event.type != PointerEvent.Type.UP;
	}

	protected boolean over(){
		return GameScene.showingWindow() || t > LONGEST || Dungeon.hero == null || !Dungeon.hero.isAlive();
	}

	@Override
	public void update() {
		super.update();
		t += Game.elapsed;
		if (over()){
			killAndErase();
			destroy();
		}
	}

	@Override
	public void destroy() {
		super.destroy();
		KeyEvent.removeKeyListener( keys );
		if (current == this) current = null;
	}
}
