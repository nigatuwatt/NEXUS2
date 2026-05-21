# Addis Ababa Nexus

Smart emergency response and dispatch simulator for Addis Ababa — **plain Java**, **JavaFX**, and **Gson** (no Maven/Gradle).

## Requirements

- **JDK 11** (Temurin/OpenJDK)
- **OpenJFX 11 SDK** — [https://openjfx.io/](https://openjfx.io/)  
  Extract to `lib/javafx-sdk-11` or set `JAVAFX_HOME` to your SDK folder.
- **Gson 2.11** — run `.\setup-libs.ps1` to download into `lib/`

## Project layout

```
NEXUS2/
├── lib/                    # gson-2.11.0.jar + javafx-sdk-11/
├── src/com/nexus/          # Java source
├── resources/
│   ├── fxml/               # login, register, dashboard, history
│   ├── css/app.css
│   └── data/               # graph + seed JSON
├── data/                   # runtime nexus-data.json (created on first run)
├── out/                    # compiled classes
├── compile.ps1
├── run.ps1
└── setup-libs.ps1
```

## Build and run

```powershell
cd C:\Users\Administrator\Projects\Desktop\NEXUS2
.\setup-libs.ps1
# Install JavaFX SDK to lib\javafx-sdk-11 (see above)
.\compile.ps1
.\run.ps1
```

**Default login:** `admin` / `admin123`

## Features

- Operator register / sign-in (Gson persistence in `data/nexus-data.json`)
- Create, edit, delete, filter incidents
- Hospital bed monitoring
- Fleet status (Fire / Police / Medical)
- Dispatch preview: nearest unit + Dijkstra route + ETA
- Confirm dispatch, complete → history view
- 10 districts with index 0–9

## IntelliJ IDEA (no build tool)

1. **File → Project Structure → Libraries** → add `lib/gson-2.11.0.jar` and all JARs under `lib/javafx-sdk-11/lib`
2. **Run → Edit Configurations** → main class `com.nexus.App`
3. VM options:
   ```
   --module-path lib/javafx-sdk-11/lib --add-modules javafx.controls,javafx.fxml
   ```
4. Working directory: project root (`NEXUS2`)

## Algorithms

Shortest path between districts uses **Dijkstra** on the weighted graph in `resources/data/graph.json`.
