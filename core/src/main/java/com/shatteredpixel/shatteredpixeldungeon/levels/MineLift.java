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
package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Raid;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.BlindMole;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Overseer;
import com.shatteredpixel.shatteredpixeldungeon.levels.MineArt.Thing;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.tweeners.PosTweener;
import com.watabou.utils.PointF;
import com.watabou.utils.Bundle;

import static com.shatteredpixel.shatteredpixeldungeon.levels.MineLayout.N;

public class MineLift {

	public static final int COMES = 15, STAYS = 10;
	//moles hear the bell from twice as far
	private static final int HEARD = 15;

	private static final int AWAY = 0, COMING = 1, HERE = 2;

	private final MineLevel level;
	//the middle of its foot, from which it is entered. Blocked, like all of it
	private int foot = -1;
	//where its picture is
	private int left0, top0;

	private int state = AWAY;
	private int left = 0;

	public MineLift( MineLevel level ){
		this.level = level;
		for (int[] t : level.layout().things) if (t[0] == Thing.LIFT.ordinal()){
			left0 = t[1];
			top0 = t[2];
			foot = ((top0 + 58) / 16 - 1) * N + (left0 + 20) / 16;
		}
	}

	public int foot(){
		return foot;
	}

	//does this cell belong to it?
	public boolean at( int cell ){
		return foot != -1 && level.layout().info[cell / N][cell % N] == Thing.LIFT.ordinal();
	}

	public boolean coming(){
		return state == COMING;
	}

	public boolean here(){
		return state == HERE;
	}

	//turns until it is here, or until it leaves
	public int left(){
		return state == COMING ? Math.min( COMES, left ) : Math.min( STAYS, left );
	}

	//the hero stands in front of it
	public void use( final Hero hero ){
		if (state == HERE){
			if (platform != null && platform.parent != null && hero.sprite != null && hero.sprite.parent != null) platform.carry( hero );
			else level.leaveBy( hero, foot, Raid.Way.LIFT );
			return;
		}
		if (state == COMING){
			GLog.i( Messages.get( this, "wait", left() ) );
			return;
		}
		Game.runOnRenderThread( () -> GameScene.show( new WndOptions( Thing.LIFT_CAGE.image(),
				Messages.get( MineInfo.class, "lift_name" ),
				Messages.get( this, "ask", COMES, STAYS ),
				Messages.get( this, "pull" ), Messages.get( this, "leave" ) ){
			@Override
			protected void onSelect( int index ) {
				if (index == 0 && state == AWAY && hero.isAlive()) ring( hero );
			}
		} ) );
	}

	public void ring( Hero hero ){
		state = COMING;
		//the turn spent on pulling does not count
		left = COMES + 1;
		Sample.INSTANCE.play( Assets.Sounds.LIFT_BELL );
		winch( 0.8f, 1.3f );
		GLog.w( Messages.get( this, "rung" ) );
		for (Mob m : level.mobs.toArray( new Mob[0] )){
			if (!m.isAlive() || m.alignment != Char.Alignment.ENEMY) continue;
			if (m instanceof Overseer) ((Overseer) m).hearBell( foot + N );
			else if (level.distance( m.pos, foot ) <= HEARD * (m instanceof BlindMole ? 2 : 1)) m.beckon( foot + N );
		}
		if (hero.sprite != null) hero.sprite.operate( foot );
		hero.spendAndNext( 1f );
	}

	//the low rumble of the winch, in the distance. However fast the turns go by, it is not heard twice at once
	private static float quietUntil;

	private static void winch( float volume, float delay ){
		float now = Game.timeTotal;
		if (now < quietUntil && quietUntil - now < 10) return;
		quietUntil = now + delay + 2.5f;
		Sample.INSTANCE.playDelayed( Assets.Sounds.LIFT_WINCH, delay, volume );
	}

	//one turn (MineClock)
	void turn(){
		if (state == AWAY) return;
		left--;
		float near = Math.max( 0, 1f - level.distance( Dungeon.hero.pos, foot ) / 30f );
		if (state == COMING){
			if (left <= 0){
				state = HERE;
				left = STAYS;
				Sample.INSTANCE.play( Assets.Sounds.LIFT_HERE, Math.max( 0.4f, near ) );
				if (near > 0.5f) PixelScene.shake( 1, 0.3f );
				GLog.p( Messages.get( this, "here", STAYS ) );
				Dungeon.hero.interrupt();
			} else if (left % 5 == 0 && near > 0){
				winch( 0.8f*near, 0 );
			}
		} else if (left <= 0){
			state = AWAY;
			winch( Math.max( 0.3f, 0.8f*near ), 0 );
			GLog.w( Messages.get( this, "gone" ) );
		}
	}

	//--- what is drawn: the platform. MineArt draws the rest

	void addVisuals( Group g ){
		if (foot != -1) g.add( platform = new Platform() );
	}

	private Platform platform;

	private class Platform extends Image {
		//how much of it has come up out of the pit, in pixels
		private float up;
		private int shown = -1;
		//going up with the hero on it: seconds since the hero stepped on (-1: not), and how far it has gone up
		private float riding = -1, raised;
		private Hero rider;

		Platform(){
			super( MineArt.THINGS );
			x = left0 + 12;
			brightness( MineArt.brightness( level.layout(), foot % N * 16 + 8, foot / N * 16 + 10 ) );
			up = goal();
			show();
		}

		private int goal(){
			if (state == HERE) return Thing.LIFT_CAGE.h;
			return state == COMING && left <= 2 ? 6*(3 - left) : 0;
		}

		private void show(){
			int h = Math.round( up );
			if (h == shown) return;
			shown = h;
			visible = h > 0;
			if (!visible) return;
			Thing t = Thing.LIFT_CAGE;
			frame( t.sx, t.sy, t.w, h );
			y = top0 + 39 + t.h - h - raised;
		}

		void carry( Hero hero ){
			rider = hero;
			riding = 0;
			hero.busy();
			Sample.INSTANCE.play( Assets.Sounds.LIFT_BELL, 0.6f );
			winch( 1f, 0.3f );
			//feet on the planks
			PointF on = new PointF( x + width/2 - hero.sprite.width/2, y + 5 - hero.sprite.height );
			hero.sprite.parent.add( new PosTweener( hero.sprite, on, 0.3f ) );
		}

		private void ride(){
			riding += Game.elapsed;
			if (riding < 0.5f) return;
			float d = Game.elapsed * 20;
			raised += d;
			shown = -1;
			show();
			if (rider.sprite != null) rider.sprite.y -= d;
			if (riding > 1.35f){
				float a = Math.max( 0, 1 - (riding - 1.35f) / 0.4f );
				alpha( a );
				if (rider.sprite != null) rider.sprite.alpha( a );
			}
			if (riding > 1.75f){
				riding = -1;
				level.leaveBy( rider, foot, Raid.Way.LIFT );
			}
		}

		@Override
		public void update() {
			super.update();
			int goal = goal();
			if (up < goal) up = Math.min( goal, up + Game.elapsed*24 );
			if (up > goal) up = Math.max( goal, up - Game.elapsed*24 );
			show();
			if (riding >= 0) ride();
		}
	}

	//--- saving

	private static final String STATE = "mine_lift", LEFT = "mine_lift_left";

	void store( Bundle b ){
		b.put( STATE, state );
		b.put( LEFT, left );
	}

	void restore( Bundle b ){
		state = b.getInt( STATE );
		left = b.getInt( LEFT );
	}
}
