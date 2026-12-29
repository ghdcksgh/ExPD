package com.shatteredpixel.shatteredpixeldungeon.items.gear;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

import java.util.Locale;

public class Plate extends Item {

	//what it is made of: how fast it wears down, and how much of a stopped round's harm still comes through
	public enum Stuff {
		CLOTH( 0.1875f, 0.33f ), PLASTIC( 0.3375f, 0.26f ), COMPOSITE( 0.375f, 0.20f ), TITANIUM( 0.4125f, 0.14f ), ALUMINIUM( 0.45f, 0.27f ), STEEL( 0.525f, 0.18f ), CERAMIC( 0.60f, 0.30f );

		public final float wears, blunt;

		Stuff( float wears, float blunt ){
			this.wears = wears;
			this.blunt = blunt;
		}
	}

	public enum Kind {
		REPLICA( 1, Stuff.PLASTIC, 90, 4 ),
		HAND_CUT( 2, Stuff.STEEL, 40, 4 ),
		LUMIS_A2( 2, Stuff.ALUMINIUM, 40, 7 ),
		WHISPER_P3( 3, Stuff.PLASTIC, 35, 13 ),
		ORCA_T3( 3, Stuff.TITANIUM, 50, 13 ),
		OLDFORGE_S3( 3, Stuff.STEEL, 45, 12 ),
		NORDIC_P4( 4, Stuff.PLASTIC, 40, 19 ),
		HELIX_T4( 4, Stuff.TITANIUM, 55, 22 ),
		BRONCO_S4( 4, Stuff.STEEL, 45, 16 ),
		WHITECAP_C5( 5, Stuff.CERAMIC, 50, 37 ),
		LATTICE_H5( 5, Stuff.COMPOSITE, 55, 37 ),
		KABAL_S5( 5, Stuff.STEEL, 60, 33 ),
		OBELISK_C6( 6, Stuff.CERAMIC, 55, 72 ),
		BULWARK_S6( 6, Stuff.STEEL, 50, 53 ),
		SCARAB_H6( 6, Stuff.COMPOSITE, 60, 68 ),
		//(later, so that the pictures of the others stay where they are: Tarkov's class 1 has no plate of its own, a soft pad under a vest)
		LIGHTPAD_N1( 1, Stuff.CLOTH, 30, 5 );

		public final int level;
		public final Stuff stuff;
		public final int most;
		private final int worth;

		Kind( int level, Stuff stuff, int most, int worth ){
			this.level = level;
			this.stuff = stuff;
			this.most = most;
			this.worth = worth;
		}
	}

	//the rarer the higher its class (the same colours as everything else)
	static ItemGrade gradeOf( int level ){
		return level <= 1 ? ItemGrade.JANHAE : level == 2 ? ItemGrade.JANHEUN : level <= 4 ? ItemGrade.JANYEONG : ItemGrade.JANGWANG;
	}

	private Kind kind;
	private float left; //what is left of it, up to kind.most

	public Plate() {
		this( Kind.REPLICA );
	}

	public Plate( Kind kind ) {
		set( kind );
		left = kind.most;
	}

	private void set( Kind kind ){
		this.kind = kind;
		image = kind == Kind.LIGHTPAD_N1 ? ItemSpriteSheet.SOFT_PLATE : ItemSpriteSheet.PLATES + kind.ordinal();
	}

	public Kind kind() { return kind; }

	public float left() { return left; }

	public Plate left( float left ){
		this.left = Math.max( 0, Math.min( kind.most, left ) );
		return this;
	}

	@Override
	public int gridW() { return 2; }

	@Override
	public int gridH() { return 2; }

	@Override
	public ItemGrade grade() { return gradeOf( kind.level ); }

	//a worn one is worth less
	@Override
	public int value() { return Math.max( 1, Math.round( kind.worth * (0.4f + 0.6f * left / kind.most) ) ); }

	//the pips in its cell: how much of it is left
	@Override
	public int fillLevel() { return pips( left, kind.most ); }

	@Override
	public String status() { return Messages.get( Plate.class, "value_left", (int) Math.ceil( left ), kind.most ); }

	static int pips( float left, int most ){
		return left < 0.5f ? 0 : left < most * 0.34f ? 1 : left < most * 0.67f ? 2 : 3;
	}

	private String key() { return kind.name().toLowerCase( Locale.ENGLISH ); }

	@Override
	public String name() { return Messages.get( Plate.class, key() ); }

	@Override
	public String desc() { return Messages.get( Plate.class, key() + "_desc" ); }

	@Override
	public String kindName() { return Messages.get( Plate.class, "kind" ); }

	@Override
	public String[][] stats() {
		return new String[][]{
				{ Messages.get( Plate.class, "stat_level" ), Messages.get( Plate.class, "value_level", kind.level ) },
				{ Messages.get( Plate.class, "stat_stuff" ), Messages.get( Plate.class, kind.stuff.name().toLowerCase( Locale.ENGLISH ) ) },
				{ Messages.get( Plate.class, "stat_left" ), Messages.get( Plate.class, "value_left", (int) Math.ceil( left ), kind.most ) } };
	}

	@Override
	public Image gridIcon() {
		if (kind == Kind.LIGHTPAD_N1) return new Image( Assets.Sprites.HEADGEAR_INV, 6 * 41 + 1, 42, 39, 39 );
		int i = kind.ordinal();
		return new Image( Assets.Sprites.ARMOR_INV, i % 9 * 41 + 1, 166 + i / 9 * 41 + 1, 39, 39 );
	}

	@Override
	public boolean isUpgradable() { return false; }

	@Override
	public boolean isIdentified() { return true; }

	@Override
	public boolean isSimilar( Item item ) {
		return super.isSimilar( item ) && ((Plate) item).kind == kind;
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
