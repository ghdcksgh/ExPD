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
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.Tactics;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.levels.AlleyLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.BacklaneLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.ShelterLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ShelterPersonSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;

public class ShelterPerson extends NPC implements Tactics.Listener {

	{
		spriteClass = ShelterPersonSprite.class;
		properties.add( Property.IMMOVABLE );
	}

	public static final String SOLDIER = "soldier";

	private String who = SOLDIER;
	//stands behind a desk or a counter: can be spoken to across it, as the lobby's doorman
	private boolean atDesk = false;
	//whose line it is: the same as who, but for the soldiers
	private String line = SOLDIER;

	public static ShelterPerson of( String who, int cell, boolean atDesk ){
		ShelterPerson p = new ShelterPerson();
		p.who = who;
		p.line = who;
		p.pos = cell;
		p.atDesk = atDesk;
		return p;
	}

	public ShelterPerson saying( String line ){
		this.line = line;
		return this;
	}

	public boolean isSaying( String line ){
		return this.line.equals( line );
	}

	//the soldier in the doorway steps across it (ShelterLevel.guardCell), the one in the yard walks to and fro (turnOf); nobody else ever moves but in a scene
	public void stepTo( int cell ){
		if (cell == pos || Actor.findChar( cell ) != null) return;
		if (sprite != null) sprite.move( pos, cell );
		pos = cell;
		if (Dungeon.level.heroFOV[cell]) Dungeon.observe();
	}

	//gives a start and is a cell farther back, his eyes on what it was: in a scene
	public void startleTo( int cell, int from ){
		if (Actor.findChar( cell ) != null) cell = pos;
		if (sprite != null){
			sprite.jump( pos, cell, 6, 0.24f, null );
			sprite.turnTo( cell, from );
			sprite.showAlert();
		}
		pos = cell;
	}

	//over a wall (levels.Climb), in a scene: he comes down behind it
	public void climbTo( int cell ){
		if (sprite != null) sprite.jump( pos, cell, 14, 0.4f, null );
		pos = cell;
	}

	@Override
	protected boolean act() {
		if (Dungeon.level instanceof ShelterLevel) ((ShelterLevel) Dungeon.level).turnOf( this );
		if (Dungeon.level instanceof AlleyLevel) ((AlleyLevel) Dungeon.level).turnOf( this );
		if (Dungeon.level instanceof BacklaneLevel) ((BacklaneLevel) Dungeon.level).turnOf( this );
		return super.act();
	}

	//only the soldier in the yard minds a noise
	@Override
	public void hear( int at ) {
		if (Dungeon.level instanceof ShelterLevel) ((ShelterLevel) Dungeon.level).heard( this, at );
	}

	@Override
	public void hearStep( int at ) {
	}

	public String line(){
		return Messages.get( this, line + "_line" );
	}

	public String who(){
		return who;
	}

	@Override
	public CharSprite sprite() {
		return new ShelterPersonSprite( who, atDesk );
	}

	@Override
	public String name() {
		return Messages.get( this, known() + "_name" );
	}

	@Override
	public String description() {
		return Messages.get( this, known() + "_desc" );
	}

	//those of the hideout he knows by now
	private String known(){
		return Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.HideoutLevel || who.equals( com.shatteredpixel.shatteredpixeldungeon.Quests.WOUNDED ) || who.equals( com.shatteredpixel.shatteredpixeldungeon.Quests.STRANGER ) ? "hideout_" + who : who;
	}

	@Override
	public int defenseSkill( Char enemy ) {
		return INFINITE_EVASION;
	}

	@Override
	public void damage( int dmg, Object src ) {
	}

	@Override
	public boolean add( Buff buff ) {
		return false;
	}

	@Override
	public boolean reset() {
		return true;
	}

	@Override
	protected Char chooseEnemy() {
		return null;
	}

	@Override
	public boolean canInteract( Char c ) {
		return super.canInteract( c ) || (atDesk && Dungeon.level.distance( pos, c.pos ) <= 2);
	}

	@Override
	public boolean interact( Char c ) {
		sprite.turnTo( pos, c.pos );
		if (c != Dungeon.hero) return true;
		if (Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.HideoutLevel){
			com.shatteredpixel.shatteredpixeldungeon.Quests.talk( (com.shatteredpixel.shatteredpixeldungeon.levels.HideoutLevel) Dungeon.level, who );
			return true;
		}
		//two in an alley two cells wide: they change places
		if (Dungeon.level instanceof BacklaneLevel){
			int mine = pos, his = c.pos;
			sprite.move( mine, his );
			c.sprite.move( his, mine );
			pos = his;
			c.pos = mine;
			c.move( mine );
			Dungeon.hero.spend( 1 / c.speed() );
			Dungeon.hero.busy();
			return true;
		}
		if (Dungeon.level instanceof ShelterLevel && ((ShelterLevel) Dungeon.level).hasTurn( this )){
			((ShelterLevel) Dungeon.level).playTurn();
			return true;
		}
		sprite.showStatus( CharSprite.NEUTRAL, line() );
		GLog.i( Messages.get( this, "says", name(), line() ) );
		return true;
	}

	private static final String WHO = "who";
	private static final String AT_DESK = "at_desk";
	private static final String LINE = "line";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( WHO, who );
		bundle.put( AT_DESK, atDesk );
		bundle.put( LINE, line );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		who = bundle.getString( WHO );
		atDesk = bundle.getBoolean( AT_DESK );
		//saved before they had lines
		line = bundle.contains( LINE ) ? bundle.getString( LINE ) : !who.equals( SOLDIER ) ? who : atDesk ? "soldier_desk" : "soldier_hall";
	}
}
