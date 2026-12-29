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
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Tactics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.levels.BayLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndKeyBindings;
import com.watabou.input.GameAction;
import com.watabou.input.KeyBindings;
import com.watabou.noosa.Image;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.PathFinder;

public class DoorIndicator extends Tag {

	private static final String SHEET = "interfaces/door.png";

	private Image icon;
	private RenderedTextBlock key;
	private String keyShown;

	private int door = -1, at = -1;

	public DoorIndicator() {
		super( 0xA3A695 );
		setSize( SIZE, SIZE );
		visible = false;
	}

	//the door he would open or shut from there: the one he looks at, if there are several. -1: none
	public static int beside( Hero hero ){
		if (!(Dungeon.level instanceof BayLevel)) return -1;
		int best = -1, w = Dungeon.level.width();
		double most = 0;
		for (int n : PathFinder.NEIGHBOURS8){
			int c = hero.pos + n;
			if (!usable( c )) continue;
			int dx = c % w - hero.pos % w, dy = c / w - hero.pos / w;
			//(straight ahead before aslant, as he looks before behind him)
			double is = 2 - Math.abs( dx * dy ) * 0.6 + Math.cos( Math.atan2( dy, dx ) - look( w ) );
			if (best == -1 || is > most){
				most = is;
				best = c;
			}
		}
		return best;
	}

	private static double look( int w ){
		int f = Tactics.facing();
		int dy = Math.round( f / (float) w );
		return Math.atan2( dy, f - dy * w );
	}

	public static boolean usable( int c ){
		int t = Dungeon.level.map[c];
		return t == Terrain.DOOR || t == Terrain.OPEN_DOOR && Actor.findChar( c ) == null && Dungeon.level.heaps.get( c ) == null;
	}

	@Override
	public GameAction keyAction() {
		return SPDAction.DOOR;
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
		if (door != -1 && Dungeon.hero.ready && Dungeon.hero.pos == at) Dungeon.hero.door( door );
	}

	@Override
	protected String hoverText() {
		return Messages.titleCase( Messages.get( WndKeyBindings.class, "door" ) );
	}

	@Override
	public void update() {
		Hero hero = Dungeon.hero;
		if (hero.ready && hero.isAlive()){
			at = hero.pos;
			door = beside( hero );
			if (door != -1) icon.frame( Dungeon.level.map[door] == Terrain.DOOR ? 0 : 16, 0, 16, 16 );
		} else if (hero.pos != at || !hero.isAlive()){
			door = -1;
		}
		visible = door != -1 && !GameScene.interfaceHidden();

		if (key != null){
			int code = KeyBindings.getFirstKeyForAction( SPDAction.DOOR, false );
			String name = code == 0 ? "" : KeyBindings.getKeyName( code );
			if (!name.equals( keyShown )){
				key.text( keyShown = name );
				layout();
			}
		}
		super.update();
	}
}
