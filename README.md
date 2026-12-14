# Chào: learn Vietnamese

A free Android app for learning basic Vietnamese, made for practicing with a real Vietnamese speaker.

- **Learn:** nearly 1,300 words and phrases in 43 topics, from greetings and pronouns to food, cooking,
  feelings, plans, texting shorthand and grammar patterns. Each lesson opens with a short tip.
- **Review:** spaced repetition (Leitner boxes) brings each word back just before you'd forget it.
  Mistakes come back at the end of a session. No hearts, no lives, no ads.
- **Talk:** a phrasebook for real conversations, a search across every word, a full-screen "show your
  friend" view, and **My words** for anything your friend teaches you (it joins your reviews).
- **Guide:** the six tones, tricky sounds, choosing "I" and "you" by age, and Northern vs Southern words.

Audio uses the phone's own Vietnamese text-to-speech voice (free, offline once installed). Speaking
exercises use the phone's speech recognition.

## Install

Open the latest release on the [Releases page](../../releases/latest) and tap the `.apk`. Later versions
install over it and keep your progress. The app checks for new versions by itself.

## Build

GitHub Actions builds everything: `ci.yml` runs lint and tests on every push; `release.yml` builds the signed
APK, starts it on an emulator, and publishes a release when `VERSION` changes on `main`.

## Course content

The course lives in plain text in `app/src/main/assets/course/`, one file per section:

```
@ Section
# Unit title | blurb
> tip (for the unit, or for the lesson when it follows ##)
## Lesson title
Vietnamese | English | optional note | other accepted answers; separated by semicolons
```

`CourseTest` checks every line: no duplicates, enough safe wrong options for every question, and a phrasebook
that points at real items.

The previous app in this repo (Ballot) is kept on the `ballot-archive` branch.
