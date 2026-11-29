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

- [Design artifacts](design/README.md) contains the revised sequence diagrams, focused class diagram, pattern diagrams, and constraints and NFR document.
- `Inventory.ItemCreator` defines the Factory Method used by `StandardItemCreator` when registering goods.
- `SalesFacade` is the JavaFX checkout entry point for availability, pricing, deduction, receipts, and cancellation.
- [Route A test cases and actual results](TESTING.md) cover both workflows and transaction consistency.
- [Sprint planning evidence](SPRINT_PLANNING_EVIDENCE.md) records the available team history.

[Submission record](SUBMISSION.md) lists the repository, GitHub Project, milestone, and evidence links.

[Working Word report](PearlMart-Milestone-2-Working-Report.docx)
