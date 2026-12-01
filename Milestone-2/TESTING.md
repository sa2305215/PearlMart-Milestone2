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

All seven cases passed on the GitHub-hosted Windows runner with Temurin JDK 21. Maven reported seven tests, zero failures, zero errors, and zero skips. JUnit assertions passed for each expected result in the table. [Workflow run](https://github.com/sa2305215/PearlMart-Milestone2/actions/runs/46174700189) · [Maven job log](https://github.com/sa2305215/PearlMart-Milestone2/actions/runs/46174700189/job/141070657059) · [Downloadable Surefire reports (GitHub sign-in may be required)](https://github.com/sa2305215/PearlMart-Milestone2/actions/runs/46174700189/artifacts/15274019598).


## Interactive demo

The [report screenshot excerpts](evidence/pearlmart-interactive-demo.pdf) document manual checks of the JavaFX workflows.

| Cases | Visible outcome | Evidence PDF pages |
| --- | --- | --- |
| AG-01–AG-03 | New item registered with 15 units, existing Milk stock increased from 10 to 15, and a zero quantity was rejected. | 1–2 |
| PS-01–PS-02 | Single-line and multiline sales produced receipts. Add Goods lookups showed the reduced quantities after checkout. | 3–4 |
| PS-03 | A request for 8 units of Rice was rejected with 5 available. | 4 |
| PS-06 | The pending sale was cancelled and a subsequent Add Goods lookup showed Milk stock still at 10. | 4–5 |

The report screenshots use a different demo configuration from the CI-tested prototype on `main`. The sale screenshots show a 5% tax setting, while the repository prototype defaults to 0% tax. The screenshot excerpts do not independently identify the OS version. The [Windows CI run](https://github.com/sa2305215/PearlMart-Milestone2/actions/runs/46174700189) verifies compilation and the seven automated cases for the source and Maven configuration on `main`.
