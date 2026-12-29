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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.Tactics;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.utils.PointF;

class AimView {

	private static final int S = DungeonTilemap.SIZE;
	private static final float ROOM = 1.75f * S, HIMSELF = 1.25f * S, CLOSE = 0.75f * S;
	private static final float SPEED = 7f, KEEP_UP = 6f;

	private static final float RISE = 0.4f, BACK = 6f;
	private float since = 0;

	private static float pace( float speed, float since ){
		return speed * Math.min( 1f, since / RISE );
	}

	//going somewhere by itself with nobody holding the button: back to him, or to whom he sees (button)
	private boolean gliding = false;
	private PointF glideTo = null; //null: back to him
	private float glideFor = 0;

	void back( Camera cam ){
		glide( cam, null );
	}

	private void glide( Camera cam, PointF to ){
		gliding = true;
		glideTo = to;
		glideFor = 0;
		go( cam );
	}

	//(the player drags the map, or something else moves the view)
	void leave(){
		gliding = false;
	}

	private void go( Camera cam ){
		glideFor += Math.min( Game.elapsed, 0.05f );
		if (glideTo == null){
			//(he walks: the view goes with his steps as ever)
			if (Dungeon.hero == null || Dungeon.hero.sprite == null || Dungeon.hero.sprite.isMoving) gliding = false;
			else cam.panFollow( Dungeon.hero.sprite, pace( BACK, glideFor ) );
		} else if (cam.followTarget() != null && glideFor > 0.06f) gliding = false;
		else cam.panTo( glideTo.clone(), pace( SPEED, glideFor ) );
		if (glideFor >= RISE) gliding = false;
	}

	//from him to the middle of the view (world pixels)
	private float x, y;
	//how far the view still is behind his own steps
	private float lagX, lagY, heroX, heroY;
	private boolean set = false, held = false;
	//where the view was, and the cursor on it, as the gun came up
	private float fromX, fromY, cursorX, cursorY;
	private float pushed = 0;
	//cells a second the cursor goes
	private float hand = 0;

	private static final float GAIN = 1.1f, SLOW = 0.4f, FAST = 1.5f, PUSH = 9f * S, PUSH_FAR = 16f * S, EDGE = 0.8f * S;
	private static final float ZONE = 0.16f, LEAST = 0.2f, OUT = 0.5f * S;
	// at once it stands still again when the cursor turns back a little, onto someone who has come into the picture
	private float startX, startY;
	//where the cursor was the last time: near the edge the view goes by the hand or by itself, whichever is quicker, never by both (together the sight went over three times as far as the hand)
	private float wasX, wasY;

	private static float beside( float push, float hand ){
		return push > 0 ? Math.max( 0, push - Math.max( 0, hand ) ) : Math.min( 0, push - Math.min( 0, hand ) );
	}

	//how fast the view goes on that way, 0 to 1: p from this edge, `start` where it was when the gun came up
	private static float push( float p, float start, float zone ){
		if (p < EDGE) return 1f;
		if (p >= zone || p > start - OUT) return 0f;
		return LEAST + (1f - LEAST) * (zone - p) / (zone - EDGE);
	}

	//how tightly the view runs after it (the higher, the closer behind)
	private static final float TIGHT = 20f;
	//where the hand has sent the view (x, y is where it is), and how fast it is going there
	private float toX, toY, runX, runY;

	private void run( float dt ){
		float e = (float) Math.exp( -TIGHT * dt ), dx = x - toX, dy = y - toY, tx = (runX + TIGHT * dx) * dt, ty = (runY + TIGHT * dy) * dt;
		runX = (runX - TIGHT * tx) * e;
		runY = (runY - TIGHT * ty) * e;
		x = toX + (dx + tx) * e;
		y = toY + (dy + ty) * e;
	}

	//the button went down afresh
	void again(){
		set = held = false;
	}

	void update( Camera cam, RecoilAim aim, PointerEvent mouse ){
		PointF c = Dungeon.hero.sprite.center();
		float mx = cam.scroll.x + cam.width / 2f - cam.centerOffset.x, my = cam.scroll.y + cam.height / 2f - cam.centerOffset.y;
		if (!held){
			held = true;
			x = mx - c.x;
			y = my - c.y;
			lagX = lagY = 0;
		} else {
			lagX += heroX - c.x;
			lagY += heroY - c.y;
		}
		heroX = c.x;
		heroY = c.y;
		float dt = Math.min( Game.elapsed, 0.05f ), k = Math.min( 1f, Game.elapsed * KEEP_UP );
		lagX -= lagX * k;
		lagY -= lagY * k;

		//(nothing moves under a finger that is holding the recoil down; after the shot it goes on from where it is)
		if (!aim.sightingUp()) set = false;
		else {
			gliding = false;
			float px = (mouse.current.x - cam.x) / cam.zoom, py = (mouse.current.y - cam.y) / cam.zoom;
			if (!set){
				set = true;
				fromX = toX = x;
				fromY = toY = y;
				runX = runY = 0;
				cursorX = startX = wasX = px;
				cursorY = startY = wasY = py;
				pushed = hand = 0;
			}
			float below = GameScene.coveredBelow() / cam.zoom, w = cam.width, h = cam.height;
			int sees = Tactics.farthest();
			boolean leaves = sees > Tactics.range();
			float left = most( sees, w / 2f - cam.centerOffset.x, w / 2f + cam.centerOffset.x, 0, 0, leaves ), right = most( sees, w / 2f + cam.centerOffset.x, w / 2f - cam.centerOffset.x, 0, 0, leaves );
			float up = most( sees, h / 2f - cam.centerOffset.y, h / 2f + cam.centerOffset.y, 0, below, leaves ), down = most( sees, h / 2f + cam.centerOffset.y, h / 2f - cam.centerOffset.y, below, 0, leaves );

			//(the way out begins anew wherever the hand turns back)
			startX = px < w / 2f ? Math.max( startX, px ) : Math.min( startX, px );
			startY = py < (h - below) / 2f ? Math.max( startY, py ) : Math.min( startY, py );
			//held near the edge: on that way, setting out slowly
			float ph = h - below, zoneX = Math.max( EDGE + 1, w * ZONE ), zoneY = Math.max( EDGE + 1, ph * ZONE );
			float goX = toX > -left ? -push( px, startX, zoneX ) : 0, goY = toY > -up ? -push( py, startY, zoneY ) : 0;
			if (goX == 0 && toX < right) goX = push( w - px, w - startX, zoneX );
			if (goY == 0 && toY < down) goY = push( ph - py, ph - startY, zoneY );
			pushed = goX == 0 && goY == 0 ? 0 : pushed + dt;
			if (pushed > 0){
				float step = (leaves ? PUSH_FAR : PUSH) * Math.min( 1f, pushed / RISE ) * dt;
				fromX += leaves ? goX * step : beside( goX * step, (px - wasX) * GAIN );
				fromY += leaves ? goY * step : beside( goY * step, (py - wasY) * GAIN );
			}
			wasX = px;
			wasY = py;
			if (leaves){
				//so far off that in step with the hand he would always stay at the very edge: a quick sweep takes the view along by much more than the cursor goes, a slow hand moves little but the sight
				float dx = px - cursorX, dy = py - cursorY;
				hand += ((float) Math.hypot( dx, dy ) / S / Math.max( Game.elapsed, 0.004f ) - hand) * Math.min( 1f, Game.elapsed * 10f );
				float g = SLOW + (FAST - SLOW) * Math.max( 0f, Math.min( 1f, (hand - 5f) / 25f ) );
				fromX = toX = Math.max( -left, Math.min( right, fromX + dx * g ) );
				fromY = toY = Math.max( -up, Math.min( down, fromY + dy * g ) );
				cursorX = px;
				cursorY = py;
			} else {
				hand = 0;
				toX = lean( px, cursorX, fromX, zoneX, w - zoneX, left, right );
				toY = lean( py, cursorY, fromY, zoneY, ph - zoneY, up, down );
			}
			run( Math.min( Game.elapsed, 0.05f ) );
		}
		cam.panTo( new PointF( c.x + x + lagX, c.y + y + lagY ), 0f );
		cam.scroll.set( c.x + x + lagX + cam.centerOffset.x - cam.width / 2f, c.y + y + lagY + cam.centerOffset.y - cam.height / 2f );
	}

	//how far the view leans with the cursor at p: `from` where it was at the start, `least` and `most` with it at either edge, if GAIN lets it
	private static float lean( float p, float start, float from, float first, float last, float least, float most ){
		if (p >= start) return from >= most ? from : Math.min( most, from + (p - start) * Math.min( GAIN, (most - from) / Math.max( 1f, last - start ) ) );
		return from <= -least ? from : Math.max( -least, from - (start - p) * Math.min( GAIN, (from + least) / Math.max( 1f, start - first ) ) );
	}

	//how far it has to go to show all of his sight that way. ahead, behind: from its middle to that edge and to the other; covered, coveredBehind: by the buttons
	private static float most( int sees, float ahead, float behind, float covered, float coveredBehind, boolean leaves ){
		float all = Math.max( 0, sees * S + ROOM + covered - ahead );
		if (leaves) return all;
		//(close up the screen is not high enough for all of it: then he goes nearer the edge, and the buttons, at the corners only, do not count)
		if (all > behind - coveredBehind - HIMSELF) return Math.max( 0, Math.min( sees * S + ROOM - ahead, behind - CLOSE ) );
		return all;
	}

	//---- raised by its button ----

	private CellSelector.Listener shown = null;

	void button( Camera cam, CellSelector.Listener listener ){
		if (gliding) go( cam );
		if (listener == shown) return;
		shown = listener;
		held = false;
		if (!(listener instanceof RecoilAim) || ((RecoilAim) listener).busy() || Dungeon.hero == null || Dungeon.hero.sprite == null) return;
		PointF c = Dungeon.hero.sprite.center();
		//as far as it takes for the nearest one he sees, then for the others as long as the nearer ones stay in it
		java.util.ArrayList<PointF> seen = new java.util.ArrayList<>();
		for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] ))
			if (mob.alignment == Char.Alignment.ENEMY && mob.isAlive() && mob.sprite != null && com.shatteredpixel.shatteredpixeldungeon.actors.Eyes.spots( mob )) seen.add( mob.sprite.center() );
		if (seen.isEmpty()) return;
		final float hx = c.x, hy = c.y;
		java.util.Collections.sort( seen, new java.util.Comparator<PointF>() {
			@Override
			public int compare( PointF a, PointF b ){
				return Double.compare( Math.hypot( a.x - hx, a.y - hy ), Math.hypot( b.x - hx, b.y - hy ) );
			}
		} );
		float below = GameScene.coveredBelow() / cam.zoom, w = cam.width, h = cam.height - below;
		//(not high enough for the nearest: as in side)
		float himself = HIMSELF, room = ROOM, high = Math.abs( seen.get( 0 ).y - c.y );
		if (high + ROOM + HIMSELF > h){
			h = cam.height;
			himself = CLOSE;
			room = Math.max( 0, Math.min( ROOM, h - high - CLOSE ) );
		}
		float left = c.x - HIMSELF, right = c.x + HIMSELF, top = c.y - himself, bottom = c.y + himself;
		for (PointF p : seen){
			float l = Math.min( left, p.x - ROOM ), r = Math.max( right, p.x + ROOM ), t = Math.min( top, p.y - room ), b = Math.max( bottom, p.y + room );
			if (r - l > w || b - t > h) continue;
			left = l;
			right = r;
			top = t;
			bottom = b;
		}
		float sx = Math.max( right - w, Math.min( left, cam.scroll.x ) ), sy = Math.max( bottom - h, Math.min( top, cam.scroll.y ) );
		if (Math.abs( sx - cam.scroll.x ) < 1 && Math.abs( sy - cam.scroll.y ) < 1) return;
		glide( cam, new PointF( sx + cam.width / 2f - cam.centerOffset.x, sy + cam.height / 2f - cam.centerOffset.y ) );
	}
}
