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
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import static com.shatteredpixel.shatteredpixeldungeon.levels.MineLayout.N;

public class VeinSpring {

	public static final int HEALS = 10; //a first guess

	private final VeinLevel level;
	private boolean drunk = false;

	VeinSpring( VeinLevel level ){
		this.level = level;
	}

	public boolean at( int cell ){
		return level.layout().K[cell / N][cell % N] == MineLayout.SPRING;
	}

	public boolean drunk(){
		return drunk;
	}

	//the hero stands at its edge or in it
	public void use( final Hero hero, final int cell ){
		if (drunk) return;
		if (hero.HP >= hero.HT){
			GLog.i( Messages.get( this, "healthy" ) );
			return;
		}
		Game.runOnRenderThread( () -> GameScene.show( new WndOptions( MineArt.cell( level.layout(), cell ),
				Messages.get( MineInfo.class, "spring_name" ),
				Messages.get( this, "ask", HEALS ),
				Messages.get( this, "drink" ), Messages.get( this, "leave" ) ){
			@Override
			protected void onSelect( int index ) {
				if (index == 0 && !drunk && hero.isAlive()) drink( hero, cell );
			}
		} ) );
	}

	public void drink( Hero hero, int cell ){
		drunk = true;
		int got = Math.min( HEALS, hero.HT - hero.HP );
		hero.HP += got;
		Sample.INSTANCE.play( Assets.Sounds.DRINK );
		if (hero.sprite != null){
			hero.sprite.operate( cell );
			hero.sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString( got ), FloatingText.HEALING );
		}
		GLog.p( Messages.get( this, "drunk" ) );
		hero.spendAndNext( 1f );
	}

	//--- looks

	void addTo( Group g ){
		for (int c = 0; c < N*N; c++) if (at( c )) g.add( new Motes( c ) );
	}

	private class Motes extends Emitter {

		private final int cell;

		Motes( int cell ){
			this.cell = cell;
			pos( cell % N * 16 + 1, cell / N * 16 + 2, 14, 12 );
			pour( MOTE, Random.Float( 1.1f, 1.6f ) );
		}

		@Override
		public void update() {
			if (drunk) on = false;
			if (visible = cell < level.heroFOV.length && level.heroFOV[cell]) super.update();
		}
	}

	private static final Emitter.Factory MOTE = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			((Mote) emitter.recycle( Mote.class )).reset( x, y );
		}
		@Override
		public boolean lightMode() {
			return true;
		}
	};

	public static class Mote extends PixelParticle {

		public void reset( float x, float y ){
			revive();
			this.x = x;
			this.y = y;
			left = lifespan = Random.Float( 1.6f, 2.6f );
			speed.set( Random.Float( -1.5f, 1.5f ), Random.Float( -9, -5 ) );
			color( Random.Int( 4 ) == 0 ? 0xC9B4F2 : 0x9FE6E2 );
			size( 1 );
		}

		@Override
		public void update() {
			super.update();
			float p = left / lifespan;
			am = (p < 0.5f ? p : 1 - p) * 1.5f;
		}
	}

	//--- saving

	private static final String DRUNK = "spring_drunk";

	void store( Bundle b ){
		b.put( DRUNK, drunk );
	}

	void restore( Bundle b ){
		drunk = b.getBoolean( DRUNK );
	}
}
