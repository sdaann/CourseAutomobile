// Pipeline CI/CD du projet CourseAutomobile (partie 3)
// Modèle : Jenkinsfile de GestionVehicule (cours Jenkins p. 23 et cours Docker p. 36)
pipeline {
    agent any

    options {
        timeout(time: 10, unit: 'MINUTES')               // un build bloqué est arrêté (ABORTED)
        buildDiscarder(logRotator(numToKeepStr: '10'))   // garder les 10 derniers builds
    }

    triggers {
        pollSCM('H/5 * * * *')        // vérifie GitHub environ toutes les 5 min (Jenkins local, sans webhook)
    }

    environment {
        LANG  = 'C.UTF-8'                         // accents corrects dans la console
        JAR   = 'build/CourseAutomobile.jar'
        MAIN  = 'fr.nanterre.course.ihm.Main'
        IMAGE = 'course-automobile'               // nom d'image imposé par le sujet
        CONTENEUR = 'course-automobile'
    }

    stages {
        // ---------- BUILD ----------
        stage('Compilation') {
            steps {
                sh 'javac -d build/classes $(find src/main -name "*.java")'
            }
        }

        // ---------- TEST : le pipeline s'arrête ici si un test échoue ----------
        stage('Tests') {
            steps {
                sh './test.sh'
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'build/test-results/*.xml'
                }
            }
        }

        // ---------- Livrable : le jar, lancé en mode automatique (sans saisie) ----------
        stage('Package') {
            steps {
                sh 'jar --create --file $JAR --main-class $MAIN -C build/classes .'
                sh 'java -jar $JAR --auto'
            }
        }

        stage('Archivage') {
            steps {
                archiveArtifacts artifacts: 'build/*.jar', fingerprint: true
            }
        }

        // ---------- DEPLOY : seulement si tout ce qui précède a réussi ----------
        stage('Image Docker') {
            steps {
                sh 'docker build -t $IMAGE:$BUILD_NUMBER -t $IMAGE:latest .'
            }
        }

        stage('Déploiement') {
            steps {
                sh 'docker rm -f $CONTENEUR || true'                    // supprime le conteneur du build précédent
                sh 'docker run --name $CONTENEUR $IMAGE:$BUILD_NUMBER'  // la course se déroule puis le conteneur s'arrête
            }
        }

        // ---------- OPERATE / MONITOR ----------
        stage('Vérification') {
            steps {
                sh 'docker ps -a --filter name=$CONTENEUR'
                sh 'docker logs $CONTENEUR | tail -n 12'
                sh '''
                    CODE=$(docker inspect --format '{{.State.ExitCode}}' $CONTENEUR)
                    echo "Code de sortie du conteneur : $CODE"
                    test "$CODE" -eq 0
                '''
            }
        }
    }

    post {
        success { echo "Build ${env.BUILD_NUMBER} réussi : image ${env.IMAGE}:${env.BUILD_NUMBER} déployée" }
        failure { echo 'Build en échec : lire la Console Output' }
        always  { cleanWs() }
    }
}
