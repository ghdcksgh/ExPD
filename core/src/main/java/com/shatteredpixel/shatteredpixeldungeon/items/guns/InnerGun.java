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
package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.actors.Tactics;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blackout;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

public abstract class InnerGun extends MagGun {

	{
		mag = inner();
	}

	//its magazine, part of the gun
	protected abstract Magazine inner();

	//the clip it can be loaded with, or null
	protected Class<? extends Magazine> clip(){
		return null;
	}

	@Override
	public Class<? extends Magazine> magazine() {
		return inner().getClass();
	}

	//what goes in at once: the clip, or as many loose rounds as in a turn
	public int handful(){
		return clip() != null ? com.watabou.utils.Reflection.newInstance( clip() ).capacity() : mag.roundsPerTurn();
	}

	//this many rounds in it, one of them in the chamber
	public InnerGun with( int rounds ){
		chambered = rounds > 0;
		mag.with( rounds - 1 );
		return this;
	}

	private int space(){
		return mag.capacity() - mag.rounds;
	}

	public boolean calibre( Item item ){ return mag.ammo().isInstance( item ); }

	@Override
	public boolean takes( Item item ) {
		if (mag.ammo().isInstance( item )) return mag.takes( item );
		if (space() <= 0) return false;
		return (clip() != null && clip().isInstance( item ) && ((Magazine) item).rounds > 0);
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		if (loaded() <= 0) actions.remove( AC_UNLOAD );
		return actions;
	}

	//the clip when it saves him a turn or more, else loose rounds
	@Override
	protected void reload( Hero hero ) {
		if (space() <= 0){
			GLog.i( Messages.get( InnerGun.class, "full" ) );
			return;
		}
		Magazine best = null;
		if (clip() != null && hero.hands()) for (Magazine m : clips( hero )) if (m.rounds > 0 && (best == null || m.rounds > best.rounds)) best = m;
		Ammo loose = Ammo.nearest( hero, mag.ammo() );
		if (best != null && (loose == null || Math.min( best.rounds, space() ) > mag.roundsPerTurn())) reload( hero, best );
		else if (loose != null) push( hero, loose );
		else GLog.w( Messages.get( InnerGun.class, "no_ammo" ) );
	}

	//his, and those in the box he has open
	private ArrayList<Magazine> clips( Hero hero ){
		ArrayList<Magazine> all = new ArrayList<>( hero.belongings.getAllItems( clip() ) );
		all.addAll( com.shatteredpixel.shatteredpixeldungeon.items.InBox.all( clip() ) );
		return all;
	}

	//loose rounds from this pile
	public void push( Hero hero, Ammo ammo ){
		if (!mag.takes( ammo )) return;
		hero.startMagJob( new Magazine.Job( mag, ammo ).of( this ) );
	}

	//a handful has gone in (Magazine.Job). With an empty chamber the first round goes up at once, so that he can shoot whenever he stops; the turns that takes
	float pushedIn( Hero hero, int n ){
		Tactics.heroReloaded( hero );
		float more = 0;
		if (!chambered && mag.rounds > 0){
			chamberOne();
			playRack( n );
			more = RACK_TIME;
		}
		return Blackout.down( hero ) ? (1f + more) * Blackout.RELOAD_TIME - 1f : more;
	}

	//one round up into the chamber, after n pushed in
	protected abstract void playRack( int n );

	//from a clip: as many as go in; it stays his
	@Override
	public void reload( Hero hero, Magazine clip ) {
		if (!takes( clip )) return;
		float time = RELOAD_TIME;
		//another kind on the clip: what is in the gun comes out first
		if (mag.rounds > 0 && clip.kind() != mag.kind()){
			Ammo out = (Ammo) Reflection.newInstance( mag.kind() );
			out.quantity( mag.rounds );
			mag.rounds = 0;
			stash( hero, out );
			time += RELOAD_TIME;
		}
		int n = Math.min( space(), clip.rounds );
		if (mag.rounds == 0) mag.of( clip.kind() );
		clip.rounds -= n;
		mag.rounds += n;
		Tactics.heroReloaded( hero );
		playReload( false, !chambered );
		if (!chambered){
			chamberOne();
			time += RACK_TIME;
		}
		if (Blackout.down( hero )) time *= Blackout.RELOAD_TIME;
		GLog.i( Messages.get( InnerGun.class, "clipped", n, Messages.decimalFormat( "#.#", time ) ) );
		hero.sprite.operate( hero.pos );
		updateQuickslot();
		hero.spendAndNext( time );
	}

	//every round out, the chambered one too, into the bag
	@Override
	protected void unload( Hero hero ) {
		int n = loaded();
		if (n <= 0) return;
		Ammo out = (Ammo) Reflection.newInstance( round().getClass() );
		out.quantity( n );
		mag.rounds = 0;
		chambered = false;
		stash( hero, out );
		GLog.i( Messages.get( InnerGun.class, "unloaded", n ) );
		playMagOut();
		hero.sprite.operate( hero.pos );
		updateQuickslot();
		hero.spendAndNext( RELOAD_TIME );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		if (mag == null) mag = inner();
	}
}
