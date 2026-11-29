# PearlMart Milestone 2

## Build and run on Windows 11

Install JDK 21 and Maven 3.9, and ensure `java -version` and `mvn -version` both report JDK 21. From this directory:

```powershell
mvn clean test
mvn javafx:run
```

Maven downloads JavaFX and JUnit. The app loads three sample items from
`src/main/resources/sample-inventory.tsv`. In Add Goods, register a new ID and barcode,
or enter an existing ID or barcode and increase its quantity. In Process Sale, start a
sale, set quantities for one or more items, calculate the total, then confirm or cancel.
Both tabs use the same in-memory inventory. Closing the app discards session data.

A sale line keeps the price captured when it was added. Setting the same item again
changes its quantity. At confirmation, every line is checked before stock is updated.
The prototype applies a 5% demonstration discount for subtotals of QAR 100 or more.
Tax defaults to 0%. These values are prototype assumptions, supplied as
`SalesFacade.PricingRules` at startup. Adjustments round to two decimal places.

[Scrum and GitHub evidence](SCRUM_EVIDENCE.md)

## Design and verification

- `design/` contains the existing Visual Paradigm models, image exports, and constraints/NFR material.
- `Inventory.ItemCreator` defines the Factory Method used by `StandardItemCreator` when registering goods.
- `SalesFacade` is the JavaFX checkout entry point for availability, pricing, deduction, receipts, and cancellation.
- [Route A test cases and actual results](TESTING.md) cover both workflows and transaction consistency.
- [Sprint planning evidence](../docs/SPRINT_PLANNING_EVIDENCE.md) records the available team history.

[Repository](https://github.com/sa2305215/PearlMart-Milestone2) · [Projects](https://github.com/users/sa2305215/projects/3) · [Milestones](https://github.com/sa2305215/PearlMart-Milestone2/milestone/1)

[Windows CI evidence](https://github.com/sa2305215/PearlMart-Milestone2/actions/runs/46174700189) · [Verified implementation commit](https://github.com/sa2305215/PearlMart-Milestone2/commit/84112ce8d5a248da861a362496fcdafab3c9f002)

[Working Word report](PearlMart-Milestone-2-Working-Report.docx)
