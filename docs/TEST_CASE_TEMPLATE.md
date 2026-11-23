# Test Case Template — Milestone 2

Choose **one** route: A (at least 3 functional cases for each of UC04 and UC13; 6 total), or B (at least 4 functional cases for one UC plus experimental verification of one specified measurable NFR).

| ID | UC / NFR | Scenario | Technique | Test input / preconditions | Expected result | Actual result | Pass/Fail | Evidence link |
|---|---|---|---|---|---|---|---|---|
| T01 | UC04 | Valid new item | Equivalence partitioning | TBD | Item registered and stock movement recorded | Not executed | Pending | |
| T02 | UC04 | Invalid quantity | Boundary analysis | TBD | Validation error; no stock change | Not executed | Pending | |
| T03 | UC04 | Existing item increase | State transition | TBD | Quantity increases and movement recorded | Not executed | Pending | |
| T04 | UC13 | Valid sale | Equivalence partitioning | TBD | Receipt and exactly one deduction | Not executed | Pending | |
| T05 | UC13 | Insufficient stock | Boundary analysis | TBD | Rejected without partial deduction | Not executed | Pending | |
| T06 | UC13 | Cancel pending sale | State transition | TBD | Cancel recorded, stock unchanged | Not executed | Pending | |

Add confirmation-twice and multi-item failure cases if feasible. Fill actual results only after running the application.
