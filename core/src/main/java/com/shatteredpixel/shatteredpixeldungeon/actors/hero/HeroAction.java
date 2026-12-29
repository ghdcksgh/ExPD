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

package com.shatteredpixel.shatteredpixeldungeon.actors.hero;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;

public class HeroAction {
	
	public int dst;
	
	public static class Move extends HeroAction {
		public Move( int dst ) {
			this.dst = dst;
		}
	}
	
	public static class PickUp extends HeroAction {
		public PickUp( int dst ) {
			this.dst = dst;
		}
	}
	
	public static class OpenChest extends HeroAction {
		public OpenChest( int dst ) {
			this.dst = dst;
		}
	}
	
	public static class Buy extends HeroAction {
		public Buy( int dst ) {
			this.dst = dst;
		}
	}
	
	public static class Interact extends HeroAction {
		public Char ch;
		public Interact( Char ch ) {
			this.ch = ch;
		}
	}
	
	public static class Unlock extends HeroAction {
		public Unlock( int door ) {
			this.dst = door;
		}
	}
	
	public static class LvlTransition extends HeroAction {
		public LvlTransition(int stairs ) {
			this.dst = stairs;
		}
	}

	//Extract Pixel Dungeon: putting money into the toll gate (levels.TollGate)
	public static class PayToll extends HeroAction {
		public PayToll( int gate ) {
			this.dst = gate;
		}
	}

	//Extract Pixel Dungeon: the lever that lets the mine's empty cart go (levels.MineLevel)
	public static class PullLever extends HeroAction {
		public PullLever( int cell ) {
			this.dst = cell;
		}
	}

	//Extract Pixel Dungeon: breaking a cracked support of the mine (levels.MineFalls)
	public static class StrikeSupport extends HeroAction {
		public StrikeSupport( int cell ) {
			this.dst = cell;
		}
	}

	//Extract Pixel Dungeon: dropping a lantern onto the oil (levels.MineOil)
	public static class DropLantern extends HeroAction {
		public DropLantern( int cell ) {
			this.dst = cell;
		}
	}

	//Extract Pixel Dungeon: touching the big crystal between the watching ones (levels.MineEyes)
	public static class TouchCrystal extends HeroAction {
		public TouchCrystal( int cell ) {
			this.dst = cell;
		}
	}

	//Extract Pixel Dungeon: the mine's ore lift: pulling its bell, or going up with it (levels.MineLift)
	public static class UseLift extends HeroAction {
		public UseLift( int foot ) {
			this.dst = foot;
		}
	}

	//Extract Pixel Dungeon: drinking from the aether spring of floor 3 (levels.VeinSpring)
	public static class DrinkSpring extends HeroAction {
		public DrinkSpring( int cell ) {
			this.dst = cell;
		}
	}

	//Extract Pixel Dungeon: opening the camp's storage (items.CampStorage)
	public static class OpenStorage extends HeroAction {
		public OpenStorage( int cell ) {
			this.dst = cell;
		}
	}

	//Extract Pixel Dungeon: over a low wall (levels.Climb), from a cell straight before it to the one behind it
	public static class Climb extends HeroAction {
		public int from, over;
		public Climb( int from, int over, int to ) {
			this.from = from;
			this.over = over;
			this.dst = to;
		}
	}

	//Extract Pixel Dungeon: opens or shuts the door beside him (ui.DoorIndicator)
	public static class DoorOnly extends HeroAction {
		public DoorOnly( int door ) { this.dst = door; }
	}

	//Extract Pixel Dungeon: up to a window: the cell of the room, the one in the outer wall below it, the step outward (AtWindow.spot)
	public static class Window extends HeroAction {
		public int wall, out;
		public Window( int before, int wall, int out ) {
			this.dst = before;
			this.wall = wall;
			this.out = out;
		}
	}

	public static class Roll extends HeroAction {
		public int from;
		public Roll( int from, int to ) {
			this.from = from;
			this.dst = to;
		}
	}

	public static class Mine extends HeroAction {
		public Mine( int wall ) {
			this.dst = wall;
		}
	}
	
	public static class Alchemy extends HeroAction {
		public Alchemy( int pot ) {
			this.dst = pot;
		}
	}
	
	public static class Attack extends HeroAction {
		public Char target;
		public Attack( Char target ) {
			this.target = target;
		}
	}
}
