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

package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InputHold;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Image;
import com.watabou.utils.Callback;
import com.watabou.utils.DeviceCompat;

import java.util.HashSet;

public class WndGuide extends Window {

	private static final int FRAME_W = 352, FRAME_H = 208, COLUMNS = 5, GAP = 4, FPS = 8;
	private static final float SPEECH = 1.3f;

	private final Image film;
	private final int frames, fps;
	private float time = 0;

	public WndGuide( String key, int frames ){
		super();
		this.frames = frames;
		//(those of the quests are a few pictures one after another, not a film)
		fps = FILMS.containsKey( key ) ? 1 : FPS;

		//whole dots on the screen, as large as there is room for
		float zoom = PixelScene.uiCamera.zoom;
		int dots = 1;
		while (FRAME_W * (dots + 1) / zoom <= Math.min( 200, PixelScene.uiCamera.width - 20 )
				&& FRAME_H * (dots + 1) / zoom <= PixelScene.uiCamera.height - 80) dots++;
		film = new Image( "interfaces/guide_" + key + ".png", 0, 0, FRAME_W, FRAME_H );
		film.scale.set( dots / zoom );
		int width = Math.max( 130, Math.round( film.width() ) );

		RenderedTextBlock title = PixelScene.renderTextBlock( Messages.get( this, key + "_title" ), 9 );
		title.hardlight( TITLE_COLOR );
		title.setPos( 0, 0 );
		add( title );

		film.x = (width - film.width()) / 2f;
		film.y = title.bottom() + GAP;
		add( film );

		RenderedTextBlock text = PixelScene.renderTextBlock( Messages.get( this, key + (DeviceCompat.isDesktop() ? "_text" : "_touch") ), 6 );
		text.maxWidth( width );
		text.setPos( 0, film.y + film.height() + GAP );
		add( text );

		RedButton ok = new RedButton( Messages.get( this, "ok" ) ){
			@Override
			protected void onClick() {
				hide();
			}
		};
		ok.setRect( 0, text.bottom() + GAP, width, 16 );
		add( ok );
		resize( width, (int) ok.bottom() );
	}

	//(on a run) the ones read already: beaten and back in the park (StreetAfterLevel), he is not stopped by them again
	private static final HashSet<String> read = new HashSet<>();

	//has this one been shown on this run?
	public static boolean seen( String key ){
		return read.contains( Dungeon.seed + key );
	}

	//to be shown once more although it has been (BacklaneStory)
	public static void again( String key ){
		read.remove( Dungeon.seed + key );
	}

	//(pictures of each of those the quests show: art/tools/TeachArt.java, words art/quests/guides.mjs)
	private static final java.util.HashMap<String, Integer> FILMS = new java.util.HashMap<>();
	static {
		Object[] all = { "search", 3, "exit", 2, "listen", 1, "wound", 1, "cover", 2, "headset", 2, "shutter", 3, "night", 2, "plates", 1, "scope", 1, "window", 2, "key", 2, "hunger", 1 };
		for (int i = 0; i < all.length; i += 2) FILMS.put( (String) all[i], (Integer) all[i + 1] );
	}
	public static void shown( String key ){ if (FILMS.containsKey( key )) after( key, FILMS.get( key ) ); }

	//opens once what he says has been read, and not over another window or a raised gun
	public static void after( String key, int frames ){
		after( key, () -> GameScene.show( new WndGuide( key, frames ) ) );
	}

	private static final float LONGEST = 10;

	public static void after( String key, Callback open ){
		if (!read.add( Dungeon.seed + key )) return;
		Game.runOnRenderThread( () -> {
			if (!(Game.scene() instanceof GameScene)) return;
			Game.scene().add( new Gizmo(){
				private float t = 0;
				@Override
				public void update() {
					super.update();
					t += Game.elapsed;
					Hero hero = Dungeon.hero;
					if (hero == null || !hero.isAlive()){
						killAndErase();
						read.remove( Dungeon.seed + key );
						return;
					}
					if (t < LONGEST && !InputHold.on() && !GameScene.showingWindow()){
						hero.interrupt();
						Game.scene().add( new InputHold() );
					}
					if (t < SPEECH || !hero.ready || CellSelector.rightHeld() || GameScene.showingWindow()) return;
					killAndErase();
					open.call();
				}
			} );
		} );
	}

	//around again after resting on the last picture for a moment
	@Override
	public void update() {
		super.update();
		time += Game.elapsed;
		int f = (int)(time * fps);
		if (f >= frames + fps){
			time = 0;
			f = 0;
		}
		f = Math.min( f, frames - 1 );
		film.frame( f % COLUMNS * FRAME_W, f / COLUMNS * FRAME_H, FRAME_W, FRAME_H );
	}
}
