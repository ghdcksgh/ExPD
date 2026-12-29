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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.ShelterPerson;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.Ammo;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.Magazine;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGrenade;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun;
import com.shatteredpixel.shatteredpixeldungeon.levels.ShelterLevel;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PointF;

import java.util.ArrayList;

public class ShelterArrival extends ShelterPlay {

	//things he has handed over
	private final ArrayList<Handed> handed = new ArrayList<>();

	private final ShelterLevel level;

	public ShelterArrival( ShelterLevel level ){
		super( level );
		this.level = level;
	}

	@Override
	protected void script(){
		String hero = Dungeon.hero.heroClass.name();
		pause( 0.9f );
		say( "medic", "arrive_stop" );
		walk( 10, 25 );
		say( "medic", "arrive_fever" );
		say( "staff_w", "arrive_job" );
		say( null, "arrive_job_" + hero );
		say( "staff_w", "arrive_band" );
		say( null, "arrive_when" );
		say( "staff_w", "arrive_epidemic" );
		think( "arrive_shard" );
		if (!toHandIn( Dungeon.hero ).isEmpty()){
			say( ShelterPerson.SOLDIER, "arrive_guns" );
			walk( 20, 25 );
			handOver();
			say( ShelterPerson.SOLDIER, "arrive_kept" );
		}
		walk( 16, 22 );
		pause( 0.3f );
	}

	@Override
	protected void played() {
		level.arrived();
	}

	private void handOver(){
		beats.add( new Beat() {
			private ArrayList<Item> left;
			private float next = 0;

			@Override
			public void start() {
				Hero hero = Dungeon.hero;
				left = toHandIn( hero );
				ShelterPerson p = person( ShelterPerson.SOLDIER );
				if (p != null) hero.sprite.turnTo( hero.pos, p.pos );
				//the first gun into his hand, if it was put away
				Belongings b = hero.belongings;
				if (b.gunInHand() == null) for (int i = 0; i < b.guns.length; i++) if (b.guns[i] != null){
					b.inHand = i;
					Sample.INSTANCE.play( Assets.Sounds.PISTOL_DRAW, 0.8f ); //his own
					break;
				}
				hero.sprite.idle();
				next = 0.7f;
			}

			@Override
			public boolean over( float t ) {
				if (t < next) return false;
				if (!left.isEmpty()){
					Item item = left.remove( 0 );
					level.handIn( item );
					handed.add( new Handed( item ) );
					next = t + (left.isEmpty() ? 1.3f : 0.8f);
					return false;
				}
				return true;
			}
		} );
	}

	//everything to shoot with: the guns first, the one in his hands before the others
	private static ArrayList<Item> toHandIn( Hero hero ){
		ArrayList<Item> all = new ArrayList<>();
		if (hero.belongings.gunInHand() != null) all.add( hero.belongings.gunInHand() );
		for (Class<?> kind : new Class<?>[]{ TestGun.class, Magazine.class, Ammo.class, TestGrenade.class }){
			for (Item i : hero.belongings) if (kind.isInstance( i ) && !all.contains( i )) all.add( i );
		}
		return all;
	}

	//a thing he hands over: as small as in his hand, across the desk and into the soldier's metal box
	private static class Handed extends Gizmo {
		private static final float FLY = 0.45f, REST = 0.35f, SINK = 0.25f;
		//over the box on cell 19 of row 24 (shelter_ground.png), into which it then goes
		private static final float BOX_X = 312, BOX_Y = 377;

		private final ArrayList<Image> parts = new ArrayList<>();
		private final ArrayList<PointF> offs = new ArrayList<>();
		private final PointF from;
		private float t = 0;
		private boolean landed = false;
		private final boolean gun;

		Handed( Item item ){
			gun = item instanceof TestGun;
			from = Dungeon.hero.sprite.center();
			from.y += 3;
			if (gun && ((TestGun) item).family() == TestGun.Family.PISTOL){
				//slide, its light upper edge, frame, grip
				block( 7, 2, 0x24272D, -3, -2 );
				block( 7, 1, 0x59606B, -3, -2 );
				block( 4, 1, 0x1A1C21, -3, 0 );
				block( 2, 3, 0x1A1C21, -3, 0 );
			} else if (gun){
				block( 14, 2, 0x24272D, -7, -1 );
				block( 9, 1, 0x59606B, -4, -1 );
				block( 2, 3, 0x1A1C21, -1, 1 );
			} else if (item instanceof Magazine){
				block( 3, 5, 0x1E2126, -1, -2 );
				block( 1, 4, 0x6A717C, 0, -2 );
			} else {
				//a small box of rounds (or whatever else)
				block( 6, 4, 0x7A5A2C, -3, -2 );
				block( 6, 2, 0xC9A05A, -3, -2 );
			}
			Game.scene().add( this );
			place();
		}

		private void block( int w, int h, int color, int x, int y ){
			part( new ColorBlock( w, h, 0xFF000000 | color ), x, y );
		}

		private void part( Image i, int x, int y ){
			parts.add( i );
			offs.add( new PointF( x, y ) );
			GameScene.effectOverFog( i );
		}

		private void place(){
			float k = Math.min( 1, t / FLY ), sink = Math.max( 0, Math.min( 1, (t - FLY - REST) / SINK ) );
			float x = Math.round( from.x + (BOX_X - from.x) * k );
			float y = Math.round( from.y + (BOX_Y - from.y) * k - 6 * (float) Math.sin( Math.PI * k ) + 5 * sink );
			for (int i = 0; i < parts.size(); i++){
				parts.get( i ).x = x + offs.get( i ).x;
				parts.get( i ).y = y + offs.get( i ).y;
				parts.get( i ).alpha( 1 - sink );
			}
		}

		@Override
		public void update() {
			super.update();
			t += Game.elapsed;
			place();
			if (t >= FLY && !landed){
				landed = true;
				Sample.INSTANCE.play( gun ? Assets.Sounds.PISTOL_HOLSTER : Assets.Sounds.PISTOL_MAG_OUT, gun ? 0.8f : 0.4f ); //his own
			}
			if (t >= FLY + REST + SINK){
				for (Image i : parts) i.killAndErase();
				killAndErase();
			}
		}
	}
}
