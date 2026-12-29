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

import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.PointF;

public class PointerNote extends Group {

	private static final float STAYS = 2.2f, FADE = 0.4f, PAD_X = 4, PAD_Y = 3, EDGE = 2;

	private static PointerNote last;

	private final ColorBlock rim, plate;
	private final RenderedTextBlock text;
	private float left = STAYS;

	private PointerNote( String words, PointF at ){
		camera = PixelScene.uiCamera;
		text = PixelScene.renderTextBlock( words, 7 );
		text.maxWidth( (int) Math.min( 140, camera.width - 20 ) );
		float w = (float) Math.ceil( text.width() + PAD_X * 2 ), h = (float) Math.ceil( text.height() + PAD_Y * 2 );
		PointF p = camera.screenToCamera( (int) at.x, (int) at.y );
		float x = DeviceCompat.isDesktop() ? p.x + 8 : p.x - w / 2, y = DeviceCompat.isDesktop() ? p.y - h - 4 : p.y - h - 16;
		x = Math.round( Math.max( EDGE, Math.min( camera.width - w - EDGE, x ) ) );
		y = Math.round( y < EDGE ? p.y + 12 : Math.min( camera.height - h - EDGE, y ) );
		rim = new ColorBlock( w, h, 0xFF7E888C );
		rim.x = x;
		rim.y = y;
		add( rim );
		plate = new ColorBlock( w - 1, h - 1, 0xFF17191B );
		plate.x = x + 0.5f;
		plate.y = y + 0.5f;
		add( plate );
		text.setPos( x + PAD_X, y + PAD_Y );
		PixelScene.align( text );
		add( text );
	}

	public static void show( String words ){
		Game.runOnRenderThread( () -> {
			if (!(Game.scene() instanceof GameScene)) return;
			if (last != null && last.parent != null) last.killAndErase();
			Game.scene().addToFront( last = new PointerNote( words, PointerEvent.lastPoint() ) );
		} );
	}

	@Override
	public synchronized void update() {
		super.update();
		//(a window opened after it does not cover it)
		if (parent != null && parent.indexOf( this ) < parent.length - 1) parent.bringToFront( this );
		if ((left -= Game.elapsed) <= 0){
			killAndErase();
			return;
		}
		float a = Math.min( 1, left / FADE );
		rim.alpha( a );
		plate.alpha( a );
		text.alpha( a );
	}
}
