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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.SoundCloud;
import com.shatteredpixel.shatteredpixeldungeon.actors.Tactics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Pebble;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.utils.PointF;

import java.util.ArrayList;

public class PebbleAim extends PointerAim {

	private static final float FLY_SPEED = 14f;

	private final Pebble stones;
	private final Overlay overlay = new Overlay();

	private static final int IDLE = 0, HOLDING = 1, FLYING = 2, DONE = 3;
	private int phase = IDLE;

	//the finger, in cells (cell centres on whole numbers)
	private float fx, fy;
	//the path: where it starts, each bounce, where it stops; and the cell it stops in
	private final ArrayList<PointF> path = new ArrayList<>();
	private int landing = -1;
	//the lit cells it will be heard in, and the landing they are for. Over the fog, or they would be lost in the dark
	private final ArrayList<ColorBlock> heard = new ArrayList<>();
	private int heardFrom = -1;

	//in flight: how far along the path
	private float flown = 0;
	private int bouncesHeard = 0;
	private ItemSprite stone = null;

	public PebbleAim( Pebble stones ){
		this.stones = stones;
		GameScene.effectOverWalls( overlay );
		PointF view = Dungeon.level.aimView();
		if (view != null) Camera.main.panTo( view, 6f );
	}

	@Override
	public void onSelect( Integer cell ) {
		if (cell == null && phase != FLYING) end();
	}

	@Override
	public String prompt() {
		return Messages.get( Pebble.class, "prompt" );
	}

	@Override
	public boolean holding() {
		return phase == HOLDING;
	}

	@Override
	public boolean press( int cell, PointerEvent event ) {
		if (phase != IDLE || !Dungeon.hero.ready) return false;
		phase = HOLDING;
		drag( event );
		return true;
	}

	@Override
	public void drag( PointerEvent event ) {
		PointF at = Camera.main.screenToCamera( (int)event.current.x, (int)event.current.y );
		fx = at.x / DungeonTilemap.SIZE - 0.5f;
		fy = at.y / DungeonTilemap.SIZE - 0.5f;
		Hero hero = Dungeon.hero;
		//he turns the way he throws
		if (!onSelf()) Tactics.face( hero.pos, GrenadeAim.cellOfPoint( fx, fy ), false );
		landing = GrenadeAim.trace( hero, fx, fy, Math.round( 12 + 2f * com.shatteredpixel.shatteredpixeldungeon.actors.hero.Strength.level() / com.shatteredpixel.shatteredpixeldungeon.actors.hero.Strength.MOST ), path );
		if (landing == hero.pos && onSelf()) landing = -1;
	}

	private boolean onSelf(){
		int w = Dungeon.level.width();
		return Math.hypot( fx - Dungeon.hero.pos % w, fy - Dungeon.hero.pos / w ) < 0.75f;
	}

	@Override
	public void release( PointerEvent event ) {
		if (phase != HOLDING) return;
		drag( event );
		//let go back on yourself: no throw
		if (onSelf() || landing < 0){
			phase = IDLE;
			overlay.clear();
			showHeard( -1 );
			return;
		}
		Hero hero = Dungeon.hero;
		phase = FLYING;
		flown = 0;
		bouncesHeard = 0;
		hero.busy();
		hero.sprite.zap( landing );
		stones.throwSound();
	}

	private void landed(){
		Hero hero = Dungeon.hero;
		int at = landing;
		Tactics.stopWatch();
		end();
		Pebble one = (Pebble) stones.detach( hero.belongings.backpack );
		if (one != null) one.land( at );
		GameScene.ready();
		if (hero.isAlive()) hero.spendAndNext( Actor.TICK );
	}

	//the point `d` cells along the path, or null past its end
	private PointF pointAt( float d ){
		for (int i = 1; i < path.size(); i++){
			PointF a = path.get( i - 1 ), b = path.get( i );
			float seg = (float)Math.hypot( b.x - a.x, b.y - a.y );
			if (d <= seg){
				float t = seg == 0 ? 1 : d / seg;
				return new PointF( a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t );
			}
			d -= seg;
		}
		return null;
	}

	//only cells he knows: the light must not give away what is behind a wall he has not seen
	private void showHeard( int from ){
		if (from == heardFrom) return;
		heardFrom = from;
		for (ColorBlock b : heard) b.killAndErase();
		heard.clear();
		if (from < 0) return;
		int w = Dungeon.level.width(), S = DungeonTilemap.SIZE;
		boolean[] within = SoundCloud.circle( from, Pebble.NOISE );
		for (int cell = 0; cell < within.length; cell++){
			if (!within[cell] || !Dungeon.level.heroFOV[cell] && !Dungeon.level.visited[cell]) continue;
			ColorBlock b = new ColorBlock( S - 1, S - 1, HEARD );
			b.x = (cell % w) * S + 0.5f;
			b.y = (cell / w) * S + 0.5f;
			b.alpha( 0.2f );
			heard.add( b );
			GameScene.effectOverFog( b );
		}
	}

	private void end(){
		showHeard( -1 );
		phase = DONE;
		overlay.clear();
		overlay.killAndErase();
	}

	private static final int PATH = 0xFFFFFFFF, BOUNCE = 0xFFFF8844, DARK = 0xFF000000, LANDS = 0xFFC1C1BC, HEARD = 0xFFE08A3C;

	private class Overlay extends Dots {

		@Override
		public void update() {
			super.update();
			if (phase == HOLDING){
				show();
			} else if (phase == FLYING){
				if (stone == null){
					clear();
					stone = new ItemSprite( stones.image() );
					stone.origin.set( stone.width / 2f, stone.height / 2f );
					add( stone );
				}
				flown += FLY_SPEED * Game.elapsed;
				knock();
				PointF p = pointAt( flown );
				if (p == null){
					landed();
					return;
				}
				stone.angle += 540 * Game.elapsed;
				stone.x = wx( p.x ) - stone.width / 2f;
				stone.y = wx( p.y ) - stone.height / 2f;
			}
		}

		//a knock for each bounce passed in flight
		private void knock(){
			float d = flown;
			for (int i = 1; i < path.size() - 1; i++){
				PointF a = path.get( i - 1 ), b = path.get( i );
				d -= (float)Math.hypot( b.x - a.x, b.y - a.y );
				if (d >= 0 && i > bouncesHeard){
					bouncesHeard = i;
					Pebble.playGround( Assets.Sounds.STONE_BOUNCE, b.x, b.y, 0.7f );
				}
			}
		}

		private void show(){
			clear();
			showHeard( landing );
			if (landing < 0) return;
			int w = Dungeon.level.width();

			//the cell it comes to lie in
			dot( wx( landing % w ), wx( landing / w ), DungeonTilemap.SIZE - 2, LANDS, 0.3f );

			//the path, dotted, and its bounces
			for (int i = 1; i < path.size(); i++){
				PointF a = path.get( i - 1 ), b = path.get( i );
				float seg = (float)Math.hypot( b.x - a.x, b.y - a.y );
				for (float t = 0.3f; t < seg; t += 0.3f){
					float x = a.x + (b.x - a.x) * t / seg, y = a.y + (b.y - a.y) * t / seg;
					dot( wx( x ), wx( y ), 3, DARK, 0.5f );
					dot( wx( x ), wx( y ), 1.5f, PATH, 0.9f );
				}
				boolean last = i == path.size() - 1;
				dot( wx( b.x ), wx( b.y ), 5, DARK, 0.6f );
				dot( wx( b.x ), wx( b.y ), 3.5f, last ? LANDS : BOUNCE, 1f );
			}
		}

		private void dot( float cx, float cy, float size, int color, float alpha ){
			block( cx - size / 2, cy - size / 2, size, size, color, alpha );
		}

		//cells to the floor's pixels, either way
		private float wx( float x ){ return x * DungeonTilemap.SIZE + DungeonTilemap.SIZE / 2f; }
	}
}
