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
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Sky;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.watabou.noosa.Game;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.DeviceCompat;

//Extract Pixel Dungeon: a development readout for tuning raid length (target 20-30 minutes on the first map).
// Shows how many turns and how much real time have passed since arriving on the current raid floor,
// and the size of the floor's map in tiles.
// Not saved: restarting the game starts the count again, and so does changing floors.
public class RaidClock extends Component {

	private static int depth = -1;
	private static float startTurn;
	private static float seconds;

	private RenderedTextBlock text, left; //left: for the player, the time left of the raid (BayLevel.LIMIT)
	private Button tap;
	private int shownTurns = -1;
	private int shownSeconds = -1;

	public RaidClock() {
		super();
		if (Dungeon.depth != depth) {
			depth = Dungeon.depth;
			startTurn = turnsNow();
			seconds = 0;
		}
		//the start room is not part of a raid
		visible = active = Dungeon.depth > 1;
	}

	private static float turnsNow() {
		return Statistics.duration + Actor.now();
	}

	@Override
	protected void createChildren() {
		text = PixelScene.renderTextBlock( 6 );
		text.hardlight( 0xCCCC88 );
		if (DeviceCompat.isDebug()) add( text );
		left = PixelScene.renderTextBlock( 7 );
		add( left );
		if (!DeviceCompat.isDebug()) return;
		//TEMPORARY: a tap on it goes on to the next sky, to look at them
		add( tap = new Button(){
			@Override
			protected void onClick(){
				if (!(Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.BayLevel)) return;
				Sky[] all = Sky.values();
				Sky.forced = all[(Sky.now().ordinal() + 1) % all.length];
				Dungeon.observe();
				com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.updateFog();
				com.shatteredpixel.shatteredpixeldungeon.utils.GLog.i( Messages.get( RaidClock.class, Sky.now().name().toLowerCase( java.util.Locale.ENGLISH ) ) );
			}
		} );
	}

	@Override
	protected void layout() {
		text.setPos( x - text.width() / 2f, y );
		PixelScene.align( text );
		//(on a narrow screen it ends before the quests' button: MenuPane)
		left.setPos( Math.min( x - left.width() / 2f, camera == null ? x : camera.width - 42 - left.width() ), DeviceCompat.isDebug() ? text.bottom() + 2 : y + 1 );
		PixelScene.align( left );
		if (tap == null) return;
		tap.setRect( text.left() - 4, text.top() - 3, text.width() + 8, text.height() + 8 );
	}

	@Override
	public void update() {
		super.update();
		seconds += Game.elapsed;

		int turns = Math.max( 0, (int) (turnsNow() - startTurn) );
		int secs = (int) seconds;
		if (turns != shownTurns || secs != shownSeconds) {
			shownTurns = turns;
			shownSeconds = secs;
			text.text( Messages.get( this, "text", Dungeon.depth - 1, turns, secs / 60, secs % 60,
					Dungeon.level.width(), Dungeon.level.height() ) );
			if (Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.BayLevel){
				int n = ((com.shatteredpixel.shatteredpixeldungeon.levels.BayLevel) Dungeon.level).left(), last = ((com.shatteredpixel.shatteredpixeldungeon.levels.BayLevel) Dungeon.level).last();
				left.text( n > 0 ? Messages.get( this, "left", n / 60, n % 60 ) : Messages.get( this, "last", last ) );
				left.hardlight( n > 0 ? n <= 300 ? 0xE0796A : 0xE8E2D2 : secs % 2 == 0 ? 0xFF4A3A : 0xFFB0A0 );
			}
			layout();
		}
	}
}
