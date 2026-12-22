
pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
    }

    environment {
        REG_NO = 'FA23BSE085'
        IMAGE_NAME = 'shopcalc'
        CONTAINER_NAME = 'shopcalc-jenkins'
        APP_PORT = '8086'
    }

    stages {

        stage('Build') {
            steps {
                echo 'Building ShopCalc application...'
                sh 'mvn -B clean compile'
            }
        }

        stage('Test') {
            steps {
                echo 'Running JUnit tests...'
                sh 'mvn -B test'
            }
        }

        stage('Package') {
            steps {
                echo 'Packaging Java application...'
                sh 'mvn -B package -DskipTests'

                archiveArtifacts(
                    artifacts: 'target/shopcalc.jar',
                    fingerprint: true
                )
            }
        }

        stage('Docker Build') {
            steps {
                echo 'Building Docker image...'

                sh '''
                    docker build -t ${IMAGE_NAME}:${BUILD_NUMBER} .
                '''
            }
        }

        stage('Approval') {
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    input(
                        message: 'Do you approve deployment of ShopCalc?',
                        ok: 'Approve Deployment'
                    )
                }
            }
        }

        stage('Deploy') {
            steps {
                echo 'Deploying ShopCalc container...'

                sh '''
                    docker rm -f ${CONTAINER_NAME} || true

                    docker run -d \
                        --restart unless-stopped \
                        --name ${CONTAINER_NAME} \
                        -e REG_NO=${REG_NO} \
                        -p ${APP_PORT}:8080 \
                        ${IMAGE_NAME}:${BUILD_NUMBER}
                '''
            }
        }

        stage('Smoke Test') {
            steps {
                echo 'Checking application health...'

                sh '''
                    for i in $(seq 1 20); do
                        if curl -fsS http://127.0.0.1:${APP_PORT}/health; then
                            break
                        fi
                        sleep 2
                    done

                    curl -fsS http://127.0.0.1:${APP_PORT}/health
                '''

                echo 'Testing personalised score endpoint...'

                sh '''
                    RESULT1=$(curl -fsS "http://127.0.0.1:${APP_PORT}/score?x=2")
                    RESULT2=$(curl -fsS "http://127.0.0.1:${APP_PORT}/score?x=5")

                    echo "Score for x=2: $RESULT1"
                    echo "Score for x=5: $RESULT2"

                    test "$RESULT1" = "19"
                    test "$RESULT2" = "37"

                    echo "Both smoke tests passed!"
                '''
            }
        }
    }

    post {
        always {
            junit(
                testResults: '**/target/surefire-reports/*.xml',
                allowEmptyResults: true
            )

            echo 'Cleaning unused Docker images...'
            sh 'docker image prune -f'
        }

        success {
            echo 'SUCCESS: ShopCalc pipeline completed successfully!'
        }

        failure {
            echo 'FAILURE: ShopCalc pipeline failed. Check Console Output.'
        }
    }
}
