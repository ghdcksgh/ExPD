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

package com.shatteredpixel.shatteredpixeldungeon.tiles;

import com.badlogic.gdx.graphics.Pixmap;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Image;
import com.watabou.utils.Rect;

import java.util.ArrayList;

public class FogOfWar extends Image {

	//first index is visibility type, second is brightness level
	private static final int FOG_COLORS[][] = new int[][]{{
			//visible
			0x00000000, //default and reduced brightness
			0x00000000, //+1  brightness
			0x00000000, //+2  brightness
	}, {
			//visited
			0x99000000,
			0x77000000,
			0x55000000
	}, {
			//mapped
			0x99193366,
			0x77193366,
			0x55193366,
	}, {
			//invisible
			0xFF000000,
			0xFF000000,
			0xFF000000
	}};

	private static final int VISIBLE    =   0x00000000;
	private static final int INVISIBLE  =   0xFF000000;

	//these two can be adjusted by brightness level
	private static int VISITED    =   0x99000000;
	private static int MAPPED     =   0x99193366;

	private int mapWidth;
	private int mapHeight;
	private int mapLength;
	
	private int pWidth;
	private int pHeight;
	
	private int width2;
	private int height2;

	private volatile ArrayList<Rect> toUpdate;
	private volatile ArrayList<Rect> updating;

	//should be divisible by 2
	private static final int PIX_PER_TILE = 2;

	/*
	TODO currently the center of each fox pixel is aligned with the inside of a cell
	might be possible to create a better fog effect by aligning them with edges of a cell,
	similar to the existing fog effect in vanilla (although probably with more precision)
	the advantage here is that it may be possible to totally eliminate the tile blocking map
	*/
	
	public FogOfWar( int mapWidth, int mapHeight ) {

		super();

		this.mapWidth = mapWidth;
		this.mapHeight = mapHeight;
		mapLength = mapHeight * mapWidth;

		pWidth = mapWidth * PIX_PER_TILE;
		pHeight = mapHeight * PIX_PER_TILE;

		width2 = 1;
		while (width2 < pWidth) {
			width2 <<= 1;
		}

		height2 = 1;
		while (height2 < pHeight) {
			height2 <<= 1;
		}

		float size = DungeonTilemap.SIZE / PIX_PER_TILE;
		width = width2 * size;
		height = height2 * size;

		String key = "FogOfWar" + width2 + "x" + height2;
		texture(TextureCache.create(key, width2, height2));

		//sets contents to all black
		texture.bitmap.setColor( 0x000000FF );
		texture.bitmap.fill();

		texture.bind();

		scale.set( size, size );

		toUpdate = new ArrayList<>();
		toUpdate.add(new Rect(0, 0, mapWidth, mapHeight));
	}

	public synchronized void updateFog(){
		toUpdate.clear();
		toUpdate.add(new Rect(0, 0, mapWidth, mapHeight));
	}
	
	public synchronized void updateFog(Rect update){
		for (Rect r : toUpdate.toArray(new Rect[0])){
			if (!r.intersect(update).isEmpty()){
				toUpdate.remove(r);
				toUpdate.add(r.union(update));
				return;
			}
		}
		toUpdate.add(update);
	}

	public synchronized void updateFog( int cell, int radius ){
		Rect update = new Rect(
				(cell % mapWidth) - radius,
				(cell / mapWidth) - radius,
				(cell % mapWidth) - radius + 1 + 2*radius,
				(cell / mapWidth) - radius + 1 + 2*radius);
		update.left = Math.max(0, update.left);
		update.top = Math.max(0, update.top);
		update.right = Math.min(mapWidth, update.right);
		update.bottom = Math.min(mapHeight, update.bottom);
		if (update.isEmpty()) return;
		updateFog( update );
	}

	public synchronized void updateFogArea(int x, int y, int w, int h){
		updateFog(new Rect(x, y, x + w, y + h));
	}

	//how often it was drawn anew: the dark of the night lies over it (SkyLayer) and has to follow
	public static int changes = 0;

	private synchronized void moveToUpdating(){
		changes++;
		updating = toUpdate;
		toUpdate = new ArrayList<>();
	}

	private boolean[] visible;
	private boolean[] visited;
	private boolean[] mapped;
	
	private void updateTexture( boolean[] visible, boolean[] visited, boolean[] mapped ) {
		this.visible = visible;
		this.visited = visited;
		this.mapped = mapped;

		moveToUpdating();

		int brightness = SPDSettings.brightness();
		if (brightness <= 0){
			VISITED = 0x99000000;
			MAPPED = 0x99193366;
		} else if (brightness >= 1){
			//fog of war is lightening if brightness is increased, to improve visibility
			VISITED = 0x77000000;
			MAPPED = 0x77193388;
		}

		boolean fullUpdate = false;
		if (updating.size() == 1){
			Rect update = updating.get(0);
			if (update.height() == mapHeight && update.width() == mapWidth){
				fullUpdate = true;
			}
		}

		Pixmap fog = texture.bitmap;
		fog.setBlending(Pixmap.Blending.None);

		int cell;
		
		for (Rect update : updating) {
			for (int i = update.top; i < update.bottom; i++) {
				cell = mapWidth * i + update.left;
				for (int j = update.left; j < update.right; j++) {
					
					if (cell >= Dungeon.level.length()) continue; //do nothing
					
					int look = Dungeon.level.fogLook(cell);
					if (look >= 0 ? look == 0 : !Dungeon.level.discoverable[cell]
							|| (!visible[cell] && !visited[cell] && !mapped[cell]) || Dungeon.level.apart(cell)) {
						//we skip filling cells here if it isn't a full update
						// because they must already be dark
						//Extract Pixel Dungeon: unless it is the cell right behind a thing seen (see liftUnder below)
						if (fullUpdate || liftUnder(cell))
							fillCell(fog, j, i, INVISIBLE);
						if (liftUnder(cell))
							fillBottom(fog, j, i, getCellFog(cell + mapWidth));
						cell++;
						continue;
					}
					
					//wall tiles (Extract Pixel Dungeon: not on maps drawn as one picture, where a wall seen is seen as it is; see
					// Level.plainFog)
					if (wall(cell) && !Dungeon.level.plainFog()) {
						
						//always dark if nothing is beneath them
						if (cell + mapWidth >= mapLength) {
							fillCell(fog, j, i, INVISIBLE);
							
						//internal wall tiles, need to check both the left and right side,
						// to account for only one half of them being seen
						} else if (wall(cell + mapWidth)) {
							
							//left side
							if (cell % mapWidth != 0) {
								
								//picks the darkest fog between current tile, left, and below-left(if left is a wall).
								if (wall(cell - 1)) {
									
									//if below-left is also a wall, then we should be dark no matter what.
									if (wall(cell + mapWidth - 1)) {
										fillLeft(fog, j, i, INVISIBLE);
									} else {
										fillLeft(fog, j, i, getCellFog(cell, cell + mapWidth - 1, cell - 1));
									}
									
								} else {
									fillLeft(fog, j, i, getCellFog(cell, cell - 1));
								}
								
							} else {
								fillLeft(fog, j, i, INVISIBLE);
							}
							
							//right side
							if ((cell + 1) % mapWidth != 0) {
								
								//picks the darkest fog between current tile, right, and below-right(if right is a wall).
								if (wall(cell + 1)) {
									
									//if below-right is also a wall, then we should be dark no matter what.
									if (wall(cell + mapWidth + 1)) {
										fillRight(fog, j, i, INVISIBLE);
									} else {
										fillRight(fog, j, i, getCellFog(cell, cell + mapWidth + 1, cell + 1));
									}
									
								} else {
									fillRight(fog, j, i, getCellFog(cell, cell + 1));
								}
								
							} else {
								fillRight(fog, j, i, INVISIBLE);
							}
							
						//camera-facing wall tiles
						//darkest between themselves and the tile below them
						} else {
							fillCell(fog, j, i, getCellFog(cell, cell + mapWidth));
						}
						
					//other tiles, just their direct value
					} else {
						fillCell(fog, j, i, getCellFog(cell));
						if (liftUnder(cell)) fillBottom(fog, j, i, getCellFog(cell + mapWidth));
					}
					
					cell++;
				}
			}
			
		}
		
		//Extract Pixel Dungeon: only the rows painted anew, not all of a big map's at every step
		if (fullUpdate) texture.bitmap(fog);
		else for (Rect update : updating) {
			int top = Math.max( 0, update.top ), bottom = Math.min( mapHeight, update.bottom );
			if (bottom > top) texture.rows( fog, top * PIX_PER_TILE, (bottom - top) * PIX_PER_TILE );
		}

	}
	
	private boolean wall(int cell) {
		return DungeonTileSheet.wallStitcheable(Dungeon.level.map[cell]);
	}

	//if multiple cells are referenced, we pick the darkest value between them.
	private int getCellFog( int... cells){
		int result = VISIBLE;
		for (int cell : cells){
			int value = getCellFog(cell);
			if (value == INVISIBLE)                         return INVISIBLE; //just return it right away
			if (value == MAPPED)                            result = MAPPED;
			else if (value == VISITED && result == VISIBLE) result = VISITED;
		}
		return result;
	}

	private int getCellFog( int cell ){
		int look = Dungeon.level.fogLook(cell);
		if (look >= 0) return look == 0 ? INVISIBLE : look == 1 ? VISITED : VISIBLE;
		if (Dungeon.level.apart(cell)) {
			return INVISIBLE;
		} else if (visible[cell] || com.shatteredpixel.shatteredpixeldungeon.actors.Eyes.shadowed( cell )) {
			return VISIBLE;
		} else if (visited[cell]) {
			return VISITED;
		} else if (mapped[cell] ) {
			return MAPPED;
		} else {
			return INVISIBLE;
		}
	}
	
	private void fillLeft( Pixmap fog, int x, int y, int color){
		fog.setColor((color << 8) | (color >>> 24));
		fog.fillRectangle(x * PIX_PER_TILE, y*PIX_PER_TILE, PIX_PER_TILE/2, PIX_PER_TILE);
	}
	
	private void fillRight( Pixmap fog, int x, int y, int color){
		fog.setColor((color << 8) | (color >>> 24));
		fog.fillRectangle(x * PIX_PER_TILE + PIX_PER_TILE/2, y*PIX_PER_TILE, PIX_PER_TILE/2, PIX_PER_TILE);
	}

	//Extract Pixel Dungeon: does the lower half of this cell take the fog of the solid thing below it, which is less fogged
	private boolean liftUnder( int cell ){
		if (!Dungeon.level.plainFog() || cell + mapWidth >= mapLength || !Dungeon.level.solid[cell + mapWidth]) return false;
		return (getCellFog( cell + mapWidth ) >>> 24) < (getCellFog( cell ) >>> 24);
	}

	private void fillBottom( Pixmap fog, int x, int y, int color){
		fog.setColor((color << 8) | (color >>> 24));
		fog.fillRectangle(x * PIX_PER_TILE, y*PIX_PER_TILE + PIX_PER_TILE/2, PIX_PER_TILE, PIX_PER_TILE/2);
	}

	private void fillCell( Pixmap fog, int x, int y, int color){
		fog.setColor((color << 8) | (color >>> 24));
		fog.fillRectangle(x * PIX_PER_TILE, y*PIX_PER_TILE, PIX_PER_TILE, PIX_PER_TILE);
	}

	@Override
	public void draw() {

		if (!toUpdate.isEmpty()){
			updateTexture(Dungeon.level.heroFOV, Dungeon.level.visited, Dungeon.level.mapped);
		}

		super.draw();
	}
	
	@Override
	public void destroy() {
		super.destroy();
		if (texture != null){
			TextureCache.remove(FogOfWar.class);
		}
	}
}
