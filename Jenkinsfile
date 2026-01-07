pipeline {
    agent none

    environment {
        BACKEND_DIR = 'backend'
        FRONTEND_DIR = 'frontend'
    }

    stages {
        stage('Checkout') {
            agent any
            steps {
                echo 'Checking out code...'
                checkout scm
                stash includes: '**', name: 'source-code'
            }
        }

        stage('Backend Build') {
            agent {
                docker {
                    image 'maven:3.9-eclipse-temurin-21'
                    args '-v maven-repo:/root/.m2'
                }
            }
            steps {
                unstash 'source-code'
                dir("${BACKEND_DIR}") {
                    echo 'Building backend...'
                    sh 'mvn clean compile'
                }
                stash includes: "${BACKEND_DIR}/**", name: 'backend-build'
            }
        }

        stage('Backend Test') {
            agent {
                docker {
                    image 'maven:3.9-eclipse-temurin-21'
                    args '-v maven-repo:/root/.m2'
                }
            }
            steps {
                unstash 'backend-build'
                dir("${BACKEND_DIR}") {
                    echo 'Running backend tests...'
                    sh 'mvn test'
                }
                stash includes: "${BACKEND_DIR}/target/**", name: 'backend-test'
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
            agent {
                docker {
                    image 'maven:3.9-eclipse-temurin-21'
                    args '-v maven-repo:/root/.m2'
                }
            }
            steps {
                unstash 'backend-test'
                dir("${BACKEND_DIR}") {
                    echo 'Packaging backend...'
                    sh 'mvn package -DskipTests'
                }
                stash includes: "${BACKEND_DIR}/target/*.jar", name: 'backend-artifacts'
            }
        }

        stage('Frontend Install Dependencies') {
            agent {
                docker {
                    image 'node:20-alpine'
                }
            }
            steps {
                unstash 'source-code'
                dir("${FRONTEND_DIR}") {
                    echo 'Installing frontend dependencies...'
                    sh 'npm install'
                }
                stash includes: "${FRONTEND_DIR}/**", name: 'frontend-deps'
            }
        }

        stage('Frontend Type Check') {
            agent {
                docker {
                    image 'node:20-alpine'
                }
            }
            steps {
                unstash 'frontend-deps'
                dir("${FRONTEND_DIR}") {
                    echo 'Running TypeScript type check...'
                    sh 'npm run type-check'
                }
            }
        }

        stage('Frontend Build') {
            agent {
                docker {
                    image 'node:20-alpine'
                }
            }
            steps {
                unstash 'frontend-deps'
                dir("${FRONTEND_DIR}") {
                    echo 'Building frontend...'
                    sh 'npm run build'
                }
                stash includes: "${FRONTEND_DIR}/dist/**", name: 'frontend-artifacts'
            }
        }

        stage('Archive Artifacts') {
            agent any
            steps {
                echo 'Archiving artifacts...'
                unstash 'backend-artifacts'
                unstash 'frontend-artifacts'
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
