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
