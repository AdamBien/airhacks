# timez

Lists the current local time of 10 major business hubs next to your own time, so a meeting slot can be checked at a glance.

```
$ java -jar zbo/app.jar
Europe/Berlin  14:54
San Francisco  05:54   -9:00
New York       08:54   -6:00
São Paulo      10:54   -4:00
London         13:54   -1:00
Frankfurt      14:54   +0:00
Dubai          17:54   +3:00
Mumbai         19:24   +4:30
Singapore      21:54   +7:00
Tokyo          22:54   +8:00
Sydney         00:54  +10:00  +1d
```

The first line is your system time zone and local time. Each hub line shows the hub's local time, the difference to your time, and `+1d` / `-1d` when the hub is on the next or previous calendar day.

<!-- sbce:generated:start — projection of the specs; do not edit; `apply` regenerates from the system doc + per-BC package docs -->
## Capabilities
- **hubtime** — Show the local time of major business hubs in relation to the user's current time. · [`spec`](src/main/java/airhacks/hubtime/package-info.java)
<!-- sbce:generated:end -->

## About

**Why it exists:** Scheduling a meeting across continents means looking up one time zone after the other. `timez` answers "what time is it there, relative to me" for all major business hubs in one call.

A zero-dependency Java 25 CLI application, built and packaged with [zb](https://github.com/AdamBien/zb) and structured after the [Boundary Control Entity](https://bce.design) (BCE/ECB) pattern. Cloned from the [airails.dev](https://airails.dev) `java-cli-app` template.

## Conventions

- The listing goes to stdout; a rejection goes to stderr with exit code 1.
- The tool takes no arguments; any argument is rejected.

## Prerequisites

Java 25+, [zb](https://github.com/AdamBien/zb), [zunit](https://github.com/AdamBien/zunit)

## Build, test & run

```
zb
java -jar zbo/app.jar
```

`zb` compiles, packages `zbo/app.jar`, and then runs [zunit](https://github.com/AdamBien/zunit) via the `post.build.hook` in `.zb`. zunit runs the `*Test.java` scripts in `test/` against the JAR; a failing test fails the build.

## Evolving

Spec-driven BCE ([sbce.space](https://sbce.space)): one capability spec ≡ one business component. The spec lives in the BC's `package-info.java`; a green `zb` run is the definition of done.

```
/sbce new "<feature description>"   # declare: extend the hubtime spec or carve a new BC
/sbce apply hubtime                 # converge: close the spec-vs-code gap until the build is green
```
