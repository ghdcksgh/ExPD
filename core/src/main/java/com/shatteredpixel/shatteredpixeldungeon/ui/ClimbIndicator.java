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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDAction;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.levels.Climb;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndKeyBindings;
import com.watabou.input.GameAction;
import com.watabou.input.KeyBindings;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.DeviceCompat;

public class ClimbIndicator extends Tag {

	private static final String SHEET = "interfaces/climb.png";

	private Image icon;
	private RenderedTextBlock key;
	private String keyShown;

	//the wall, and where he stood when it was looked for
	private int over = -1, at = -1;

	public ClimbIndicator() {
		super( 0xA3A695 );
		setSize( SIZE, SIZE );
		visible = false;
	}

	@Override
	public GameAction keyAction() {
		return SPDAction.CLIMB;
	}

	@Override
	protected void createChildren() {
		super.createChildren();
		icon = new Image( SHEET, 0, 0, 16, 16 );
		add( icon );
		if (DeviceCompat.isDesktop()) key = RimPatch.label( this, "", 0, 0, 0xC9C7B8 );
	}

	@Override
	protected void layout() {
		super.layout();
		if (!flipped)   icon.x = x + (SIZE - icon.width()) / 2f + 1;
		else            icon.x = x + width - (SIZE + icon.width()) / 2f - 1;
		icon.y = y + (height - icon.height()) / 2f;
		PixelScene.align( icon );
		if (key == null) return;
		//beside it, on the side of the map
		key.setPos( flipped ? x + width + 2 : x - key.width() - 2, y + (height - key.height()) / 2f );
		PixelScene.align( key );
	}

	@Override
	protected void onPointerDown() {
		if (Dungeon.hero.ready) brightnessWithColor( 1.5f );
	}

	@Override
	protected void onPointerUp() {
		if (Dungeon.hero.ready) brightnessWithColor( 1f );
	}

	@Override
	protected void onClick() {
		super.onClick();
		if (over != -1 && Dungeon.hero.ready && Dungeon.hero.pos == at) Dungeon.hero.climb( over );
	}

	@Override
	protected String hoverText() {
		return Messages.titleCase( Messages.get( WndKeyBindings.class, "climb" ) );
	}

	@Override
	public void update() {
		Hero hero = Dungeon.hero;
		if (hero.ready && hero.isAlive()){
			at = hero.pos;
			int now = com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow.of( hero ) != null ? -1 : Climb.over( hero );
			if (now != -1 && over == -1) flash();
			over = now;
		} else if (hero.pos != at || !hero.isAlive()){
			over = -1;
		}
		visible = over != -1 && !GameScene.interfaceHidden();

		if (key != null){
			int code = KeyBindings.getFirstKeyForAction( SPDAction.CLIMB, false );
			String name = code == 0 ? "" : KeyBindings.getKeyName( code );
			if (!name.equals( keyShown )){
				key.text( keyShown = name );
				layout();
			}
		}
		super.update();
	}

	//the arrow on the wall. It belongs to the map, not to the interface: GameScene puts it over the fog
	public Image arrow(){
		return new Image( SHEET, 16, 0, 9, 9 ){
			private float t = 0;
			@Override
			public void update() {
				super.update();
				t += Game.elapsed;
				visible = ClimbIndicator.this.visible && over != -1;
				if (!visible) return;
				int w = Dungeon.level.width(), d = over - at;
				frame( 16 + (d == -w ? 0 : d == 1 ? 9 : d == w ? 18 : 27), 0, 9, 9 );
				//over the wall's top, moving a dot or two the way it points
				float go = 1.5f * (float) Math.abs( Math.sin( t * 3f ) );
				x = over % w * 16 + 3.5f + (d == 1 ? go : d == -1 ? -go : 0);
				y = over / w * 16 + 1 + (d == w ? go : d == -w ? -go : 0);
			}
		};
	}
}
