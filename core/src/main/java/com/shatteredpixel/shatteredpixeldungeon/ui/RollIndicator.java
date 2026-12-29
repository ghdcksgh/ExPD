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
import com.shatteredpixel.shatteredpixeldungeon.actors.Tactics;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roll;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndKeyBindings;
import com.watabou.input.GameAction;
import com.watabou.input.KeyBindings;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.utils.DeviceCompat;

public class RollIndicator extends Tag {

	private static final int READY = 0xA3A695, RESTS = 0x55574F;

	private Image icon;
	private RenderedTextBlock key, count;
	private String keyShown, countShown = "";
	private int color = 0;

	public RollIndicator() {
		super( READY );
		setSize( SIZE, SIZE );
		visible = false;
	}

	@Override
	public GameAction keyAction() {
		return SPDAction.ROLL;
	}

	@Override
	protected void createChildren() {
		super.createChildren();
		icon = new Image( "interfaces/roll.png" );
		add( icon );
		count = RimPatch.label( this, "", 0, 0, 0xFFFFFF );
		if (DeviceCompat.isDesktop()) key = RimPatch.label( this, "", 0, 0, 0xC9C7B8 );
	}

	@Override
	protected void layout() {
		super.layout();
		if (!flipped)   icon.x = x + (SIZE - icon.width()) / 2f + 1;
		else            icon.x = x + width - (SIZE + icon.width()) / 2f - 1;
		icon.y = y + (height - icon.height()) / 2f;
		PixelScene.align( icon );
		count.setPos( icon.x + icon.width() - count.width() - 1, y + height - count.height() - 2 );
		PixelScene.align( count );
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
		Hero hero = Dungeon.hero;
		if (!visible || !hero.ready || !Roll.allowed( hero ) || Roll.rest() > 0) return;
		int held = GameScene.heldWay();
		if (asking) {
			GameScene.cancelCellSelector();
			go( held != 0 ? held : Tactics.facing() );
		} else if (held != 0) go( held );
		else GameScene.selectCell( WHERE );
	}

	private static void go( int step ){
		if (!Dungeon.hero.roll( step )) GLog.i( Messages.get( Roll.class, "no" ) );
	}

	//---- which way? ----

	private static boolean asking = false;

	//a tap anywhere stands for the nearest of the eight ways
	public static int toward( int from, int cell ){
		int w = Dungeon.level.width(), dx = cell % w - from % w, dy = cell / w - from / w;
		if (dx == 0 && dy == 0) return 0;
		double a = Math.round( Math.atan2( dy, dx ) / (Math.PI / 4) ) * Math.PI / 4;
		return (int) Math.round( Math.cos( a ) ) + w * (int) Math.round( Math.sin( a ) );
	}

	public static final CellSelector.Listener WHERE = new CellSelector.Listener() {
		@Override
		public void onSelect( Integer cell ) {
			asking = false;
			//(a tap on himself: he thinks better of it)
			if (cell != null && cell != Dungeon.hero.pos) go( toward( Dungeon.hero.pos, cell ) );
		}

		@Override
		public String prompt() {
			asking = true;
			return Messages.get( Roll.class, "where" );
		}
	};

	@Override
	protected String hoverText() {
		return Messages.titleCase( Messages.get( WndKeyBindings.class, "roll" ) );
	}

	@Override
	public void update() {
		Hero hero = Dungeon.hero;
		visible = Roll.allowed( hero ) && !GameScene.interfaceHidden();
		if (visible){
			int rest = Roll.rest(), now = rest > 0 ? RESTS : READY;
			if (now != color){
				int was = color;
				setColor( color = now );
				icon.brightness( now == RESTS ? 0.5f : 1f );
				if (now == READY && was == RESTS) flash();
			}
			String n = rest == 0 ? "" : Integer.toString( rest );
			if (!n.equals( countShown )){
				count.text( countShown = n );
				layout();
			}
		}
		if (key != null){
			int code = KeyBindings.getFirstKeyForAction( SPDAction.ROLL, false );
			String name = code == 0 ? "" : KeyBindings.getKeyName( code );
			if (!name.equals( keyShown )){
				key.text( keyShown = name );
				layout();
			}
		}
		super.update();
	}

	@Override
	public void destroy() {
		super.destroy();
		asking = false;
	}

	//the cells he can roll over, while it asks; the ones he would come to rest on are brighter. On the floor, under the people (GameScene)
	public static class Ways extends Group {

		private final ColorBlock[] at = new ColorBlock[16];
		private int from = -1;

		public Ways(){
			for (int i = 0; i < at.length; i++) add( at[i] = new ColorBlock( 14, 14, 0xFFF2C14E ) );
			visible = false;
		}

		@Override
		public void update() {
			super.update();
			Hero hero = Dungeon.hero;
			visible = asking && hero != null && hero.ready && Dungeon.level != null;
			if (!visible){
				from = -1;
				return;
			}
			if (from == hero.pos) return;
			from = hero.pos;
			int w = Dungeon.level.width(), i = 0;
			for (int dy = -1; dy <= 1; dy++) for (int dx = -1; dx <= 1; dx++){
				if (dx == 0 && dy == 0) continue;
				int step = dx + w * dy, end = Roll.end( from, step );
				put( at[i++], end == -1 ? -1 : from + step, end == from + step ? 0.42f : 0.2f );
				put( at[i++], end == from + 2 * step ? end : -1, 0.42f );
			}
		}

		private void put( ColorBlock b, int cell, float light ){
			b.visible = cell != -1;
			if (cell == -1) return;
			b.x = cell % Dungeon.level.width() * 16 + 1;
			b.y = cell / Dungeon.level.width() * 16 + 1;
			b.alpha( light );
		}
	}
}
