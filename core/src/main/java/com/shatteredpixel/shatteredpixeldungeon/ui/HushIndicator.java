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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hush;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InputHold;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndKeyBindings;
import com.watabou.input.GameAction;
import com.watabou.input.KeyBindings;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.utils.DeviceCompat;

//Extract Pixel Dungeon: the button of the doctor's ability (Hush), over the right end of the hotbar, there as soon as he has learned it: lit while it works, dim while it
// rests, with the turns left on it. And the cells round him where no sound is made while it works
public class HushIndicator extends Tag {

	private static final int READY = 0xA3A695, WORKS = 0x6FB7C9, RESTS = 0x55574F;

	private Image icon;
	private RenderedTextBlock key, count;
	private String keyShown, countShown = "";
	private int color = 0;

	public HushIndicator() {
		super( READY );
		setSize( SIZE, SIZE );
		visible = false;
	}

	@Override
	public GameAction keyAction() {
		return SPDAction.HUSH;
	}

	@Override
	protected void createChildren() {
		super.createChildren();
		icon = new Image( "interfaces/hush.png" );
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
		Hush hush = Hush.of();
		if (hush != null && Dungeon.hero.ready && Dungeon.hero.isAlive() && visible) hush.start();
	}

	@Override
	protected String hoverText() {
		return Messages.titleCase( Messages.get( WndKeyBindings.class, "hush" ) );
	}

	@Override
	public void update() {
		Hero hero = Dungeon.hero;
		Hush hush = Hush.of();
		visible = hush != null && hero.isAlive() && !GameScene.interfaceHidden();
		if (visible){
			int now = hush.left() > 0 ? WORKS : hush.rest() > 0 ? RESTS : READY;
			if (now != color){
				int was = color;
				setColor( color = now );
				icon.brightness( now == RESTS ? 0.5f : 1f );
				if (now == READY && was == RESTS) flash();
			}
			String n = hush.ready() ? "" : Integer.toString( hush.left() > 0 ? hush.left() : hush.rest() );
			if (!n.equals( countShown )){
				count.text( countShown = n );
				layout();
			}
		}
		if (key != null){
			int code = KeyBindings.getFirstKeyForAction( SPDAction.HUSH, false );
			String name = code == 0 ? "" : KeyBindings.getKeyName( code );
			if (!name.equals( keyShown )){
				key.text( keyShown = name );
				layout();
			}
		}
		super.update();
	}

	public static class Around extends Group {

		private static final int S = 16, N = 2 * 2 + 2, COLOR = 0xFF9FDCEB;
		private final ColorBlock[] fill = new ColorBlock[N * N], line = new ColorBlock[N * N * 4];
		private float strength = 0, time = 0, grown = 0;
		//where he stands, and where he comes from while he is on his way
		private int at = -1, from = -1;

		public Around(){
			for (int i = 0; i < fill.length; i++) add( fill[i] = new ColorBlock( 1, 1, COLOR ) );
			for (int i = 0; i < line.length; i++) add( line[i] = new ColorBlock( 1, 1, COLOR ) );
			visible = false;
		}

		@Override
		public void update() {
			super.update();
			Hero hero = Dungeon.hero;
			boolean there = hero != null && hero.sprite != null && Dungeon.level != null;
			boolean on = there && Hush.on() && hero.isAlive();
			//it comes and goes softly
			strength = Math.max( 0, Math.min( 1, strength + (on ? Game.elapsed : -Game.elapsed) * 3 ) );
			visible = there && strength > 0;
			//it spreads from his feet; slowly the first time (BacklaneStory)
			grown = !visible ? 0 : Math.min( 1, grown + Game.elapsed * (InputHold.on() ? 0.9f : 5) );
			if (!visible) return;
			time += Game.elapsed;

			int w = Dungeon.level.width();
			if (hero.pos != at){
				from = at;
				at = hero.pos;
			}
			//the middle of his cell; on his way, of the ground under him
			int cx = at % w * S + S / 2, cy = at / w * S + S / 2;
			if (hero.sprite.isMoving){
				cx = Math.round( hero.sprite.x + hero.sprite.width() / 2f );
				cy = Math.round( hero.sprite.y + hero.sprite.height() ) + 6 - S / 2;
			} else from = at;

			int half = Math.max( 2, Math.round( (Hush.reach() * S + S / 2) * grown * (2 - grown) ) ), l = cx - half, t = cy - half, r = cx + half, b = cy + half;
			int x0 = Math.floorDiv( l, S ), y0 = Math.floorDiv( t, S );
			float light = strength * (0.10f + 0.03f * (float) Math.sin( time * 2.5f ));
			for (int j = 0; j < N; j++) for (int i = 0; i < N; i++){
				int x = x0 + i, y = y0 + j, k = i + N * j;
				boolean open = part( x, y, l, t, r, b );
				fill[k].visible = open;
				int px = Math.max( l, x * S ), py = Math.max( t, y * S ), qx = Math.min( r, x * S + S ), qy = Math.min( b, y * S + S );
				if (open) put( fill[k], px, py, qx - px, qy - py, light );
				side( line[4 * k], open && !part( x, y - 1, l, t, r, b ), px, py, qx - px, 1 );
				side( line[4 * k + 1], open && !part( x, y + 1, l, t, r, b ), px, qy - 1, qx - px, 1 );
				side( line[4 * k + 2], open && !part( x - 1, y, l, t, r, b ), px, py, 1, qy - py );
				side( line[4 * k + 3], open && !part( x + 1, y, l, t, r, b ), qx - 1, py, 1, qy - py );
			}
		}

		//does the light lie on some of that cell?
		private boolean part( int x, int y, int l, int t, int r, int b ){
			int w = Dungeon.level.width();
			if (x < 0 || y < 0 || x >= w || y >= Dungeon.level.height()) return false;
			if (Math.max( l, x * S ) >= Math.min( r, x * S + S ) || Math.max( t, y * S ) >= Math.min( b, y * S + S )) return false;
			int cell = x + w * y;
			return Hush.reaches( at, cell ) || from != -1 && Hush.reaches( from, cell );
		}

		private void side( ColorBlock c, boolean shown, int x, int y, int w, int h ){
			c.visible = shown;
			if (shown) put( c, x, y, w, h, strength * 0.42f );
		}

		private static void put( ColorBlock c, int x, int y, int w, int h, float alpha ){
			c.x = x;
			c.y = y;
			c.size( w, h );
			c.alpha( alpha );
		}
	}
}
