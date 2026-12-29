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

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.Image;

public class WndHeroesOpen extends Window {

	private static final int WIDTH = 150, GAP = 5, SCALE = 2;

	public WndHeroesOpen(){
		super();
		RenderedTextBlock title = PixelScene.renderTextBlock( Messages.get( this, "title" ), 9 );
		title.hardlight( TITLE_COLOR );
		title.setPos( (WIDTH - title.width()) / 2f, 1 );
		PixelScene.align( title );
		add( title );

		float y = title.bottom() + GAP + 1, below = y;
		int n = 0;
		for (HeroClass c : HeroClass.values()){
			if (c == HeroClass.SILVER) continue;
			float mid = WIDTH * (2 * n++ + 1) / 6f;
			Image who = new Image( c.spritesheet(), 0, 90, 12, 15 );
			who.scale.set( SCALE );
			who.x = mid - who.width() / 2f;
			who.y = y;
			PixelScene.align( who );
			add( who );
			RenderedTextBlock job = PixelScene.renderTextBlock( Messages.get( this, c.name() ), 6 );
			job.setPos( mid - job.width() / 2f, y + who.height() + 3 );
			PixelScene.align( job );
			add( job );
			below = job.bottom();
		}

		RenderedTextBlock text = PixelScene.renderTextBlock( Messages.get( this, "text" ), 6 );
		text.maxWidth( WIDTH );
		text.setPos( (WIDTH - text.width()) / 2f, below + GAP + 1 );
		PixelScene.align( text );
		add( text );

		RedButton ok = new RedButton( Messages.get( this, "ok" ) ){
			@Override
			protected void onClick() {
				hide();
			}
		};
		ok.setRect( 0, text.bottom() + GAP, WIDTH, 16 );
		add( ok );
		resize( WIDTH, (int) ok.bottom() );
	}
}
