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
package com.shatteredpixel.shatteredpixeldungeon.scenes;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.ShelterPerson;
import com.shatteredpixel.shatteredpixeldungeon.levels.ShelterLevel;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.noosa.Camera;
import com.watabou.utils.PointF;

public class DoctorStory extends ShelterPlay {

	//lying down and the four days; the talk; the desk with the records; the cart with the tests; that evening, the paper; the
	// mother in the ward; the girl in the canteen; that night: what he hears, the drawer, the yard door and the truck; seen by the soldier; out
	public enum Part { SLEEP, TALK, RECORDS, BLOOD, EVENING, MOTHER, GIRL, NIGHT, PAPERS, LEAVE, CAUGHT, OUT }

	private static final String DOCTOR = "medic2", MOTHER = "mother", GIRL = "girl", MEDIC = "medic", SOLDIER = ShelterPerson.SOLDIER;

	private final ShelterLevel level;
	private final Part part;

	public DoctorStory( ShelterLevel level, Part part ){
		super( level );
		this.level = level;
		this.part = part;
	}

	@Override
	protected void script() {
		switch (part){
			case SLEEP:
				//(his words over the cot first)
				pause( 1.6f );
				fade( true );
				act( level::doctorWakes );
				page( "doc_days" );
				fade( false );
				talk();
				break;
			case TALK:
				talk();
				break;
			case RECORDS:
				pause( 0.3f );
				think( "doc_records_1" );
				think( "doc_records_2" );
				think( "doc_records_3" );
				break;
			case BLOOD:
				pause( 0.3f );
				think( "doc_blood_1" );
				think( "doc_blood_2" );
				think( "doc_blood_3" );
				act( level::doctorTested );
				pause( 0.4f );
				fade( true );
				evening();
				break;
			//(left in the middle of it)
			case EVENING:
				dark();
				evening();
				break;
			case MOTHER:
				pause( 0.3f );
				say( MOTHER, "doc_ask" );
				say( null, "doc_ask_yes" );
				say( MOTHER, "doc_daughter" );
				say( null, "doc_promise" );
				pause( 0.5f );
				think( "doc_normal" );
				break;
			case GIRL:
				pause( 0.3f );
				say( null, "doc_soon" );
				say( GIRL, "doc_carrots" );
				say( null, "doc_tell_her" );
				act( level::doctorPassedOn );
				pause( 0.4f );
				fade( true );
				night();
				break;
			//(left in the middle of it)
			case NIGHT:
				dark();
				night();
				break;
			case PAPERS:
				pause( 0.3f );
				think( "doc_papers" );
				think( "doc_truck_out" );
				break;
			case LEAVE:
				act( level::yardReady );
				walk( 47, 8 );
				walk( 47, 7 );
				walk( 48, 7 );
				think( "doc_hide" );
				act( level::motherOut );
				yard();
				break;
			case CAUGHT:
				say( SOLDIER, "doc_halt" );
				fade( true );
				act( level::yardAgain );
				pause( 0.3f );
				fade( false );
				think( "doc_again" );
				break;
			case OUT:
				fade( true );
				//the alley behind the yard (AlleyLevel)
				act( level::doctorOut );
				pause( 5f );
				break;
		}
	}

	private void talk(){
		pause( 0.7f );
		say( DOCTOR, "doc_test" );
		say( null, "doc_what" );
		say( DOCTOR, "doc_danger" );
		say( null, "doc_where" );
		say( DOCTOR, "doc_none" );
		//out into the corridor and away to the headquarters
		walk( DOCTOR, 45, 13, 44, 12, 44, 11, 44, 10, 43, 10, 42, 9 );
		pause( 0.3f );
	}

	//he is at the desk when the other comes in with the paper
	private void evening(){
		act( level::doctorEvening );
		page( "doc_evening" );
		fade( false );
		pause( 0.4f );
		walk( DOCTOR, 44, 11, 44, 12, 44, 13, 44, 14 );
		say( DOCTOR, "doc_sign" );
		say( null, "doc_alive" );
		say( DOCTOR, "doc_threat" );
		walk( DOCTOR, 44, 13, 44, 12, 44, 11, 44, 10, 43, 10, 42, 9 );
		pause( 0.4f );
		think( "doc_in_ward" );
	}

	//he stands beside the door of the clinic; they are in the corridor and do not see him
	private void night(){
		act( level::doctorNight );
		page( "doc_night" );
		fade( false );
		pause( 0.4f );
		say( MEDIC, "doc_who_wrote" );
		say( DOCTOR, "doc_that_one" );
		say( MEDIC, "doc_to_canteen" );
		say( DOCTOR, "doc_bring_him" );
		say( SOLDIER, "doc_yes_sir" );
		walk( SOLDIER, 47, 9, 46, 9, 45, 9, 44, 9, 43, 9, 42, 9, 41, 10, 40, 10, 39, 10, 38, 10, 38, 11, 38, 12, 37, 12, 36, 12 );
		walk( new String[]{ MEDIC, DOCTOR }, 49, 10, 50, 10, 51, 10, 52, 10, 53, 10 );
		think( "doc_no_help" );
	}

	//she is put on the truck from behind, and it drives out by the gate
	private void yard(){
		act( () -> Camera.main.panTo( new PointF( 53 * 16, 4 * 16 ), 3f ) );
		walk( new String[]{ MOTHER, MEDIC }, 60, 6, 59, 6, 58, 6, 57, 6, 56, 6, 55, 6, 54, 6, 53, 6, 52, 6 );
		pause( 0.3f );
		act( level::motherAboard );
		pause( 0.6f );
		act( level::truckGoes );
		until( level::truckGone );
		act( level::yardBegins );
		//he takes his place before the open gate
		walk( SOLDIER, 53, 3, 52, 2 );
		pause( 0.5f );
		act( () -> Camera.main.panFollow( Dungeon.hero.sprite, 5f ) );
		think( "doc_wait" );
		think( "doc_stones" );
		act( () -> GLog.i( Messages.get( ShelterLevel.class, "doc_stones_hint" ) ) );
	}

	@Override
	protected void played() {
		switch (part){
			case SLEEP: case TALK:
				level.doctorTold();
				break;
			case RECORDS:
				level.doctorRead();
				break;
			case BLOOD: case EVENING:
				level.doctorTold();
				break;
			case MOTHER:
				level.doctorAsked();
				break;
			case GIRL: case NIGHT:
				level.doctorHeard();
				break;
			case PAPERS:
				level.doctorTookPapers();
				break;
		}
	}
}
