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

## Partie 3 — DevOps

### Fichiers
| Fichier | Rôle |
|---|---|
| `Jenkinsfile` | Pipeline : Compilation → Tests → Package → Archivage → Image Docker → Déploiement → Vérification |
| `test.sh` | Compile et lance les tests JUnit 5 ; code de sortie ≠ 0 si un test échoue |
| `Dockerfile` | Image `course-automobile` : Java 21 JRE + le jar, lancée en mode `--auto` |
| `.dockerignore` | N'envoie au démon Docker que le jar (pas `.git`, pas les sources) |

### Docker à la main (sans Jenkins)
```sh
javac -d build/classes $(find src/main -name "*.java")
jar --create --file build/CourseAutomobile.jar --main-class fr.nanterre.course.ihm.Main -C build/classes .
docker build -t course-automobile:1.0.0 -t course-automobile:latest .
docker run --name course-automobile course-automobile          # séquentiel
docker run --rm course-automobile pool                          # partie 2, pool de 3 threads
```

### Exploitation (exercice 4)
```sh
docker ps -a                                                    # conteneurs, y compris arrêtés
docker logs course-automobile                                   # logs de la simulation
docker inspect --format '{{.State.ExitCode}}' course-automobile # code de sortie (0 = succès)
```

### Version stable (exercice 3)
```sh
git checkout main
git tag -a v1.0.0 -m "Version stable 1.0.0"
git push origin v1.0.0
```

 Demostration video devops version 4 
