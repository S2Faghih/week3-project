# ExpenseSplit — Week 3 Agent Instructions

ExpenseSplit is a Kotlin, Jetpack Compose, and Material 3 workshop app. Complete the group expense flow using the existing store, calculator, components, and design tokens. Follow the supplied Figma frames and record actual evidence of the work.

## Repository map

Kotlin source root: `app/src/main/java/com/mse/expensesplit/`.

| File or directory | Purpose |
| --- | --- |
| `MainActivity.kt` | Navigation from Home to `group/{groupId}`, passing the selected group ID. |
| `ui/screens/HomeScreen.kt` | Group creation, the group list, and the reusable `GroupRow`. |
| `ui/screens/GroupScreen.kt` | Main implementation entry point for members, expense entry, and the receipt. |
| `data/GroupStore.kt` | Reactive, in-memory group storage and member/expense operations. |
| `data/SettlementCalculator.kt` | Member, Expense, Balance, and Transfer models and settlement logic. |
| `ui/components/Buttons.kt` | Existing primary and secondary buttons. |
| `ui/components/Inputs.kt` | Existing text, number, select, and text-select inputs. |
| `ui/theme/` | Colors, typography, shapes, and dimension tokens. |

Additional paths from the repository root:

- `docs/DesignMapping.md` maps Figma components and tokens to Kotlin.
- `app/src/test/java/com/mse/expensesplit/SettlementCalculatorTest.kt` contains seven starter unit tests.
- `README.md`, `SETUP.md`, and `HANDOFF.md` provide starter context. Confirm their claims against the current code and observed behavior.

## Build and run

Run commands from the repository root, beside `settings.gradle.kts`.

The starter uses Android Gradle Plugin 8.7.3, Kotlin 2.0.21, and Gradle Wrapper 8.9. Use JDK 17 for Gradle and install Android SDK Platform 35. The code targets JVM 11. The minimum device API is 24 and target SDK is 35. Keep machine-specific SDK paths in `local.properties`.

| Task | Windows PowerShell | Linux / macOS |
| --- | --- | --- |
| Build debug APK | `.\gradlew.bat :app:assembleDebug` | `./gradlew :app:assembleDebug` |
| Run debug unit tests | `.\gradlew.bat :app:testDebugUnitTest` | `./gradlew :app:testDebugUnitTest` |
| Install on a connected device | `.\gradlew.bat :app:installDebug` | `./gradlew :app:installDebug` |

- APK output: `app/build/outputs/apk/debug/app-debug.apk`.
- Test report: `app/build/reports/tests/testDebugUnitTest/index.html`.
- Check device availability with `adb devices`.
- Launch with `adb shell am start -n com.mse.expensesplit/.MainActivity`. Use `adb -s SERIAL ...` when selecting a particular device.
- On Linux/macOS, repair CRLF line endings or the executable bit of `gradlew` locally if needed. Keep environment-only changes separate from feature changes.
- Report commands actually executed and their outcomes. Do not describe an unexecuted command as verified.

## Locked files and required reuse

Preserve these workshop files:

- `data/SettlementCalculator.kt` and its supplied tests.
- `ui/components/Buttons.kt` and `ui/components/Inputs.kt`.
- All files under `ui/theme/`.

Use the existing APIs instead of duplicating their implementations:

- `GroupStore.groupById`, `GroupStore.addMember`, and `GroupStore.addExpense`.
- `SettlementCalculator.calculateTransfers`, and `calculateBalances` if required by the design.
- `PrimaryButton`, `SecondaryButton`, `TextInput`, `NumberInput`, `SelectInput`, and `TextSelectInput` as appropriate to the design.
- `GroupRow` for existing group rows.
- `MaterialTheme.colorScheme`, `MaterialTheme.typography`, `MaterialTheme.shapes`, and `Dimens` for styling.

Implement screen-specific multi-participant selection using Compose controls. Use the existing inputs inside screen-level wrappers when additional error messages or decoration are needed. Do not recreate the calculator, reusable input/button components, or design system.

## Figma reference and screen flow

The user supplied screenshots showing Foundations, reusable components, and complete app frames. Inspect the connected file to obtain the exact frame names and node IDs. The relevant reference states include:

1. Empty Home.
2. Home with the New Group dialog.
3. Home with a group listed.
4. Add Expense.
5. Add Expense with validation errors.
6. Receipt.

Use Figma MCP to inspect these frames and map their components through `docs/DesignMapping.md`. A frame link includes its child elements. Discover relevant frame IDs from the file or page structure before requesting additional links. The user does not need to supply a separate link for every component.

Match the existing frames' layout, colors, spacing, typography, navigation, and validation states. Preserve the Add Expense and Receipt flow shown in the reference. Do not replace it with a different navigation pattern or introduce arbitrary visual changes. Report design details that remain unknown.

If a frame is unavailable, state which details could not be inspected and continue independent work such as verifying data contracts or running baseline tests. Claim visual fidelity only after comparison with the actual frame or supplied screenshot.

AGENTS.md is written in English. App labels and content should follow the supplied design. Check Persian names, numbers, and RTL behavior where applicable.

## Form and data behavior

- Resolve the open group through its navigation ID. Handle a missing group gracefully.
- A new group has no members or expenses. Allow member creation through the normal UI using `GroupStore.addMember(groupId, name)`.
- Trim member names. For a blank name, show an error beside the member field and add no member.
- Collect an expense title, whole-toman amount, payer, and at least one participant.
- Trim the title and reject a blank title. Parse the amount safely as `Long` and reject invalid, out-of-range, zero, or negative amounts. Normalize supported Persian or Arabic decimal digits before parsing as needed.
- The payer and all participants must belong to the open group. Store `Member.id` values rather than member names. Disambiguate duplicate display names with stable ID mappings.
- Keep payer selection independent of participant selection. A payer may participate in an expense or pay only for other members.
- Keep participant IDs unique and in a deterministic order, preferably group member order. The calculator distributes remaining whole tomans according to participant order.
- Show a clear error beside each invalid input. Preserve other draft values and add no expense until the form is valid.
- On a valid submit, construct `Expense` with named arguments and call `GroupStore.addExpense(groupId, expense)` exactly once from the event callback. Recomposition must not submit data.
- Clear or close the draft after successful submission and render updated group data from the store.
- The receipt must show recorded expenses, the group total, and transfers using member names and amounts in tomans.
- Obtain transfers from `SettlementCalculator.calculateTransfers(group.members, group.expenses)`. Do not implement splitting or settlement in the screen.
- Distinguish an empty expense list from a nonempty receipt with no outstanding transfers.
- Returning to Home and reopening the same group within the running app must retain members and expenses. The store is intentionally in memory and resets when its process ends.

## Acceptance checks

Use separate groups for these split scenarios:

| Scenario | Payer | Participants | Expected transfers |
| --- | --- | --- | --- |
| Taxi, 90,000 tomans | Sara | Sara, Ali, Nima | Ali pays Sara 30,000; Nima pays Sara 30,000. |
| Shared supplies, 90,000 tomans | Sara | Ali, Nima | Ali pays Sara 45,000; Nima pays Sara 45,000. |

Also check:

- Group creation and the empty group receipt.
- Blank member name validation.
- Blank title, zero amount, missing payer, and no selected participants. Invalid submission adds no receipt entry and retains the draft.
- One valid submit adds exactly one expense and updates the total and settlement.
- Returning to Home and reopening the same group retains its data during the same app session.
- An expense shared only by its payer produces no transfer.
- Both split scenarios still pass after a related fix.
- All seven supplied calculator tests pass and the debug APK builds.

Review light and dark themes, RTL, a narrow screen or large text, dropdowns, and access to Save with the keyboard open. Check a field label or focus order with TalkBack. Record one visual observation and one verified behavior.

The starter handoff mentions a dark-theme group-dialog issue. Reproduce it on the current app before deciding whether a scoped fix in `HomeScreen.kt` is needed. Use existing theme tokens.

## Workshop workflow

1. Observe the current request, `git status --short`, relevant code, and Figma frames. Preserve existing user changes.
2. Before feature edits, propose a short plan listing affected files, reusable APIs/components, reference frames, and a device check for each step. Wait for the user's approval. The user should inspect one named file and verify a claim in the plan.
3. Implement the approved form, store integration, expense list, and receipt in reviewable steps. Avoid unrelated architecture, database, dependency, or Gradle upgrades.
4. Review the diff against the design, acceptance criteria, and locked-file list. Report actual build, test, and device results and any checks still pending.
5. For a failed scenario, record expected and actual transfers, inspect `paidById` and `participantIds`, make a small cause-specific correction, and repeat the same scenario and the other split scenario. If both already pass, record the evidence and one remaining case to test.
6. Record a user decision and its evidence for the Observe / Decide / Act / Review reflection.

After preparing this guide, use a fresh agent session to demonstrate that it was loaded by stating the build/test command and one project rule before feature edits.

## Demo and submission

The demo video is required and must be recorded by the agent from the running app on an emulator or device. ADB recording is permitted. Select the intended device explicitly when more than one is connected.

The demo must show group creation, adding Sara/Ali/Nima, an incomplete submission with visible errors and an empty receipt, then a 90,000-toman taxi expense paid by Sara and shared by all three. Show the recorded expense, the 90,000 total, and the two 30,000-toman transfers to Sara.

The user must push the final code and `AGENTS.md` to their public fork. The submission archive is `Week3_{STUDENT_NUMBER}.zip` and contains:

- `transcript.md`: actual Markdown exports of the OpenCode conversations for this exercise, in chronological order.
- `repo.txt`: only the public fork URL.
- `app-debug.apk`: the APK built from the project.
- `demo.mp4`: the agent-recorded demo.

Use confirmed student and repository details. Report evidence truthfully. Do not fabricate conversations, successful runs, or recordings.

## Collaboration and usage limits

- Keep explanations and final reports concise and specific to the current step.
- Read only relevant files and Figma resources. Reuse inspected frame structures instead of fetching the same information repeatedly.
- Do not spawn subagents for this exercise.
- If dependency downloads or tool connections fail, report the primary error and a proposed next action. Do not enter repeated retry loops.
- Keep `local.properties`, `.gradle/`, `.kotlin/`, build outputs, credentials, recordings, and transcripts out of feature commits.
- Commit or push only when the user explicitly requests it.
