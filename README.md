# gym-threshold-lab

_Working notes for a small project. Early and small. The flow works end to end in the sample, but expect rough edges._

## Where it is at

Helps you pick a match threshold for the members from your own photos instead of guessing. The use case I had in mind: members look at the tablet on the turnstile and the gate opens on a match.

The biometric part is the FaceOnLive on-device SDK (https://github.com/FaceOnLive/Face-Recognition-SDK-Android); this repo is the app around it.

## What I learned

- It is only as good as your sample. Fifty faces from one office will not predict a public gate.
- The sweep maths is plain Kotlin with unit tests in `app/src/test`, so you can trust or change it without a phone.
- Keep the test photos off the repo. `.gitignore` already skips common image extensions.
- Lighting swings a lot between early morning and evening, so enrol members under both if you can.

## Rough edges

- No instrumented tests that need a licence, so the SDK calls are only exercised by hand.
- The UI is deliberately plain.
- Thresholds (0.80 match, 0.50 liveness) are a first guess, not a measurement.

## Next

- [x] Pairwise comparison across a batch
- [ ] CSV export of the sweep
- [ ] Plot FAR/FRR curves
- [ ] Separate runs per lighting condition
- [ ] Pick the threshold for a target FAR automatically

## Running it

- **SDK:** The SDK is not in this repo. Get it from FaceOnLive (https://github.com/FaceOnLive/Face-Recognition-SDK-Android) and put the aar in `app/libs/`.
- **Licence:** Copy `local.properties.example` to `local.properties` and set `face.license`. Licences are issued against a machine code (see `FaceSdk.machineCode`).
- **Build:** Open the folder in Android Studio (Hedgehog or newer, JDK 17) and let Gradle sync.
- **Device:** Plug in an arm64 phone and run the `app` configuration.
- **Try it:** Select a folder's worth of photos named `person_1.jpg`, `person_2.jpg`... and read the table.

## See also

Related: [idv-agent](https://github.com/faceonlive/idv-agent) runs ID document reading, liveness and 1:1 matching end to end if you want more than the on-device check.
