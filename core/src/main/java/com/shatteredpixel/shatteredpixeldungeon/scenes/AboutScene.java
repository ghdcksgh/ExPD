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

import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.ui.ExitButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.TitleBackground;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.RectF;

public class AboutScene extends PixelScene {

	@Override
	public void create() {
		super.create();

		final float colWidth = landscape() ? 120 : 130;
		final float fullWidth = colWidth * (landscape() ? 2 : 1);

		int w = Camera.main.width;
		int h = Camera.main.height;

		RectF insets = getCommonInsets();

		TitleBackground BG = new TitleBackground( w, h );
		add( BG );

		//darkens the arches
		add(new ColorBlock(w, h, 0x44000000));

		ScrollPane list = new ScrollPane( new Component() );
		add( list );

		Component content = list.content();
		content.clear();

		//*** Extract Pixel Dungeon ***

		CreditsBlock extract = new CreditsBlock(true, 0x7FD4EA,
				"Extract Pixel Dungeon",
				null,
				Messages.get(this, "fork"),
				"github.com/bluejay13-sav",
				"https://github.com/bluejay13-sav/Extract-Pixel-Dungeon-Alpha-");
		extract.setRect((w - fullWidth)/2f, insets.top + 6, fullWidth, 0);
		content.add(extract);
		float top = extract.bottom() + 8;

		//*** Shattered Pixel Dungeon Credits ***

		CreditsBlock shpx = new CreditsBlock(true, Window.SHPX_COLOR,
				"Shattered Pixel Dungeon",
				Icons.SHPX.get(),
				"Developed by: _Evan Debenham_\nBased on Pixel Dungeon's open source",
				"ShatteredPixel.com",
				"https://ShatteredPixel.com");
		if (landscape()){
			shpx.setRect((w - fullWidth)/2f - 6, top + 20, 120, 0);
		} else {
			shpx.setRect((w - fullWidth)/2f, top, 120, 0);
		}
		content.add(shpx);

		CreditsBlock aleks = new CreditsBlock(false, Window.SHPX_COLOR,
				"Splash & Dungeon Art:",
				Icons.ALEKS.get(),
				"Aleksandar Komitov",
				"alekskomitov.com",
				"https://www.alekskomitov.com/");
		aleks.setSize(colWidth/2f, 0);
		if (landscape()){
			aleks.setPos(shpx.right(), top);
		} else {
			aleks.setPos(w/2f - colWidth/2f, shpx.bottom()+6);
		}
		content.add(aleks);

		CreditsBlock lumine = new CreditsBlock(false, Window.SHPX_COLOR,
				"Composer:",
				Icons.LUMINE.get(),
				"Lumine Haaristo",
				"youtube.com/@Lumine...",
				"https://www.youtube.com/@LumineThomasHaaristo");
		lumine.setRect(aleks.right(), aleks.top(), colWidth/2f, 0);
		content.add(lumine);

		CreditsBlock pumpkin = new CreditsBlock(false, Window.SHPX_COLOR,
				"Item Pixel Art:",
				Icons.PUMPKINVOLT.get(),
				"PumpkinVolt",
				null,
				null);
		pumpkin.setSize(colWidth/2f, 0);
		pumpkin.setRect(aleks.left(), aleks.bottom()+6, colWidth/2f, 0);
		content.add(pumpkin);

		CreditsBlock celesti = new CreditsBlock(false, Window.SHPX_COLOR,
				"Sound Effects:",
				Icons.CELESTI.get(),
				"Celesti",
				"celesti-whispers.itch.io",
				"https://celesti-whispers.itch.io/");
		celesti.setRect(pumpkin.right(), pumpkin.top(), colWidth/2f, 0);
		content.add(celesti);

		CreditsBlock alastair = new CreditsBlock(false, Window.SHPX_COLOR,
				"Additional Pixel Art:",
				Icons.ALASTAIR.get(),
				"Alastair Braun",
				null,
				null);
		alastair.setSize(colWidth/2f, 0);
		alastair.setRect(pumpkin.left(), celesti.bottom()+6, colWidth/2f, 0);
		content.add(alastair);

		//*** Pixel Dungeon Credits ***

		final int WATA_COLOR = 0x55AAFF;
		CreditsBlock wata = new CreditsBlock(true, WATA_COLOR,
				"Pixel Dungeon",
				Icons.WATA.get(),
				"Developed by: _Watabou_\nInspired by Brian Walker's Brogue",
				"watabou.itch.io",
				"https://watabou.itch.io/");
		if (landscape()){
			wata.setRect(shpx.left(), alastair.bottom() + 8, colWidth, 0);
		} else {
			wata.setRect(shpx.left(), alastair.bottom() + 8, colWidth, 0);
		}
		content.add(wata);

		addLine(wata.top() - 4, content);

		CreditsBlock cube = new CreditsBlock(false, WATA_COLOR,
				"Music:",
				Icons.CUBE_CODE.get(),
				"Cube Code",
				null,
				null);
		cube.setSize(colWidth/2f, 0);
		if (landscape()){
			cube.setPos(wata.right() + colWidth/4f, wata.top() + (wata.height() - cube.height())/2f);
		} else {
			cube.setPos(aleks.left() + colWidth/4f, wata.bottom()+6);
		}
		content.add(cube);

		//*** libGDX Credits ***

		final int GDX_COLOR = 0xE44D3C;
		CreditsBlock gdx = new CreditsBlock(true,
				GDX_COLOR,
				"libGDX",
				Icons.LIBGDX.get(),
				"ShatteredPD is powered by _libGDX_!",
				"libgdx.com",
				"https://libgdx.com/");
		if (landscape()){
			gdx.setRect(wata.left(), wata.bottom() + 8, colWidth, 0);
		} else {
			gdx.setRect(wata.left(), cube.bottom() + 8, colWidth, 0);
		}
		content.add(gdx);

		addLine(gdx.top() - 4, content);

		CreditsBlock arcnor = new CreditsBlock(false, GDX_COLOR,
				"Pixel Dungeon GDX:",
				Icons.ARCNOR.get(),
				"Edu García",
				"gamedev.place/@arcnor",
				"https://mastodon.gamedev.place/@arcnor");
		arcnor.setSize(colWidth/2f, 0);
		if (landscape()){
			arcnor.setPos(gdx.right(), gdx.top() + (gdx.height() - arcnor.height())/2f);
		} else {
			arcnor.setPos(aleks.left(), gdx.bottom()+6);
		}
		content.add(arcnor);

		CreditsBlock purigro = new CreditsBlock(false, GDX_COLOR,
				"Shattered GDX Help:",
				Icons.PURIGRO.get(),
				"Kevin MacMartin",
				"github.com/prurigro",
				"https://github.com/prurigro/");
		purigro.setRect(arcnor.right()+2, arcnor.top(), colWidth/2f, 0);
		content.add(purigro);

		//*** Transifex Credits ***

		CreditsBlock transifex = new CreditsBlock(true,
				Window.TITLE_COLOR,
				null,
				null,
				"ShatteredPD is community-translated via _Transifex_! Thank you so much to all of Shattered's volunteer translators!",
				"transifex.com/shattered-pixel/...",
				"https://explore.transifex.com/shattered-pixel/shattered-pixel-dungeon/");
		transifex.setRect((Camera.main.width - colWidth)/2f, purigro.bottom() + 12, colWidth, 0);
		content.add(transifex);

		addLine(transifex.top() - 4, content);

		addLine(transifex.bottom() + 4, content);

		//*** Freesound Credits ***

		CreditsBlock freesound = new CreditsBlock(true,
				Window.TITLE_COLOR,
				null,
				null,
				"Shattered Pixel Dungeon uses the following sound samples from _freesound.org_:\n\n" +

				"Creative Commons Attribution License:\n" +
				"_SFX ATTACK SWORD 001.wav_ by _JoelAudio_\n" +
				"_Pack: Slingshots and Longbows_ by _saturdaysoundguy_\n" +
				"_Cracking/Crunching, A.wav_ by _InspectorJ_\n" +
				"_Extracting a sword.mp3_ by _Taira Komori_\n" +
				"_Pack: Uni Sound Library_ by _timmy h123_\n" +
				//Extract Pixel Dungeon: the gun sounds (art/sounds)
				"_Pistol reloads_ by _Ruben Uitenweerde_ (edited)\n" +
				"_Pistols dry firing_ by _Ruben Uitenweerde_ (edited)\n" +
				"_Pistol holstering_ by _Ruben Uitenweerde_ (edited)\n" +
				"_Glock 17 Reload_ by _KNO SFX_ (edited)\n" +
				"_Bullet passbys_ by _Audionautics_ (edited)\n" +
				"_Bullet Impact 1, 2, 3_ by _toxicwafflezz_ (edited)\n" +
				"_Guns & Explosions Album - Bullet Impact 14_ by _OGsoundFX_ (edited)\n" +
				//Extract Pixel Dungeon: searching boxes and eating (art/tools/SearchSnd.java)
				"_Rummaging in a plastic drawer with small items_ by _rar2k_ (edited)\n" +
				"_Tools metal rummage toolbox 2_ by _MattRuthSound_ (edited)\n" +
				"_Toolbox Wrench Drawer Rummage 2_ by _j_soundeffects_ (edited)\n" +
				"_Rummaging through a plastic toolbox_ by _SoundsnapFX_ (edited)\n" +
				"_small metal parts rummaging texture_ by _jerry.berumen_ (edited)\n" +
				"_tearing beef jerky3_ by _luffy_ (edited)\n" +
				"_Wooden Cupboard Open Close_ by _iniyandg_ (edited)\n" +
				"_Ulsanbear-eating-chicken02_ by _ty66kill_ (edited)\n" +
				"_CanOpening12oz_ by _AcousticMemory_ (edited)\n" +
				"_eating dry noodles_ by _bernicetredoux_ (edited)\n" +
				"_Drinking Sip Swallow Gasp_ by _Stevious42_ (edited)\n" +
				"_Printer paper tray_ by _chemicalcrux_ (edited)\n" +
				"_Wooden box lid opening and closing_ by _Benjamin152_ (edited)\n" +
				"_Bandage Wrap Heal_ by _Frostnox_ (edited)\n" +
				"_FootstepsOnaDock_ by _mmaruska_ (edited)\n" +
				"_Empty Room Tone_ by _sons_pt_ (edited)\n" +
				"_Pill Bottle Foley_ by _SoundsLikeFoley_ (edited)\n" +
				"_Rustling Around in Shopping Bags 2_ by _F.M.Audio_ (edited)\n" +
				"_Tablet blister_ by _tosha73_ (edited)\n" +
				"_jump_land_gravel_sand_ by _Troutpack_ (edited)\n" +
				"_Searching Drawer_ by _danehager_ (edited)\n" +
				"_Squeaky Street Sign in Wind_ by _kasparbossers_ (edited)\n" +
				"_pull_ by _ReneFerreira_ (edited)\n" +
				"_Plastic toolbox C_ by _Taira Komori_ (edited)\n" +
				"_Open Vault_ by _Funkelfang_ (edited)\n" +
				"_Small cardboard box_ by _MaslovyTygr_ (edited)\n" +
				"_Foam-foley_ by _soundfridgepr_ (edited)\n" +
				"_Tools Backpack RattleMovement 003_ by _duckduckpony_ (edited)\n" +
				"_Steel door opening and closing_ by _Kamix0_ (edited)\n" +
				"_Spotted alert, synth_ by _packsmithy_ (edited)\n" +
				"_Stomp_ by _MAJ061785_ (edited)\n" +
				"\n" +

				"Creative Commons Zero License:\n" +
				"_Pack: Movie Foley: Swords_ by _Black Snow_\n" +
				"_machine gun shot 2.flac_ by _qubodup_\n" +
				"_m240h machine gun burst 4.flac_ by _qubodup_\n" +
				"_Pack: Onomatopoeia_ by _Adam N_\n" +
				"_Pack: Watermelon_ by _lolamadeus_\n" +
				"_metal chain_ by _Mediapaja2009_\n" +
				"_Pack: Sword Clashes Pack_ by _JohnBuhr_\n" +
				"_Pack: Metal Clangs and Pings_ by _wilhellboy_\n" +
				"_Pack: Stabbing Stomachs & Crushing Skulls_ by _TheFilmLook_\n" +
				"_Sheep bleating_ by _zachrau_\n" +
				"_Lemon,Juicy,Squeeze,Fruit.wav_ by _Filipe Chagas_\n" +
				"_Lemon,Squeeze,Squishy,Fruit.wav_ by _Filipe Chagas_\n" +
				"_Glock 19X_ by _areniporgen_\n" +
				"_Gun_Shot_85_ by _SignatureSoundsOrg_\n" +
				"_gun .22 7.5mm 9mm close single shots M10_ by _johanwestling_\n" +
				"_MP5 submachine gun down the street_ by _Franki-01234_\n" +
				"_Remington 870_ by _areniporgen_\n" +
				"_Glock 17 Handling_ by _Benthran_\n" +
				"_MP5 Reloading_ by _KeshaFilm_\n" +
				"_Pump Action Shotgun Reload_ by _AugustSandberg_\n" +
				"_M1 30 Carbine_ and _Enfield charger clips_ by _shelbyshark_\n" +
				"_12 Gauge Shell drop_ by _rammbostein_\n" +
				"_12 guage shotgun shell drop_ by _MrGungus_\n" +
				"_Sig Sauer P229 Handgun Slide Rack_ by _nikkolaus_\n" +
				"_Loading Magazine_ by _brianhanson2nd_\n" +
				"_Gun handling near mono_ by _stubb_\n" +
				"_Real Bullet Flyby Sound_ by _qubodup_\n" +
				"_Single Rock hit Dirt_ by _worthahep88_\n" +
				"_Single rock hitting wood 1, 2, 4_ by _worthahep88_\n" +
				"_Visceral Bullet Impacts_ by _u1769092_\n" +
				"_Headshot_ by _Pablobd_\n" +
				"_Indiana Jones style punch_ by _thebondman_\n" +
				"_Tile Breaking_ by _Fission9_\n" +
				"_Bash plastic bike helmet_ by _kyles_\n" +
				"_Body hit_ by _insanity54_\n" +
				"_Cloth Grabbing_ and _plastic wrapper handling_ by _j1987_\n" +
				"_Rummaging a drawer_ by _robertvari_\n" +
				"_Till Open and Close_ by _muse384_\n" +
				"_Car Trunk_ by _Tokyoshowdown_\n" +
				"_Rummaging through Luggage_ by _DapperDaniel_\n" +
				"_Unwrapping, biting into, and swallowing chocolate_ by _mht23SD_\n" +
				"_Chew Food_ by _philip1789_\n" +
				"_Beer can open and drink_ by _DMDoom_\n" +
				"_Searching through a pile of papers_ by _xkeril_\n" +
				"_FILE FOLDER FLAP_ by _MPierluissi_\n" +
				"_Stacking Plates In Kitchen Cupboard_ by _Glitchedtones_\n" +
				"_small glass container_ by _j1987_\n" +
				"_Wooden Box: Open / Close 2_ by _Sheyvan_\n" +
				"_Rummaging Through Wooden Toys v2_ by _OverlookHotelRecords_\n" +
				"_Metal Till Cash Drawer Slide In And Out_ by _lolamadeus_\n" +
				"_Backpack Rummaging_ by _Timmeh515_\n" +
				"_Push-bar fire door opening_ by _wlabarron_\n" +
				"_cash register modern store_ by _kyles_\n" +
				"_rummage in metal box_ by _monotraum_\n" +
				"_Drawer opening/closing - Ball Bearing rails_ by _leocb_\n" +
				"_Opening and squeezing out a bottle of hair gel_ by _jvdicke_\n" +
				"_Hand lotion application_ by _BigHoly_\n" +
				"_dying female_ by _AmeAngelofSin_\n" +
				"_Woman in Pain 2_ by _silversatyr_\n" +
				"_VideoGameMaleVoice_ by _C.E.Bailey_\n" +
				"_locking and unlocking the door_ by _Tomlija_\n" +
				"_M1911_Outdoor_Echo_ by _MaxWiley_\n" +
				"_Gun reloading, Gun reloading 2_ by _KNO SFX_\n" +
				"_AK-12 sounds 1, 2_ by _MeeMd1c_\n" +
				"_AKM Inserting Loaded Polymer Magazine, AR15 Closing Bolt 1_ by _DrinkingWindGames_\n" +
				"_AK 47 Action Rack 4_ by _dwightsabeast_\n" +
				"_GUNShotg_Winchester 1300 Load Push 01, RAIN_Heavy Rain Outdoor 01_ by _KVV_Audio_\n" +
				"_Insert Magazine into Rifle_ by _Dave_Girtsman_\n" +
				"_distant thunder_ by _csengeri_\n" +
				"\n" +

				"Creative Commons Attribution-NonCommercial License (changed):\n" +
				"_AK-47 Steel Case 1, 2, 5, 6_ by _dwightsabeast_\n" +
				"_9mm Bullet Casing Single Drop_ by _A.Warner_\n" +
				"_Dragunov SVD Rifle Load_ by _PNMCarrieRailfan_\n" +
				"_Gun Magazine Insert 1_ by _Gnarlyedits_\n" +
				"_FX Metallic hit_ by _ForTheHorde68_\n" +
				"_Brick Debris Fall 06_ by _Debsound_\n" +
				"_clothes on hangers_ by _Luzanne0_\n" +
				"_finding screw in box_ by _Robinhood76_\n" +

				"From _opengameart.org_, Creative Commons Zero License:\n" +
				"_The Free Firearm Sound Library_ by _Ben Jaszczak, Brian Nelson, Kevin Heras, Matthew Nanney_",
				"freesound.org",
				"https://www.freesound.org");
		freesound.setRect(transifex.left()-10, transifex.bottom() + 8, colWidth+20, 0);
		content.add(freesound);

		content.setSize( fullWidth, freesound.bottom()+10 + insets.bottom );

		list.setRect( 0, 0, w, h );
		list.scrollTo(0, 0);

		ExitButton btnExit = new ExitButton();
		int ofs = PixelScene.landscape() ? 0 : 4;
		btnExit.setPos( Camera.main.width - btnExit.width() - ofs, ofs );
		add( btnExit );

		//fadeIn();
	}
	
	@Override
	protected void onBackPressed() {
		ShatteredPixelDungeon.switchScene(TitleScene.class);
	}

	private void addLine( float y, Group content ){
		ColorBlock line = new ColorBlock(Camera.main.width, 1, 0xFF333333);
		line.y = y;
		content.add(line);
	}

	private static class CreditsBlock extends Component {

		boolean large;
		RenderedTextBlock title;
		Image avatar;
		Flare flare;
		RenderedTextBlock body;

		RenderedTextBlock link;
		ColorBlock linkUnderline;
		PointerArea linkButton;

		//many elements can be null, but body is assumed to have content.
		private CreditsBlock(boolean large, int highlight, String title, Image avatar, String body, String linkText, String linkUrl){
			super();

			this.large = large;

			if (title != null) {
				this.title = PixelScene.renderTextBlock(title, large ? 8 : 6);
				if (highlight != -1) this.title.hardlight(highlight);
				add(this.title);
			}

			if (avatar != null){
				this.avatar = avatar;
				add(this.avatar);
			}

			if (large && highlight != -1 && this.avatar != null){
				this.flare = new Flare( 7, 24 ).color( highlight, true ).show(this.avatar, 0);
				this.flare.angularSpeed = 20;
			}

			this.body = PixelScene.renderTextBlock(body, 6);
			if (highlight != -1) this.body.setHightlighting(true, highlight);
			if (large) this.body.align(RenderedTextBlock.CENTER_ALIGN);
			add(this.body);

			if (linkText != null && linkUrl != null){

				int color = 0xFFFFFFFF;
				if (highlight != -1) color = 0xFF000000 | highlight;
				this.linkUnderline = new ColorBlock(1, 1, color);
				add(this.linkUnderline);

				this.link = PixelScene.renderTextBlock(linkText, 6);
				if (highlight != -1) this.link.hardlight(highlight);
				add(this.link);

				linkButton = new PointerArea(0, 0, 0, 0){
					@Override
					protected void onClick( PointerEvent event ) {
						ShatteredPixelDungeon.platform.openURI( linkUrl );
					}
				};
				add(linkButton);
			}

		}

		@Override
		protected void layout() {
			super.layout();

			float topY = top();

			if (title != null){
				title.maxWidth((int)width());
				title.setPos( x + (width() - title.width())/2f, topY);
				topY += title.height() + (large ? 2 : 1);
			}

			if (large){

				if (avatar != null){
					avatar.x = x + (width()-avatar.width())/2f;
					avatar.y = topY;
					PixelScene.align(avatar);
					if (flare != null){
						flare.point(avatar.center());
					}
					topY = avatar.y + avatar.height() + 2;
				}

				body.maxWidth((int)width());
				body.setPos( x + (width() - body.width())/2f, topY);
				topY += body.height() + 2;

			} else {

				if (avatar != null){
					avatar.x = x;
					body.maxWidth((int)(width() - avatar.width - 1));

					float fullAvHeight = Math.max(avatar.height(), 16);
					if (fullAvHeight > body.height()){
						avatar.y = topY + (fullAvHeight - avatar.height())/2f;
						PixelScene.align(avatar);
						body.setPos( avatar.x + avatar.width() + 1, topY + (fullAvHeight - body.height())/2f);
						topY += fullAvHeight + 1;
					} else {
						avatar.y = topY + (body.height() - fullAvHeight)/2f;
						PixelScene.align(avatar);
						body.setPos( avatar.x + avatar.width() + 1, topY);
						topY += body.height() + 2;
					}

				} else {
					topY += 1;
					body.maxWidth((int)width());
					body.setPos( x, topY);
					topY += body.height()+2;
				}

			}

			if (link != null){
				if (large) topY += 1;
				link.maxWidth((int)width());
				link.setPos( x + (width() - link.width())/2f, topY);
				topY += link.height() + 2;

				linkButton.x = link.left()-1;
				linkButton.y = link.top()-1;
				linkButton.width = link.width()+2;
				linkButton.height = link.height()+2;

				linkUnderline.size(link.width(), PixelScene.align(0.49f));
				linkUnderline.x = link.left();
				linkUnderline.y = link.bottom()+1;

			}

			topY -= 2;

			height = Math.max(height, topY - top());
		}
	}
}
