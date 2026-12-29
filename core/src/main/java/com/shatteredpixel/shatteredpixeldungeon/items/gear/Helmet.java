package com.shatteredpixel.shatteredpixeldungeon.items.gear;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.HeadWound;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Raider;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.Ammo;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.Locale;

public class Helmet extends Item {

	private static final int BLOW = 3;
	//(so that of a plain 9mm round a class 3 takes two, class 4 two or three, class 5 three or four)
	private static final float WEARS = 9f;

	//in the order of the pictures: class, stuff, durability, worth in bundles of banknotes
	public enum Kind {
		OLDTANKER_L1( 1, Plate.Stuff.PLASTIC, 20, 4 ),
		CITYGUARD_P2( 2, Plate.Stuff.PLASTIC, 24, 9 ),
		IRONPOT_S3( 3, Plate.Stuff.STEEL, 48, 14 ),
		DUNE_N3( 3, Plate.Stuff.CLOTH, 18, 19 ),
		SCOUT_H4( 4, Plate.Stuff.COMPOSITE, 30, 42 ),
		SENTINEL_N4( 4, Plate.Stuff.CLOTH, 22, 38 ),
		GARGOYLE_H5( 5, Plate.Stuff.COMPOSITE, 42, 66 ),
		ANVIL_T5( 5, Plate.Stuff.TITANIUM, 60, 74 );

		public final int level, most;
		public final Plate.Stuff stuff;
		private final int worth;

		Kind( int level, Plate.Stuff stuff, int most, int worth ){
			this.level = level;
			this.stuff = stuff;
			this.most = most;
			this.worth = worth;
		}
	}

	public static final String AC_EQUIP = "EQUIP", AC_UNEQUIP = "UNEQUIP";

	private Kind kind;
	private float left;

	{
		stackable = false;
	}

	public Helmet() {
		this( Kind.OLDTANKER_L1 );
	}

	public Helmet( Kind kind ) {
		set( kind );
		left = kind.most;
	}

	private void set( Kind kind ){
		this.kind = kind;
		image = ItemSpriteSheet.HELMETS + kind.ordinal();
	}

	public Kind kind() { return kind; }

	public float left() { return left; }

	public Helmet left( float left ){
		this.left = Math.max( 0, Math.min( kind.most, left ) );
		return this;
	}

	//its class now, 0: broken
	public int level() { return left > 0 ? kind.level : 0; }

	//--- a round into the head

	public static Helmet of( Char ch ){
		return ch instanceof Hero ? ((Hero) ch).belongings.helmet : ch instanceof Raider ? ((Raider) ch).helmet() : null;
	}

	//what is left of `dmg` for his head; how it fared: Protection.fate
	public static int strike( Char ch, int dmg, Ammo round ){
		Protection.fate = Protection.Fate.BARE;
		Helmet h = of( ch );
		if (h == null || round == null || h.level() == 0) return dmg;
		float pen = round.penetration(), strength = Protection.strengthOf( h.kind.level, h.left / h.kind.most );
		if (Protection.pierce( pen, strength, Protection.pellets( dmg, round ) ) == 0){
			Protection.fate = Protection.Fate.STOPPED;
			h.left -= pen * round.armorDamage() * h.kind.stuff.wears * WEARS * Math.max( 0.6f, Math.min( 1.1f, pen / (h.kind.level * 10f) ) ) * Protection.pellets( dmg, round );
			dmg = Math.min( dmg, BLOW );
		} else {
			Protection.fate = Protection.Fate.THROUGH;
			h.left = 0;
			dmg = Math.max( 1, Math.min( dmg, HeadWound.left( ch ) - 1 ) );
		}
		if (h.left <= 0){
			h.left = 0;
			if (ch == Dungeon.hero) GLog.w( Messages.get( Helmet.class, "gone" ) );
		}
		if (ch == Dungeon.hero) updateQuickslot();
		return dmg;
	}

	//--- as an item

	@Override
	public boolean takesCells() { return true; }

	@Override
	public int gridW() { return 2; }

	@Override
	public int gridH() { return 2; }

	@Override
	public ItemGrade grade() { return Plate.gradeOf( kind.level ); }

	@Override
	public int value() { return Math.max( 1, Math.round( kind.worth * (0.4f + 0.6f * left / kind.most) ) ); }

	@Override
	public int fillLevel() { return Plate.pips( left, kind.most ); }

	@Override
	public String status() { return Messages.get( Plate.class, "value_left", (int) Math.ceil( left ), kind.most ); }

	private String key() { return kind.name().toLowerCase( Locale.ENGLISH ); }

	@Override
	public String name() { return Messages.get( Helmet.class, key() ); }

	@Override
	public String desc() { return Messages.get( Helmet.class, key() + "_desc" ); }

	@Override
	public String kindName() { return Messages.get( Helmet.class, "kind" ); }

	@Override
	public String[][] stats() {
		return new String[][]{
				{ Messages.get( Plate.class, "stat_level" ), Messages.get( Plate.class, "value_level", kind.level ) },
				{ Messages.get( Plate.class, "stat_stuff" ), Messages.get( Plate.class, kind.stuff.name().toLowerCase( Locale.ENGLISH ) ) },
				{ Messages.get( Plate.class, "stat_left" ), Messages.get( Plate.class, "value_left", (int) Math.ceil( left ), kind.most ) } };
	}

	@Override
	public Image gridIcon() {
		int i = kind.ordinal();
		return new Image( Assets.Sprites.HEADGEAR_INV, i * 41 + 1, 1, 39, 39 );
	}

	@Override
	public boolean isUpgradable() { return false; }

	@Override
	public boolean isIdentified() { return true; }

	@Override
	public boolean isSimilar( Item item ) {
		return super.isSimilar( item ) && ((Helmet) item).kind == kind;
	}

	//--- wearing: it takes no time

	@Override
	public boolean isEquipped( Hero hero ) {
		return hero != null && hero.belongings.helmet == this;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.remove( AC_THROW );
		actions.add( isEquipped( hero ) ? AC_UNEQUIP : AC_EQUIP );
		return actions;
	}

	@Override
	public String defaultAction() { return null; }

	@Override
	public boolean keepsBagOpen( String action ) {
		return action.equals( AC_EQUIP ) || action.equals( AC_UNEQUIP );
	}

	@Override
	public String actionName( String action, Hero hero ) {
		if (action.equals( AC_EQUIP ) || action.equals( AC_UNEQUIP )) return Messages.get( Helmet.class, "ac_" + action.toLowerCase( Locale.ENGLISH ) );
		return super.actionName( action, hero );
	}

	@Override
	public void execute( Hero hero, String action ) {
		if (action.equals( AC_EQUIP )){
			Helmet old = hero.belongings.helmet;
			detachAll( hero.belongings.backpack );
			wear( hero, this );
			if (old != null && !old.collect( hero.belongings.backpack )) Dungeon.level.drop( old, hero.pos ).sprite.drop();
		} else if (action.equals( AC_UNEQUIP )){
			wear( hero, null );
			if (!collect( hero.belongings.backpack )) Dungeon.level.drop( this, hero.pos ).sprite.drop();
		} else {
			super.execute( hero, action );
		}
	}

	//sets what he has on his head (null: nothing); the helmets themselves are moved by the caller
	public static void wear( Hero hero, Helmet helmet ){
		hero.belongings.helmet = helmet;
		if (helmet != null){
			helmet.gridX = helmet.gridY = -1;
			helmet.gridRotated = false;
		}
		Sample.INSTANCE.play( Assets.Sounds.PICK_UP, 0.6f, helmet != null ? 0.95f : 1.05f ); //his own
		com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.updateAvatar();
		updateQuickslot();
		WndBag.refreshSoon();
	}

	@Override
	public void doDrop( Hero hero ) {
		if (isEquipped( hero )) wear( hero, null );
		super.doDrop( hero );
	}

	private static final String KIND = "kind", LEFT = "left";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( KIND, kind );
		bundle.put( LEFT, left );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		set( bundle.getEnum( KIND, Kind.class ) );
		left = bundle.getFloat( LEFT );
	}
}
