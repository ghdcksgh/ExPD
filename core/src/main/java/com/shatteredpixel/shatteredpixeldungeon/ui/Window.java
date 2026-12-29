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

import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.SPDAction;
import com.shatteredpixel.shatteredpixeldungeon.effects.ShadowBox;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.watabou.input.KeyBindings;
import com.watabou.input.KeyEvent;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.NoosaScript;
import com.watabou.noosa.PointerArea;
import com.watabou.utils.PlatformSupport;
import com.watabou.utils.Point;
import com.watabou.utils.RectF;
import com.watabou.utils.Signal;

public class Window extends Group implements Signal.Listener<KeyEvent> {

	protected int width;
	protected int height;

	protected int xOffset;
	protected int yOffset;
	
	protected PointerArea blocker;
	protected ShadowBox shadow;
	protected NinePatch chrome;

	//Extract Pixel Dungeon: opacity of window backgrounds (1 = solid). Not for RimPatch frames: their rim is solid and their inside
	// has its own opacity in the picture
	public static final float CHROME_ALPHA = 0.85f;

	public static final int WHITE = 0xFFFFFF;
	public static final int TITLE_COLOR = 0xE9E6D6;
	public static final int TEXT_SIZE = 8;
	public static final int SHPX_COLOR = 0x33BB33;
	
	public Window() {
		this( 0, 0, Chrome.get( Chrome.Type.WINDOW ) );
	}
	
	public Window( int width, int height ) {
		this( width, height, Chrome.get( Chrome.Type.WINDOW ) );
	}

	public Window( int width, int height, NinePatch chrome ) {
		super();
		
		blocker = new PointerArea( 0, 0, PixelScene.uiCamera.width, PixelScene.uiCamera.height ) {
			@Override
			protected void onClick( PointerEvent event ) {
				if (Window.this.parent != null && !Window.this.chrome.overlapsScreenPoint(
					(int) event.current.x,
					(int) event.current.y )) {
					
					onBackPressed();
				}
			}
		};
		blocker.camera = PixelScene.uiCamera;
		add( blocker );
		
		this.chrome = chrome;

		this.width = width;
		this.height = height;

		shadow = new ShadowBox();
		shadow.am = 0.5f;
		shadow.camera = PixelScene.uiCamera.visible ?
				PixelScene.uiCamera : Camera.main;
		add( shadow );

		chrome.x = -chrome.marginLeft();
		chrome.y = -chrome.marginTop();
		chrome.size(
			width - chrome.x + chrome.marginRight(),
			height - chrome.y + chrome.marginBottom() );
		//Extract Pixel Dungeon: window backgrounds are slightly see-through, so the game shows faintly behind them
		if (!(chrome instanceof RimPatch)) chrome.alpha( CHROME_ALPHA );
		add( chrome );

		RectF insets = Game.platform.getSafeInsets(PlatformSupport.INSET_BLK);
		int screenW = (int)(Game.width - insets.left - insets.right);
		int screenH = (int)(Game.height - insets.top - insets.bottom);
		
		camera = new Camera( 0, 0,
			(int)chrome.width,
			(int)chrome.height,
			PixelScene.defaultZoom );
		camera.x = (int)(insets.left + (screenW - camera.width * camera.zoom) / 2);
		camera.y = (int)(insets.top + (screenH - camera.height * camera.zoom) / 2);
		camera.y -= yOffset * camera.zoom;
		camera.scroll.set( chrome.x, chrome.y );
		Camera.add( camera );

		shadow.boxRect(
				camera.x / camera.zoom,
				camera.y / camera.zoom,
				chrome.width(), chrome.height );

		KeyEvent.addKeyListener( this );
	}
	
	public void resize( int w, int h ) {
		this.width = w;
		this.height = h;
		
		chrome.size(
			width + chrome.marginHor(),
			height + chrome.marginVer() );
		
		camera.resize( (int)chrome.width, (int)chrome.height );

		RectF insets = Game.platform.getSafeInsets(PlatformSupport.INSET_BLK);
		int screenW = (int)(Game.width - insets.left - insets.right);
		int screenH = (int)(Game.height - insets.top - insets.bottom);

		camera.x = (int)(screenW - camera.screenWidth()) / 2;
		camera.x += insets.left;
		camera.x += xOffset * camera.zoom;

		camera.y = (int)(screenH - camera.screenHeight()) / 2;
		camera.y += insets.top;
		camera.y += yOffset * camera.zoom;

		shadow.boxRect( camera.x / camera.zoom, camera.y / camera.zoom, chrome.width(), chrome.height );
	}

	public Point getOffset(){
		return new Point(xOffset, yOffset);
	}

	public final void offset( Point offset ){
		offset(offset.x, offset.y);
	}

	//windows with scroll panes will likely need to override this and refresh them when offset changes
	public void offset( int xOffset, int yOffset ){
		camera.x -= this.xOffset * camera.zoom;
		this.xOffset = xOffset;
		camera.x += xOffset * camera.zoom;

		camera.y -= this.yOffset * camera.zoom;
		this.yOffset = yOffset;
		camera.y += yOffset * camera.zoom;

		shadow.boxRect( camera.x / camera.zoom, camera.y / camera.zoom, chrome.width(), chrome.height );
	}

	//ensures the window, with offset, does not go beyond a given margin
	public void boundOffsetWithMargin( int margin ){
		float x = camera.x / camera.zoom;
		float y = camera.y / camera.zoom;

		Camera sceneCam = PixelScene.uiCamera.visible ? PixelScene.uiCamera : Camera.main;

		int newXOfs = xOffset;
		if (newXOfs != 0) {
			if (x < margin) {
				newXOfs += margin - x;
			} else if (x + camera.width > sceneCam.width - margin) {
				newXOfs += (sceneCam.width - margin) - (x + camera.width);
			}
		}

		int newYOfs = yOffset;
		if (newYOfs != 0) {
			if (y < margin) {
				newYOfs += margin - y;
			} else if (y + camera.height > sceneCam.height - margin) {
				newYOfs += (sceneCam.height - margin) - (y + camera.height);
			}
		}

		offset(newXOfs, newYOfs);
	}
	
	public void hide() {
		if (leaving) return;
		if (soft && !instant && parent != null) {
			leave();
			return;
		}
		if (parent != null) {
			parent.erase(this);
		}
		destroy();
	}


	private static final float OPEN_TIME  = 0.12f;
	private static final float CLOSE_TIME = 0.1f;
	private static final int RISE = 4;

	//true while windows are only put in place of themselves (an item was moved, another tab): that must not be seen
	protected static boolean instant = false;

	private boolean soft = false;
	private boolean leaving = false;
	private float shown = 1f; //0: not to be seen yet, 1: fully there

	//called once, by the constructor of a window that opens and closes softly
	protected void openSoftly(){
		soft = true;
		shown = instant ? 1f : 0f;
	}

	//a slow frame (building the window takes one) does not skip the fade
	private static float step(){
		return Math.min( Game.elapsed, 1/30f );
	}

	@Override
	public synchronized void update() {
		if (shown < 1f && !leaving) shown = Math.min( 1f, shown + step() / OPEN_TIME );
		super.update();
	}

	@Override
	public synchronized void draw() {
		if (shown >= 1f) {
			super.draw();
			return;
		}
		//quick at first, then settling
		float seen = leaving ? shown : 1f - (1f - shown) * (1f - shown);
		int down = leaving ? 0 : Math.round( RISE * (1f - seen) * camera.zoom );
		NoosaScript.fade = seen;
		nudge( down );
		super.draw();
		nudge( -down );
		NoosaScript.fade = 1f;
	}

	//moves everything the window draws with, for this frame's picture only
	protected void nudge( int screenPixels ){
		if (screenPixels == 0) return;
		camera.nudge( screenPixels );
		shadow.y += screenPixels / camera.zoom;
		//the camera in use has moved, so it has to be set again
		NoosaScript.get().resetCamera();
	}

	//stops listening to keys; the window is on its way out
	protected void stopKeys(){
		KeyEvent.removeKeyListener( this );
	}

	private void leave(){
		leaving = true;
		active = false;
		stopKeys();
		//what is left is only a picture: not a Window any more for whoever looks through the scene for windows
		Group scene = parent;
		Leaving picture = new Leaving();
		scene.replace( this, picture );
		picture.add( this );
	}

	private class Leaving extends Group {
		@Override
		public synchronized void update() {
			shown -= step() / CLOSE_TIME;
			if (shown <= 0){
				shown = 0;
				if (parent != null) parent.erase( this );
				destroy();
			}
		}
	}
	
	@Override
	public void destroy() {
		super.destroy();
		
		Camera.remove( camera );
		KeyEvent.removeKeyListener( this );
	}

	@Override
	public boolean onSignal( KeyEvent event ) {
		if (event.pressed) {
			if (KeyBindings.getActionForKey( event ) == SPDAction.BACK
				|| KeyBindings.getActionForKey( event ) == SPDAction.WAIT){
				onBackPressed();
			}
		}
		
		return true;
	}
	
	public void onBackPressed() {
		hide();
	}

}
