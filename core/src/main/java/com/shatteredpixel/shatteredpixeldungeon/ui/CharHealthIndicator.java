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
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.HeadWound;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.PointF;

public class CharHealthIndicator extends HealthBar {
	
	private static final int HEIGHT = 1;

	private static final String BAR = "interfaces/elite_bar.png", RING = "interfaces/elite_ring.png";
	private static final int RING_W = 34, RING_H = 18, RING_FRAMES = 6;
	private static final int ELITE_BG = 0xFF3A1218;
	
	private Char target;

	//the gold frame, drawn under the bar, and the ring, laid on the floor (made when first needed)
	private Image frame;
	private Image ring;
	private float spin;
	private boolean eliteLook;

	private static final int HEAD = 0xFFF0DFA8, HEAD_EDGE = 0xD0101214, HEAD_EMPTY = 0xFF4A4436, HEAD_LOST = 0xFFE0603C;
	private static final int BODY = 0xFF4FC15A, BODY_SHINE = 0xFF86DE8C, BODY_EMPTY = 0xFF5C1E22;
	//seconds the white stays, and how much of the bar it then loses a second
	private static final float LOST_STAYS = 0.35f, LOST_SPEED = 1.5f;
	private ColorBlock headEdge, headEmpty, headLost, headLeft, shine;
	private float lost = 1f, last = 1f, lostStays;
	
	public CharHealthIndicator( Char c ){
		target = c;
		GameScene.add(this);
	}
	
	@Override
	protected void createChildren() {
		frame = new Image( BAR );
		frame.visible = false;
		add( frame );
		add( headEdge = new ColorBlock( 1, 1, HEAD_EDGE ) );
		super.createChildren();
		height = HEIGHT;
		colors( BODY_EMPTY, BODY );
		add( shine = new ColorBlock( 1, 1, BODY_SHINE ) );
		shine.visible = false;
		add( headEmpty = new ColorBlock( 1, 1, HEAD_EMPTY ) );
		add( headLost = new ColorBlock( 1, 1, HEAD_LOST ) );
		add( headLeft = new ColorBlock( 1, 1, HEAD ) );
		headEdge.visible = headEmpty.visible = headLost.visible = headLeft.visible = false;
	}

	private boolean headHurt(){
		return HeadWound.left( target ) < HeadWound.MAX;
	}

		//one dot of the bars: a quarter of a map pixel, whole on the screen
		private float dot(){
			float zoom = camera() != null ? camera().zoom : 4;
			return Math.max( 1, Math.round( zoom / 4f ) ) / zoom;
		}

		//the head's line, `h` high, its foot at `bottom`
		private void head( float left, float bottom, float w, float h ){
			boolean hurt = headHurt();
			headEmpty.visible = headLost.visible = headLeft.visible = hurt;
			float now = Math.max( 0, HeadWound.left( target ) ) / (float)HeadWound.MAX;
			if (now < last) lostStays = LOST_STAYS;
			last = now;
			if (lostStays > 0) lostStays -= Game.elapsed;
			else lost = Math.max( now, lost - LOST_SPEED * Game.elapsed );
			if (!hurt) return;
			headEmpty.size( w, h );
			headLost.size( w * lost, h );
			headLeft.size( w * now, h );
			headEmpty.x = headLost.x = headLeft.x = left;
			headEmpty.y = headLost.y = headLeft.y = bottom - h;
		}

		//the dark frame from (left, top) round both lines
		private void edge( float left, float top, float w, float h ){
			headEdge.visible = true;
			headEdge.x = left;
			headEdge.y = top;
			headEdge.size( w, h );
		}

	public static boolean elite( Char ch ){
		return ch instanceof Mob && ch.properties().contains( Char.Property.MINIBOSS );
	}

	private static boolean boss( Char ch ){
		return ch.properties().contains( Char.Property.BOSS );
	}
	
	@Override
	public void update() {
		super.update();
		
		if (target != null && target.isAlive() && target.isActive() && target.sprite != null && target.sprite.visible) {
			CharSprite sprite = target.sprite;
			if (boss( target )){
				visible = false;
				hideRing();
				return;
			}
			if (elite( target )){
				eliteUpdate( sprite );
				return;
			}
			look( false );
			hideRing();
			//the body's line three dots high, the head's two, a dot between them
			float d = dot();
			width = Math.round( sprite.bodyWidth()*(4/6f) / d ) * d;
			height = 3 * d;
			x = PixelScene.align( camera(), sprite.bodyX() + sprite.bodyWidth()/6f );
			y = PixelScene.align( camera(), sprite.bodyY() ) - 9 * d;
			level( target );
			boolean aimed = TargetHealthIndicator.instance != null && TargetHealthIndicator.instance.target() == target;
			visible = aimed || target.HP < target.HT || target.shielding() > 0 || target.incomingDOT() > 0 || headHurt();
			head( x, y - d, width, 2 * d );
			float top = headHurt() ? y - 4 * d : y - d;
			edge( x - 2 * d, top, width + 4 * d, y + height + d - top );
			shine.visible = true;
			shine.x = x;
			shine.y = y;
			shine.size( Hp.width(), d );
		} else {
			visible = false;
			hideRing();
		}
	}

	private void eliteUpdate( CharSprite sprite ){
		look( true );
		boolean seen = Dungeon.level != null && target.pos >= 0 && target.pos < Dungeon.level.length() && Dungeon.level.heroFOV[target.pos];

		//where the sprite is against where it rests on its cell, so the ring and bar follow it while it moves
		PointF rest = sprite.worldToCamera( target.pos );
		int w = Dungeon.level.width();
		float cx = (target.pos % w + 0.5f) * DungeonTilemap.SIZE + (sprite.x - rest.x);
		float cy = (target.pos / w + 0.5f) * DungeonTilemap.SIZE + (sprite.y - rest.y);

		if (ring == null || ring.parent == null){
			ring = new Image( RING, 0, 0, RING_W, RING_H );
			GameScene.onGround( ring );
		}
		spin += Game.elapsed;
		ring.frame( ((int)(spin * 5) % RING_FRAMES) * RING_W, 0, RING_W, RING_H );
		ring.x = Math.round( cx - RING_W/2f );
		ring.y = Math.round( cy - RING_H/2f );
		ring.visible = seen;

		frame.x = Math.round( cx - frame.width/2f );
		frame.y = Math.round( sprite.bodyY() - 11 );
		x = frame.x + 3;
		y = frame.y + 5;
		width = 20;
		height = 2;
		level( target );
		//its head's line above the gold frame, in a dark frame of its own
		head( x, frame.y - 1, width, 1 );
		if (headHurt()) edge( x - 1, frame.y - 3, width + 2, 3 );
		else            headEdge.visible = false;
		shine.visible = false;
		visible = seen;
	}

	//from the thin bar to the framed one and back
	private void look( boolean elite ){
		if (eliteLook == elite) return;
		eliteLook = elite;
		frame.visible = elite;
		if (elite){
			usualColors();
			background( ELITE_BG );
		} else {
			colors( BODY_EMPTY, BODY );
			height = HEIGHT;
		}
	}

	private void hideRing(){
		if (ring != null) ring.visible = false;
	}

	@Override
	public void kill() {
		super.kill();
		if (ring != null){
			ring.killAndErase();
			ring = null;
		}
	}

	@Override
	public void destroy() {
		super.destroy();
		if (ring != null){
			ring.killAndErase();
			ring = null;
		}
	}
	
	public void target( Char ch ) {
		if (ch != null && ch.isAlive() && ch.isActive()) {
			target = ch;
		} else {
			target = null;
		}
	}
	
	public Char target() {
		return target;
	}
}
