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
package com.shatteredpixel.shatteredpixeldungeon.actors;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleed;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blackout;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GunnerDummy;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.Ammo;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGrenade;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.noosa.Game;
import com.watabou.utils.Callback;

public class Fell {

	//the last round that went into him: whose, from what gun, which round, where
	private static Object by = null;
	private static String gun, round, where;

	//(TestGun.hitHead, hitBody: before its damage is done)
	public static void shot( Object src, Ammo with, boolean head ){
		by = src;
		gun = src instanceof GunnerDummy ? ((GunnerDummy) src).inHand().name() : "?";
		round = with == null ? "?" : with.name();
		where = Messages.get( Fell.class, head ? "head" : Blackout.down( Dungeon.hero ) ? "body_blackout" : "body" );
	}

	private static String told = null;

	//(Hero.die, before anything is made well again)
	public static void of( Object cause ){
		if (cause instanceof GunnerDummy && by == cause)
			told = Messages.get( Fell.class, "shot", ((Mob) cause).name() ) + "\n\n" + Messages.get( Fell.class, "with", gun, round, where );
		else if (cause instanceof Mob)         told = Messages.get( Fell.class, "killed", ((Mob) cause).name() );
		else if (cause instanceof TestGrenade) told = Messages.get( Fell.class, "grenade" );
		else if (cause instanceof Hunger)      told = Messages.get( Fell.class, "hunger" );
		else if (cause instanceof Blackout)    told = Messages.get( Fell.class, "blackout" );
		else if (cause instanceof Bleed)       told = Messages.get( Fell.class, "bleed" );
		else if (cause instanceof com.shatteredpixel.shatteredpixeldungeon.levels.BayRaid) told = Messages.get( Fell.class, "time" );
		else                                   told = Messages.get( Fell.class, "unknown" );
		by = null;
	}

	public static String told(){ return told; }

	//what he lost by it: told when he is home (Hideout.arrive)
	private static boolean home = false;

	public static void lost( int things, int worth, int kept, com.shatteredpixel.shatteredpixeldungeon.items.Item gun ){
		told += "\n\n" + Messages.get( Fell.class, "lost", things, worth ) + "\n" + Messages.get( Fell.class, "kept", kept ) + (gun == null ? "" : "\n" + Messages.get( Fell.class, "body", gun.name() ));
		home = true;
	}

	public static void showHome(){
		if (home) show();
		home = false;
	}

	//he is up again elsewhere: told in a window
	public static void show(){
		final String text = told;
		if (text != null) Game.runOnRenderThread( new Callback() {
			@Override
			public void call() {
				GameScene.show( new WndTitledMessage( Icons.get( Icons.SKULL ), Messages.get( Fell.class, "title" ), text ) );
			}
		} );
	}
}
