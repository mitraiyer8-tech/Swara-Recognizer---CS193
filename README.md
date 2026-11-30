# Swara-Recognizer---CS193

An Indian Classical (Carnatic) note recognizer: type the swaras (notes) you hear and it tells you which raga (scale) they belong to.

## Problem statement

As a violinist I keep having to work out which Carnatic scale a song is in. This is a Java command-line tool. You type a series of swaras and it prints the most likely ragam, followed by the other ragams ranked from best match to worst.

**Project goal:** recognize notes from the Carnatic scale (S R G M P D N S) and name the raga those notes come from.

## Vocabulary

New to Carnatic music? These are the terms used in this README and in the program's output.

| Term | Meaning |
|---|---|
| **Carnatic music** | The classical music tradition of South India. |
| **Swara** | A single note, like a note of the Western scale. There are seven: **S**a, **R**i, **G**a, **M**a, **P**a, **D**ha, **N**i, roughly Do Re Mi Fa Sol La Ti. They are written by their first letter. |
| **Variant (R1, R2, R3 ...)** | Most swaras come in slightly higher or lower versions, a bit like sharps and flats. R, G, D and N have three versions each (R1/R2/R3), M has two (M1/M2), and S and P have only one. Changing one number changes the raga. |
| **Semitone** | The smallest step between two notes, one piano key to the next. The program stores each swara as its number of semitones above Sa (for example R2 = 2, P = 7). |
| **Enharmonic** | Two names for the same pitch. Carnatic music has 16 swara names but only 12 pitches, so R2 = G1, R3 = G2, D2 = N1 and D3 = N2. The program treats these as the same note. |
| **Raga (ragam)** | A scale: a fixed set of swaras that a piece of music is built on. Naming the raga is what this tool does. |
| **Arohanam** | The order of a raga's notes going **up**, from low Sa to high Sa. |
| **Avarohanam** | The order of a raga's notes coming **down**, from high Sa to low Sa. |
| **Melakarta** | One of the 72 "parent" ragas. Each uses exactly one variant of all seven swaras, and they are numbered 1–72 by a fixed rule. Every raga in this program is a melakarta. |
| **Chakra** | A group of six consecutive melakartas that share the same R and G. The 72 melakartas form 12 chakras. |
| **Alias** | Another common name for a raga. For example, Mechakalyani is usually just called Kalyani, and Dheerasankarabharanam is called Shankarabharanam. |

## Setup

You need **Java 17 or newer** and **Maven 3.6+**. Check with `java -version` and `mvn -version`.

```bash
git clone https://github.com/mitraiyer8-tech/Swara-Recognizer---CS193.git
cd Swara-Recognizer---CS193
mvn package
java -jar target/swara-recognizer.jar
```

The first time, `mvn package` downloads Gson and JUnit. It then runs the tests and builds `target/swara-recognizer.jar`.

## Usage

**Interactive prompt.** Check as many scales as you like and type `q` to quit:

```
$ java -jar target/swara-recognizer.jar
Swara Recognizer - type swaras (e.g. S R2 G3 M1 P D2 N3 S), or q to quit.
swaras> S R1 G3 M1 P D1 N3 S
You played: S R1 G3 M1 P D1 N3 S

 #  Raga                     Type              Fit  Raga notes played
 1  Mayamalavagowla          melakarta 15     100%  7 of 7
 2  Dhenuka                  melakarta 9       86%  6 of 7
 ...
Best match: Mayamalavagowla (melakarta 15)
  Also called: Mayamalavagaula
  Arohanam:   S R1 G3 M1 P D1 N3 S
  Avarohanam: S N3 D1 P M1 G3 R1 S
swaras> q
```

**One scale from the command line:**

```bash
java -jar target/swara-recognizer.jar S R2 G2 M1 P D2 N2 S
```

**Look up a raga by name.** The lookup ignores case and spaces, and it accepts common alternate names (Kalyani, Shankarabharanam, Todi, Pantuvarali):

```
$ java -jar target/swara-recognizer.jar --lookup kalyani
Mechakalyani (melakarta 65)
  Also called: Kalyani
  Arohanam:   S R2 G3 M2 P D2 N3 S
  Avarohanam: S N3 D2 P M2 G3 R2 S
```

If the name isn't found, the tool suggests ragas that start with the same letters.

**Help:** `java -jar target/swara-recognizer.jar --help`

**Swara names:** `S`, `R1 R2 R3`, `G1 G2 G3`, `M1 M2`, `P`, `D1 D2 D3`, `N1 N2 N3`. You can type them in any case and separate them with spaces or commas. A bare `R` (or `G`, `M`, `D`, `N`) is rejected with a hint, because the variant number decides the raga.

**Exit codes:** `0` means success, `1` means invalid input, and `2` means the raga data could not be loaded.

## How matching works

1. Each swara maps to a pitch, counted in semitones above Sa. Some names share a pitch (R2 = G1, R3 = G2, D2 = N1, D3 = N2), so the tool compares pitches rather than spellings.
2. **Fit** is the percentage of the distinct notes you typed that are in the raga.
3. Ties on fit are broken by **coverage**: how many of the raga's notes you actually played. The smallest raga that explains everything you typed comes first.
4. The top 5 are printed. If no raga has 100% fit, the tool warns you that one of your notes is probably wrong. If several ragas tie, it asks you to play more notes.

The 72 melakartas live in `src/main/resources/ragas.json`. They were entered by hand, so a unit test regenerates every melakarta from the chakra rule and compares it with the file. The rule: 1–36 use M1 and 37–72 use M2; the chakra (block of six) fixes R and G; the position inside the chakra fixes D and N.

## Try it yourself

Copy any of these into a terminal from the project folder, after `mvn package`. The expected results were checked against the program.

### Recognizing well-known ragas

| Command | Best match |
|---|---|
| `java -jar target/swara-recognizer.jar S R1 G3 M1 P D1 N3 S` | Mayamalavagowla (melakarta 15) |
| `java -jar target/swara-recognizer.jar S R2 G2 M1 P D2 N2 S` | Kharaharapriya (melakarta 22) |
| `java -jar target/swara-recognizer.jar S R2 G3 M1 P D2 N3 S` | Dheerasankarabharanam / Shankarabharanam (melakarta 29) |
| `java -jar target/swara-recognizer.jar S R2 G3 M2 P D2 N3 S` | Mechakalyani / Kalyani (melakarta 65) |
| `java -jar target/swara-recognizer.jar S R1 G2 M1 P D1 N2 S` | Hanumatodi / Todi (melakarta 8) |
| `java -jar target/swara-recognizer.jar S R2 G3 M1 P D2 N2 S` | Harikambhoji (melakarta 28) |

Each one shows 100% fit and "7 of 7" raga notes played.

### Input the program is flexible about

| Command | What it shows |
|---|---|
| `java -jar target/swara-recognizer.jar S N3 D1 P M1 G3 R1 S` | Notes typed **descending** still find Mayamalavagowla |
| `java -jar target/swara-recognizer.jar s, r2, g3, m1, p, d2, n3, s` | **Lowercase and commas** work: Dheerasankarabharanam |
| `java -jar target/swara-recognizer.jar S G1 G2 M1 P D2 N2 S` | **Enharmonic spelling** (G1 is the same pitch as R2) still finds Kharaharapriya |

### When the notes are ambiguous

| Command | What it shows |
|---|---|
| `java -jar target/swara-recognizer.jar S R2 G3 M2 P D2 N3 M1` | Both M1 and M2 were typed, so no raga fits perfectly. The top two (Dheerasankarabharanam and Mechakalyani) are tied at 88%, and the program warns `No raga contains every note you played` |
| `java -jar target/swara-recognizer.jar S R2 G3 P` | Only 4 notes fit 12 ragas equally well, so the program says `12 ragas fit these notes equally well - play more notes` |

### Bad input (shows an error, never crashes)

| Command | Message | Exit code |
|---|---|---|
| `java -jar target/swara-recognizer.jar S R G3` | `'R' needs a variant number, e.g. R1, R2 or R3` | 1 |
| `java -jar target/swara-recognizer.jar S M G3` | `'M' needs a variant number: M1 or M2` | 1 |
| `java -jar target/swara-recognizer.jar S X9` | `'X9' is not a swara. Use S, R1-R3, ...` | 1 |

To see the exit code, run `echo $?` right after the command (Git Bash, Mac or Linux), or `$LASTEXITCODE` in PowerShell.

### Looking up ragas by name

| Command | Result |
|---|---|
| `java -jar target/swara-recognizer.jar --lookup kalyani` | Mechakalyani (melakarta 65) |
| `java -jar target/swara-recognizer.jar --lookup Shankarabharanam` | Dheerasankarabharanam (melakarta 29) |
| `java -jar target/swara-recognizer.jar --lookup todi` | Hanumatodi (melakarta 8) |
| `java -jar target/swara-recognizer.jar --lookup maya malava gowla` | Mayamalavagowla (melakarta 15); spaces are ignored |
| `java -jar target/swara-recognizer.jar --lookup Kharahara` | `no raga named 'Kharahara'` and `Did you mean: Kharaharapriya?` |
| `java -jar target/swara-recognizer.jar --lookup` | `--lookup needs a raga name, e.g. --lookup Kalyani` |

### Interactive session

Run `java -jar target/swara-recognizer.jar` with nothing after it, then type these one line at a time:

```
swaras> S R G3
Error: 'R' needs a variant number, e.g. R1, R2 or R3
swaras>
swaras> S R2 G2 M1 P D2 N2 S
...
Best match: Kharaharapriya (melakarta 22)
swaras> q
```

A bad line shows an error and the prompt comes back. An empty line is ignored. `q`, `quit` or `exit` ends the session.

## Project structure

| File | Responsibility |
|---|---|
| `Swara.java` | The 16 swara names and their semitone positions |
| `SwaraParser.java` | Turns a typed line into swaras, with user-friendly errors |
| `Raga.java` / `RagaDatabase.java` | Raga model, plus Gson loading, validation and name lookup for `ragas.json` |
| `RagaMatcher.java` / `MatchResult.java` | Scoring and ranking |
| `ResultPrinter.java` | Terminal table output |
| `RecognizerCli.java` / `Main.java` | Argument handling and the interactive loop |

See `System Diagram.png` for the program flow.

## Roadmap

MVP:
- [x] Parse typed swara input (S R2 G3 M1 P D2 N3 S)
- [x] Raga database: the 72 melakartas, loaded from `ragas.json`
- [x] Scoring: percentage of input notes that fit each raga
- [x] Print the top 5 matches, ranked

Schedule:
- [ ] Check arohanam/avarohanam order, not just the note set
- [ ] Add janya ragas to the database
- [ ] "Guess the raga" quiz mode
- [ ] Read note sequences from a text file
- [x] Show a raga's notes when you look it up by name (`--lookup`)

Later:
- [ ] Audio input: read WAV files (`javax.sound.sampled`), detect pitch with TarsosDSP, and convert frequencies to swaras

## Tech stack

- Language: Java 17
- Build tool: Maven
- Libraries: Gson (reading `ragas.json`), JUnit 4 (tests)
- Data storage: `ragas.json`, bundled into the jar; results are printed to the console
- Data sources: raga definitions entered by hand from public references such as the Melakarta chart

## What changed between ideation and implementation

- **Audio input is deferred.** The typed-swara recognizer is the MVP. TarsosDSP, WAV reading and ffmpeg are not in the build yet; they are listed under *Later* in the Roadmap.
- **The raga data is JSON (`ragas.json`), not CSV,** because each raga needs two ordered note lists (arohanam and avarohanam).
- **Matching compares pitches instead of swara names,** so enharmonic spellings like G1/R2 still match.
- **Top 5 matches are shown,** from the planned range of 3 to 5.

