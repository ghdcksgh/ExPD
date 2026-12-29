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
package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mutant;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun;
import com.shatteredpixel.shatteredpixeldungeon.levels.BacklaneLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

public class Hush extends Buff {

	//(what the hideout's lab found out makes it better: Hideout.Study)
	public static int turns(){ return com.shatteredpixel.shatteredpixeldungeon.Hideout.known( com.shatteredpixel.shatteredpixeldungeon.Hideout.Study.LONGER ) ? 26 : 20; }
	public static int resting(){ return com.shatteredpixel.shatteredpixeldungeon.Hideout.known( com.shatteredpixel.shatteredpixeldungeon.Hideout.Study.SOONER ) ? 14 : 20; }
	public static int reach(){ return com.shatteredpixel.shatteredpixeldungeon.Hideout.known( com.shatteredpixel.shatteredpixeldungeon.Hideout.Study.WIDER ) ? 2 : 1; }

	private int left = 0, rest = 0;

	static {
		Sample.mute = Hush::mutes;
	}

	public static Hush of(){
		return Dungeon.hero == null ? null : Dungeon.hero.buff( Hush.class );
	}

	public static boolean on(){
		Hush h = of();
		return h != null && h.left > 0;
	}

	//is a sound made in that cell gone?
	public static boolean covers( int cell ){
		return on() && Dungeon.level != null && reaches( Dungeon.hero.pos, cell );
	}

	public static boolean reaches( int from, int cell ){
		Level l = Dungeon.level;
		if (cell < 0 || cell >= l.length() || l.distance( from, cell ) > reach()) return false;
		if (cell == from) return true;
		if (l.distance( from, cell ) > 1) return com.shatteredpixel.shatteredpixeldungeon.actors.Tactics.los( from, cell );
		int w = l.width();
		return !l.losBlocking[cell] && (!l.losBlocking[from % w + cell / w * w] || !l.losBlocking[cell % w + from / w * w]);
	}

	//what Sample is told to play itself is his own doing (TestGun.playAt has the rest), but for the buttons
	private static boolean mutes( Object id ){
		return !TestGun.fromAfar && !Assets.Sounds.CLICK.equals( id ) && Game.scene() instanceof GameScene && on();
	}

	public int left(){
		return left;
	}

	public int rest(){
		return rest;
	}

	public boolean ready(){
		return left == 0 && rest == 0;
	}

	//(it takes no turn)
	public void start(){
		if (!ready()) return;
		left = turns();
		timeToNow();
		spend( TICK );
		GLog.i( Messages.get( this, "on", turns() ) );
		for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )) if (mob instanceof Mutant) ((Mutant) mob).lose();
	}

	//in a scene, where no time goes by (BacklaneStory)
	public void inScene( boolean on ){
		left = on ? turns() : 0;
		rest = 0;
	}

	@Override
	public boolean act() {
		if (left > 0){
			if (--left == 0){
				rest = resting();
				GLog.i( Messages.get( this, "off" ) );
				Dungeon.hero.interrupt();
				if (Dungeon.level instanceof BacklaneLevel) ((BacklaneLevel) Dungeon.level).soundIsBack();
			}
		} else if (rest > 0) rest--;
		spend( TICK );
		return true;
	}

	private static final String LEFT = "left", RESTING = "rest";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( LEFT, left );
		bundle.put( RESTING, rest );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		left = bundle.getInt( LEFT );
		rest = bundle.getInt( RESTING );
	}
}
