## What and why

<!-- One or two sentences: which test, object or suite you changed, and why. -->

## How I tested it

- Suite or test case run locally:
- Result (passed / failed, and why):
- Lab preset and data (e.g. Clean, after Reset lab data):

## Reviewer checklist (Days 1 and 2)

- [ ] Stable selectors: test ids or accessibility IDs, no absolute paths, no styling classes on their own
- [ ] Real assertions: the test checks content and outcomes, not only that an element is present
- [ ] Waits, not delays: wait for ready before acting and for the result after, no `delay(...)`
- [ ] No secrets: no plain passwords, tokens or API keys in tests, profiles or data files
- [ ] No copied steps: shared steps are called (`Common/CM_...`) or a keyword
- [ ] Names follow the conventions (`TC_`, `CM_`, `TS_`, `txt_`/`btn_`/`lbl_` objects) and the test sits in the right platform folder
- [ ] The test has been seen to fail at least once (it can catch the bug it is for)
