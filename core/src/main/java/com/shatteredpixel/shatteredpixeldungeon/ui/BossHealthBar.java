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
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoMob;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.Callback;

public class BossHealthBar extends Component {

	private static final String FRAME = "interfaces/boss_bar.png", FILL = "interfaces/boss_fill.png";
	private static final int W = 196, H = 17, FILL_X = 18, FILL_Y = 5, FILL_W = 160, FILL_H = 7, NAME_H = 12;
	private static final int LOST = 0xFFB0485A;

	private Image frame, fill;
	private ColorBlock lost;
	private RenderedTextBlock name;
	private Button bossInfo;

	private static Mob boss;
	private static BossHealthBar instance;
	private static boolean bleeding;

	//the part of the bar shown as just lost runs out from here, after a moment
	private float shown = 1, hold;

	public BossHealthBar() {
		super();
		visible = active = (boss != null);
		instance = this;
	}

	@Override
	public synchronized void destroy() {
		super.destroy();
		if (instance == this) instance = null;
	}

	@Override
	protected void createChildren() {
		frame = new Image( FRAME );
		add( frame );
		fill = new Image( FILL );
		add( fill );
		lost = new ColorBlock( 1, FILL_H, LOST );
		add( lost );
		name = PixelScene.renderTextBlock( 9 );
		name.hardlight( 0xFFF3C4 );
		add( name );

		bossInfo = new Button(){
			@Override
			protected void onClick() {
				super.onClick();
				if (boss != null) GameScene.show( new WndInfoMob( boss ) );
			}
			@Override
			protected String hoverText() {
				return boss != null ? boss.name() : super.hoverText();
			}
		};
		add( bossInfo );

		width = W;
		height = NAME_H + H;
		named();
	}

	private void named(){
		name.text( boss != null ? boss.name() : "" );
		layout();
	}

	@Override
	protected void layout() {
		name.setPos( x + Math.round( (W - name.width())/2f ), y );
		PixelScene.align( name );
		frame.x = x;
		frame.y = y + NAME_H;
		fill.x = lost.x = frame.x + FILL_X;
		fill.y = lost.y = frame.y + FILL_Y;
		bossInfo.setRect( x, y, W, NAME_H + H );
	}

	@Override
	public void update() {
		super.update();
		if (boss == null) return;
		if (!boss.isAlive() || !Dungeon.level.mobs.contains( boss )){
			boss = null;
			visible = active = false;
			return;
		}

		float now = Math.max( 0, Math.min( 1, boss.HP / (float) boss.HT ) );
		int w = Math.round( FILL_W * now );
		fill.visible = w > 0;
		if (w > 0) fill.frame( 0, 0, w, FILL_H );

		if (now >= shown){
			shown = now;
			hold = 0;
		} else if ((hold += Game.elapsed) > 0.45f){
			shown = Math.max( now, shown - Game.elapsed * 0.35f );
		}
		int l = Math.round( FILL_W * shown ) - w;
		lost.visible = l > 0;
		if (l > 0){
			lost.x = fill.x + w;
			lost.size( l, FILL_H );
		}
	}

	public static void assignBoss(Mob boss){
		assignBoss(boss, false);
	}

	public static void assignBoss(Mob boss, boolean forceSpriteRefresh){
		if (BossHealthBar.boss == boss && instance != null) return;
		BossHealthBar.boss = boss;
		bleed(false);
		if (instance != null) {
			ShatteredPixelDungeon.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					if (instance == null) return;
					instance.visible = instance.active = BossHealthBar.boss != null;
					instance.shown = BossHealthBar.boss != null ? BossHealthBar.boss.HP / (float) BossHealthBar.boss.HT : 1;
					instance.named();
				}
			});
		}
	}

	public static boolean isAssigned(){
		return boss != null && boss.isAlive() && Dungeon.level.mobs.contains(boss);
	}

	//the original's bleeding boss icon is gone; kept so the original bosses still compile
	public static void bleed(boolean value){
		bleeding = value;
	}

	public static boolean isBleeding(){
		return isAssigned() && bleeding;
	}

}
