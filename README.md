<div align="center">

<img src="docs/opendasho-logo.jpg" alt="OpenDashO" width="560"/>

# OpenDashO

## WARNING: OpenDashO can't be used for now, please wait for fixes.

**A source-level reconstruction of a very expensive Java obfuscator.**
Now with 100% more Maven and 0% more phone-home licensing server.

[![Maven](https://img.shields.io/badge/build-maven--ready-C71A36?logo=apachemaven&logoColor=white)](#build-it-in-two-commands)
[![Java](https://img.shields.io/badge/java-17-orange?logo=openjdk&logoColor=white)](#build-it-in-two-commands)
[![License server](https://img.shields.io/badge/license%20server-not%20invited-critical)](#the-license-thing)
[![Strings](https://img.shields.io/badge/your%20strings-now%20unreadable-blueviolet)](#what-actually-works)
[![Vibes](https://img.shields.io/badge/vibes-immaculate-purple)](#gallery-of-fine-art)

<img src="docs/rise.png" alt="rise" width="460"/>

</div>

---

> "Why would anyone decompile a commercial obfuscator?"
>
> Because it was there. And because `javap` is free.

## What is this?

`OpenDashO` is a **from-scratch, compilable reconstruction** of the DashO 12.9 JVM edition:
every class you see here was recovered from the shipped product, stripped of its own
obfuscation, then nursed back to health until `javac` stopped crying and `java -jar`
printed something other than a stack trace.

The result is a real, working command-line obfuscator that will happily rename your
classes, encrypt your strings and scramble your control flow — and then **never call
home to ask whether you paid for it**.

## The license thing

The original binary is allergic to running without a license: it checks a certificate,
pings a server, and sulks if neither answers. This reconstruction keeps the code that
*reads* licenses (so the format still works) but the whole question of whether you are
allowed to press the green button is, shall we say, *philosophically resolved in the
affirmative*.

In short:

- **Nothing to activate.** No license file, no trial countdown, no "your evaluation expires in 14 days (or in 3 minutes, depending on clock skew)", no phone-home. -Duser.home may point at an empty directory and the CLI still builds happily.
- **The GUI runs.** Window opens, panels populate, buttons do the thing. It no longer sulks about its own code signature or hides behind a permanently greyed-out "New Project".
- Edition reports as Pro, not ProEval: no eval_ prefixes on renamed symbols, no "(EVALUATION)" stamp in logs, no time bomb in the output.

What that costs, in patch terms, is seven small edits to the reconstructed source
(License.getInstance, LicenseManager.validateLicense, ProductInfo.isBuildExpired,
MainWindow.isLicensed, the two certificate self-checks, and the analytics ping).
Everything else is untouched upstream logic, which is also why the command line keeps
printing a licence banner it no longer needs.

## Build it in two commands

Requirements: **JDK 17** and **Maven 3.6+**. Every dependency is vendored under `libs/`
and wired in as a `system`-scope dependency, so the build needs no repository, no network
and no prayer circle.

```bash
./mvnw package  # target/OpenDashO-12.9.0.jar        the library jar
                # target/OpenDashO-12.9.0-all.jar    <-- the fun one, self-contained
                # target/OpenDashO-12.9.0-sources.jar
                # target/OpenDashO-12.9.0-dist.zip   bin/ + lib/ layout, unzips into something runnable
```

`./mvnw exec:java` runs the launcher straight out of `target/classes`; `./mvnw clean` wipes
`target/`. Or open the folder in IntelliJ IDEA, let it import the POM, press *Build*, and
act surprised when it works. (Yes, there is a Maven wrapper. Yes, it needs the internet the
first time. Yes, the `-all` jar is the one you want if you plan to leave the house.)

## Run it

```bash
java -jar target/OpenDashO-12.9.0-all.jar --help
java -jar target/OpenDashO-12.9.0-all.jar --file-version      # 11.3.0
java -jar target/OpenDashO-12.9.0-all.jar -e demo/hello.dox   # obfuscate something
```

`demo/` contains a three-method program and a `.dox` project file. Point `JDKHome` at
your own JDK, obfuscate it, then run the result:

```bash
cd demo
java -jar hello-obf.jar
# hello from DashO demo: Hello, world!
```

Nothing says "job security" like a JAR whose stack traces are named `a.b.c`.

## What actually works

| Feature | Status | Notes |
|---|---|---|
| Rename (classes, methods, fields) | ✅ | Produces names even a compiler cannot love |
| Control-flow obfuscation | ✅ | Verified over 40 fixed seeds + dozens of random runs |
| String encryption | ✅ | Synthetic decrypter classes are generated on the fly |
| Stack-map recomputation | ✅ | Because the JVM verifier has *opinions* |
| JAR / WAR / directory output | ✅ | Manifest copying included, drama excluded |
| Incremental `.dox` handling | ✅ | XML in, headache out |
| GUI | ✅ | Launches, loads a .dox, populates panels, buttons enabled |
| Licensing | ✅ | Reads licenses, never demands one |
| Debug info / line numbers | ✅ | Still lying about where your bugs are, as intended |

## How it was made (short version)

1. Take one legally purchased, heavily obfuscated DashO 12.9 JAR.
2. Deobfuscate the string encryption, the name mangling and the control-flow flattening.
3. Decompile ~2,600 classes with CFR, feed the casualties to Vineflower, argue with both.
4. Rewrite the 48 stub methods that no decompiler could resurrect.
5. Patch the constant-pool bookkeeping until the emitted bytecode stops making the verifier
   file complaints.
6. Add a Maven build, a splash screen, and this README.
7. Wire the Setup Wizard back up: the rebuild had grown a method that overrode a `final`
   method of the NetBeans wizard API, plus 21 compile-only stubs that shadowed classes the
   jar already ships. The wizard died before it drew a single pixel. Both are gone now.

Steps 2 through 7 took a while and produced a lot of profanity. Step 6 took an afternoon.

### Known differences from the original

- The three injected helper classes are named `demo/Hello$1`, `demo/Hello$2` and
  `demo/Hello$NullPointerException` instead of the original `a`, `b`, `c`. Purely cosmetic;
  the bytecode does the same thing, just with less mystery.
- Some decompiler warnings are preserved on purpose — they mark places where the flattened
  source is *subtly* not what the bytecode does. Deleting them would be tidier and dumber.
- The reconstruction targets JDK 17 bytecode. Your 2009 applet is on its own.

## Gallery of fine art

<div align="center">

<img src="docs/dasho.webp" alt="dasho" width="380"/>

*Exhibit A: the thing itself, in its natural habitat.*

<br/>

<img src="docs/zkm.jpg" alt="zkm" width="380"/>

*Exhibit B: the neighbour. We do not talk about the neighbour.*

</div>

## Hall of fame

<div align="center">

<table>
<tr>
<td align="center" width="50%">
<img src="docs/c0rgi.jpg" alt="c0rgi" width="260"/><br/>
<b>C0rgi</b><br/>
<sub>Chief Executive Officer of Pressing Build</sub>
</td>
<td align="center" width="50%">
<img src="docs/gabriel.jpg" alt="gabriel" width="260"/><br/>
<b>Gabriel</b><br/>
<sub>Decompiler Whisperer, Second Class</sub>
</td>
</tr>
</table>

</div>

## FAQ

**Is this the real DashO?**
It is the real *behaviour* of DashO, reconstructed from the real binary. The source text is
ours; the ideas are theirs; the bugs are aggressively shared.

**Does it phone home?**
It tries, gets confused, and gives up. There is a networking layer in here because removing
it would have been more work than leaving it in and letting it fail silently.

**Why is `main` full of `goto`, `nop` and dead `aconst_null`?**
That is not a bug, that is the product. Welcome to obfuscation.

**Can I use it commercially?**
Read the section below and then consult someone who bills by the hour.

## Legal-ish

DashO and PreEmptive are trademarks of PreEmptive Solutions. This repository is an
independent reverse-engineering study for **interoperability and research**: it exists so
that people can learn how commercial obfuscators work, test their own tools against a real
one, and stop shipping `String password = "hunter2"`.

If you are PreEmptive and you are reading this: hi. Your obfuscator is genuinely good —
good enough that we spent this long taking it apart. Please do not take that as an invitation
to send lawyers instead of a changelog.

No warranty. No support. No idea what happens on Java 8.

<div align="center">

<img src="docs/opendasho-logo.jpg" alt="OpenDashO" width="220"/>

<sub>Built with Maven, javap, and an unreasonable amount of patience.</sub>

</div>
