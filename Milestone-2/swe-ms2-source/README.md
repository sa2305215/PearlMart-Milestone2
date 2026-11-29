# Running the PearlMart app (Eclipse + JavaFX)

The Eclipse project is in `Milestone-2/swe-ms2-source/swe-ms2`. JavaFX is **not** bundled with Java
or stored in this repo, so a fresh clone will not run until you finish the steps below.

## 1. Install

| What | Version | Where |
|---|---|---|
| JDK | 23 or newer | <https://adoptium.net> (or any JDK 23+) |
| Eclipse IDE for Java Developers | any recent | <https://www.eclipse.org/downloads/> |
| JavaFX SDK | 25, Windows x64, **SDK** (not jmods) | <https://gluonhq.com/products/javafx/> |

Unzip the JavaFX SDK somewhere permanent, e.g. `C:\javafx-sdk-25.0.5`.
You need its `lib` folder later.

## 2. Import the project

1. Open Eclipse with a workspace **outside** the repo (e.g. `C:\eclipse-workspace`).
2. **File → Import → General → Existing Projects into Workspace**.
3. Select the folder `Milestone-2/swe-ms2-source/swe-ms2` and click **Finish**.

## 3. Point Eclipse at your JDK

**Window → Preferences → Java → Installed JREs**: add your JDK 23+ and tick it.
The project expects `JavaSE-23`. If the build path still shows an error, open
**Project → Properties → Java Build Path → Libraries** and set the JRE System Library to your JDK.

## 4. Create the `JavaFX25` user library

The project references a user library named exactly **`JavaFX25`**. That name has to match.

1. **Window → Preferences → Java → Build Path → User Libraries → New…**
2. Name it `JavaFX25` and click **OK**.
3. Select it, then **Add External JARs…** and add **every `.jar`** in your JavaFX SDK `lib` folder.
4. **Apply and Close**.

If the build path also shows **"Unbound classpath container: JavaFX SDK"**
(`org.eclipse.fx.ide.jdt.core.JAVAFX_CONTAINER`), you don't have the e(fx)clipse plugin installed.
Remove that entry under **Project → Properties → Java Build Path → Libraries**. The
`JavaFX25` library already covers it.

## 5. Create the run configuration

1. Right-click `src/application/Main.java` → **Run As → Java Application**. It will fail the first time; that's expected.
2. **Run → Run Configurations… → Java Application → Main → Arguments** tab.
3. In **VM arguments** (not Program arguments), paste the line below, using **your own** SDK path:

   ```
   --module-path "C:\javafx-sdk-25.0.5\lib" --add-modules javafx.controls,javafx.fxml
   ```

4. **Apply → Run**. The PearlMart main menu should open.

## Common errors

| Error | Cause / fix |
|---|---|
| `JavaFX runtime components are missing` | VM arguments are missing. Do step 5. |
| `FindException: Module javafx.controls not found` | The `--module-path` doesn't point at a real JavaFX `lib` folder. Check the path and keep the quotes. |
| `Unbound classpath container` / `javafx cannot be resolved` | Step 4 was skipped or the library isn't named exactly `JavaFX25`. |
| `UnsupportedClassVersionError` or a "release 23" compile error | Eclipse is using a JDK older than 23. Do step 3. |
| `Could not find or load main class application.main` | Old run configuration from before `main.java` was renamed `Main.java`. Delete it and recreate it from `Main.java`. |

Don't commit your local Eclipse files (`.metadata/`, personal run configurations). Everyone's
JavaFX path is different.
