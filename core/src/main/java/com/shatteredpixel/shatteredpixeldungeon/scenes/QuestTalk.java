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

import com.shatteredpixel.shatteredpixeldungeon.Quests;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;

//Extract Pixel Dungeon: somebody in the hideout speaks to him, as in the shelter's scenes. The lines are one text of Quests, a line each: "man: ..", "me: .."
public class QuestTalk extends ShelterPlay {

	private final String lines;
	private final Runnable after;

	public QuestTalk( Level level, String lines, Runnable after ){
		super( level );
		this.lines = lines;
		this.after = after;
	}

	@Override
	protected void script() {
		for (String l : lines.split( "\n" )){
			int at = l.indexOf( ": " );
			if (at > 0) tell( Quests.who( l.substring( 0, at ) ), l.substring( at + 2 ) );
		}
	}

	@Override
	protected void played() {
		if (after != null) after.run();
	}
}
