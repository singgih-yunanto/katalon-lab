# katalon-lab

[![CI](https://github.com/singgih-yunanto/katalon-lab/actions/workflows/ci.yml/badge.svg)](https://github.com/singgih-yunanto/katalon-lab/actions/workflows/ci.yml)

Reference Katalon Studio 11.7.0 project for the course *Katalon Studio for Test Automation* (3-day Core Skills), at the start of Day 3 (everything from Days 1 and 2, plus CI on GitHub Actions).
It runs against **Demo Shop 1.2.0** (`demo-shop.exe`, `http://localhost:8080`) and, from Day 2, the Demo Shop Android app
(`C:\Training\demo-shop.apk`) on an emulator.

## Before you run anything

1. Start `demo-shop.exe`. Open `http://localhost:8080/lab/toggles`, apply preset **Clean**, then **Reset lab data**.
2. Day 2 mobile tests: start the emulator (`adb devices` shows it) and set the Appium directory in Katalon
   (*Mobile Setup Guide*).
3. Each test's description names the preset it needs. Tests under `Web/Demos/` and `Clinic/` are meant to fail
   under their preset: that is the lesson.

## Layout

| Folder | What's in it |
|---|---|
| `Object Repository/` | One folder per platform: `Web/` by page (test ids, except the slide 14 and 21 demos), `Mobile/` by screen (accessibility IDs), `API/` request objects by resource |
| `Test Cases/Common/` | `CM_` callable steps: login, search, add to cart, API token |
| `Test Cases/Web/`, `Mobile/`, `API/`, `Data/` | One folder per platform; `TC_MB_` mobile, `TC_API_` API |
| `Test Suites/Web/`, `Mobile/`, `API/` | One folder per platform; `TS_Web_` web suites |
| `Test Cases/Lab/`, `Clinic/` | Lab reference solutions and the Day 1 troubleshooting clinic |
| `Data Files/`, `Data/` | `DF_` data files and their CSV files (relative paths, so a clone works anywhere) |
| `Keywords/common/Auth.groovy` | `common.Auth.loginAs`, the slide 17 custom keyword |
| `Profiles/default` | `baseUrl`, `username`, `password` (encrypted), and from Day 2 `baseApi`, `token`, `appPath` |

## Test cases

| Test case | What it shows |
|---|---|
| `Common/CM_Login` | Opens the browser and logs in. With waitForHome = true (the default) it ends when the welcome label is visible; negative tests pass false and check the error themselves. |
| `Common/CM_Search` | Searches for ${term} from the home page and waits for the results. Closes the promo panel if it appears. Call it after CM_Login. |
| `Common/CM_Add_First_Item` | Adds the first laptop to the cart and waits until the request has finished. Call it after CM_Login. |
| `Common/CM_API_Token` | Logs in through the API and stores the bearer token in GlobalVariable.token (slide 11 setup test). |
| `Web/TC_Login` | Slides 9 to 11: log in and check the welcome text and the URL. Preset Clean. |
| `Web/TC_Login_Wrong_Pass` | Wrong password shows the error. Preset Clean (with account lock off). |
| `Web/TC_Login_Locked` | locked_user is always locked. Preset Clean. |
| `Web/TC_Search` | Slides 15 and 17: built-in checks, one value against an expected value. Slide 17: breakpoint on the verifyElementText row. |
| `Web/TC_Add_To_Cart` | Slide 16: loop over a parameterized object. Reads the badge first and expects ${numOfItems} more, so leftover items don't break it. "laptop" has 6 results. |
| `Web/TC_Cart_Total` | Slide 15: a Groovy rule across several values: cart total = sum of the line amounts. Adds two items itself. Fails with preset Wrong cart total. |
| `Web/TC_Remove_Item` | Slide 19: the JavaScript confirm on Remove. Preset Clean. |
| `Web/TC_Checkout` | Slides 19 and 20: payment iFrame (switch out in finally), shadow DOM date picker, Pay, confirmation, and the order recorded as Paid. Preset Clean. |
| `Web/TC_Invoice_Window` | Slide 19 (if time): a new window. Needs at least one order (run Web/TC_Checkout first). |
| `Web/Demos/TC_Recorded` | Slide 12, after cleanup: renamed objects, stray click removed, a verification added. Reset lab data first (expects 1). |
| `Web/Demos/TC_Login_AbsPath` | Slide 14: absolute path. Breaks with presets "Absolute path, not found" and "Absolute path, wrong element". |
| `Web/Demos/TC_Login_ByClass` | Slide 14: styling class. With preset "Ambiguous class" it clicks Register. |
| `Web/Demos/TC_Login_Label` | Slide 14: relative to the label. Passes under every slide 14 preset. |
| `Web/Demos/TC_Waits` | Slide 18: wait for ready before you act, and for the result after. Preset "Waits demo"; Reset lab data before every run. |
| `Web/Demos/TC_Login_Spy` | Slide 21: the Spy object with Smart XPath alternatives. Preset "Release 2.0 ids", self-healing on (paid). |
| `Lab/TC_Lab_Scenario` | Day 2 slide 19 exercise, done: the Day 1 lab refactored. Login through the custom keyword, URLs from the profile, search term and product as variables (bound to DF_Search in Web/TS_Web_Lab_Data). Works with or without preset "Lab scenario". |
| `Clinic/TC_Clinic_01` | Clinic 01, passes about half the time (preset "Clinic 01: flaky"). Broken on purpose: fixed delay. |
| `Clinic/TC_Clinic_02` | Clinic 02, not clickable (preset "Clinic 02: not clickable"). The overlay never clears: an app defect. |
| `Clinic/TC_Clinic_03` | Clinic 03, wrong element (preset "Clinic 03: wrong element"). Broken on purpose: styling class. |
| `Clinic/TC_Clinic_04` | Clinic 04, green but wrong (preset "Clinic 04: green but wrong"). Broken on purpose: presence check only. |
| `Clinic/TC_Clinic_05` | Clinic 05, Loading price... (preset "Clinic 05: Loading price..."). Broken on purpose: no wait for clickable or for the badge. |
| `Clinic/Solutions/TC_Clinic_01_Fixed` | Clinic 01 fixed: explicit waits, asserted. |
| `Clinic/Solutions/TC_Clinic_03_Fixed` | Clinic 03 fixed: the test id locator. |
| `Clinic/Solutions/TC_Clinic_04_Fixed` | Clinic 04 fixed: verify the text, not just presence. |
| `Clinic/Solutions/TC_Clinic_05_Fixed` | Clinic 05 fixed: wait until clickable (asserted), then wait for the badge. Reset lab data first. |
| `Mobile/TC_MB_Login` | Slide 7: the first mobile test. Clean install every run (startApplication ..., true). Call it with closeApp = false to stay logged in. |
| `Mobile/TC_MB_Locators` | Slide 6: which locator survives a release. Clean: all four found. Preset Mobile: login redesign: only btn_login (accessibility ID). |
| `Mobile/TC_MB_Add_To_Cart` | Slide 8, all fixes in: reads the badge first (the cart lives on the server), scrolls to the off-screen Webcam row, waits for the badge to go up by one. |
| `Mobile/TC_MB_Checkout` | Module 4: cart, checkout with reference TEST-001, confirmation, status Paid, and the same total as the cart. Preset Clean. |
| `Lab/TC_MB_Lab` | Module 4 lab reference solution. Preset "Mobile lab": 5 s start, 3 s product list, location prompt, cart kept. Ends with the cross-layer check: the order placed on the phone is in GET /orders?status=paid. |
| `API/TC_API_Orders` | Slides 11 and 12: status code, a field, the schema and the business rule. Needs a paid order (run Web/TC_Checkout first). Preset API field renamed: the status passes, the schema check fails. |
| `API/TC_API_Chain` | Slide 13: create 201, read 200, update 200, delete 204 in finally, so a failure in the middle leaves no order behind. |
| `API/TC_API_Negative` | Slide 14: one block per row, each checks the status AND the error field. Creates its own order for the 403 row and deletes it at the end. includeExpired = true adds the expired-token row (preset Short-lived API tokens, waits 35 s). |
| `Data/TC_Login_Data` | Slides 15 and 16: one login test, many inputs. Bound to DF_User_Login in Web/TS_Web_Login_Data (paid), or looped by TC_Login_Data_Wrapper (free). |
| `Data/TC_Login_Data_Wrapper` | Slide 16, free-edition fallback: reads DF_User_Login and calls Data/TC_Login_Data once per row. |

## Suites

- `Web/TS_Web_Smoke`
- `Web/TS_Web_Regression`
- `Web/TS_Web_Login_Data`
- `Web/TS_Web_Lab_Data`
- `API/TS_API`
- `Mobile/TS_Mobile`

Suites sit in one folder per platform. `Web/TS_Web_Smoke` (and, from Day 2, `API/TS_API`) is the CI gate: a thin happy path that finishes in minutes. Regression runs before a release.

## Conventions

- Object names: `txt_` input, `btn_` button, `lbl_` text, `lnk_` link, `lst_` list, `pnl_` panel, `frm_` frame, `sh_` shadow host.
  `_is` objects take a parameter (`${count}`, `${name}`).
- No fixed delays. Wait for ready before you act and for the result after. The only `delay` is the expired-token row in
  `API/TC_API_Negative`, where waiting is the test.
- No secrets in Git: the profile holds the lab account only. In CI, pass real values with `-g_<variable>=` from a credential.

## How we change tests (Day 3)

`main` is protected: nobody pushes to it directly.

1. **Pull** the latest `main` (Katalon: Git › Pull).
2. **Branch:** `feature/<your-name>-<topic>`, e.g. `feature/ani-search-mouse` (Git › Create Branch).
3. **Change and run** the test locally; see it pass, and see it fail once.
4. **Commit** small, with a message that says what and why (Git › Commit), then **Push**.
5. **Open a pull request** on GitHub. Fill in the template.
6. **CI runs** (`.github/workflows/ci.yml`): `project-check` (case-sensitive paths, no absolute paths, no fixed delays,
   no secrets) on every pull request, and `katalon-smoke` (`Web/TS_Web_Smoke`, then `API/TS_API`, on a Windows runner
   against Demo Shop) when the repository has the `KATALON_API_KEY` secret.
7. **Another tester reviews** against the checklist and approves. Merge needs one approval and a green `project-check`.
8. **Squash and merge**, delete the branch, everyone pulls.

Run the project check yourself before you push: `python tools/ci/check_project.py .`

This project is generated by `tools/gen_katalon_lab.py` in the course folder. Rerunning it rewrites the folders listed at
the top of that script.
