# Extract Pixel Dungeon

[Shattered Pixel Dungeon](https://github.com/00-Evan/shattered-pixel-dungeon) 4.0.3을 바탕으로 만든 **비공식 팬 모드**입니다. 원작 개발자와는 관계가 없습니다.

바다 위의 도시에서 총과 장비를 챙겨 레이드를 나가고, 쓸 만한 것을 찾아 살아서 은신처로 돌아오는 턴제 게임입니다.

> **알파 버전입니다.**

## 내려받기

[Releases](../../releases)에서 Windows용 압축 파일을 받아 풀고 `Extract Pixel Dungeon.exe`를 실행하면 됩니다. 따로 설치할 것은 없습니다. 게임은 한국어로 되어 있습니다.

버그는 [Issues](../../issues)에 올려 주세요.

## 직접 빌드하기

JDK 21 이상이 필요합니다.

- 실행: `./gradlew desktop:debug`
- JAR 만들기: `./gradlew desktop:release` (`desktop/build/libs`에 생김)

Android와 iOS 폴더는 원작의 것이며, 이 모드에서는 아직 빌드해 보지 않았습니다. `docs` 폴더의 글은 원작의 안내입니다.

## 원작에서 바뀐 점

2026년 12월부터 고쳤습니다.

- 총, 탄약, 탄창, 부착물, 방탄 장비와 그에 맞춘 턴제 전투
- 손으로 만든 도시 맵과 레이드, 은신처, 퀘스트, 거래
- 칸으로 된 소지품 창과 새 그림, 새 효과음
- 원작의 음악, 업데이트 알림, 새 소식, 후원 화면은 뺐습니다

## 라이선스

[GNU GPL v3](LICENSE.txt)입니다. 고쳐서 배포하려면 소스를 같은 라이선스로 공개해야 합니다.

- [Shattered Pixel Dungeon](https://shatteredpixel.com) © 2014-2026 Evan Debenham
- [Pixel Dungeon](https://github.com/watabou/pixel-dungeon) © 2012-2015 Oleg Dolya (Watabou)

효과음에는 따로 라이선스가 있습니다(CC0, CC BY, CC BY-NC). 만든 사람들의 이름은 게임의 '소개' 화면과 [AboutScene.java](core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/scenes/AboutScene.java)에 모두 적혀 있습니다. CC BY-NC 소리가 들어 있어 **상업적으로 쓸 수 없습니다.**

글꼴은 Neo둥근모와 Galmuri11(SIL Open Font License 1.1)입니다.

---

*An unofficial fan mod of Shattered Pixel Dungeon: a turn-based, gun-based extraction game. Korean only for now. Not affiliated with or endorsed by the original developer.*
