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
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.SoundCloud;
import com.shatteredpixel.shatteredpixeldungeon.actors.Tactics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GunnerDummy;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;

//Extract Pixel Dungeon: TEMPORARY draws the angle rules (Tactics) on the floor of the shooting range, under the
// characters: the watched fan as faintly lit cells (enemies' in red), a short bright bar on each side of the hero's cell he leans
// out of, and a yellow one on each side with low cover. It also fires the watching shot once the hero has his turn.
public class TacticsOverlay extends Dots {

	private static final int ASKED = 0xFFF2F2EC, GUARDED = 0xFFF0B93C, LEAN = 0xFF66DDCC, ENEMY_FAN = 0xFFFF4444, COVER = 0xFFFFDD44,
			BLAST_NEAR = 0xFFFF4444, BLAST_FAR = 0xFFFFAA44, GRENADE = 0xFF557744;

	private String drawn = "";
	//what is drawn over the fog (the sound clouds), redrawn with the rest
	private final java.util.ArrayList<com.watabou.noosa.Visual> overFog = new java.util.ArrayList<>();

	@Override
	public void update() {
		super.update();
		Hero hero = Dungeon.hero;
		if (hero == null || Dungeon.level == null) return;

		//an enemy stepped into the watched fan: as soon as the hero has his turn, he shoots it by himself
		if (Tactics.shotAt != null && hero.ready){
			TestGun gun = Tactics.shotGun;
			if (Tactics.shotAt.isAlive() && gun.loaded() > 0){
				new RecoilAim( gun ).autoFire( Tactics.shotAt, Math.min( gun.watchRounds(), gun.loaded() ) );
			} else {
				if (Tactics.shotAt.isAlive()) gun.dryClick( hero );
				Tactics.stopWatch();
			}
			Tactics.shotAt = null;
			Tactics.shotGun = null;
		}

		//the floor only changes when time moves on, the hero moves or the watch starts or stops
		String now = Tactics.watching() + "/" + hero.pos + "/" + Actor.now() + "/" + Tactics.version + "/" + SPDSettings.coverMarks();
		if (TestGun.asksWatch()){
			float[] to = Tactics.wouldWatch();
			now += "/" + Math.round( to[0] * 50 ) + "/" + Math.round( to[1] * 50 );
		}
		if (now.equals( drawn )) return;
		drawn = now;
		show( hero );
	}

	private void show( Hero hero ){
		clear();
		int w = Dungeon.level.width();
		int S = DungeonTilemap.SIZE;

		//sound clouds: where an unseen enemy could be, over the cells the hero does not see, fading as they grow old.
		// Those cells are under the fog (dark, or black if never seen), so these are drawn over the fog instead
		for (com.watabou.noosa.Visual b : overFog) b.killAndErase();
		overFog.clear();
		for (SoundCloud.Cloud c : SoundCloud.live().toArray( new SoundCloud.Cloud[0] )){
			float alpha = 0.4f * (1f - c.age() / SoundCloud.LIFE) + 0.1f;
			//(clearer with a better headset)
			com.shatteredpixel.shatteredpixeldungeon.items.guns.TestHeadset.Kind on = com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Headset.of( hero );
			if (on != null) alpha *= on == com.shatteredpixel.shatteredpixeldungeon.items.guns.TestHeadset.Kind.OWL ? 1.15f : on.tier >= com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Headset.GOOD ? 1f : 0.8f;
			for (int cell = 0; cell < Dungeon.level.length(); cell++){
				if (Dungeon.level.heroFOV[cell] || Dungeon.level.losBlocking[cell] || !c.holds( cell )) continue;
				ColorBlock b = new ColorBlock( S - 4, S - 4, SoundCloud.color( c ) );
				b.x = (cell % w) * S + 2;
				b.y = (cell / w) * S + 2;
				b.alpha( alpha );
				overFog.add( b );
				GameScene.effectOverFog( b );
			}
		}

		if (TestGun.asksWatch()){
			float[] to = Tactics.wouldWatch();
			guarded( hero, to[0], to[1], ASKED, 0.75f );
		} else if (Tactics.watching()) guarded( hero, Tactics.watchX(), Tactics.watchY(), GUARDED, 1f );

		//grenades burning: the cells they will blow up (red hard, orange a little), the grenade, and a white pip
		// for each turn left
		for (GrenadeFuse fuse : GrenadeFuse.lit.toArray( new GrenadeFuse[0] )){
			for (int cell = 0; cell < Dungeon.level.length(); cell++){
				int hit = GrenadeAim.blast( fuse.cell, cell );
				if (hit == 0) continue;
				block( (cell % w) * S + 1, (cell / w) * S + 1, S - 2, S - 2, hit == 2 ? BLAST_NEAR : BLAST_FAR,
						hit == 2 ? 0.3f : 0.15f );
			}
			float gx = (fuse.cell % w) * S + S / 2f, gy = (fuse.cell / w) * S + S / 2f;
			block( gx - 3, gy - 3, 6, 6, 0xFF000000, 0.6f );
			block( gx - 2, gy - 2, 4, 4, GRENADE, 1f );
			int left = fuse.turnsLeft();
			for (int i = 0; i < left; i++){
				float px = gx - (left - 1) * 2.5f + i * 5;
				block( px - 1.5f, gy - 8.5f, 3, 3, 0xFF000000, 0.6f );
				block( px - 1, gy - 8, 2, 2, 0xFFFFFFFF, 1f );
			}
		}

		for (int n : com.watabou.utils.PathFinder.NEIGHBOURS8){
			int cell = hero.pos + n;
			if (Dungeon.level.passable[cell] && Tactics.deadly( cell )) aimedAt( cell );
		}

		//where one still takes him to be: himself, faintly
		for (Image i : ghosts) i.killAndErase();
		ghosts.clear();
		java.util.HashSet<Integer> at = new java.util.HashSet<>();
		for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )){
			if (!(mob instanceof GunnerDummy)) continue;
			int cell = ((GunnerDummy) mob).lastSeenAt();
			if (cell == -1 || cell == hero.pos || !at.add( cell )) continue;
			Image i = new Image( hero.heroClass.spritesheet(), 0, 0, 12, 15 );
			i.x = (cell % w) * S + (S - 12) / 2f;
			i.y = (cell / w) * S + S - 15;
			i.flipHorizontal = hero.sprite != null && hero.sprite.flipHorizontal;
			i.frame( i.frame() );
			i.alpha( 0.3f );
			ghosts.add( i );
			GameScene.effect( i );
		}

		for (com.watabou.noosa.Visual v : shields) v.killAndErase();
		shields.clear();
		if (com.shatteredpixel.shatteredpixeldungeon.levels.Trial.shields()) shields( hero );
		if (com.shatteredpixel.shatteredpixeldungeon.levels.Trial.corners()) corners( hero );

		//the rest is about cover: only if it is on in the settings
		if (!SPDSettings.coverMarks()) return;

		//an enemy leaning out at a corner, the hero in the strip it looks down (Tactics.leanSees, he sees it whole): a
		// short red bar on the side it leans out of
		for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )){
			if (!(mob instanceof GunnerDummy)) continue;
			GunnerDummy g = (GunnerDummy) mob;
			if (!Tactics.leanSees( g, hero.pos ) || g.sprite == null) continue;
			int[] ls = g.leanSeen( hero.pos );
			int dx = ls[0] % w - g.pos % w, dy = ls[0] / w - g.pos / w;
			float cx = (g.pos % w) * S + S / 2f + dx * (S / 2f - 1);
			float cy = (g.pos / w) * S + S / 2f + dy * (S / 2f - 1);
			float bw = dx != 0 ? 2 : 10, bh = dx != 0 ? 10 : 2;
			block( cx - bw / 2, cy - bh / 2, bw, bh, ENEMY_FAN, 0.95f );
		}

		//an enemy behind low cover from where he stands: the yellow mark on the side of it that hides it
		for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )){
			if (mob.alignment != Char.Alignment.ENEMY || !Dungeon.level.heroFOV[mob.pos]) continue;
			int by = Tactics.coverBefore( hero.pos, mob.pos );
			if (by >= 0) coverMark( mob.pos, by );
		}

		//low cover in any of the eight cells round the hero (Tactics.behindCover): a short yellow bar on that side, or a
		// small square at that corner
		if (!com.shatteredpixel.shatteredpixeldungeon.levels.Trial.shields()) for (int side : com.watabou.utils.PathFinder.NEIGHBOURS8){
			if (Tactics.lowCover( hero.pos + side )) coverMark( hero.pos, hero.pos + side );
		}

		float in = Dungeon.level.doorway( hero.pos ) ? 4 : 1;
		for (int lean : Tactics.leanCells( hero.pos )){
			int dx = lean % w - hero.pos % w, dy = lean / w - hero.pos / w;
			float cx = (hero.pos % w) * S + S / 2f + dx * (S / 2f - in);
			float cy = (hero.pos / w) * S + S / 2f + dy * (S / 2f - 1);
			float bw = dx != 0 ? 2 : 10, bh = dx != 0 ? 10 : 2;
			block( cx - bw / 2, cy - bh / 2, bw, bh, LEAN, 0.95f );
		}
	}

	private final java.util.ArrayList<com.watabou.noosa.Visual> shields = new java.util.ArrayList<>();
	private static final int[] SHIELD = { 7, 7, 7, 7, 5, 3, 1 };

	private void shields( Hero hero ){
		int w = Dungeon.level.width(), S = DungeonTilemap.SIZE;
		boolean beside = false;
		for (int n : com.watabou.utils.PathFinder.NEIGHBOURS8) if (Tactics.lowCover( hero.pos + n )) beside = true;
		if (!beside) return;
		java.util.HashSet<Integer> done = new java.util.HashSet<>();
		for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )){
			if (!(mob instanceof GunnerDummy) || !mob.isAlive() || !Dungeon.level.heroFOV[mob.pos] || Tactics.exposedTo( hero.pos, mob.pos ) != 2) continue;
			int by = Tactics.coverBefore( mob.pos, hero.pos );
			if (by >= 0){
				if (done.add( by )) shield( (by % w) * S + S / 2f, (by / w) * S + 4, 0xFFF2F2EC );
			} else {
				float dx = mob.pos % w - hero.pos % w, dy = mob.pos / w - hero.pos / w, d = (float)Math.hypot( dx, dy );
				if (done.add( -1 - Math.round( (float)Math.toDegrees( Math.atan2( dy, dx ) ) / 30 ) - 20 )) shield( (hero.pos % w) * S + S / 2f + dx / d * 13, (hero.pos / w) * S + S / 2f + dy / d * (dy < 0 ? 19 : 13), 0xFFE84A3C );
			}
		}
	}

	//a white shield on each corner that hides a good part of him from an enemy he sees (Tactics.hidden)
	private static final float HIDES = 0.3f;

	private void corners( Hero hero ){
		int w = Dungeon.level.width(), S = DungeonTilemap.SIZE;
		java.util.HashSet<Integer> done = new java.util.HashSet<>();
		for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )){
			if (!(mob instanceof GunnerDummy) || !mob.isAlive() || !Dungeon.level.heroFOV[mob.pos] || Tactics.exposedTo( hero.pos, mob.pos ) != 2) continue;
			if (Tactics.cornerStops( mob.pos, hero.pos ) < HIDES) continue;
			int by = Tactics.hiddenBy;
			if (by >= 0 && done.add( by )) shield( (by % w) * S + S / 2f, (by / w) * S + S / 2f, 0xFFF2F2EC );
		}
	}

	private void shield( float x, float y, int color ){
		x = Math.round( x );
		y = Math.round( y );
		for (int pass = 0; pass < 2; pass++) for (int i = 0; i < SHIELD.length; i++){
			int wide = SHIELD[i] + (pass == 0 ? 2 : 0);
			ColorBlock b = new ColorBlock( wide, pass == 0 ? 3 : 1, pass == 0 ? 0xFF1A1A1E : color );
			b.x = x - wide / 2f;
			b.y = y - 4 + i - (pass == 0 ? 1 : 0);
			shields.add( b );
			GameScene.effect( b );
		}
	}

	private final java.util.ArrayList<Image> ghosts = new java.util.ArrayList<>();

	private void guarded( Hero hero, float wx, float wy, int color, float alpha ){
		int w = Dungeon.level.width(), S = DungeonTilemap.SIZE, far = Tactics.watchRange( hero.belongings.gunInHand() ), hx = hero.pos % w, hy = hero.pos / w;
		for (int y = Math.max( 0, hy - far ); y <= Math.min( Dungeon.level.height() - 1, hy + far ); y++){
			for (int x = Math.max( 0, hx - far ); x <= Math.min( w - 1, hx + far ); x++){
				if (!Tactics.inFan( x + y * w, hero.pos, wx, wy, far )) continue;
				int l = x * S + 1, t = y * S + 1, e = S - 2;
				block( l, t, e, e, color, 0.13f * alpha );
				for (int i = 0; i < 4; i++){
					int cx = i % 2 == 0 ? l : l + e - 3, cy = i < 2 ? t : t + e - 1;
					block( cx, cy, 3, 1, color, 0.6f * alpha );
					block( i % 2 == 0 ? l : l + e - 1, i < 2 ? t + 1 : t + e - 3, 1, 2, color, 0.6f * alpha );
				}
			}
		}
	}

	private static final String[] SIGHT = {
			"....#....",
			"..##.##..",
			".#.....#.",
			".#.....#.",
			"#...#...#",
			".#.....#.",
			".#.....#.",
			"..##.##..",
			"....#...." };

	private void aimedAt( int cell ){
		int w = Dungeon.level.width(), S = DungeonTilemap.SIZE;
		float x = (cell % w) * S + 3, y = (cell / w) * S + 4;
		for (int pass = 0; pass < 2; pass++) for (int j = 0; j < SIGHT.length; j++) for (int i = 0; i < SIGHT[j].length(); i++)
			if (SIGHT[j].charAt( i ) == '#') block( x + i + (pass == 0 ? 1 : 0), y + j + (pass == 0 ? 1 : 0), 1, 1, pass == 0 ? 0xFF14141A : ENEMY_FAN, pass == 0 ? 0.5f : 1f );
	}

	//someone at pos, the low cover beside him: a short bar on that side of his cell, or a small square at that corner
	private void coverMark( int pos, int by ){
		int w = Dungeon.level.width(), S = DungeonTilemap.SIZE;
		int dx = by % w - pos % w, dy = by / w - pos / w;
		float cx = (pos % w) * S + S / 2f + dx * (S / 2f - 1);
		float cy = (pos / w) * S + S / 2f + dy * (S / 2f - 1);
		boolean corner = dx != 0 && dy != 0;
		float bw = corner ? 3 : dx != 0 ? 2 : 10, bh = corner ? 3 : dx != 0 ? 10 : 2;
		block( cx - bw / 2, cy - bh / 2, bw, bh, COVER, 0.95f );
	}

}
