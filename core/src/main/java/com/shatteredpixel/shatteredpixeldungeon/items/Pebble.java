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
package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Tactics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PebbleAim;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

public class Pebble extends Item {

	public static final int NOISE = 5;

	{
		image = ItemSpriteSheet.PEBBLE;
		stackable = true;
		defaultAction = AC_THROW;
	}

	//press and drag, the path is shown (PebbleAim)
	@Override
	public void execute( Hero hero, String action ) {
		if (action.equals( AC_THROW )){
			curUser = hero;
			curItem = this;
			GameScene.selectCell( new PebbleAim( this ) );
		} else {
			super.execute( hero, action );
		}
	}

	//thrown, it comes to lie there
	public void land( int cell ){
		onThrow( cell );
	}

	public static float loudness( float cells ){
		return Math.max( 0.06f, 0.55f * (1f - cells / (NOISE + 1f)) );
	}
	public static void playGround( String sound, float x, float y, float part ){
		PointF off = new PointF( x - Dungeon.hero.pos % Dungeon.level.width(), y - Dungeon.hero.pos / Dungeon.level.width() );
		TestGun.playFrom( sound, off, part * loudness( off.length() ), 0f, Random.Float( 0.94f, 1.07f ) );
	}

	@Override
	protected void onThrow( int cell ) {
		super.onThrow( cell );
		playGround( Assets.Sounds.STONE_LAND, cell % Dungeon.level.width(), cell / Dungeon.level.width(), 1f );
		Tactics.landed( cell, NOISE );
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}
}
