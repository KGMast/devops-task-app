pipeline {
    agent any

    options {
        skipDefaultCheckout(true)
    }

    triggers {
        cron('H H * * *')
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Compile') {
            steps {
                sh 'mvn -B -ntp clean compile'
            }
        }

        stage('Test') {
            steps {
                sh 'mvn -B -ntp test'
            }
            post {
                always {
                    junit testResults: 'target/surefire-reports/TEST-*.xml'
                }
            }
        }

        stage('Package') {
            steps {
                sh 'mvn -B -ntp package -DskipTests'
            }
        }

        stage('Build image') {
            steps {
                sh 'docker build --tag devops-task-app:${BUILD_NUMBER} .'
            }
        }
    }
}