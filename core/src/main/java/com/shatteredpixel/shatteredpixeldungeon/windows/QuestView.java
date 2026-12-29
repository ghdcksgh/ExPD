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
package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class QuestView extends Group {

	public static final int W = 160, H = 144;

	//one thing that moves: where it is when (seconds, x, y of its middle; evenly between two of them); before the first and after the last of them it is not there
	private static class Mover {
		Image image;
		int x, y;
		float w, h;
		float[] way;
	}

	private final ArrayList<Mover> movers = new ArrayList<>();
	private final Image scene, glass;
	private final float zoom;
	private float time = 0, left, top, end = 0;

	public QuestView( String key, float room ){
		float z = PixelScene.uiCamera.zoom;
		int dots = Math.max( 1, (int) (room * z / W) );
		while (dots > 1 && H * dots / z > PixelScene.uiCamera.height * .45f) dots--;
		zoom = dots / z;
		String picture = "interfaces/view_" + key + ".png";
		scene = new Image( picture, 0, 0, W, H );
		scene.scale.set( zoom );
		add( scene );
		switch (key){
			case "gate":
				//(it stops before the bar, the bar goes up, it drives on)
				mover( picture, 0, H + 44, 8, 64, 0, 135, 78, 5.5f, 135, 78, 6.2f, 135, 40 );
				mover( picture, 0, H, 140, 44, 0, -80, 74, 2.5f, 58, 84, 6.4f, 58, 84, 9, 240, 98 );
				break;
			case "gym":
				mover( picture, 0, H, 140, 44, 0, -90, 105, 3.2f, 62, 105 );
				mover( picture, 0, H + 44, 44, 140, 3.2f, 80, 62, 3.8f, 80, 62, 7, 80, -80 );
				break;
			case "police":
				mover( picture, 0, H, 14, 17, 0, 84, 30, 5, 84, 128 );
				break;
			default:
				mover( picture, 0, H, 140, 44, 0, -90, 88, 6.5f, 250, 66 );
				break;
		}
		glass = new Image( "interfaces/view_glass.png" );
		glass.scale.set( zoom );
		add( glass );
	}

	private void mover( String picture, int x, int y, int w, int h, float... way ){
		Mover m = new Mover();
		m.image = new Image( picture, x, y, w, h );
		m.image.scale.set( zoom );
		m.x = x;
		m.y = y;
		m.w = w;
		m.h = h;
		m.way = way;
		movers.add( m );
		add( m.image );
		end = Math.max( end, way[way.length - 3] );
	}

	public float wide(){ return W * zoom; }
	public float high(){ return H * zoom; }

	public void place( float x, float y ){
		left = x;
		top = y;
		scene.x = glass.x = x;
		scene.y = glass.y = y;
		move();
	}

	//(cut off at the edge of the picture: the frame of what sticks out is made smaller)
	private void move(){
		float t = time % (end + 1.5f);
		for (Mover m : movers){
			float[] way = m.way;
			m.image.visible = t >= way[0] && t < way[way.length - 3];
			if (!m.image.visible) continue;
			int k = 0;
			while (k + 6 < way.length && way[k + 3] <= t) k += 3;
			float share = Math.min( 1, (t - way[k]) / (way[k + 3] - way[k]) );
			int x = Math.round( way[k + 1] + (way[k + 4] - way[k + 1]) * share - m.w / 2 ), y = Math.round( way[k + 2] + (way[k + 5] - way[k + 2]) * share - m.h / 2 );
			int l = Math.max( 0, -x ), o = Math.max( 0, -y ), r = (int) Math.min( m.w, W - x ), b = (int) Math.min( m.h, H - y );
			if (r <= l || b <= o){
				m.image.visible = false;
				continue;
			}
			m.image.frame( m.x + l, m.y + o, r - l, b - o );
			m.image.x = left + (x + l) * zoom;
			m.image.y = top + (y + o) * zoom;
		}
	}

	@Override
	public void update() {
		super.update();
		time += Game.elapsed;
		move();
	}
}
