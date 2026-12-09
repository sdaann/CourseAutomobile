# CourseAutomobile — Projet transversal L3 MIAGE

Simulation de courses automobiles en Java 21 (parties 1 et 2) + tests JUnit 5 (partie 3).

## Structure
```
src/main/java/fr/nanterre/course/
├── modele/      Voiture, Participation, Course, EtatCourse, Resultat, ComparateurArrivee
├── service/     ApplicationCourse (façade), GestionnaireVoitures
├── simulation/  StrategieSimulation, SimulationSequentielle (partie 1),
│                SimulationThreads, SimulationPool, VoitureRunnable, ClassementPartage (partie 2)
└── ihm/         Main, MenuConsole
src/test/java/fr/nanterre/course/ApplicationCourseTest.java   (tests JUnit 5)
test.sh                                                        (compile + lance les tests)
```

## Compiler et lancer
```sh
javac -d build/classes $(find src/main -name "*.java")
java -cp build/classes fr.nanterre.course.ihm.Main                 # menu console
java -cp build/classes fr.nanterre.course.ihm.Main --auto          # mode automatique, séquentiel
java -cp build/classes fr.nanterre.course.ihm.Main --auto threads  # partie 2 : un thread par voiture
java -cp build/classes fr.nanterre.course.ihm.Main --auto pool     # partie 2 : pool de 3 threads
```
Si les accents s'affichent mal : `export LANG=C.UTF-8`.

## Tests
```sh
sudo apt install junit5      # une seule fois (fournit junit-platform-console-standalone.jar)
./test.sh
```
