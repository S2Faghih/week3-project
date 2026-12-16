# ExpenseSplit

ExpenseSplit is an Android app for sharing group expenses and calculating who should pay whom. It was completed for the Week 3 Jetpack Compose workshop using the provided project, reusable components, settlement calculator, and Figma references.

All amounts are whole tomans. Expenses are divided equally among the selected participants, and the person who pays can be included in or excluded from that selection.

## Features

- Create groups from Home and open the selected group.
- Add members with inline validation for an empty name.
- Record an expense title, amount, payer, and participants.
- Validate required fields while preserving the expense draft.
- Show a receipt with expense details, the group total, and named settlement transfers.
- Display separate states for an empty receipt and a receipt with no outstanding payments.
- Retain group data when navigating within the same running app process.
- Support light/dark themes, keyboard-aware scrolling, and adaptive receipt rows for larger text.

## Requirements

| Tool or setting          | Project version |
| ------------------------ | --------------- |
| Gradle JDK               | 17              |
| Gradle Wrapper           | 8.9             |
| Android Gradle Plugin    | 8.7.3           |
| Kotlin                   | 2.0.21          |
| Compose BOM              | 2024.12.01      |
| Compile / target SDK     | 35              |
| Minimum device API       | 24              |
| Java / Kotlin JVM target | 11              |

Use Android Studio with Android SDK Platform 35 and Android SDK Platform-Tools installed. Configure the local SDK location through Android Studio or `local.properties`.

## Open and run

1. Clone the public fork being used for the assignment.
2. Open the repository root in Android Studio, selecting the directory containing `settings.gradle.kts`.
3. Set the Gradle JDK to JDK 17 and complete Gradle Sync.
4. Start an Android emulator or connect an Android phone with USB debugging enabled. Accept the debugging authorization on the phone.
5. Select the device and run the `app` configuration.

The application ID is `com.mse.expensesplit`.

### Windows PowerShell

Run these commands from the repository root.

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest
.\gradlew.bat :app:installDebug
```

The terminal needs access to a compatible JDK. If necessary, set `JAVA_HOME` to the actual JDK 17 installation directory for the current terminal session.

### Linux / macOS

```bash
./gradlew :app:assembleDebug :app:testDebugUnitTest
./gradlew :app:installDebug
```

If the wrapper lacks execution permission, use `chmod +x gradlew`. A wrapper copied from a Windows ZIP may also require LF line endings.

### Device commands

If `adb` is available on the command path, check the device and launch the installed app with these commands.

```bash
adb devices
adb shell am start -n com.mse.expensesplit/.MainActivity
```

When several devices are connected, select the intended device using `adb -s SERIAL` for device-specific commands.

### Build outputs

| Output                | Location                                               |
| --------------------- | ------------------------------------------------------ |
| Debug APK             | `app/build/outputs/apk/debug/app-debug.apk`            |
| Unit-test HTML report | `app/build/reports/tests/testDebugUnitTest/index.html` |
| Unit-test XML results | `app/build/test-results/testDebugUnitTest/`            |

## Using the app

1. Tap **+** on Home, enter a group name, and choose **Create**.
2. Open the group. A group without expenses opens the expense-entry flow. A group with expenses opens its receipt.
3. Add people using **Member name** and **Add member**.
4. Enter the expense title and amount, choose a payer, and select the members sharing the expense.
5. Tap **Save expense**. A valid submission adds one expense and shows the updated receipt.
6. Use **Add expense** on the receipt to enter another expense. Return to Home to open another group.

A fresh expense amount starts at `0`. Replace it with a positive whole-toman amount before saving.

### Validation

| Input or state                                 | Behavior                                                                 |
| ---------------------------------------------- | ------------------------------------------------------------------------ |
| Empty group name                               | Create remains disabled.                                                 |
| Blank member name submitted through Add member | An inline member-name error appears and no member is added.              |
| Group with no members                          | The form asks the user to add at least one member. Save adds no expense. |
| Blank expense title                            | An inline title error appears.                                           |
| Empty, zero, invalid, or out-of-range amount   | Submission is rejected. The amount must be a positive `Long`.            |
| Missing payer when members exist               | The form requests a payer.                                               |
| No selected participants when members exist    | The form requests at least one participant.                              |

The payer and participants must belong to the current group. The payer placeholder is display text and is never treated as a member. The member-name field can remain blank when saving an otherwise valid expense.

Invalid expense submission preserves the draft and adds no expense. After a successful save, the expense draft resets and the amount returns to `0`. Supported Persian and Arabic decimal digits are normalized at screen level for safe amount parsing.

## Settlement examples

Use a separate group for each scenario when comparing these results.

| Expense                 | Payer | Participants    | Expected result                                               |
| ----------------------- | ----- | --------------- | ------------------------------------------------------------- |
| Taxi, 90,000 tomans     | Sara  | Sara, Ali, Nima | Ali pays Sara 30,000 and Nima pays Sara 30,000.               |
| Supplies, 90,000 tomans | Sara  | Ali, Nima       | Ali pays Sara 45,000 and Nima pays Sara 45,000.               |
| Personal, 45,000 tomans | Sara  | Sara            | The expense appears in the receipt and no transfer is needed. |

The existing calculator distributes any remaining whole tomans according to participant order. Multiple expenses are combined into the group's net settlement. The screen displays the calculator's output using member names.

## Data and navigation

`GroupStore` holds reactive group data in memory. Navigation passes the selected group ID to `GroupScreen`, and writes target that same group.

Returning to Home and reopening a group retains its members and expenses while the app process remains alive. Ending or restarting the process resets the store. A database or persistent expense history is outside this workshop implementation.

## Project structure

Source paths in the table are relative to `app/src/main/java/com/mse/expensesplit/`.

| Path                           | Responsibility                                               |
| ------------------------------ | ------------------------------------------------------------ |
| `MainActivity.kt`              | App entry point and Home/group navigation.                   |
| `data/GroupStore.kt`           | In-memory groups and member/expense operations.              |
| `data/SettlementCalculator.kt` | Models, equal splitting, balances, and settlement transfers. |
| `ui/screens/HomeScreen.kt`     | Home, group creation dialog, and `GroupRow`.                 |
| `ui/screens/GroupScreen.kt`    | Member entry, expense form, validation, and receipt states.  |
| `ui/components/Buttons.kt`     | Reusable primary and secondary buttons.                      |
| `ui/components/Inputs.kt`      | Reusable text, number, select, and text-select inputs.       |
| `ui/theme/`                    | Shared colors, typography, shapes, and dimension tokens.     |

Other repository paths include:

- `AGENTS.md` for repository instructions, scope, commands, and acceptance criteria.
- `docs/DesignMapping.md` for the Figma-to-code component and token mapping.
- `docs/design/` for the exported design references used during implementation and review.
- `app/src/test/java/com/mse/expensesplit/SettlementCalculatorTest.kt` for the seven supplied calculator tests.

## Reuse and design references

Expense entry uses `GroupStore.groupById`, `addMember`, and `addExpense`. Home uses `createGroup`, and the receipt uses `SettlementCalculator.calculateTransfers`.

The screens reuse `PrimaryButton`, `SecondaryButton`, `TextInput`, `NumberInput`, `SelectInput`, and `GroupRow`. Styling uses `MaterialTheme` and `Dimens`. Screen-specific validation, amount formatting, and adaptive layout connect these existing implementations to the user flow.

The calculator, supplied calculator tests, reusable button/input files, and `ui/theme/` were kept unchanged for the workshop.

The design reference is the Expense Splitter Figma file. Its relevant frames cover empty Home, group creation, populated Home, Add Expense, validation errors, and Receipt. Exported images were used after Figma MCP returned HTTP 451. The iterative review and correction process is recorded in the OpenCode conversations.

[Open the Figma reference](https://www.figma.com/community/file/1714242173389916229)

### Remaining visual difference

The Figma fields keep a caption inside a continuous outline above the value. The supplied input components pass their captions to Material 3 `OutlinedTextField`, which floats labels onto the top border when focused or filled.

The existing APIs do not expose an internal persistent-label layout. The implementation retains those components and recolors their existing outline and label locally for validation. This preserves reuse and the locked-file constraints, with a documented difference in label placement from Figma.

## Verification

The debug build, unit-test task, and installation on a Samsung phone succeeded during the workshop. The supplied suite contains seven calculator tests. Consult the generated XML/HTML report for the exact results of a local run.

Manual checks reported during the workshop covered:

- Invalid expense submission, visible validation messages, and draft retention.
- The 30,000- and 45,000-toman transfer scenarios above.
- A payer-only expense with no transfer.
- Returning to Home and reopening a group within the same process.
- Zero-member behavior and member entry.
- Reaching Save while the keyboard is open.
- Adaptive receipt layout with larger text.
- Basic TalkBack reading of touched receipt text.

Full TalkBack focus order and all control-state announcements remain unverified. The screenshot review and manual checks provide evidence for the tested states. The remaining label-placement difference is documented above.

To repeat the main checks, run the build/test commands, install the app, and exercise the scenarios using separate groups. Check both the expense list and settlement after an invalid or valid submission.

## Workshop hand-in

Push the final project code and `AGENTS.md` to the public fork. Prepare `Week3_{STUDENT_NUMBER}.zip` with these four files at its root:

| File            | Contents                                                                         |
| --------------- | -------------------------------------------------------------------------------- |
| `transcript.md` | Actual Markdown exports of the related OpenCode sessions in chronological order. |
| `repo.txt`      | Only the public fork URL.                                                        |
| `app-debug.apk` | The debug APK from the final project version.                                    |
| `demo.mp4`      | The agent-recorded demo of the running app.                                      |

The demo should show group creation, adding Sara/Ali/Nima, an incomplete submission with visible errors and an empty receipt, then Taxi for 90,000 tomans paid by Sara and shared by all three. Show the total and both 30,000-toman transfers to Sara. Review the saved video before submission and use a recording of the final app version.

Keep machine-specific configuration, credentials, Gradle/Kotlin caches, and generated build directories out of source commits. Store submission outputs separately from tracked application source.

## Troubleshooting

| Symptom                                                       | Check                                                                                                                                             |
| ------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------- |
| `JAVA_HOME` is missing or Gradle uses an incompatible runtime | Select JDK 17 in Android Studio and configure the terminal JDK separately if needed.                                                              |
| Android plugin or dependencies cannot be resolved             | Check connectivity, Gradle Offline Mode, and the required proxy configuration. Review the actual download error before changing project versions. |
| No authorized device appears                                  | Run `adb devices`, check the cable and USB debugging, and accept the authorization prompt on the phone.                                           |
| Groups disappear after the process restarts                   | This is expected for the workshop's in-memory store.                                                                                              |
| Figma MCP returns HTTP 451                                    | Use the exported references under `docs/design/` and document the access limitation.                                                              |
