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

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.Scene;

import java.util.ArrayList;

public class CutsceneScene extends PixelScene {

	private static final float FADE = 0.8f;
	private static final float NEXT_LINE = 1.3f;
	private static final float WAIT = 0.4f;
	private static final float FADE_OUT = 0.45f;

	private static String[] pages = new String[0];
	private static Class<? extends Scene> next = InterlevelScene.class;

	private int page = 0;
	private final ArrayList<RenderedTextBlock> lines = new ArrayList<>();
	private RenderedTextBlock hint;
	//since the page came; since it began to go (-1: it stands)
	private float time = 0, going = -1;
	private boolean left = false;

	{
		inGameScene = true;
	}

	//pages are split on blank-line pairs ("\n\n\n" in the message is a page break)
	public static void show( String story, Class<? extends Scene> then ){
		pages = story.split( "\n\n\n" );
		next = then;
		//from the dark straight into the map: no loading picture between
		if (then == InterlevelScene.class) InterlevelScene.plain = true;
		Game.switchScene( CutsceneScene.class );
	}

	public static void opening( HeroClass hero ){
		show( Messages.get( CutsceneScene.class, "opening_city" ) + "\n\n\n"
				+ Messages.get( CutsceneScene.class, "opening_" + hero.name() ) + "\n\n\n"
				+ Messages.get( CutsceneScene.class, "opening_tonight" ), InterlevelScene.class );
	}

	@Override
	public void create() {
		super.create();

		hint = renderTextBlock( Messages.get( this, "tap" ), 6 );
		hint.hardlight( 0x777777 );
		hint.setPos( (Camera.main.width - hint.width()) / 2f, Camera.main.height - hint.height() - 8 );
		hint.alpha( 0 );
		add( hint );

		PointerArea area = new PointerArea( 0, 0, Camera.main.width, Camera.main.height ) {
			@Override
			protected void onClick( PointerEvent event ) {
				if (time < WAIT || going >= 0) return;
				if (time < allShown()) time = allShown();
				else going = 0;
			}
		};
		add( area );

		showPage();
		fadeIn();
	}

	//when the last line of the page stands in full
	private float allShown(){
		return (lines.size() - 1) * NEXT_LINE + FADE;
	}

	private void showPage(){
		for (RenderedTextBlock l : lines) l.killAndErase();
		lines.clear();
		float gap = 8, height = -gap;
		for (String line : (pages.length > 0 ? pages[page] : "").split( "\n\n" )){
			RenderedTextBlock l = renderTextBlock( line, 9 );
			l.maxWidth( Math.min( Camera.main.width - 24, 280 ) );
			l.align( RenderedTextBlock.CENTER_ALIGN );
			l.alpha( 0 );
			add( l );
			lines.add( l );
			height += l.height() + gap;
		}
		float y = (Camera.main.height - height) / 2f;
		for (RenderedTextBlock l : lines){
			l.setPos( (Camera.main.width - l.width()) / 2f, y );
			y += l.height() + gap;
		}
		time = 0;
		going = -1;
	}

	@Override
	public void update() {
		super.update();
		if (left) return;
		time += Game.elapsed;
		float stay = 1;
		if (going >= 0){
			going += Game.elapsed;
			stay = Math.max( 0, 1 - going / FADE_OUT );
		}
		for (int i = 0; i < lines.size(); i++){
			lines.get( i ).alpha( stay * Math.max( 0, Math.min( 1, (time - i * NEXT_LINE) / FADE ) ) );
		}
		hint.alpha( stay * Math.max( 0, Math.min( 1, (time - allShown() - WAIT) / FADE ) ) );
		if (going >= FADE_OUT){
			page++;
			if (page < pages.length) showPage();
			else {
				left = true;
				Game.switchScene( next );
			}
		}
	}

	@Override
	protected void onBackPressed() {
	}
}
