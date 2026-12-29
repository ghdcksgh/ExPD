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
package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Quests;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.ShelterPerson;
import com.shatteredpixel.shatteredpixeldungeon.levels.BayLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;

import java.util.ArrayList;

//Extract Pixel Dungeon: a small sign over whoever in the hideout has something to say to him (a speech bubble, green once he has done what they asked), and over a place in a raid where something
// he was asked to do is done, once he sees it (Quests)
public class QuestMark extends Group {

	private static final String PICTURE = "interfaces/quest_marks.png";
	private static final int SIZE = 9;

	private final Level level;
	private final ArrayList<Image> shown = new ArrayList<>();
	private float t = 0, next = 0;
	private final ArrayList<float[]> at = new ArrayList<>(); //which, x, y

	public QuestMark( Level level ){
		this.level = level;
	}

	@Override
	public void update() {
		super.update();
		t += Game.elapsed;
		//(looked for a few times a second: it is not needed oftener)
		if (t >= next){
			next = t + .2f;
			look();
		}
		float bob = Math.round( Math.sin( t * 3f ) * 1.2f );
		for (int i = 0; i < shown.size(); i++) shown.get( i ).y = at.get( i )[2] + bob;
	}

	private void look(){
		at.clear();
		if (level instanceof BayLevel){
			for (int c : Quests.spots( (BayLevel) level )) at.add( new float[]{ 2, c % level.width() * 16 + 3.5f, c / level.width() * 16 - 7 } );
		} else for (Mob m : level.mobs) if (m instanceof ShelterPerson && m.sprite != null){
			int has = Quests.has( ((ShelterPerson) m).who() );
			if (has != Quests.NOTHING) at.add( new float[]{ has - 1, m.sprite.x + 1.5f, m.sprite.y - 10 } );
		}
		while (shown.size() > at.size()) shown.remove( shown.size() - 1 ).killAndErase();
		while (shown.size() < at.size()){
			Image i = new Image( PICTURE, 0, 0, SIZE, SIZE );
			shown.add( i );
			add( i );
		}
		for (int i = 0; i < shown.size(); i++){
			shown.get( i ).frame( (int) at.get( i )[0] * SIZE, 0, SIZE, SIZE );
			shown.get( i ).x = at.get( i )[1];
		}
	}
}
