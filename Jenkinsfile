pipeline {
    agent any

    tools {
        maven 'Maven 3.9'
        jdk 'JDK 21'
        nodejs 'NodeJS 20'
    }

    environment {
        BACKEND_DIR = 'backend'
        FRONTEND_DIR = 'frontend'
    }

    stages {
        stage('Checkout') {
            steps {
                echo 'Checking out code...'
                checkout scm
            }
        }

        stage('Backend Build') {
            steps {
                dir("${BACKEND_DIR}") {
                    echo 'Building backend...'
                    bat 'mvn clean compile'
                }
            }
        }

        stage('Backend Test') {
            steps {
                dir("${BACKEND_DIR}") {
                    echo 'Running backend tests...'
                    bat 'mvn test'
                }
            }
            post {
                always {
                    junit "${BACKEND_DIR}/target/surefire-reports/*.xml"
                    jacoco(
                        execPattern: "${BACKEND_DIR}/target/jacoco.exec",
                        classPattern: "${BACKEND_DIR}/target/classes",
                        sourcePattern: "${BACKEND_DIR}/src/main/java",
                        exclusionPattern: '**/*Test*.class'
                    )
                }
            }
        }

        stage('Backend Package') {
            steps {
                dir("${BACKEND_DIR}") {
                    echo 'Packaging backend...'
                    bat 'mvn package -DskipTests'
                }
            }
        }

        stage('Frontend Install Dependencies') {
            steps {
                dir("${FRONTEND_DIR}") {
                    echo 'Installing frontend dependencies...'
                    bat 'npm install'
                }
            }
        }

        stage('Frontend Type Check') {
            steps {
                dir("${FRONTEND_DIR}") {
                    echo 'Running TypeScript type check...'
                    bat 'npm run type-check'
                }
            }
        }

        stage('Frontend Build') {
            steps {
                dir("${FRONTEND_DIR}") {
                    echo 'Building frontend...'
                    bat 'npm run build'
                }
            }
        }

        stage('Archive Artifacts') {
            steps {
                echo 'Archiving artifacts...'
                archiveArtifacts artifacts: "${BACKEND_DIR}/target/*.jar", fingerprint: true
                archiveArtifacts artifacts: "${FRONTEND_DIR}/dist/**/*", fingerprint: true
            }
        }
    }

    post {
        success {
            echo 'Pipeline succeeded!'
        }
        failure {
            echo 'Pipeline failed!'
        }
        always {
            echo 'Cleaning up workspace...'
            cleanWs()
        }
    }
}
