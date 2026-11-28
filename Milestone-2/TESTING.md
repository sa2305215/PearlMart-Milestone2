# Route A functional testing

## Test plan and traceability

The team selected Route A in the [original test plan discussion for issue #6](https://github.com/sa2305215/PearlMart-Milestone2/issues/6#issuecomment-7219758149). Route A requires at least three functional cases per use case. The current suite contains three UC04 cases and four UC13 cases. The matrix below records the planned inputs and expected outcomes. The results section links the Windows execution evidence tracked in [issue #10](https://github.com/sa2305215/PearlMart-Milestone2/issues/10).

Run `mvn clean test` from `Milestone-2`. Each JUnit case starts with fresh in-memory inventory. The automated cases exercise the same inventory and sales methods used by JavaFX. Run the GUI separately on Windows 11 to verify navigation, validation feedback, totals, receipts, and live stock refresh.

| Case | Technique and test data | Expected result |
| --- | --- | --- |
| UC04 register | Valid equivalence partition. Register R / 101 with quantity 4. | Barcode lookup returns 4 and one +4 movement exists. |
| UC04 restock | State transition. R starts at 4. Restock 3 using barcode 101. | Both identifiers yield 7 and one additional +3 movement exists. |
| UC04 reject | Duplicate barcode and boundary value 0. | Both requests fail. Stock and movement history are unchanged. |
| UC13 confirm | State transition. Buy two R and one S at QAR 50 each. Confirm twice. | QAR 150.00 less QAR 7.50 discount. One receipt, two deductions, and second confirmation rejected. |
| UC13 reject | Invalid item partition and upper boundary +1. Request 5 of 4 available. | Both lines fail, no receipt, no stock deduction. |
| UC13 cancel | State transition with two pending units. | One cancellation record, no completed receipt, no deduction. |
| UC13 recheck | Pending quantity 2, then available stock drops to 1 on the second line. | Confirmation fails and neither line is deducted by the pending sale. |

## Actual results

All seven cases passed on the GitHub-hosted Windows runner with Temurin JDK 21. Maven reported seven tests, zero failures, zero errors, and zero skips. The actual outcomes matched every expected result in the table. [Workflow run](https://github.com/sa2305215/PearlMart-Milestone2/actions/runs/46174700189) · [Maven job log](https://github.com/sa2305215/PearlMart-Milestone2/actions/runs/46174700189/job/141070657059) · [Surefire reports](https://github.com/sa2305215/PearlMart-Milestone2/actions/runs/46174700189/artifacts/15274019598).

Interactive Windows 11 GUI verification remains pending. Capture a successful stock addition, a confirmed sale and receipt, an insufficient-stock error, and a cancellation. These screenshots exercise the interface beyond the automated service tests.
