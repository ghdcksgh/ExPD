package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.items.GridContainer;
import com.shatteredpixel.shatteredpixeldungeon.items.InBox;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;

final class Cells {

	//after its size has changed: it stays where it lies if it has the room there, else goes to another free place in the same bag. false: there is none, and it lies as before.
	// leaving: what is going into it, and leaves its own cells
	static boolean settle( Item item, Item... leaving ){
		if (Dungeon.hero == null || item.gridX < 0) return true;
		int[] was = new int[leaving.length];
		for (int i = 0; i < was.length; i++){
			was[i] = leaving[i].gridX;
			leaving[i].gridX = -1;
		}
		try {
			Belongings.Backpack pack = Dungeon.hero.belongings.backpack;
			if (pack.items.contains( item )) return pack.validSpot( item ) || pack.place( item );
			GridContainer in = InBox.where( item );
			return in == null || in.fitsInside( item, item.gridX, item.gridY, item.gridRotated ) || in.findSpotInside( item, true );
		} finally {
			for (int i = 0; i < was.length; i++) leaving[i].gridX = was[i];
		}
	}
}
