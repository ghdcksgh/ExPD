package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.Locale;

public class GunPart extends Item {

	public static final int MUZZLE = 0, SIGHT = 1, GRIP = 2, STOCK = 3, DEVICE = 4, HANDGUARD = 5, PISTOL = 6, DEVICE2 = 7, PLACES = 8;
	public static int sort( int place ){ return place == DEVICE2 ? DEVICE : place; }
	//as TestGun.places writes them
	public static final String LETTERS = "MSGKDHP";
	public static final float TIME = 2f;

	//climb and side: the recoil is so many times as large; ergo: added; hasty: times the wider circle of a shot in haste; circle: times the whole circle; sure: cells added;
	// noise: so many cells instead of the gun's (0: as it is); worth in bundles of notes. fits: any of these is among the gun's marks (TestGun.rig); "9P": both of them
	public enum Kind {
		//muzzles
		COMP9(      MUZZLE, "P",      .88f, 1, -3, 1, 1, 0, 0, 16 ),
		NOVESKE(    MUZZLE, "9S",      .90f, 1, -2, 1, 1, 0, 0, 18 ),
		HIDER9(     MUZZLE, "9 45",    .95f, 1,  0, 1, 1, 0, 0, 7 ),
		SF3P(       MUZZLE, "556 51",  .92f, .95f, 0, 1, 1, 0, 0, 14 ),
		DTK1(       MUZZLE, "545 39",  .86f, 1, -3, 1, 1, 0, 0, 13 ),
		REM_CHOKE(  MUZZLE, "12",      .95f, 1,  0, 1, .8f, 0, 0, 9 ),
		BRAKE51(    MUZZLE, "51 54",   .85f, .95f, -4, 1, 1, 0, 0, 18 ),
		OSPREY9(    MUZZLE, "9",       .92f, 1, -10, 1, 1, 0, 4, 62 ),
		OMEGA45(    MUZZLE, "9 45",    .95f, 1,  -7, 1, 1, 0, 4, 58 ),
		PBS4(       MUZZLE, "545",     .97f, 1, -12, 1, 1, 0, 4, 44 ),
		PBS1(       MUZZLE, "39",      .95f, 1, -10, 1, 1, 0, 5, 46 ),
		RC2(        MUZZLE, "556",     1, 1,    -9, 1, 1, 0, 4, 72 ),
		SDN6(       MUZZLE, "51 54",   .92f, 1, -14, 1, 1, 0, 5, 78 ),
		SALVO12(    MUZZLE, "12",      .87f, 1, -16, 1, 1, 0, 4, 70 ),
		//sights
		RMR(        SIGHT, "P",        1, 1,  0, .85f, 1, 0, 0, 24 ),
		PK06(       SIGHT, "S G R A",  1, 1,  0, .90f, 1, 0, 0, 12 ),
		ROMEO5(     SIGHT, "S G R A",  1, 1,  0, .84f, 1, 0, 0, 22 ),
		COMPM4(     SIGHT, "S G R A",  1, 1, -1, .80f, 1, 0, 0, 32 ),
		EOTECH(     SIGHT, "S G R A",  1, 1, -3, .72f, 1, 0, 0, 38 ),
		MONSTRUM2(  SIGHT, "S R A D",  1, 1, -2, 1, 1, 1, 0, 26 ),
		PRISM3(     SIGHT, "R A D",    1, 1, -3, 1.05f, 1, 2, 0, 34 ),
		ACOG4(      SIGHT, "R A D",    1, 1, -3, 1.15f, 1, 3, 0, 52 ),
		PSO1(       SIGHT, "side",     1, 1, -5, 1.2f, 1, 3, 0, 36 ),
		RAZOR6(     SIGHT, "R A D N",  1, 1, -6, 1, 1, 4, 0, 88 ),
		MARK4(      SIGHT, "D N",      1, 1, -7, 1.5f, 1, 6, 0, 82 ),
		NSPU(       SIGHT, "R A D N",  1, 1, -8, 1.1f, 1, 1, 0, 64 ),
		//grips
		RK1(        GRIP, "rail",      .88f, 1, -1, 1, 1, 0, 0, 14 ),
		GOLIAF(     GRIP, "rail",      .95f, .95f, 0, 1, 1, 0, 0, 6 ),
		BGV(        GRIP, "rail",      .92f, 1,  0, 1, 1, 0, 0, 11 ),
		AFG(        GRIP, "rail",      1, .85f,  2, 1, 1, 0, 0, 13 ),
		SE5(        GRIP, "rail",      .94f, .94f, 2, 1, 1, 0, 0, 15 ),
		SHIFT(      GRIP, "rail",      1, 1,     8, 1, 1, 0, 0, 24 ),
		//stocks: any other than its own; then those that come with a gun
		AKSFOLD(    STOCK, "ak",       1.1f, 1,  7, 1, 1, 0, 0, 12 ),
		CTR(        STOCK, "stock",    .88f, 1,  4, 1, 1, 0, 0, 28 ),
		UAS(        STOCK, "stock",    .92f, 1,  6, 1, 1, 0, 0, 24 ),
		SUPERCELL(  STOCK, "butt",     .93f, 1,  0, 1, 1, 0, 0, 9 ),
		ST_MP5(     STOCK, "mp5",      1, 1, 0, 1, 1, 0, 0, 8 ),
		ST_MP133(   STOCK, "mp133",    1, 1, 0, 1, 1, 0, 0, 5 ),
		ST_SKS(     STOCK, "sks",      1, 1, 0, 1, 1, 0, 0, 6 ),
		ST_M870(    STOCK, "m870",     1, 1, 0, 1, 1, 0, 0, 6 ),
		ST_AK74M(   STOCK, "ak74m",    1, 1, 0, 1, 1, 0, 0, 7 ),
		ST_AKM(     STOCK, "akm",      1, 1, 0, 1, 1, 0, 0, 5 ),
		ST_M4(      STOCK, "m4",       1, 1, 0, 1, 1, 0, 0, 9 ),
		ST_M1A(     STOCK, "m1a",      1, 1, 0, 1, 1, 0, 0, 9 ),
		ST_SVDS(    STOCK, "svds",     1, 1, 0, 1, 1, 0, 0, 9 ),
		ST_M700(    STOCK, "m700",     1, 1, 0, 1, 1, 0, 0, 9 ),
		//devices
		TBL(        DEVICE, "P S G R A D", 1, 1, 0, .90f, 1, 0, 0, 8 ),
		XC1(        DEVICE, "P",       1, 1, -1, 1, 1, 0, 0, 14 ),
		M600(       DEVICE, "S G R A D", 1, 1, -2, 1, 1, 0, 0, 20 ),
		BALDR(      DEVICE, "P S",     1, 1, -2, .90f, 1, 0, 0, 24 ),
		PEQ15(      DEVICE, "S G R A D", 1, 1, -1, .82f, 1, 0, 0, 36 ),
		X400(       DEVICE, "P S G R A D", 1, 1, -2, .88f, 1, 0, 0, 40 ),
		MK7(        DEVICE, "S G R A D", 1, 1, -6, 1, 1, 0, 0, 46 ),

		HYBRID46(   MUZZLE, "9 45 545 39 556 51 54", .94f, 1, -13, 1, 1, 0, 4, 66 ),
		VORTEX(     MUZZLE, "545 39 556 51 54", .97f, 1, 0, 1, 1, 0, 0, 12 ),
		HIDER12(    MUZZLE, "12",      .96f, 1,  0, 1, 1, 0, 0, 8 ),
		OKP7(       SIGHT, "S G R A",  1, 1,  0, .87f, 1, 0, 0, 16 ),
		KAC(        GRIP, "rail",      .96f, 1,  4, 1, 1, 0, 0, 8 ),
		PT1(        STOCK, "ak",       .90f, 1,  3, 1, 1, 0, 0, 24 ),
		MOE(        STOCK, "stock",    .93f, 1,  6, 1, 1, 0, 0, 18 ),
		SOPMOD(     STOCK, "stock",    .84f, 1,  1, 1, 1, 0, 0, 32 ),
		LIMBSAVER(  STOCK, "stock mp153", .88f, 1, -3, 1, 1, 0, 0, 13 ),
		GLR17(      STOCK, "glock",    .80f, .92f, -7, 1, 1, 0, 0, 20 ),
		KLESCH2U(   DEVICE, "S G R A D", 1, 1, -1, 1, 1, 0, 0, 13 ),
		RK3(        PISTOL, "ak",      1, 1,     5, 1, 1, 0, 0, 8 ),
		AGR47(      PISTOL, "ak",      1, .95f,  3, 1, 1, 0, 0, 7 ),
		MOEGRIP(    PISTOL, "ar",      1, 1,     5, 1, 1, 0, 0, 8 ),
		HOGUE(      PISTOL, "ar",      .96f, 1,  3, 1, 1, 0, 0, 9 ),
		STARK(      PISTOL, "ar",      1, 1,     7, 1, 1, 0, 0, 14 ),
		HANDALL(    PISTOL, "P",       .96f, 1,  3, 1, 1, 0, 0, 5 ),
		B10(        HANDGUARD, "akr",  1, 1,     2, 1, 1, 0, 0, 16 ),
		B30(        HANDGUARD, "akr",  .96f, .96f, 0, 1, 1, 0, 0, 30 ),
		MOEAK(      HANDGUARD, "akr",  1, 1,     7, 1, 1, 0, 0, 13 ),
		B11(        HANDGUARD, "aks74u", 1, 1,   2, 1, 1, 0, 0, 15 ),
		RIS(        HANDGUARD, "m4",   1, 1,     1, 1, 1, 0, 0, 15 ),
		RIS2(       HANDGUARD, "m4",   .97f, .94f, -1, 1, 1, 0, 0, 34 ),
		MOESL(      HANDGUARD, "m4",   1, 1,     7, 1, 1, 0, 0, 14 ),
		TL99(       HANDGUARD, "mp5",  1, 1,     2, 1, 1, 0, 0, 14 ),
		PMOE(       HANDGUARD, "m870", 1, 1,     6, 1, 1, 0, 0, 10 ),
		PR870(      HANDGUARD, "m870", 1, 1,     1, 1, 1, 0, 0, 12 ),
		SAG(        HANDGUARD, "svds", 1, 1,     2, 1, 1, 0, 0, 28 ),
		SAIGAR(     HANDGUARD, "saiga", 1, 1,    1, 1, 1, 0, 0, 18 ),
		//a whole new shell in place of the stock
		CH_SKS(     STOCK, "sks",      .90f, 1,  6, 1, 1, 0, 0, 26 ),
		CH_M1A(     STOCK, "m1a",      .88f, 1,  7, 1, 1, 0, 0, 44 ),
		CH_MOSIN(   STOCK, "mosin",    .86f, 1,  9, 1, 1, 0, 0, 36 ),
		CH_M700(    STOCK, "m700",     .92f, 1,  8, 1, 1, 0, 0, 58 );

		public final int place;
		private final String[] fits;
		public final float climb, side, hasty, circle;
		public final int ergo, sure, noise, worth;

		Kind( int place, String fits, float climb, float side, int ergo, float hasty, float circle, int sure, int noise, int worth ){
			this.place = place;
			this.fits = fits.split( " " );
			this.climb = climb;
			this.side = side;
			this.ergo = ergo;
			this.hasty = hasty;
			this.circle = circle;
			this.sure = sure;
			this.noise = noise;
			this.worth = worth;
		}

		public boolean suppressor(){ return noise > 0; }

		public boolean hider(){ return this == HIDER9 || this == SF3P || this == VORTEX || this == HIDER12; }
		public float flash(){ return suppressor() ? .12f : hider() ? .4f : 1f; }

		//comes with a gun
		public boolean standard(){ return name().startsWith( "ST_" ); }

		//cells wide in the bag
		public int cells(){ return PartArt.cells( this ); }

		//its name in the drawings (GunArt)
		String art(){ return this == HANDALL ? "pach" : name().toLowerCase( Locale.ENGLISH ); }

		public boolean chassis(){ return name().startsWith( "CH_" ); }
		//put over the end of the stock, which stays on
		public boolean pad(){ return this == SUPERCELL || this == LIMBSAVER; }
		//can the gun be folded with it (TestGun.canFold)
		public boolean folds(){ return this == AKSFOLD || this == PT1 || this == UAS || this == GLR17 || this == ST_AK74M || this == ST_SVDS || this == CH_M700; }

		//the places it makes on a gun that has none of its own there: a rail under it or at its side (GunPart.LETTERS)
		public String opens(){
			if (this == CH_MOSIN) return "P";
			if (this == CH_M700) return "PG";
			if (chassis()) return "PGD";
			return place != HANDGUARD ? "" : this == MOEAK || this == MOESL || this == PMOE ? "D" : "GD";
		}

		//how far it lights the dark (cells), and the half of its angle; 0: none
		public int light(){ return this == XC1 ? 7 : this == KLESCH2U ? 8 : this == M600 ? 10 : this == MK7 ? 13 : 0; }
		public float beam(){ return this == MK7 ? 26f : this == M600 ? 20f : 22f; }
		//so strong that whoever looks into it is dazzled, this near (Glare)
		public int glare(){ return this == MK7 ? 9 : 0; }
		public boolean laser(){ return this == TBL || this == PEQ15; }
		public boolean gone(){ return this == BALDR || this == X400; }

		public Scope scope(){
			switch (this){
				case MONSTRUM2: return Scope.TWO;
				case PRISM3:    return Scope.THREE;
				case ACOG4:     return Scope.FOUR;
				case PSO1:      return Scope.PSO;
				case RAZOR6:    return Scope.SIX;
				case MARK4: return Scope.TEN;
				case NSPU:      return Scope.NIGHT;
				default:        return null;
			}
		}
	}

	//through a sight that enlarges: how far he tells who is there, how far he sees that way at all, how wide its glass is (cells); at arm's length it is a hindrance: nearer than
	// `near` the circle is half as wide again
	public enum Scope {
		TWO(   2, 12, 18, 5f,   0 ),
		THREE( 3, 15, 21, 4.2f, 2 ),
		FOUR(  4, 18, 25, 3.6f, 3 ),
		PSO(   4, 19, 26, 3.4f, 3 ),
		SIX(   6, 23, 31, 3.2f, 0 ),
		TEN(  10, 31, 40, 2.6f, 5 ),
		NIGHT( 3, 11, 16, 3.5f, 2 );

		public final int power, tells, sees, near;
		public final float glass;

		Scope( int power, int tells, int sees, float glass, int near ){
			this.power = power;
			this.tells = tells;
			this.sees = sees;
			this.glass = glass;
			this.near = near;
		}
	}

	private Kind kind;

	public GunPart(){
		this( Kind.HIDER9 );
	}

	public GunPart( Kind kind ){
		set( kind );
	}

	private void set( Kind kind ){
		this.kind = kind;
		image = PartArt.small( kind );
	}

	public Kind kind(){ return kind; }

	//as the gun is now
	public boolean fits( TestGun gun ){ return gun != null && gun.hasPlace( kind.place ) && couldFit( gun ); }

	//with a handguard or a chassis that makes the place, too
	public boolean couldFit( TestGun gun ){
		if (gun == null || kind.gone() || !gun.hasPlace( kind.place ) && !gun.mayOpen( kind.place )) return false;
		ArrayList<String> marks = gun.marks();
		for (String f : kind.fits){
			if (f.equals( "rail" )) return true;
			if (marks.contains( f )) return true;
			//a calibre and the kind of gun together
			if (f.length() == 2 && Character.isDigit( f.charAt( 0 ) ) && Character.isLetter( f.charAt( 1 ) )
					&& marks.contains( f.substring( 0, 1 ) ) && marks.contains( f.substring( 1 ) )) return true;
		}
		return false;
	}

	@Override
	public boolean takesCells() { return true; }

	@Override
	public int gridW() { return kind.cells(); }

	@Override
	public int gridH() { return 1; }

	@Override
	public Image gridIcon() { return PartArt.icon( kind ); }

	@Override
	public int value() { return kind.worth; }

	@Override
	public ItemGrade grade() {
		return kind.worth >= 60 ? ItemGrade.values()[3] : kind.worth >= 30 ? ItemGrade.values()[2] : kind.worth >= 12 ? ItemGrade.values()[1] : ItemGrade.values()[0];
	}

	private static String key( Kind kind ){ return kind.name().toLowerCase( Locale.ENGLISH ); }

	@Override
	public String name() { return Messages.get( GunPart.class, key( kind ) ); }

	@Override
	public String desc() { return Messages.get( GunPart.class, key( kind ) + "_desc" ); }

	@Override
	public String kindName() { return kind.chassis() ? Messages.get( GunPart.class, "chassis" ) : Messages.get( GunPart.class, "place_" + kind.place ); }

	public static String placeName( int place ){ return Messages.get( GunPart.class, "place_" + sort( place ) ); }

	//its numbers in one line each
	public String told(){
		StringBuilder s = new StringBuilder( desc() );
		for (String[] l : stats()) s.append( "\n" ).append( l[0] ).append( "  " ).append( l[1] );
		return s.toString();
	}

	//onto a gun he wears, that in his hands first
	public static final String AC_FIT = "FIT";

	private TestGun gunFor(){
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero hero = com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;
		TestGun g = hero.belongings.gunInHand();
		if (g != null && g.refuses( this ) == null) return g;
		for (com.shatteredpixel.shatteredpixeldungeon.items.Item i : hero.belongings) if (i instanceof TestGun && i.isEquipped( hero ) && ((TestGun) i).refuses( this ) == null) return (TestGun) i;
		return null;
	}

	@Override
	public ArrayList<String> actions( com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero hero ){
		ArrayList<String> all = super.actions( hero );
		if (gunFor() != null) all.add( AC_FIT );
		return all;
	}

	@Override
	public boolean keepsBagOpen( String action ){ return action.equals( AC_FIT ) || super.keepsBagOpen( action ); }

	@Override
	public void execute( com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero hero, String action ){
		super.execute( hero, action );
		if (!action.equals( AC_FIT )) return;
		TestGun g = gunFor();
		if (g != null) g.fit( hero, this );
	}

	private static void line( ArrayList<String[]> all, String key, Object value ){
		all.add( new String[]{ Messages.get( GunPart.class, "stat_" + key ), String.valueOf( value ) } );
	}

	private static String share( float k ){
		int p = Math.round( (k - 1f) * 100 );
		return (p > 0 ? "+" : "") + p + "%";
	}

	private static TestGun[] guns;

	private String guns(){
		if (guns == null) guns = new TestGun[]{ new P365(), new Glock17(), new M9a3(), new M1911(), new Glock18(), new Mp5(), new Aks74u(), new Ak74m(), new Akm(), new M4a1(), new Mp133(), new M870(), new Mp153(), new Saiga12(),
				new Sks(), new M1a(), new Sr25(), new Svds(), new Mosin(), new M700(), new Sv98() };
		StringBuilder s = new StringBuilder();
		for (TestGun.Family f : TestGun.Family.values()){
			int all = 0, fit = 0;
			for (TestGun g : guns) if (g.family() == f){
				all++;
				if (couldFit( g )) fit++;
			}
			if (fit == 0) continue;
			if (fit == all && all > 1){
				if (s.length() > 0) s.append( ", " );
				s.append( Messages.get( GunPart.class, "all_of", f.title() ) );
			} else for (TestGun g : guns) if (g.family() == f && couldFit( g )){
				if (s.length() > 0) s.append( ", " );
				s.append( g.name() );
			}
		}
		return s.toString();
	}

	private static String cells( int n ){ return Messages.get( GunPart.class, "cells", n ); }

	@Override
	public String[][] stats() {
		ArrayList<String[]> all = new ArrayList<>();
		Scope s = kind.scope();
		if (s != null){
			line( all, "power", Messages.get( GunPart.class, "times", s.power ) );
			line( all, "tells", cells( s.tells ) );
		}
		if (kind.noise > 0) line( all, "noise", "-" + cells( kind.noise ) );
		//(how much farther off he is taken to be when he fires unseen: SoundCloud.roughShot)
		if (kind.hider() || kind.suppressor()) line( all, "hides", kind.suppressor() ? "+67%" : "+25%" );
		if (kind.climb != 1) line( all, "climb", share( kind.climb ) );
		if (kind.side != 1)  line( all, "side", share( kind.side ) );
		if (kind.ergo != 0)  line( all, "ergo", (kind.ergo > 0 ? "+" : "") + kind.ergo );
		if (kind.hasty != 1) line( all, "hasty", share( kind.hasty ) );
		if (kind.circle != 1) line( all, "circle", share( kind.circle ) );
		if (kind.sure > 0)   line( all, "sure", "+" + kind.sure );
		if (kind.light() > 0) line( all, "light", cells( kind.light() ) );
		if (kind.glare() > 0) line( all, "glare", cells( kind.glare() ) );
		if (!kind.opens().isEmpty()){
			StringBuilder o = new StringBuilder();
			for (char c : kind.opens().toCharArray()) o.append( o.length() > 0 ? ", " : "" ).append( placeName( LETTERS.indexOf( c ) ) );
			line( all, "opens", o );
		}
		line( all, "for", guns() );
		return all.toArray( new String[0][] );
	}

	@Override
	public boolean isUpgradable() { return false; }

	@Override
	public boolean isIdentified() { return true; }

	//read from a save as a light and a laser in one: it is the light now; on a gun with room for it the laser too (TestGun)
	boolean joined = false;

	private static final String KIND = "part_kind";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( KIND, kind.name() );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		try {
			//(the one that was only for trying the shadow of the eye: every magnified sight has it now)
			String k = bundle.getString( KIND );
			set( Kind.valueOf( k.equals( "MARK4X" ) ? "MARK4" : k ) );
			joined = kind.gone();
			if (joined) set( Kind.XC1 );
		} catch (IllegalArgumentException e){
			set( Kind.HIDER9 );
		}
	}
}
