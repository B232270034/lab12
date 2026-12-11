# Лаборатори №12 — Бохь зарагч машины загварт суурилсан тест

Оюутны овог, нэр: Ц.Мөнхжин

Оюутны код: B232270034

`java -version`

```text
openjdk version "21.0.13.1" 2026-11-17
OpenJDK Runtime Environment (build 21.0.13.1+2-1-deb13u1-Debian)
OpenJDK 64-Bit Server VM (build 21.0.13.1+2-1-deb13u1-Debian, mixed mode, sharing)
```

`mvn -version`

```text
Apache Maven 3.9.9
Maven home: /usr/share/maven
Java version: 21.0.13.1, vendor: Debian, runtime: /usr/lib/jvm/java-21-openjdk-amd64
Default locale: en, platform encoding: UTF-8
OS name: "linux", version: "6.12.115+deb13.1-amd64", arch: "amd64", family: "unix"
```

## A. Төлөвийн машин

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]
    IDLE --> READY : insertCoin / зоос авна (true)
    IDLE --> IDLE : ejectCoin / өөрчлөлтгүй (false)
    IDLE --> IDLE : turnCrank / өөрчлөлтгүй (false)
    IDLE --> IDLE : refill(n) [n > 0] / нөөц нэмнэ (true)
    READY --> READY : insertCoin / илүү зоосыг буцаана (false)
    READY --> IDLE : ejectCoin / зоос буцаана (true)
    READY --> IDLE : turnCrank [gumballs > 1] / бохь гаргана (true)
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / сүүлийн бохийг гаргана (true)
    READY --> READY : refill(n) [n > 0] / нөөц нэмнэ (true)
    SOLD_OUT --> SOLD_OUT : insertCoin / зоос буцаана (false)
    SOLD_OUT --> SOLD_OUT : ejectCoin / өөрчлөлтгүй (false)
    SOLD_OUT --> SOLD_OUT : turnCrank / өөрчлөлтгүй (false)
    SOLD_OUT --> IDLE : refill(n) [n > 0] / нөөц нэмнэ (true)
```

## B. Шилжилтийн тестүүд

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
| ---: | --- | --- | --- | --- | --- |
| 1 | — | `new GumballMachine(n)` | n > 0 | IDLE | `startsIdleWithStock` |
| 2 | — | `new GumballMachine(n)` | n == 0 | SOLD_OUT | `startsSoldOutWithoutStock` |
| 3 | IDLE | `insertCoin` | — | READY | `idleAcceptsCoin` |
| 4 | IDLE | `ejectCoin` | — | IDLE | `idleIgnoresEject` |
| 5 | IDLE | `turnCrank` | — | IDLE | `idleIgnoresCrank` |
| 6 | IDLE | `refill(n)` | n > 0 | IDLE | `idleRefills` |
| 7 | READY | `insertCoin` | — | READY | `readyRejectsExtraCoin` |
| 8 | READY | `ejectCoin` | — | IDLE | `readyEjectsCoin` |
| 9 | READY | `turnCrank` | gumballs > 1 | IDLE | `readyDispensesWithStockRemaining` |
| 10 | READY | `turnCrank` | gumballs == 1 | SOLD_OUT | `readyDispensesLastGumball` |
| 11 | READY | `refill(n)` | n > 0 | READY | `readyRefills` |
| 12 | SOLD_OUT | `insertCoin` | — | SOLD_OUT | `soldOutRejectsCoin` |
| 13 | SOLD_OUT | `ejectCoin` | — | SOLD_OUT | `soldOutIgnoresEject` |
| 14 | SOLD_OUT | `turnCrank` | — | SOLD_OUT | `soldOutIgnoresCrank` |
| 15 | SOLD_OUT | `refill(n)` | n > 0 | IDLE | `soldOutRefillsAndReturnsToIdle` |

Бүх төлөвт `refill(n)` үйлдлийн `n <= 0` нөхцөл `false` буцааж, төлөв ба нөөцийг хэвээр үлдээнэ.

[mvn-test-B.txt](results/mvn-test-B.txt) файлд 15 тест, 0 алдаа бүртгэгдсэн. Тестүүд сонгосон 13 шилжилт болон эхлэх хоёр нөхцөлд төлөв, нөөц, гаргасан бохины тоо, үйлдлийн буцаах утга хүлээлттэй таарсныг харуулсан. Эдгээр шалгалтад зоосны төлөв болон бүх дараалал хамрагдаагүй тул I3 үргэлж биелэх эсэх нь нээлттэй үлдсэн.

## C. Хязгаарлагдмал гүнтэй бүрэн хайлт

[checker-bug.txt](results/checker-bug.txt) файлд 4095 дараалал шалгаснаас 196 нь инвариант зөрчсөн. Хайлт 0–5 гүнд, 0, 1, 3 бохьтой эхлэх нөхцөл тус бүрд дөрвөн үйлдлийн бүх боломжит дарааллыг шалгасан.

Хамгийн богино сөрөг жишээ нь 1 бохьтой эхлээд `insertCoin → turnCrank` хийхэд гарсан. Машин `SOLD_OUT` болсон ч `hasCoin == true` хэвээр үлдэж I3 зөрчигдсөн. Хэсэг B-ийн `readyDispensesLastGumball` тест ижил дарааллыг ажиллуулсан ч зөвхөн буцаах утга, очих төлөв, нөөц болон гаргасан бохины тоог шалгасан.

## D. Регресс тест ба засвар

[mvn-test-regression-red.txt](results/mvn-test-regression-red.txt) файлд 16 тестээс 1 нь унасан. `dispensingLastGumballConsumesCoin` тестийн `assertFalse(machine.hasCoin())` шалгалт зоосны төлөв `true` хэвээр байсныг илрүүлсэн. Засвараар амжилттай борлуулалт бүрд `hasCoin`-ийг шинэ төлөв сонгохоос өмнө `false` болгосон.

```diff
diff --git a/src/main/java/mn/edu/must/sqat/GumballMachine.java b/src/main/java/mn/edu/must/sqat/GumballMachine.java
index f43ac6d..4372a2e 100644
--- a/src/main/java/mn/edu/must/sqat/GumballMachine.java
+++ b/src/main/java/mn/edu/must/sqat/GumballMachine.java
@@ -60,8 +60,8 @@ public class GumballMachine {
         if (state != State.READY) return false;
         gumballs--;
         dispensed++;
+        hasCoin = false;
         if (gumballs > 0) {
-            hasCoin = false;
             state = State.IDLE;
         } else {
             state = State.SOLD_OUT;
```

[checker-clean.txt](results/checker-clean.txt) файлд гүн 0–5-ын 4095 дарааллаас 0 зөрчил бүртгэгдсэн. [mvn-test-final.txt](results/mvn-test-final.txt) файлд регресс тестийг багтаасан нийт 17 тест бүгд тэнцсэн.

Инвариантууд сонгосон гурван эхлэл, дөрвөн үйлдэл, тав хүртэлх урттай бүх дараалалд биелсэн. Урт дараалал, бусад эхлэх нөөц болон `refill(2)`-оос өөр дүүргэлтийн утгуудад баталгаа өгөхийн тулд илүү өргөн шалгалт эсвэл ерөнхий баталгаа хэрэгтэй.

## Дүгнэлт

FSM-ээс тест гаргаснаар 13 шилжилт болон эхлэх хоёр нөхцөлийг системтэй хамруулсан. Эдгээр тест үйлдэл тус бүрийн буцаах утга, очих төлөв, нөөц болон гаргасан бохины тоог тодорхой жишээгээр шалгасан. Инвариантын шалгалт нь боломжит богино дараалал бүрийн дараах төлөвт нийтлэг нөхцөлүүдийг шалгасан. Ингэснээр шилжилтийн тестүүд тэнцсэн ч сүүлийн бохийг гаргах үед зоос бүртгэлтэй үлдсэнийг илрүүлсэн. Хамгийн богино сөрөг жишээг регресс тест болгосноор уг алдааг засварын өмнө болон дараа шууд шалгах боломжтой болсон. TLA+ дээр төлөв, үйлдэл, инвариантыг тусдаа формал загварт бичиж, TLC-ээр төгсгөлөг загварын хүрч болох төлөвүүдийг системтэй хайж болно. Энэ нь гар ажиллагаатай Java checker-ийн хайлтыг илүү нарийн загварт өргөжүүлэх боломж өгдөг бөгөөд Java хэрэгжүүлэлт загвартай нийцэж байгааг тусад нь шалгана.
