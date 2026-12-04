# Лаборатори №12 — Бохь зарагч машины загварт суурилсан тест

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
