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
package com.shatteredpixel.shatteredpixeldungeon.items.weapon.raid;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class RaidBow extends RaidWeapon {

	public static final int RANGE = 7;

	public static final String AC_SHOOT = "SHOOT";

	public RaidBow(){
		this( Model.OLD_BOW );
	}

	protected RaidBow( Model model ){
		super( model );
	}

	private boolean inHand( Hero hero ){
		return hero.belongings.weapon == this;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		if (inHand( hero )) actions.add( AC_SHOOT );
		return actions;
	}

	@Override
	public String defaultAction() {
		boolean shoots = Dungeon.hero != null && inHand( Dungeon.hero );
		usesTargeting = shoots;
		return shoots ? AC_SHOOT : super.defaultAction();
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute( hero, action );
		if (action.equals( AC_SHOOT ) && inHand( hero )){
			curUser = hero;
			curItem = this;
			GameScene.selectCell( shooter );
		}
	}

	private final CellSelector.Listener shooter = new CellSelector.Listener() {
		@Override
		public void onSelect( Integer target ) {
			if (target != null && target != curUser.pos) new Arrow().cast( curUser, target );
		}
		@Override
		public String prompt() {
			return Messages.get( RaidWeapon.class, "shoot_prompt" );
		}
	};

	//the bow is drawn (HeroSprite shows it)
	public static boolean aiming( Hero hero ){
		return hero.belongings != null && hero.belongings.weapon() instanceof RaidBow && steady( hero );
	}

	//where an arrow shot at this cell ends up: what it hits on the way, or as far as it flies
	private static int lands( Hero hero, int target ){
		Ballistica way = new Ballistica( hero.pos, target, Ballistica.PROJECTILE );
		return way.dist > RANGE ? way.path.get( RANGE ) : way.collisionPos;
	}

	@Override
	public int targetingPos( Hero user, int dst ) {
		return inHand( user ) ? lands( user, dst ) : super.targetingPos( user, dst );
	}

	//can the hero shoot this enemy from here? Flying ones too
	public boolean reaches( Hero hero, Char enemy ){
		return Dungeon.level.distance( hero.pos, enemy.pos ) <= RANGE && lands( hero, enemy.pos ) == enemy.pos;
	}

	//the hero attacks with the bow in hand. True if it shoots; an enemy right beside the hero is struck with the bow itself
	public boolean shootAt( Hero hero, Char enemy ){
		if (adjacent( hero, enemy )) return false;
		new Arrow().cast( hero, enemy.pos );
		return true;
	}

	//the bow itself, as a stick: weak whatever the bow, so that swapping to the other weapon is worth the turn
	@Override
	public int damageRoll( Char owner ) {
		return sneaky( Random.NormalIntRange( 1, 3 ) );
	}

	@Override
	public void hitSound( float pitch ) {
		Sample.INSTANCE.play( Assets.Sounds.HIT, 1, pitch );
	}

	//--- shooting

	private boolean aimed = false;

	private float shotAccuracy( Char owner, Char target ){
		float accuracy = accuracy( owner, target ) * (aimed ? 1.5f : 0.8f);
		if (adjacent( owner, target )) accuracy *= model().kind == Kind.LIGHT ? 0.75f : 0.5f;
		return accuracy;
	}

	private int shotDamage( Char owner ){
		int damage = Hero.heroDamageIntRange( min(), max() );
		return sneaky( aimed ? Math.round( damage * 1.5f ) : damage );
	}

	//an arrow on its way. Not a thing one can have: it belongs to the bow (as SPD's SpiritArrow does)
	public class Arrow extends MissileWeapon {

		{
			image = ItemSpriteSheet.FLYING_ARROW;
			hitSound = Assets.Sounds.HIT_ARROW;
			setID = 0;
			levelKnown = cursedKnown = true;
		}

		@Override
		public ArrayList<String> actions( Hero hero ) { return new ArrayList<>(); }

		@Override
		public String defaultAction() { return null; }

		@Override
		public int defaultQuantity() { return 1; }

		@Override
		public int STRReq( int lvl ) { return 0; }

		@Override
		public Item split( int amount ) { return null; }

		@Override
		public boolean hasEnchant( Class<? extends Enchantment> type, Char owner ) { return false; }

		@Override
		public int throwPos( Hero user, int dst ) { return lands( user, dst ); }

		@Override
		public float castDelay( Char user, int cell ) { return Actor.TICK; }

		@Override
		public void throwSound() {
			Sample.INSTANCE.play( Assets.Sounds.ATK_SPIRITBOW, 1, Random.Float( 0.87f, 1.15f ) );
		}

		@Override
		public float accuracyFactor( Char owner, Char target ) {
			look( owner, target );
			return shotAccuracy( owner, target );
		}

		@Override
		public int damageRoll( Char owner ) { return shotDamage( owner ); }

		@Override
		public int proc( Char attacker, Char defender, int damage ) { return damage; }

		@Override
		public void cast( Hero user, int dst ) {
			aimed = steady( user );
			Buff.detach( user, Steady.class );
			if (user.sprite instanceof HeroSprite) ((HeroSprite) user.sprite).shootNext();
			super.cast( user, dst );
		}

		@Override
		protected void onThrow( int cell ) {
			Char enemy = Actor.findChar( cell );
			if (enemy != null && enemy != curUser) curUser.shoot( enemy, this );
			noise( curUser.pos );
		}
	}
}
