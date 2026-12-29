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

import com.shatteredpixel.shatteredpixeldungeon.Hideout;
import com.shatteredpixel.shatteredpixeldungeon.Raid;
import com.shatteredpixel.shatteredpixeldungeon.levels.HideoutLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.RimPatch;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.PointerArea;
import com.watabou.utils.PointF;

public class WndIslandMap extends Window {

	private static final String MAP = "interfaces/island_map.png", MAP_PORT = "interfaces/island_map_port.png";
	private static final int W = 256, H = 160, GAP = 4, BUTTON = 18;
	private static final int LEAST_W = 170;
	private static final int BX = 72, BY = 98, BW = 58, BH = 29, HX = 36, HY = 112, RIM = 6;

	public interface Leave { void to( boolean port ); }

	//somewhere he can go: its ring, its name, and what it is like there now
	private class Place {
		final boolean port;
		final int px, py, pw, ph;
		final Image ring;
		final RenderedTextBlock name;
		final ColorBlock plate;

		Place( boolean port ){
			this.port = port;
			px = port ? 131 : BX;
			py = BY;
			pw = port ? 33 : BW;
			ph = port ? 23 : BH;
			ring = new Image( port ? "interfaces/island_ring_port.png" : "interfaces/island_ring.png" );
			ring.scale.set( shown );
			ring.y = (py - RIM) * shown;
			WndIslandMap.this.add( ring );
			name = PixelScene.renderTextBlock( Messages.get( HideoutLevel.class, port ? "port" : "bay", HideoutLevel.state() ), 7 );
			name.hardlight( RimPatch.BRIGHT );
			plate = new ColorBlock( name.width() + 6, name.height() + 4, 0xE01D1F20 );
			WndIslandMap.this.add( plate );
			WndIslandMap.this.add( name );
		}

		void from( int at ){
			//(only what of the ring is on that part)
			int l = Math.max( 0, at - (px - RIM) ), r = Math.min( pw + 2 * RIM, at + wide - (px - RIM) );
			ring.visible = r > l;
			if (ring.visible){
				ring.frame( l, 0, r - l, ph + 2 * RIM );
				ring.x = (px - RIM + l - at) * shown;
			}
			//(the port's below it, on the sea: the two would lie over each other)
			float tx = (px + pw / 2f - at) * shown - name.width() / 2, ty = port ? (py + ph + RIM) * shown + 3 : (py - RIM + 1) * shown - name.height() - 3;
			tx = Math.max( 4, Math.min( wide * shown - name.width() - 4, tx ) );
			plate.x = PixelScene.align( tx - 3 );
			plate.y = PixelScene.align( ty - 2 );
			name.setPos( PixelScene.align( tx ), PixelScene.align( ty ) );
		}

		//(its name is a part of it)
		boolean at( float x, float y ){
			float sx = (x - left) * shown, sy = y * shown;
			return x >= px - 4 && x < px + pw + 4 && y >= py - 4 && y < py + ph + 6 || sx >= plate.x && sx < plate.x + plate.width() && sy >= plate.y && sy < plate.y + plate.height();
		}
	}

	private final Leave leave;
	private final Image map;
	private final Place[] places;
	private final RenderedTextBlock line;
	private final RedButton go;
	private final float shown;
	//on a phone held upright the words get a line of their own above the buttons
	private final int low;
	private final int wide;
	private float left = 0;
	private Place chosen = null;
	private float time = 0;

	public WndIslandMap( Leave leave ){
		super();
		this.leave = leave;

		//as large as fits, each point of it a whole number of the screen's
		int zoom = Math.max( 1, Math.round( PixelScene.defaultZoom ) ), n = zoom;
		float roomW = PixelScene.uiCamera.width - 20, roomH = PixelScene.uiCamera.height - 24 - GAP - BUTTON;
		while (n > 1 && (LEAST_W * n / (float) zoom > roomW || H * n / (float) zoom > roomH)) n--;
		shown = n / (float) zoom;
		//(on a phone held upright a part of it, dragged to see the rest)
		wide = Math.min( W, (int)(roomW / shown) );
		float w = wide * shown, h = H * shown;
		low = w < 180 ? 13 : 0;

		map = new Image( com.shatteredpixel.shatteredpixeldungeon.Statistics.nextMapOpen ? MAP_PORT : MAP );
		map.scale.set( shown );
		add( map );

		places = com.shatteredpixel.shatteredpixeldungeon.Statistics.nextMapOpen ? new Place[]{ new Place( false ), new Place( true ) } : new Place[]{ new Place( false ) };
		from( 0 );

		line = PixelScene.renderTextBlock( Messages.get( HideoutLevel.class, "choose_text" ), TEXT_SIZE );
		add( line );

		go = new RedButton( Messages.get( this, "go" ) ){
			@Override
			protected void onClick() {
				set();
			}
		};
		go.setRect( w - Math.max( 50, w / 4 ), h + GAP + low, Math.max( 50, w / 4 ), BUTTON );
		add( go );
		go.enable( false );

		//(the table itself: what it can become)
		RedButton table = new RedButton( Messages.get( this, "table" ), 7 ){
			@Override
			protected void onClick() {
				hide();
				GameScene.show( new WndFacility( Hideout.Facility.MAP ) );
			}
		};
		table.setRect( go.left() - 3 - 34, h + GAP + low, 34, BUTTON );
		add( table );

		add( new PointerArea( 0, 0, w, h ){
			@Override
			protected void onClick( PointerEvent event ) {
				//(the end of a drag is no tap)
				if (moved > 6 * camera().zoom) return;
				PointF p = camera().screenToCamera( (int) event.current.x, (int) event.current.y );
				tapped( left + p.x / shown, p.y / shown );
			}

			private float dragged = -1, moved = 0;

			@Override
			protected void onPointerDown( PointerEvent event ) {
				dragged = event.current.x;
				moved = 0;
			}

			@Override
			protected void onDrag( PointerEvent event ) {
				if (dragged >= 0) moved += Math.abs( event.current.x - dragged );
				if (dragged >= 0) from( left - (event.current.x - dragged) / camera().zoom / shown );
				dragged = event.current.x;
			}
		} );

		resize( (int) Math.ceil( w ), (int)(h + GAP + low + BUTTON) );
		say( "choose_text" );
	}

	//which part of it is seen, by its left edge
	private void from( float x ){
		left = Math.max( 0, Math.min( W - wide, x ) );
		int at = Math.round( left );
		map.frame( at, 0, wide, H );
		for (Place p : places) p.from( at );
	}

	//a tap on this point of the picture
	public void tapped( float x, float y ){
		float hut = (float) Math.hypot( x - HX, y - HY );
		Place to = null;
		//(where the two meet, the one whose land it is)
		if (hut >= 6) for (Place p : places) if (p.at( x, y ) && (to == null || x >= p.px)) to = p;
		if (to != null){
			if (chosen == to){
				set();
				return;
			}
			chosen = to;
			go.enable( true );
			say( to.port ? "port_name" : "bay_name" );
		} else {
			chosen = null;
			go.enable( false );
			say( hut < 10 ? "home" : "unknown" );
		}
	}

	private void set(){
		hide();
		leave.to( chosen.port );
	}

	private void say( String key ){
		line.text( Messages.get( HideoutLevel.class, key ) );
		place();
	}

	private void place(){
		line.setPos( 2, PixelScene.align( H * shown + GAP + ((low > 0 ? low : BUTTON) - line.height()) / 2 ) );
	}

	@Override
	public void update() {
		super.update();
		time += Game.elapsed;
		for (Place p : places) p.ring.alpha( chosen == p ? 1f : chosen != null ? 0.4f : 0.55f + 0.3f * (float) Math.sin( time * 3 ) );
	}
}
