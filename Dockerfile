# Dockerfile de CourseAutomobile (modèle : cours Docker p. 22)
# Le jar est produit par Jenkins (stage Package) ou à la main (voir README).

# Image de base : Java 21, JRE seul (pas besoin du compilateur pour exécuter)
FROM eclipse-temurin:21-jre

# Dossier de travail dans l'image
WORKDIR /app

# Compte sans droits root pour l'application
RUN useradd --system --uid 10001 app

# Le jar en dernier : seule cette couche est reconstruite à chaque commit (cache)
COPY build/CourseAutomobile.jar app.jar

# Accents corrects dans la console
ENV LANG=C.UTF-8

USER app

# Mode automatique imposé par le sujet : aucune saisie, le conteneur s'arrête en fin de course.
# Un argument en plus choisit le mode : docker run course-automobile threads   (ou pool)
ENTRYPOINT ["java", "-jar", "app.jar", "--auto"]
