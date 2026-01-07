pipeline {
    agent any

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
                    sh 'mvn clean compile'
                }
            }
        }

        stage('Backend Test') {
            steps {
                dir("${BACKEND_DIR}") {
                    echo 'Running backend tests...'
                    sh 'mvn test'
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
                    sh 'mvn package -DskipTests'
                }
            }
        }

        stage('Frontend Install Dependencies') {
            steps {
                dir("${FRONTEND_DIR}") {
                    echo 'Installing frontend dependencies...'
                    sh 'npm install'
                }
            }
        }

        stage('Frontend Type Check') {
            steps {
                dir("${FRONTEND_DIR}") {
                    echo 'Running TypeScript type check...'
                    sh 'npm run type-check'
                }
            }
        }

        stage('Frontend Build') {
            steps {
                dir("${FRONTEND_DIR}") {
                    echo 'Building frontend...'
                    sh 'npm run build'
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
            mail to: 'c27661488@gmail.com',
                 subject: "✅ 建置成功: ${env.JOB_NAME} #${env.BUILD_NUMBER}",
                 body: """建置成功！

專案: ${env.JOB_NAME}
建置編號: #${env.BUILD_NUMBER}
分支: ${env.GIT_BRANCH}
執行時間: ${currentBuild.durationString}

建置資訊:
- 後端測試: 通過
- 前端類型檢查: 通過
- 建置產物: 已封存

查看詳情: ${env.BUILD_URL}
查看日誌: ${env.BUILD_URL}console

建置時間: ${new Date()}
"""
        }
        failure {
            echo 'Pipeline failed!'
            mail to: 'c27661488@gmail.com',
                 subject: "❌ 建置失敗: ${env.JOB_NAME} #${env.BUILD_NUMBER}",
                 body: """建置失敗！

專案: ${env.JOB_NAME}
建置編號: #${env.BUILD_NUMBER}
分支: ${env.GIT_BRANCH}
執行時間: ${currentBuild.durationString}

請檢查建置日誌找出錯誤原因。

查看詳情: ${env.BUILD_URL}
查看完整日誌: ${env.BUILD_URL}console

建置時間: ${new Date()}
"""
        }
        always {
            echo 'Cleaning up workspace...'
            cleanWs()
        }
    }
}