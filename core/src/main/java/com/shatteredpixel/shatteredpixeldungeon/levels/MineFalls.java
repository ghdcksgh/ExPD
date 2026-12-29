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
package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Raid;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.CeilingBreaks;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroAction;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.BlindMole;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Overseer;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.MineArt.Thing;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.Visual;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;

import static com.shatteredpixel.shatteredpixeldungeon.levels.MineLayout.N;

public class MineFalls {

	//a fall is heard from this far, by moles from twice as far
	private static final int HEARD = 15;

	private static final int STANDS = 0, BREAKING = 1, FELL = 2;

	private final MineLevel level;
	private final MineLayout layout;
	//the cells under each cracked support
	private final ArrayList<int[]> supports = new ArrayList<>();
	//the two cells of wall its posts stand against
	private final ArrayList<int[]> posts = new ArrayList<>();
	private int[] state;
	//what is blocked by what came down
	private final boolean[] fallen = new boolean[N*N];
	private int count = 0;

	public MineFalls( MineLevel level ){
		this.level = level;
		layout = level.layout();
		for (int[] b : layout.beams) if (b[4] == 1){
			int[] u = MineLayout.under( b );
			int step = b[0] == 1 ? 1 : N;
			supports.add( u );
			posts.add( new int[]{ u[0] - step, u[u.length-1] + step } );
		}
		state = new int[supports.size()];
	}

	public boolean fallen( int cell ){
		return fallen[cell];
	}

	//is there a cracked support over this cell, or a post of one at this wall, that has not come down?
	public boolean cracked( int cell ){
		for (int i = 0; i < state.length; i++) if (state[i] != FELL && (under( i, cell ) || post( i, cell ))) return true;
		return false;
	}

	private boolean under( int i, int cell ){
		for (int c : supports.get( i )) if (c == cell) return true;
		return false;
	}

	private boolean post( int i, int wall ){
		return posts.get( i )[0] == wall || posts.get( i )[1] == wall;
	}

	private int standing( int cell ){
		for (int i = 0; i < state.length; i++) if (state[i] == STANDS && under( i, cell )) return i;
		return -1;
	}

	//cells where something is about to come down
	public ArrayList<Integer> warned(){
		ArrayList<Integer> w = new ArrayList<>();
		for (int i = 0; i < state.length; i++) if (state[i] == BREAKING) for (int c : supports.get( i )) if (!w.contains( c )) w.add( c );
		return w;
	}

	void block(){
		for (int c = 0; c < fallen.length; c++) if (fallen[c]) block( c );
	}

	private void block( int cell ){
		level.block( cell, true );
		level.losBlocking[cell] = true;
	}

	//--- cracked supports

	//a cell of the support the hero stands at or under, the nearest one; or -1
	public int inReach( Hero hero ){
		int best = -1;
		for (int i = 0; i < state.length; i++){
			if (state[i] != STANDS) continue;
			for (int c : supports.get( i )){
				if (c == hero.pos) return c;
				if (level.adjacent( c, hero.pos ) && level.heroFOV[c]
						&& (best == -1 || level.trueDistance( c, hero.pos ) < level.trueDistance( best, hero.pos ))) best = c;
			}
		}
		return best;
	}

	public boolean isPost( int wall ){
		return postOf( wall ) != -1;
	}

	private int postOf( int wall ){
		for (int i = 0; i < state.length; i++) if (state[i] == STANDS && post( i, wall )) return i;
		return -1;
	}

	//can it be struck there from here? The hero has to be at this very post, under the support or right beside it
	private boolean reaches( int i, int from, int wall ){
		if (!level.adjacent( from, wall )) return false;
		if (under( i, from )) return true;
		for (int c : supports.get( i )) if (level.adjacent( c, from ) && level.adjacent( c, wall )) return true;
		return false;
	}

	//what a tap on a post does. From further off the hero only walks up to it, so that a slip of the finger does not shut a
	// way for good
	public HeroAction onTap( Hero hero, int wall ){
		int i = postOf( wall );
		if (reaches( i, hero.pos, wall )) return new HeroAction.StrikeSupport( wall );

		PathFinder.buildDistanceMap( hero.pos, level.passable );
		int to = -1;
		for (int d : PathFinder.NEIGHBOURS8){
			int c = wall + d;
			if (!level.insideMap( c ) || !level.passable[c] || under( i, c ) || !reaches( i, c, wall ) || PathFinder.distance[c] == Integer.MAX_VALUE) continue;
			if (to == -1 || PathFinder.distance[c] < PathFinder.distance[to]) to = c;
		}
		if (to == -1) to = supports.get( i )[0];
		else GLog.i( Messages.get( this, "walk_up" ) );
		return new HeroAction.Move( to );
	}

	//at one of its posts, or from the button at the cell of it that is nearest
	public void strike( final Hero hero, final int at ){
		final int post = postOf( at ), cell = post == -1 ? at : supports.get( post )[posts.get( post )[0] == at ? 0 : supports.get( post ).length-1];
		if (standing( cell ) == -1) return;
		hero.busy();
		hero.sprite.attack( at, new Callback() {
			@Override
			public void call() {
				crack( cell, null );
				hero.spendAndNext( 1f );
			}
		} );
	}

	//something thrown landed here
	public static void thrown( int cell ){
		if (Dungeon.level instanceof MineLevel) ((MineLevel) Dungeon.level).falls().crack( cell, null );
	}

	//the overseer's pickaxe came down on these cells. True if it broke a support, which will hit the overseer, too
	public static boolean slammed( Overseer by, int[] cells ){
		if (!(Dungeon.level instanceof MineLevel)) return false;
		MineFalls f = ((MineLevel) Dungeon.level).falls();
		boolean broke = f.crack( by.pos, by );
		for (int c : cells) broke |= f.crack( c, by );
		return broke;
	}

	private boolean crack( int cell, Overseer by ){
		int i = standing( cell );
		if (i == -1) return false;
		state[i] = BREAKING;
		CeilingBreaks b = Buff.append( Dungeon.hero, CeilingBreaks.class, 1f );
		b.support = i;
		b.overseer = by == null ? 0 : by.id();
		Sample.INSTANCE.play( Assets.Sounds.HIT_CRUSH, 1f, 0.8f );
		if (level.heroFOV[cell]){
			GLog.w( Messages.get( this, "support_breaks" ) );
			Dungeon.hero.interrupt();
		}
		return true;
	}

	//is someone under this support?
	public boolean someoneUnder( int i ){
		if (i < 0 || i >= state.length) return false;
		for (int c : supports.get( i )) if (Actor.findChar( c ) != null) return true;
		return false;
	}

	//a monster has stepped on this cell
	void entered( int cell ){
		for (CeilingBreaks b : Dungeon.hero.buffs( CeilingBreaks.class )){
			if (b.waits() && b.support >= 0 && b.support < state.length && under( b.support, cell )) b.timeToNow();
		}
	}

	//a turn after it broke (CeilingBreaks)
	public void comeDown( int i, int overseer ){
		if (i < 0 || i >= state.length || state[i] != BREAKING) return;
		state[i] = FELL;
		int[] cells = supports.get( i );
		int mid = cells[cells.length/2];
		boolean seen = false;
		for (int c : cells) seen |= level.heroFOV[c];

		//it stands right at what it brought down
		Actor o = overseer == 0 ? null : Actor.findById( overseer );
		if (o instanceof Overseer && ((Overseer) o).isAlive() && !under( i, ((Overseer) o).pos ) && level.distance( ((Overseer) o).pos, mid ) <= 4){
			rocks( ((Overseer) o).pos );
			((Overseer) o).damage( Random.NormalIntRange( 18, 26 ), new Rocks() );
		}
		collapse( cells, 12, 18 );
		sound( mid, seen );
		if (!seen) GLog.w( Messages.get( this, "support_heard" ) );
	}

	private void sound( int cell, boolean seen ){
		float near = seen ? 1f : Math.max( 0.35f, 1f - level.distance( Dungeon.hero.pos, cell ) / 40f );
		Sample.INSTANCE.play( Assets.Sounds.ROCKS, near, 0.9f );
		if (near > 0.5f) PixelScene.shake( 2*near, 0.35f );
		call( cell );
	}

	//a bang here: whoever hears it comes to the side of it they are on
	void call( int cell ){
		for (Mob m : level.mobs.toArray( new Mob[0] )){
			if (!m.isAlive() || m.alignment != Char.Alignment.ENEMY || level.distance( m.pos, cell ) > HEARD * (m instanceof BlindMole ? 2 : 1)) continue;
			int to = -1;
			for (int d : PathFinder.NEIGHBOURS8){
				if (level.passable[cell + d] && (to == -1 || level.trueDistance( m.pos, cell + d ) < level.trueDistance( m.pos, to ))) to = cell + d;
			}
			m.beckon( to == -1 ? beside( cell, false ) : to );
		}
	}

	private void rocks( int cell ){
		if (cell >= N && level.heroFOV[cell] && Dungeon.hero.sprite != null && Dungeon.hero.sprite.parent != null){
			CellEmitter.get( cell - N ).start( Speck.factory( Speck.ROCK ), 0.07f, 8 );
		}
	}

	//rock fills these cells for good: it hurts and pushes out whoever is there
	private void collapse( int[] cells, int min, int max ){
		for (int c : cells){
			Char ch = Actor.findChar( c );
			if (ch != null) arrived( ch );
		}
		ArrayList<Char> hit = new ArrayList<>();
		for (int c : cells){
			if (fallen[c]) continue;
			for (Mob m : level.mobs) if (m.pos == c) hit.add( m );
			if (Dungeon.hero.pos == c) hit.add( Dungeon.hero );
			rocks( c );
			fallen[c] = true;
			count++;
			block( c );
		}
		for (int c : cells){
			Heap h = level.heaps.get( c );
			if (h == null) continue;
			int to = beside( c, false );
			ArrayList<Item> items = new ArrayList<>( h.items );
			h.destroy();
			for (Item i : items) level.drop( i, to );
		}
		for (Char ch : hit){
			int to = beside( ch.pos, ch == Dungeon.hero ? -1 : Dungeon.hero.pos, true );
			if (ch.sprite != null && ch.sprite.parent != null) Actor.add( new Pushing( ch, ch.pos, to ) );
			ch.pos = to;
			if (max > 0){
				if (ch == Dungeon.hero){
					GLog.n( Messages.get( this, "hit" ) );
					Dungeon.hero.interrupt();
				}
				ch.damage( Random.NormalIntRange( min, max ), new Rocks() );
				if (ch.isAlive()) level.occupyCell( ch );
			}
		}
		if (Dungeon.hero.sprite != null && Dungeon.hero.sprite.parent != null) Dungeon.observe();
	}

	//whoever is still on the way there is hit when they get there
	private static void arrived( Char ch ){
		if (ch.sprite == null || ch.sprite.parent == null) return;
		synchronized (ch.sprite){
			try {
				if (ch.sprite.isMoving) ch.sprite.wait( 500 );
			} catch (InterruptedException e){
				Thread.currentThread().interrupt();
			}
		}
	}

	//the nearest cell that is still free, looking through what has come down
	private int beside( int from, boolean noChar ){
		return beside( from, -1, noChar );
	}

	//of several that are as near, the one furthest from this cell: a pursuer is thrown back, not past the rocks
	private int beside( int from, int away, boolean noChar ){
		boolean[] through = level.passable.clone();
		for (int c = 0; c < fallen.length; c++) through[c] |= fallen[c];
		PathFinder.buildDistanceMap( from, through );
		int best = from, d = Integer.MAX_VALUE;
		for (int c = 0; c < through.length; c++){
			if (PathFinder.distance[c] == Integer.MAX_VALUE || PathFinder.distance[c] > d || !level.passable[c] || (noChar && Actor.findChar( c ) != null)) continue;
			if (PathFinder.distance[c] == d && (away == -1 || level.trueDistance( c, away ) <= level.trueDistance( best, away ))) continue;
			d = PathFinder.distance[c];
			best = c;
		}
		return best;
	}

	//the hero has just come down, or the game was loaded: what happened meanwhile
	void arrive(){
		for (int i = 0; i < state.length; i++){
			if (state[i] != BREAKING || coming( i )) continue;
			state[i] = FELL;
			collapse( supports.get( i ), 0, 0 );
		}
	}

	private static boolean coming( int i ){
		for (CeilingBreaks b : Dungeon.hero.buffs( CeilingBreaks.class )) if (b.support == i) return true;
		return false;
	}

	//what hit someone, for the record of the hero's death
	public static class Rocks implements Hero.Doom {
		@Override
		public void onDeath() {
			Dungeon.fail( Rocks.class );
			GLog.n( Messages.get( Rocks.class, "ondeath" ) );
		}
	}

	//--- what is drawn

	void addVisuals( Group g ){
		g.add( new Shadows() );
		g.add( new Rubble( false ) );
		g.add( new Strike() );
	}

	void addWallVisuals( Group g ){
		g.add( new Rubble( true ) );
		for (int i = 0; i < state.length; i++) g.add( new Beam( i ) );
	}

	//over everything else
	void addTopVisuals( Group g ){
		g.add( new Dust() );
	}

	public static class DustParticle extends PixelParticle {

		public static final Emitter.Factory FACTORY = new Emitter.Factory() {
			@Override
			public void emit( Emitter emitter, int index, float x, float y ) {
				((DustParticle) emitter.recycle( DustParticle.class )).reset( x, y );
			}
		};

		private static final int[] COLORS = { 0xB5A698, 0x8F8177, 0x6D6059 };

		public DustParticle(){
			super();
			acc.set( 0, 70 );
		}

		public void reset( float x, float y ){
			revive();
			this.x = x;
			this.y = y;
			speed.set( Random.Float( -3, 3 ), Random.Float( 4, 14 ) );
			color( COLORS[Random.Int( COLORS.length )] );
			size( Random.Int( 3 ) == 0 ? 2 : 1 );
			left = lifespan = 0.7f;
		}

		@Override
		public void update() {
			super.update();
			am = Math.min( 1, left / lifespan * 2 );
		}
	}

	//dust keeps trickling where something is about to come down
	private class Dust extends Group {
		private ArrayList<Integer> shown = new ArrayList<>();

		@Override
		public void update() {
			super.update();
			ArrayList<Integer> now = warned();
			if (now.equals( shown )) return;
			shown = now;
			for (Object o : members.toArray()) if (o instanceof Emitter) ((Emitter) o).on = false;
			for (int c : now){
				Emitter e = new Emitter();
				e.pos( c % N * 16 + 2, c / N * 16 - 12, 12, 4 );
				e.pour( DustParticle.FACTORY, 0.035f );
				add( e );
			}
		}
	}

	//and its shadow lies on the ground
	private class Shadows extends Group {
		private ArrayList<Integer> shown = new ArrayList<>();
		private final int[][] shape = { {3, 4, 10, 2}, {1, 6, 14, 5}, {3, 11, 10, 2} };

		@Override
		public void update() {
			super.update();
			ArrayList<Integer> now = warned();
			if (now.equals( shown )) return;
			shown = now;
			for (Object o : members.toArray()) ((Gizmo) o).killAndErase();
			clear();
			for (int c : now) for (int[] r : shape){
				ColorBlock b = new ColorBlock( r[2], r[3], 0x70140E14 );
				b.x = c % N * 16 + r[0];
				b.y = c / N * 16 + r[1];
				add( b );
			}
		}
	}

	private class Beam extends Group {
		private static final int SLICE = 2;

		private final int i;
		private final boolean wide; //seen from the front: the crossbeam runs left to right
		private final ArrayList<Image> parts = new ArrayList<>();
		private final float x, y;
		private final int w, h;
		//seconds since it broke
		private float since;

		Beam( int i ){
			this.i = i;
			since = state[i] == BREAKING ? 1 : 0;
			int[] c = supports.get( i );
			wide = c.length > 1 ? c[1] - c[0] == 1 : !layout.open( c[0] % N - 1, c[0] / N );
			Image whole = MineArt.cracked( layout, i );
			x = whole.x;
			y = whole.y;
			w = (int) whole.width;
			h = (int) whole.height;
			for (int at = 0; at < (wide ? w : h); at += SLICE){
				Image p = MineArt.cracked( layout, i );
				if (wide) p.frame( at, 0, Math.min( SLICE, w-at ), h );
				else p.frame( 0, at, w, Math.min( SLICE, h-at ) );
				parts.add( p );
				add( p );
			}
			show();
		}

		//how far this part hangs down: most in the middle, where it snapped
		private int sag( int at ){
			float drop = since < 0.12f ? since/0.12f : since < 0.24f ? 1 - 0.35f*(float) Math.sin( (since-0.12f)/0.12f*Math.PI ) : 1;
			if (!wide) return Math.round( 2*drop );
			float u = (at + SLICE/2f)/w, mid = 1 - Math.abs( 2*u - 1 );
			return Math.round( 6*drop*mid );
		}

		private void show(){
			for (int k = 0; k < parts.size(); k++){
				Image p = parts.get( k );
				p.visible = state[i] != FELL;
				p.x = wide ? x + k*SLICE : x;
				p.y = (wide ? y : y + k*SLICE) + (state[i] == BREAKING ? sag( k*SLICE ) : 0);
			}
		}

		@Override
		public void update() {
			super.update();
			if (state[i] == BREAKING) since += Game.elapsed;
			show();
		}
	}

	//what came down: its top hides whoever is behind it
	private class Rubble extends Group {
		private final boolean upper;
		private int shown = -1;

		Rubble( boolean upper ){
			this.upper = upper;
			show();
		}

		private void show(){
			if (shown == count) return;
			shown = count;
			for (Object o : members.toArray()) ((Gizmo) o).killAndErase();
			clear();
			if (!upper) for (int c = 0; c < fallen.length; c++) if (fallen[c]){
				ColorBlock dark = new ColorBlock( 16, 16, 0x99140E14 );
				dark.x = c % N * 16;
				dark.y = c / N * 16;
				add( dark );
			}
			for (int c = 0; c < fallen.length; c++){
				if (!fallen[c]) continue;
				int x = c % N, y = c / N;
				Thing t = look( c );
				Image i = t.image();
				i.x = x*16 - 1;
				i.y = y*16 - 8;
				i.brightness( MineArt.brightness( layout, x*16 + 8, y*16 + 10 ) );
				if (upper) i.frame( t.sx, t.sy, t.w, 8 );
				add( i );
			}
		}

		@Override
		public void update() {
			super.update();
			show();
		}
	}

	private static final Thing[] LOOKS = { Thing.FALLEN_A, Thing.FALLEN_B, Thing.FALLEN_C };

	public static Thing look( int cell ){
		return LOOKS[(int) (MineLayout.hash( cell % N, cell / N, 130 )*3)];
	}

	//the button for breaking a support, on screen while the hero stands at one. It may take the place of another button,
	// which comes back afterwards
	private class Strike extends Gizmo implements ActionIndicator.Action {
		private ActionIndicator.Action before;

		@Override
		public void update() {
			super.update();
			boolean near = Dungeon.hero != null && Dungeon.hero.isAlive() && Dungeon.level == level && inReach( Dungeon.hero ) != -1;
			if (near && ActionIndicator.action != this){
				before = ActionIndicator.action;
				ActionIndicator.setAction( this );
			} else if (!near && ActionIndicator.action == this){
				giveBack();
			}
		}

		private void giveBack(){
			ActionIndicator.clearAction( this );
			if (before instanceof Buff && Dungeon.hero != null && Dungeon.hero.buffs().contains( before )) ActionIndicator.setAction( before );
			before = null;
		}

		@Override
		public void destroy() {
			super.destroy();
			if (ActionIndicator.action == this) giveBack();
		}

		@Override
		public String actionName() {
			return Messages.get( MineFalls.class, "strike" );
		}

		@Override
		public Visual primaryVisual() {
			return Thing.STRIKE.image();
		}

		@Override
		public int indicatorColor() {
			return 0x8A5A3A;
		}

		@Override
		public void doAction() {
			int c = inReach( Dungeon.hero );
			if (c != -1) strike( Dungeon.hero, c );
		}
	}

	//--- saving

	private static final String STATE = "mine_supports", FALLEN = "mine_fallen";

	void store( Bundle b ){
		b.put( STATE, state );
		b.put( FALLEN, fallen );
	}

	void restore( Bundle b ){
		if (!b.contains( STATE )) return;
		int[] s = b.getIntArray( STATE );
		if (s.length == state.length) state = s;
		boolean[] f = b.getBooleanArray( FALLEN );
		for (int c = 0; c < f.length; c++) if (f[c]){
			fallen[c] = true;
			count++;
		}
	}
}
