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

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.LightBirds;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.items.LootChest;
import com.shatteredpixel.shatteredpixeldungeon.items.Silver;
import com.shatteredpixel.shatteredpixeldungeon.items.food.PreservedFood;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.Bone;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.Cloth;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.EmptyVial;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.Fang;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.Feather;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.HerbBundle;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.IronIngot;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.IronOre;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.Leather;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.Nail;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.Plank;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.RopeCoil;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.StoneBrick;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.Timber;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.Runestone;
import com.shatteredpixel.shatteredpixeldungeon.items.valuables.BrassCup;
import com.shatteredpixel.shatteredpixeldungeon.items.valuables.PorcelainVase;
import com.shatteredpixel.shatteredpixeldungeon.items.valuables.RawCrystal;
import com.shatteredpixel.shatteredpixeldungeon.items.valuables.SilverSpoon;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.HashMap;

class LooseItems {

	static final int LEAST = 6, MOST = 10;
	private static final int PER_PLACE = 2; //in one room
	private static final int APART = 2;     //cells between two of them
	private static final int LEFT_IN = 2;   //a chest keeps at least this many things

	//what kind of place it is, as bits: a thing lies only where one of its own fits
	static final int HOME = 1, KITCHEN = 2, WORK = 4, RUIN = 8, MINE = 16;

	private static int belongs( Item i ){
		if (i instanceof Nail)       return WORK | RUIN | MINE;
		if (i instanceof Feather)    return HOME | RUIN;
		if (i instanceof HerbBundle) return KITCHEN | RUIN;
		if (i instanceof EmptyVial)  return HOME | KITCHEN;
		if (i instanceof Plank)      return WORK | RUIN | MINE;
		if (i instanceof Timber)     return WORK | RUIN | MINE;
		if (i instanceof RopeCoil)   return WORK | MINE;
		if (i instanceof Cloth)      return HOME;
		if (i instanceof StoneBrick) return WORK | RUIN | MINE;
		if (i instanceof Bone)       return KITCHEN | RUIN | MINE;
		if (i instanceof IronOre)    return WORK | MINE;
		if (i instanceof Fang)       return RUIN;
		if (i instanceof Leather)    return HOME | WORK;
		if (i instanceof IronIngot)  return WORK | MINE;
		if (i instanceof BrassCup)      return HOME | KITCHEN;
		if (i instanceof PorcelainVase) return HOME;
		if (i instanceof SilverSpoon)   return HOME | KITCHEN;
		if (i instanceof RawCrystal)    return WORK | MINE;
		if (i instanceof PreservedFood) return KITCHEN | MINE;
		if (i instanceof Potion)     return HOME | KITCHEN;
		if (i instanceof Scroll)     return HOME;
		if (i instanceof Runestone)  return HOME | RUIN | MINE;
		if (i instanceof Plant.Seed) return KITCHEN | RUIN;
		if (i instanceof Silver)     return HOME | WORK | RUIN | MINE;
		return 0;
	}

	//a cell something may lie on, what kind of place it is in, and which one
	static class Spot {
		final int cell, kind, place;
		Spot( int cell, int kind, int place ){
			this.cell = cell;
			this.kind = kind;
			this.place = place;
		}
	}

	//can the hero walk there, is it out of the way, and is there a wall or a piece of furniture beside it?
	// Expects PathFinder's distances from the entrance
	private static boolean good( Level l, int c ){
		if (!l.insideMap( c ) || !l.passable[c] || PathFinder.distance[c] == Integer.MAX_VALUE) return false;
		if (PathFinder.distance[c] < 4) return false;
		int t = l.map[c];
		if (t == Terrain.DOOR || t == Terrain.OPEN_DOOR || t == Terrain.WATER || t == Terrain.HIGH_GRASS
				|| t == Terrain.FURROWED_GRASS || l.pit[c] || l.heaps.get( c ) != null || l.traps.get( c ) != null) return false;
		//not Level.getTransition: while a floor is being made, Dungeon.level is not this one yet
		Point at = l.cellToPoint( c );
		for (LevelTransition s : l.transitions) if (at.x >= s.left && at.x <= s.right && at.y >= s.top && at.y <= s.bottom) return false;
		boolean side = false;
		for (int o : PathFinder.NEIGHBOURS4){
			int n = c + o, m = l.map[n];
			if (m == Terrain.DOOR || m == Terrain.OPEN_DOOR || m == Terrain.LOCKED_DOOR) return false;
			if (!l.passable[n] && !l.pit[n]) side = true;
		}
		if (!side) return false;
		//not in a narrow way
		int room = 0;
		for (int o : PathFinder.NEIGHBOURS8) if (l.passable[c + o]) room++;
		return room >= 4;
	}

	static void scatter( Level l, ArrayList<LootChest> plain, ArrayList<Spot> spots, LightBirds.Perches birds ){
		PathFinder.buildDistanceMap( l.entrance(), l.passable );
		ArrayList<Spot> free = new ArrayList<>();
		for (Spot s : spots) if (good( l, s.cell )) free.add( s );
		//not under anyone's feet, nor under a bird
		for (Mob m : l.mobs) free.removeIf( s -> s.cell == m.pos );
		if (birds != null) for (int i = 0; i < birds.size(); i++){
			int c = (birds.at[i*4+1] + LightBirds.FEET)/16 * l.width() + (birds.at[i*4] + 7)/16;
			free.removeIf( s -> l.distance( s.cell, c ) <= 1 );
		}
		Random.shuffle( free );

		int want = Random.IntRange( LEAST, MOST );
		boolean coins = false;
		HashMap<Integer, Integer> at = new HashMap<>();
		ArrayList<Integer> lying = new ArrayList<>();
		//one thing from each chest in turn, so that none is picked bare
		for (int round = 0; round < 4 && lying.size() < want; round++){
			Random.shuffle( plain );
			for (LootChest chest : plain){
				if (lying.size() >= want) break;
				if (chest.contents().size() <= LEFT_IN) continue;
				ArrayList<Item> things = new ArrayList<>( chest.contents() );
				Random.shuffle( things );
				for (Item i : things){
					int fits = belongs( i );
					if (fits == 0 || coins && i instanceof Silver) continue;
					//the best is always in a chest
					if (i.rarity() != null && i.rarity().above( ItemGrade.JANYEONG )) continue;
					Spot to = null;
					for (Spot s : free){
						if ((s.kind & fits) == 0 || at.getOrDefault( s.place, 0 ) >= PER_PLACE) continue;
						boolean near = false;
						for (int o : lying) if (l.distance( o, s.cell ) < APART){ near = true; break; }
						if (!near){ to = s; break; }
					}
					if (to == null) continue;
					chest.contents().remove( i );
					i.searchLeft = i.searchTotal = 0; //it lies in plain sight
					i.gridX = i.gridY = -1;
					i.gridRotated = false;
					l.drop( i, to.cell ).type = Heap.Type.HEAP;
					lying.add( to.cell );
					at.merge( to.place, 1, Integer::sum );
					coins |= i instanceof Silver;
					break;
				}
			}
		}
	}
}
