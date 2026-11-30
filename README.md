# Roomly (room and flat finder)
1. In pgAdmin: `CREATE DATABASE roomfinder;`
2. Set your password in `src/main/resources/application.properties`
3. Run `./gradlew bootRun` (Windows: `gradlew.bat bootRun`), then open http://localhost:8080
In Eclipse: right-click project > Gradle > Refresh Gradle Project, then Project > Clean. In IntelliJ: open the folder and let Gradle sync.

## Database password (one-time setup)
Create a file named `roomfinder-local.properties` in the project root (next to build.gradle):
    spring.datasource.password=your_real_password
It overrides CHANGE_ME and is never touched by project updates.

## Images and font
Placeholders live in src/main/resources/static/images (overwrite with your own, same names). Font setup: static/fonts/README.txt
