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
package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Canary;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.DirtParticle;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;

import java.util.HashMap;

public class StuckFeathers extends Gizmo {

	private static final float FALL = 0.3f;

	private final Canary owner;
	private final HashMap<Integer, Image> shown = new HashMap<>();
	private final HashMap<Image, Float> falling = new HashMap<>();
	private boolean first = true;

	private StuckFeathers( Canary owner ){
		this.owner = owner;
	}

	public static void of( Canary owner ){
		GameScene.onGround( new StuckFeathers( owner ) );
	}

	private static int kind( int cell ){
		return Math.abs( cell * 7 ) % 3;
	}

	private float groundX( int cell ){
		return (cell % Dungeon.level.width()) * DungeonTilemap.SIZE + DungeonTilemap.SIZE/2f - 32;
	}

	private float groundY( int cell ){
		return (cell / Dungeon.level.width() + 1) * DungeonTilemap.SIZE - 5 - 55;
	}

	@Override
	public void update() {
		super.update();
		int[] now = owner.feathers();
		//new ones
		for (int c : now){
			if (shown.containsKey( c )) continue;
			Image i = new Image( Assets.Sprites.CANARY_FEATHER );
			i.x = groundX( c );
			if (first){
				i.frame( (3 + kind( c )) * 64, 0, 64, 64 );
				i.y = groundY( c );
			} else {
				i.frame( kind( c ) * 64, 0, 64, 64 );
				i.y = groundY( c ) - 150;
				falling.put( i, 0f );
			}
			shown.put( c, i );
			GameScene.addStanding( i );
		}
		first = false;
		//gone ones
		for (Integer c : shown.keySet().toArray( new Integer[0] )){
			boolean kept = false;
			for (int k : now) kept |= k == c;
			if (kept) continue;
			Image i = shown.remove( c );
			falling.remove( i );
			if (i.visible){
				CellEmitter.get( c ).burst( Speck.factory( Speck.LIGHT ), 8 );
				CellEmitter.center( c ).burst( ShardsOfLight.FACTORY, 10 );
			}
			i.killAndErase();
		}
		//falling ones
		for (Image i : falling.keySet().toArray( new Image[0] )){
			float t = falling.get( i ) + Game.elapsed;
			int c = -1;
			for (Integer k : shown.keySet()) if (shown.get( k ) == i) c = k;
			if (t >= FALL || c < 0){
				falling.remove( i );
				if (c < 0) continue;
				i.frame( (3 + kind( c )) * 64, 0, 64, 64 );
				i.y = groundY( c );
				GameScene.sortMobSprites();
				if (Dungeon.level.heroFOV[c]){
					CellEmitter.get( c ).burst( DirtParticle.CHIPS, 6 );
					CellEmitter.bottom( c ).burst( DirtParticle.HAZE, 5 );
					Sample.INSTANCE.play( Assets.Sounds.ROCKS, 0.5f, 1.4f );
				}
			} else {
				falling.put( i, t );
				float u = t / FALL;
				i.y = groundY( c ) - 3 - 150 * (1 - u*u);
			}
		}
		for (Integer c : shown.keySet()) shown.get( c ).visible = Dungeon.level.heroFOV[c] || Dungeon.level.visited[c];
		if (!owner.isAlive() || !Dungeon.level.mobs.contains( owner )){
			for (Image i : shown.values()) i.killAndErase();
			shown.clear();
			killAndErase();
		}
	}

	//small sharp bits of light, for a feather that shatters
	public static class ShardsOfLight extends com.watabou.noosa.particles.PixelParticle {

		public static final com.watabou.noosa.particles.Emitter.Factory FACTORY = new com.watabou.noosa.particles.Emitter.Factory() {
			@Override
			public void emit( com.watabou.noosa.particles.Emitter emitter, int index, float x, float y ) {
				((ShardsOfLight) emitter.recycle( ShardsOfLight.class )).reset( x, y );
			}
			@Override
			public boolean lightMode() {
				return true;
			}
		};

		public ShardsOfLight(){
			super();
			lifespan = 0.6f;
		}

		public void reset( float x, float y ){
			revive();
			this.x = x;
			this.y = y;
			left = lifespan = com.watabou.utils.Random.Float( 0.4f, 0.7f );
			color( com.watabou.utils.Random.oneOf( 0xF1FCF8, 0xB9EBE3, 0xD6C6EC, 0xBFDDEA ) );
			speed.polar( com.watabou.utils.Random.Float( 6.2832f ), com.watabou.utils.Random.Float( 18, 46 ) );
			acc.set( 0, 60 );
			size( 2 );
		}

		@Override
		public void update() {
			super.update();
			am = left / lifespan;
		}
	}
}
