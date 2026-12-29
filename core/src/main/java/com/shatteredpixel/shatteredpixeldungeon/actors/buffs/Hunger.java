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

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfChallenge;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.SaltCube;
import com.shatteredpixel.shatteredpixeldungeon.journal.Document;
import com.shatteredpixel.shatteredpixeldungeon.levels.CampLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.HomeLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.LobbyLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.StreetLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.VaultLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class Hunger extends Buff implements Hero.Doom {

	public static final float HUNGRY	= 300f;
	public static final float STARVING	= 450f;

	public static final int SPARED = 150, EVERY = 10;

	public static final float SLOWER = 2.5f;

	private float level;
	//turns gone by starving, since he last ate enough
	private int starved;

	private static final String LEVEL			= "level";
	private static final String STARVED			= "starved";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put( LEVEL, level );
		bundle.put( STARVED, starved );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		level = bundle.getFloat( LEVEL );
		starved = bundle.getInt( STARVED );
	}

	static boolean atCamp(){
		return Dungeon.level instanceof CampLevel || Dungeon.level instanceof HomeLevel
				|| Dungeon.level instanceof LobbyLevel || Dungeon.level instanceof StreetLevel
				|| Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.ShelterLevel
				|| Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.AlleyLevel
				|| Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.BacklaneLevel
				|| Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.PrintlaneLevel
				|| Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.HideoutLevel;
	}

	@Override
	public boolean act() {

		if (Dungeon.level.locked
				|| atCamp()
				|| target.buff(WellFed.class) != null
				|| SPDSettings.intro()
				|| target.buff(ScrollOfChallenge.ChallengeArena.class) != null){
			spend(TICK);
			return true;
		}

		if (target.isAlive() && target instanceof Hero) {

			Hero hero = (Hero)target;

			if (isStarving()) {

				starve( hero );

			} else {

				float hungerDelay = SLOWER;
				if (target.buff(Shadows.class) != null){
					hungerDelay *= 1.5f;
				}
				if (Mending.working( target, Mending.Kind.DEW )) hungerDelay /= 1.5f;
				if (Blackout.down( target )) hungerDelay /= 3f;
				hungerDelay /= SaltCube.hungerGainMultiplier();

				float newLevel = level + (1f/hungerDelay);
				if (newLevel >= STARVING) {

					GLog.n( Messages.get(this, "onstarving") );

					hero.interrupt();
					newLevel = STARVING;

				} else if (newLevel >= HUNGRY && level < HUNGRY) {

					GLog.w( Messages.get(this, "onhungry") );

					if (!Document.ADVENTURERS_GUIDE.isPageRead(Document.GUIDE_FOOD)){
						GameScene.flashForDocument(Document.ADVENTURERS_GUIDE, Document.GUIDE_FOOD);
					}

				}
				level = newLevel;

			}
			
			spend( TICK );

		} else {

			diactivate();

		}

		return true;
	}

	//Extract Pixel Dungeon: another turn of starving
	private void starve( Hero hero ){
		starved++;
		if (starved == SPARED){
			GLog.n( Messages.get( this, "wasting" ) );
			hero.interrupt();
			BuffIndicator.refreshHero();
		}
		if (starved <= SPARED || (starved - SPARED) % EVERY != 0) return;
		//(a small groan, not every time)
		if (Random.Int( 2 ) == 0) com.shatteredpixel.shatteredpixeldungeon.items.guns.Voices.ache( hero );
		//(blacked out, his head loses it already: Blackout.EVERY)
		if (Blackout.down( hero )) return;
		//(straight off the body, not as a blow: it does not stop what he is doing)
		hero.HP = Math.max( 0, hero.HP - 1 );
		if (hero.sprite != null) hero.sprite.showStatus( CharSprite.NEGATIVE, "1" );
		if (hero.HP == 0) Blackout.knockOut( hero );
	}

	public void satisfy( float energy ) {
		affectHunger( energy, false );
	}

	public void affectHunger(float energy ){
		affectHunger( energy, false );
	}

	public void affectHunger(float energy, boolean overrideLimits ) {

		if (energy < 0 && atCamp()) return;

		if (energy < 0 && target.buff(WellFed.class) != null){
			target.buff(WellFed.class).left += energy;
			BuffIndicator.refreshHero();
			return;
		}

		float oldLevel = level;

		level -= energy;
		if (level < 0 && !overrideLimits) {
			level = 0;
		} else if (level > STARVING) {
			level = STARVING;
		}
		if (level < STARVING) starved = 0;

		if (oldLevel < HUNGRY && level >= HUNGRY){
			GLog.w( Messages.get(this, "onhungry") );
		} else if (oldLevel < STARVING && level >= STARVING){
			GLog.n( Messages.get(this, "onstarving") );
		}

		BuffIndicator.refreshHero();
	}

	public static final float WALK = 1.5f;

	public static float walk( Hero hero ){
		Hunger hunger = hero.buff( Hunger.class );
		if (hunger == null || !hunger.isStarving() || atCamp()) return 1f;
		float step = Blackout.down( hero ) && !Steady.on( hero ) ? Blackout.STEP_TIME : 1f;
		return step / (step + WALK - 1f);
	}

	public boolean isStarving() {
		return level >= STARVING;
	}

	public int hunger() {
		return (int)Math.ceil(level);
	}

	@Override
	public int icon() {
		if (level < HUNGRY) {
			return BuffIndicator.NONE;
		} else if (level < STARVING) {
			return BuffIndicator.HUNGER;
		} else {
			return BuffIndicator.STARVATION;
		}
	}

	private boolean wasting(){
		return isStarving() && starved >= SPARED;
	}

	public int untilLoss(){
		return starved < SPARED ? SPARED + EVERY - starved : EVERY - (starved - SPARED) % EVERY;
	}

	@Override
	public void tintIcon( Image icon ) {
		if (wasting()) icon.hardlight( 1f, 0.42f, 0.36f );
		else           icon.resetColor();
	}

	@Override
	public float iconFadePercent() {
		return !isStarving() || wasting() ? 0 : starved / (float)(SPARED + EVERY);
	}

	@Override
	public String iconTextDisplay() {
		return isStarving() ? Integer.toString( untilLoss() ) : "";
	}

	@Override
	public String name() {
		if (wasting()) {
			return Messages.get(this, "wasting_name");
		} else if (level < STARVING) {
			return Messages.get(this, "hungry");
		} else {
			return Messages.get(this, "starving");
		}
	}

	@Override
	public String desc() {
		String result;
		if (level < STARVING) {
			result = Messages.get(this, "desc_intro_hungry");
		} else {
			result = wasting() ? Messages.get(this, Blackout.down( target ) ? "desc_intro_head" : "desc_intro_wasting", Blackout.down( target ) ? Blackout.EVERY : EVERY, Blackout.down( target ) ? target.buff( Blackout.class ).untilLoss() : untilLoss()) : Messages.get(this, "desc_intro_starving", untilLoss());
		}

		result += Messages.get(this, "desc");

		return result;
	}

	@Override
	public void onDeath() {

		Badges.validateDeathFromHunger();

		Dungeon.fail( this );
		GLog.n( Messages.get(this, "ondeath") );
	}
}
