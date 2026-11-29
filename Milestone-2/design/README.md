# Milestone 2 design artifacts

## Latest sequence diagrams

The files below are the current UC04 and UC13 models and exports for the Milestone 2 report. This revision supersedes the earlier `PearlMart Design Sequence Diagrams.vpp` copies in the repository.

- [Editable Visual Paradigm project](PearlMart%20Design%20Sequence%20Diagrams%20-%20Updated.vpp)
- [UC04 Add Goods (PNG)](UC04%20-%20Add%20Goods.png) shows the JavaFX boundary, controller, and `InventoryService` handling lookup, preview, the duplicate recheck on confirmation, and recovery if a write fails.
- [UC13 Process Sale (PNG)](UC13%20-%20Process%20Sale.png) shows `SaleService`, the availability, pricing and cancellation services, `SaleItem` subtotals, and receipt generation. Pricing goes through `SaleService`, and the controller converts the payable `BigDecimal` to `double` for the view.

[Class-alignment revision](https://github.com/sa2305215/PearlMart-Milestone2/commit/85e824cf4596083d8e0eb43940a12431e56b2e07)

The sequence diagrams use the participants and operation names declared in the [focused class model](updatedMS2CD.vpp). The Add Goods factory is referenced by an attribute in that model, so its internal call is folded into the new-item flow. The cancellation branch details the work performed by `CancelReceiptService` after confirmation. The class model leaves the service’s caller unspecified. The [prototype README](../README.md) identifies the Java implementation entry points.

## Focused class diagram

- [Class diagram image](updatedMS2CD.jpg.jpeg)
- [Editable class diagram](updatedMS2CD.vpp)

## Constraints and design patterns

- [Constraints, NFRs, and assumptions](Constraints-NFRs-Assumptions%201.docx)
- [Factory Method UML](Factory%20Method%20-%20Inventory%20Item%20Creation.png)
- [Facade UML](Facade%20-%20Sales%20Processing.png)
- [Editable pattern diagrams](PearlMart%20Design%20Patterns.vpp)
