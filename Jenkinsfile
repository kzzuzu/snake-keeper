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
            script {
                try {
                    echo '=== 開始發送成功郵件 ==='
                    echo "收件者: c27661488@gmail.com"
                    echo "主旨: ✅ Jenkins 建置成功 - ${env.JOB_NAME} #${env.BUILD_NUMBER}"

                    emailext(
                        to: 'c27661488@gmail.com',
                        subject: "✅ Jenkins 建置成功 - ${env.JOB_NAME} #${env.BUILD_NUMBER}",
                        body: """
                            <h2>建置成功！</h2>
                            <p><strong>專案：</strong> ${env.JOB_NAME}</p>
                            <p><strong>建置編號：</strong> #${env.BUILD_NUMBER}</p>
                            <p><strong>分支：</strong> ${env.GIT_BRANCH}</p>
                            <p><strong>狀態：</strong> <span style="color: green;">成功</span></p>
                            <p><strong>執行時間：</strong> ${currentBuild.durationString.replace(' and counting', '')}</p>
                            <hr>
                            <h3>建置資訊</h3>
                            <ul>
                                <li>後端測試：通過</li>
                                <li>前端類型檢查：通過</li>
                                <li>建置產物：已封存</li>
                            </ul>
                            <p><a href="${env.BUILD_URL}">查看建置詳情</a></p>
                            <p><a href="${env.BUILD_URL}console">查看建置日誌</a></p>
                        """,
                        mimeType: 'text/html'
                    )

                    echo '✅ emailext 函數已執行完畢'
                } catch (Exception e) {
                    echo "❌ 發送郵件時發生錯誤"
                    echo "錯誤類型: ${e.class.name}"
                    echo "錯誤訊息: ${e.message}"
                    e.printStackTrace()
                }
            }
        }
        failure {
            echo 'Pipeline failed!'
            script {
                try {
                    echo '=== 開始發送失敗郵件 ==='
                    echo "收件者: c27661488@gmail.com"
                    echo "主旨: ❌ Jenkins 建置失敗 - ${env.JOB_NAME} #${env.BUILD_NUMBER}"

                    emailext(
                        to: 'c27661488@gmail.com',
                        subject: "❌ Jenkins 建置失敗 - ${env.JOB_NAME} #${env.BUILD_NUMBER}",
                        body: """
                            <h2>建置失敗</h2>
                            <p><strong>專案：</strong> ${env.JOB_NAME}</p>
                            <p><strong>建置編號：</strong> #${env.BUILD_NUMBER}</p>
                            <p><strong>分支：</strong> ${env.GIT_BRANCH}</p>
                            <p><strong>狀態：</strong> <span style="color: red;">失敗</span></p>
                            <p><strong>執行時間：</strong> ${currentBuild.durationString.replace(' and counting', '')}</p>
                            <hr>
                            <h3>請檢查建置日誌</h3>
                            <p><a href="${env.BUILD_URL}">查看建置詳情</a></p>
                            <p><a href="${env.BUILD_URL}console">查看完整日誌</a></p>
                        """,
                        mimeType: 'text/html'
                    )

                    echo '✅ emailext 函數已執行完畢'
                } catch (Exception e) {
                    echo "❌ 發送郵件時發生錯誤"
                    echo "錯誤類型: ${e.class.name}"
                    echo "錯誤訊息: ${e.message}"
                    e.printStackTrace()
                }
            }
        }
        always {
            echo 'Cleaning up workspace...'
            cleanWs()
        }
    }
}
