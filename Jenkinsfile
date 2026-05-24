pipeline {
    agent any

    tools {
        maven 'Maven'
        jdk 'JDK17'
    }

    environment {
        S3_BUCKET      = 'liveinlink-test-reports'
        AWS_REGION     = 'ap-south-1'
        REPORT_DIR     = 'reports'
    }

    parameters {
        choice(
            name: 'BROWSER',
            choices: ['chrome', 'firefox'],
            description: 'Browser to run tests on'
        )
        choice(
            name: 'ENVIRONMENT',
            choices: ['local', 'staging', 'prod'],
            description: 'Environment to run tests against'
        )
        string(
            name: 'BASE_URL',
            defaultValue: 'http://localhost:5174',
            description: 'Base URL of the application'
        )
    }

    stages {

            stage('Debug') {
                steps {
                    sh 'pwd'
                    sh 'ls -la'
                }
            }

            stage('Checkout') {
                steps {
                    git branch: 'main',
                    url: 'https://github.com/liveinlinkofficial-dev/liveinlink-tests.git'
                }
            }

        stage('Build') {
            steps {
                    sh 'mvn clean compile -DskipTests'
                }
        }

        stage('Run Tests') {
            steps {
                dir('liveinlink-tests') {
                    sh """
                        mvn test \
                        -DsuiteXmlFile=testng.xml \
                        -DBROWSER=${params.BROWSER} \
                        -DENVIRONMENT=${params.ENVIRONMENT} \
                        -DBASE_URL=${params.BASE_URL}
                    """
                }
            }
            post {
                always {
                    // Publish TestNG results in Jenkins
                    testNG(
                        reportFilenamePattern: 'liveinlink-tests/target/surefire-reports/testng-results.xml'
                    )
                }
            }
        }

        stage('Publish Report') {
            steps {
                dir('liveinlink-tests') {
                    publishHTML(target: [
                        allowMissing         : false,
                        alwaysLinkToLastBuild: true,
                        keepAll              : true,
                        reportDir            : 'reports',
                        reportFiles          : '*.html',
                        reportName           : 'Extent Test Report'
                    ])
                }
            }
        }

        stage('Upload Report to S3') {
            steps {
                dir('liveinlink-tests') {
                    withAWS(credentials: 'aws-credentials', region: "${AWS_REGION}") {
                        s3Upload(
                            bucket        : "${S3_BUCKET}",
                            includePathPattern: 'reports/*.html',
                            workingDir    : '.'
                        )
                    }
                }
            }
        }

        stage('Notify') {
            steps {
                echo "✅ Tests complete | Browser: ${params.BROWSER} | Env: ${params.ENVIRONMENT}"
                echo "📊 Report uploaded to s3://${S3_BUCKET}/reports/"
            }
        }
    }

    post {
        success {
            echo '✅ Pipeline passed — all tests green'
        }
        failure {
            echo '❌ Pipeline failed — check Extent report in S3'
        }
        always {
            cleanWs() // clean workspace after every run
        }
    }
}