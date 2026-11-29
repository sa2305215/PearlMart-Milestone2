# Milestone 2 design artifacts

## Latest sequence diagrams

These sequence diagrams follow the final class diagram supplied as `CD-Final.png`. Use the editable project and both PNGs below for the Milestone 2 report.

- [Editable Visual Paradigm project](PearlMart%20Design%20Sequence%20Diagrams%20-%20Updated.vpp)
- [UC04 Add Goods (PNG)](UC04%20-%20Add%20Goods.png) shows `InventoryService` calling `InventoryItemCreator.createItem(details, quantity)` on the new-item path and the `AddGoods.fxml` duplicate error path.
- [UC13 Process Sale (PNG)](UC13%20-%20Process%20Sale.png) shows the controller going through `SalesFacade` for checkout, pricing, cancellation, and receipt lookup. Successful completion calls `SalesReceipt.createReceipt(lines, totals)`.

The earlier sequence project copies are superseded. The [prototype README](../README.md) identifies the Java implementation entry points.

## Earlier focused class diagram

- [Earlier class diagram image](updatedMS2CD.jpg.jpeg)
- [Earlier editable class diagram](updatedMS2CD.vpp)

## Constraints and design patterns

- [Constraints, NFRs, and assumptions](Constraints-NFRs-Assumptions%201.docx)
- [Factory Method UML](Factory%20Method%20-%20Inventory%20Item%20Creation.png)
- [Facade UML](Facade%20-%20Sales%20Processing.png)
- [Editable pattern diagrams](PearlMart%20Design%20Patterns.vpp)
