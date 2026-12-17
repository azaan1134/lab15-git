# PR #1 — AI review (ганцаарчилсан хувилбар)

- **AI:** Claude (Anthropic), загвар: Claude Opus 5.5, claude.ai
- **Огноо:** 2026-12-18
- **Оролт:** PR #1-ийн diff (`feature/multiply-divide`, "feat: multiply and divide with tests" commit) + `review-checklist.md`

## Prompt

```
Чи туршлагатай Java reviewer. Доорх Pull Request-ийн diff-ийг review-checklist.md-ийн
6 чиглэлээр (Correctness, Tests, Readability, Security, Design, Process) шалга.
Олдвор бүрт: файл:мөр, чиглэл, юу нь асуудал, санал болгох засвар.
Эргэлзсэн зүйлээ асуулт хэлбэрээр бич. Асуудалгүй чиглэлийг "олдворгүй" гэж тэмдэглэ.

(git diff main...feature/multiply-divide гаралтыг энд буулгасан)
```

## AI-ийн олдворууд ба шийдвэр

| # | Олдвор (AI) | Чиглэл | Шийдвэр | Үндэслэл |
|---|---|---|---|---|
| 1 | `CalculatorTest.divideByZeroThrows` — `assertThrows` зөвхөн төрлийг шалгадаг, мессежийг (`"0-д хуваах боломжгүй"`) шалгахгүй | Tests | **Хүлээн авсан — зассан** | Мессеж нь спецификацийн нэг хэсэг (TODO-д заасан); `e.getMessage()`-ийг assert хийв |
| 2 | `Calculator.divide` — `divide(-7, 2) == -3` (0 руу тайрах) гэдэг Javadoc-д бичигдээгүй, уншигч -4 гэж бодож магадгүй | Readability | **Хүлээн авсан — зассан** | Javadoc-д жишээтэй нь нэмэв |
| 3 | `divide(0, x)` тохиолдлын тест алга (хуваагдагч 0 — BVA-ийн зааг) | Tests | **Хүлээн авсан — зассан** | `divideZeroByNumber` тест нэмэв |
| 4 | `divide(Integer.MIN_VALUE, -1)` overflow-оор `Integer.MIN_VALUE` буцаана | Correctness | **Няцаасан** | `add`, `subtract` (эхлэлийн код) ч overflow шалгадаггүй — ижил int гэрээ. Өөрчлөх нь API-ийн шийдвэр, энэ PR-ын хүрээнээс гадуур. `multiply`-ийн Javadoc-д overflow-ийн гэрээг тэмдэглэв |
| 5 | `multiply`-ийн overflow (`Integer.MAX_VALUE * 2`) тестлэгдээгүй | Tests | **Няцаасан** | 4-тэй ижил үндэслэл; Javadoc-д баримтжуулсан |
| 6 | `Calculator`-ийн методууд төлөвгүй тул `static` болгох нь зүйтэй | Design | **Няцаасан — худал дохио** | Эхлэлийн код (`add`, `subtract`) instance метод; тестүүд `new Calculator()` ашигладаг. Өөрчилбөл API эвдэрнэ, энэ PR-ын зорилго биш |

Security: олдворгүй (гаднаас оролт, нууц мэдээлэл байхгүй). Process: PR жижиг (~80 мөр), тайлбар юу/яагаад/хэрхэн гурвыг агуулсан, CI ногоон — олдворгүй.

**Дүн:** AI 6 олдвор → 3 хүлээн авч зассан, 3 няцаасан; үүнээс 1 (#6) нь шууд худал дохио (≈17%),
2 (#4, #5) нь үнэн боловч энэ PR-ын хүрээнд ач холбогдолгүй.
