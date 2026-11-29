# PearlMart Inventory Management System

The JavaFX prototype implements UC04 Add Goods and UC13 Process Sale using one shared inventory. The sale workflow includes UC14 stock verification, UC15 payable amount calculation, UC16 discount and tax rules, and UC17 pending-sale cancellation.

## Team

| Member | GitHub username | Scrum role | Milestone 2 responsibilities |
| --- | --- | --- | --- |
| Sarah Al-Hajri | `sa2305215` | Scrum Master | Maintained the backlog and sprint planning record and prepared the UC04 and UC13 sequence diagrams. |
| Shamma Alkaabi | `sa2402368` | Product Owner | Reviewed the sequence diagrams and contributed the constraints and NFRs, focused class diagram, and design patterns. |
| Hafsa Moulana Tazumullck | `hafsa-ht2314077` | Developer | Prepared the Java scaffold and worked on Process Sale and integration. |
| AlMayasa Al-Khelaifi | `aa2403264` | Developer | Worked on Add Goods and test planning and reviewed the constraints and class model. |

[GitHub Project](https://github.com/users/sa2305215/projects/3) · [Scrum and contribution evidence](Milestone-2/SCRUM_EVIDENCE.md)

## Requirements

- Java JDK 25
- JavaFX SDK 25
- Eclipse IDE

## How to Run

1. Clone or download this repository.
2. Open Eclipse.
3. Select **File → Import → General → Existing Projects into Workspace**.
4. Select the `Milestone-2/swe-ms2-source/swe-ms2` project folder and click **Finish**.
5. Configure the JavaFX 25 SDK JARs as an Eclipse user library named `JavaFX25`. See the [detailed Eclipse setup guide](Milestone-2/swe-ms2-source/README.md) if the build path needs adjustment.
6. Open **Run → Run Configurations → Java Application**, select `application.Main` as the main class, and open **Arguments**.
7. In **VM arguments**, add the following line. Replace the example path with your JavaFX 25 SDK’s `lib` directory.

   ```text
   --module-path "/path/to/javafx-sdk-25/lib" --add-modules javafx.controls,javafx.fxml --enable-native-access=javafx.graphics
   ```

8. Click **Apply**, then **Run** to launch `application.Main` as a Java Application.

## Implemented Use Cases

- UC04 Add Goods
- UC13 Process Sale
- UC17 Cancel Current Receipt, within UC13

## Storage

The application uses in-memory storage. Inventory data is discarded when the application closes.

## Project Evidence and Submission

- [Eclipse setup for `swe-ms2-source` (JavaFX config, read before running on a new device)](Milestone-2/swe-ms2-source/README.md)
- [Test cases and results](Milestone-2/TESTING.md) · [Windows CI evidence](https://github.com/sa2305215/PearlMart-Milestone2/actions/runs/46174700189)
- [Design artifacts](Milestone-2/design/) · [Sprint planning evidence](docs/SPRINT_PLANNING_EVIDENCE.md)
- [Milestone 2 backlog](https://github.com/sa2305215/PearlMart-Milestone2/issues?q=is%3Aissue+M2) · [Repository projects](https://github.com/users/sa2305215/projects/3) · [Repository milestones](https://github.com/sa2305215/PearlMart-Milestone2/milestone/1)
- [Working Word report](Milestone-2/PearlMart-Milestone-2-Working-Report.docx)
- [Latest UC04 and UC13 sequence diagrams](Milestone-2/design/README.md#latest-sequence-diagrams) and [other design artifacts](Milestone-2/design/README.md)
- [Scrum evidence](Milestone-2/SCRUM_EVIDENCE.md) and [Milestone 2 issues](https://github.com/sa2305215/PearlMart-Milestone2/milestone/1)
- [Submission record](Milestone-2/SUBMISSION.md) and [working Word report](Milestone-2/PearlMart-Milestone-2-Working-Report.docx)
