# Лаб 15 — Git workflow, PR review, CI

- **Овог нэр:** С. Азжаргал
- **Оюутны код:** B232270052
- **GitHub:** azaan1134 — https://github.com/azaan1134/lab15-git
- **Хувилбар:** ганцаарчилсан (хамтрагчгүй) — өөрийн review + AI review (`review-ai.md`)
- **Орчин:** Windows, cmd.exe

`results/versions.txt`:

```
openjdk version "17.0.20.1" 2026-08-18
OpenJDK Runtime Environment Temurin-17.0.20.1+1 (build 17.0.20.1+1)
OpenJDK 64-Bit Server VM Temurin-17.0.20.1+1 (build 17.0.20.1+1, mixed mode, sharing)
Apache Maven 3.9.16 (2bdd9fddda4b155ebf8000e807eb73fd829a51d5)
Maven home: C:\Program Files\apache-maven-3.9.16
Java version: 17.0.20.1, vendor: Eclipse Adoptium, runtime: C:\Program Files\Eclipse Adoptium\jdk-17.0.20.101-hotspot
Default locale: en_US, platform encoding: Cp1252
OS name: "windows 11", version: "10.0", arch: "amd64", family: "windows"
```

## CI-ийн хаалганууд (`mvn -B verify`)

1. **Checkstyle** (validate) — кодын хэв маяг (`checkstyle.xml`), зөрчил байвал шууд улаан
2. **Surefire** (test) — нэгжийн тестүүд, нэг ч тест унавал улаан
3. **JaCoCo** (verify) — шугамын хамралт **80%-иас доош** бол улаан

## Хэсэг 1: Хамгаалагдсан main

Ruleset `protect-main` (Settings → Rules → Rulesets), Target: default branch (`main`), Enforcement: **Active**, Bypass list: хоосон:

- Restrict deletions
- Require a pull request before merging — Required approvals: **0** (ганцаараа, GitHub авторт өөрийн PR-ыг approve хийлгэдэггүй)
- Require status checks to pass — `build`
- Require branches to be up to date before merging
- Block force pushes

Шууд push-ийн оролдлого (`results/direct-push-rejected.txt`):

```
remote: error: GH013: Repository rule violations found for refs/heads/main.
remote: - Changes must be made through a pull request.
remote: - Required status check "build" is expected.
 ! [remote rejected] main -> main (push declined due to repository rule violations)
```

Эхлэлийн build (`results/mvn-verify-start.txt`): `You have 0 Checkstyle violations`, `Tests run: 4, Failures: 0`, `All coverage checks have been met`, `BUILD SUCCESS`.

## Хэсэг 2-3: PR #1 — multiply, divide + review

PR: https://github.com/azaan1134/lab15-git/pull/1 (Create a merge commit → `5eb0b1f`)

- `multiply(a, b)`, `divide(a, b)` (`b == 0` → `IllegalArgumentException("0-д хуваах боломжгүй")`).
- Тестүүд: multiply — эерэг, 0 (хоёр талд), сөрөг; divide — энгийн, таслагдах (`divide(7, 2) == 3`, `divide(-7, 2) == -3`), `assertThrows`-оор 0-д хуваах; review-ийн дараа мессежийн assert ба `divide(0, 5)`.
- `results/mvn-verify-pr1.txt`: `Tests run: 11, Failures: 0`, `BUILD SUCCESS`.

**Процессын тэмдэглэл:** эхний локал ажиллуулалт `Nothing to compile - all classes are up to date`, `Tests run: 4` гэж гарсан — хуулсан файлууд хуучин огноотой байсан тул Maven `target/`-ийн класс файлыг шинэ гэж үзэж дахин хөрвүүлээгүй. `mvn -B clean verify`-ээр дахин ажиллуулж засав (`4447ee8`). CI нь цэвэр орчинд ажилладаг тул энэ асуудал тэнд гардаггүй — "локал ногоон" гэдгийг CI-ээр баталгаажуулах шалтгаан.

**Review-ийн олдворууд** (PR-ыг нээснээс 1 цагийн дараа өөрийн review, дээр нь AI review — `review-ai.md`):

| # | Олдвор | Мөр | Checklist-ийн чиглэл | Авторын хариу |
|---|---|---|---|---|
| 1 | `divide(-7, 2)` нь -3 буцаадаг (0 руу тайрна) ч Javadoc-д бичигдээгүй | `Calculator.java` R30 `return a / b;` | 3. Уншигдах байдал | **Зассан** (`635380c`) — Javadoc-д тайрах дүрэм жишээтэй нэмэв |
| 2 | Хуваагдагч 0 (`divide(0, 5)`) — BVA-ийн зааг утга тестлэгдээгүй | `CalculatorTest.java` `divideBasic` | 2. Тестүүд | **Зассан** (`635380c`) — `divideZeroByNumber` тест |
| 3 | `assertThrows` зөвхөн төрлийг шалгаж, мессежийг шалгаагүй | `CalculatorTest.java` R73 | 2. Тестүүд | **Зассан** (`635380c`) — `e.getMessage()`-ийг assert хийв |
| 4 | AI: `divide(Integer.MIN_VALUE, -1)` overflow | `Calculator.java` | 1. Зөв байдал | **Няцаасан** — add/subtract-тай ижил int гэрээ |
| 5 | AI: multiply-ийн overflow тестлэгдээгүй | `Calculator.java` | 2. Тестүүд | **Няцаасан** — ижил үндэслэл; multiply-ийн Javadoc-д тэмдэглэв |
| 6 | AI: методуудыг `static` болгох | `Calculator.java` | 5. Дизайн | **Няцаасан — худал дохио**: эхлэлийн кодын API-г эвдэнэ |

AI-ийн 6 олдвороос 3 нь миний гараар олсон олдвортой давхцсан, 3-ыг няцаасан (1 нь шууд худал дохио, ≈17%).

## Хэсэг 4: PR #2 — улаан CI-ийг зориуд үзэх

PR: https://github.com/azaan1134/lab15-git/pull/2 (Squash and merge → `95e53c5`). Checks-ийн түүх commit бүрээр:

| Commit | Checks | Локал гаралт |
|---|---|---|
| `2071f86` feat: percent (deliberately bad) | ✗ Checkstyle | `results/pr2-1-checkstyle.txt` |
| `201e3b1` style: fix percentOf naming, braces and operator spacing | ✗ JaCoCo | `results/pr2-2-coverage.txt` |
| `706d7eb` test: percentOf tests including b == 0 branch | ✓ | `results/pr2-3-green.txt` |

**1-р commit — Checkstyle-ийн 6 зөрчил:**

```
[ERROR] src\main\java\mn\edu\must\sqat\Calculator.java:[42,19] (naming) MethodName: Name 'Percent_Of' must match pattern '^[a-z][a-zA-Z0-9]*$'.
[ERROR] src\main\java\mn\edu\must\sqat\Calculator.java:[43,9] (blocks) NeedBraces: 'if' construct must use '{}'s.
[ERROR] src\main\java\mn\edu\must\sqat\Calculator.java:[44,17] (whitespace) WhitespaceAround: '*' is not followed by whitespace.
[ERROR] src\main\java\mn\edu\must\sqat\Calculator.java:[44,17] (whitespace) WhitespaceAround: '*' is not preceded with whitespace.
[ERROR] src\main\java\mn\edu\must\sqat\Calculator.java:[44,23] (whitespace) WhitespaceAround: '/' is not followed by whitespace.
[ERROR] src\main\java\mn\edu\must\sqat\Calculator.java:[44,23] (whitespace) WhitespaceAround: '/' is not preceded with whitespace.
[ERROR] Failed to execute goal org.apache.maven.plugins:maven-checkstyle-plugin:3.3.1:check (checkstyle-check) on project lab15-review-ci: You have 6 Checkstyle violations.
```

**2-р commit — JaCoCo:**

```
[INFO] You have 0 Checkstyle violations.
[INFO] Tests run: 11, Failures: 0, Errors: 0, Skipped: 0
[WARNING] Rule violated for bundle lab15-review-ci: lines covered ratio is 0.70, but expected minimum is 0.80
[INFO] BUILD FAILURE
```

`percentOf`-ийн 3 мөр тестгүй: нийт 10 мөрөөс 7 хамрагдсан = 0.70.

**3-р commit — ногоон:** `Tests run: 13, Failures: 0`, `All coverage checks have been met`, `BUILD SUCCESS`.

**Яагаад эхний логт JaCoCo гараагүй вэ.** Maven-ий lifecycle үе шатуудыг дарааллаар нь ажиллуулдаг: `validate → compile → test → package → verify`. Checkstyle нь `validate` үе шатад холбогдсон тул эхэлж ажиллаж, зөрчил олмогц build зогсдог. Тиймээс `compile`, `test` (Surefire) болон `verify` (JaCoCo check) үе шат огт эхлээгүй. Хэв маягийг зассаны дараа л тестүүд ажиллаж, `verify` үе шатад хамралтын хаалга шалгагдсан. Хаалгууд нэг нэгээрээ, хамгийн хямдаас нь эхлэн шалгагддаг.

PR #2-ын review: `percentOf`-ийн `return 0;` мөрөнд «b == 0 үед 0 буцаах нь зөв гэрээ мөн үү, exception шидэх ёстой юм биш үү?» гэж асууж, «Няцаасан: хувь тооцоололд 0-ийн 0% утгатай; лабын заасан гэрээ» гэж хариулсан.

## Дүгнэлт

Review нь CI огт барьж чадахгүй зүйлийг олсон: `divide(-7, 2)`-ийн тайрах дүрэм баримтжуулаагүй байсан, тест мессежийг шалгахгүй сул байсан, `divide(0, 5)` гэсэн зааг утга орхигдсон байсан. Эдгээр үед код компайл болж, бүх тест ногоон, хамралт 80%-иас дээш байсан тул CI-ийн гурван хаалганы аль нь ч асуудал гэж үзээгүй. Харин CI хүн мартамхай, нүдээрээ алгасдаг зүйлийг механикаар барьсан: `a*100.0/b` дахь зайгүй оператор, `{}`-гүй `if`, нэршлийн дүрэм болон тестгүй гурван мөрийг бүгдийг секундийн дотор илрүүлж, merge-ийг түгжсэн. Мөн локал build хуучин класс дээр ажиллаж 4 тестийг "ногоон" гэж харуулсан алдааг CI цэвэр орчинд ажилладаг тул давтаагүй. Энэ нь CI-г шалгагч биш, баталгаажуулагч гэж үзэх шалтгаан. PR #1-ийн кодын өөрчлөлт ердөө 80 орчим мөр байсан тул review хийхэд хэдхэн минут зарцуулж, олдвор бүрийг тодорхой мөрөнд холбож чадсан. PR #2-т commit бүр нэг хаалгыг засаж, улаанаас ногоон болох эргэлт хурдан байсан нь Лекц 15-ын "жижиг PR, түргэн эргэлт" зарчмыг батласан. AI review нь гурван зөв олдвор гаргасан ч нэг нь шууд худал дохио, хоёр нь хамааралгүй байсан тул эцсийн шийдвэрийг хүн гаргах ёстой гэдгийг харуулсан. Хамгаалагдсан main, PR, CI-ийн хаалгатай энэ процессыг курсын багийн төслүүддээ хэрэглэнэ.
