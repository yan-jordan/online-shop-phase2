# Online Shop — Phase 2
Java 17 desktop shop (Swing and CLI). Team: Pouya Mehdibeik (40213433), Amirhossein Zamanzadeh (40213418).

## Run (macOS/Linux)
```sh
mkdir -p out
javac --release 17 -encoding UTF-8 -d out $(find shop -name '*.java')
java -cp out shop.Main
# or
java -cp out shop.gui.ShopGuiMain
```
Windows: run-cli.bat / run-gui.bat. Demo admin: admin@shop.test / admin123. Data is reset on exit.

## Structure
- shop/model: domain entities and value objects
- shop/service: application services and interfaces
- shop/gui, shop/cli: presentation
- tests: standalone regression harness
- docs: design PDF and editable DOT diagrams

## Verify

```sh
mkdir -p out
javac --release 17 -encoding UTF-8 -d out $(find shop tests -name '*.java')
java -cp out ShopRegression
```

The shop uses in-memory data and simulated payment. Checkout validates available stock,
and stock changes are administered separately.

## Repository

[online-shop-phase2](https://github.com/yan-jordan/online-shop-phase2)

The design report is in [docs/Phase2-design.pdf](docs/Phase2-design.pdf).
Each diagram includes editable DOT source and a rendered PNG.

## Contributions
- Pouya was responsible for the code, including implementation and SOLID refactoring, regression testing, and GitHub integration.
- Amirhossein reviewed the architecture and UML and prepared the architecture walkthrough and checkout demonstration offline.
