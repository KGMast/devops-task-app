pipeline {
    agent any

    options {
        skipDefaultCheckout(true)
    }

    triggers {
        githubPush()
    }

    environment {
        IMAGE_REPO = "${env.DOCKERHUB_USER}/devops-task-app"
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
                script {
                    def sha = sh(script: 'git rev-parse --short=7 HEAD', returnStdout: true).trim()
                    env.IMAGE_TAG = "${env.BUILD_NUMBER}-${sha}"
                }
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
                sh "docker build --tag ${IMAGE_REPO}:${IMAGE_TAG} ."
            }
        }

        stage('Push image') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub', usernameVariable: 'DH_USER', passwordVariable: 'DH_PASS')]) {
                    sh 'echo "$DH_PASS" | docker login -u "$DH_USER" --password-stdin'
                    sh "docker push ${IMAGE_REPO}:${IMAGE_TAG}"
                }
            }
        }

        stage('Deploy staging') {
            steps {
                sshagent(['ec2-ssh-key']) {
                    sh "ansible-playbook -i ansible/inventory.ini ansible/deploy.yml --limit staging -e image=${IMAGE_REPO}:${IMAGE_TAG}"
                }
            }
        }

        stage('Smoke test staging') {
            steps {
                sh 'test "$(curl -s -o /dev/null -w "%{http_code}" http://$STAGING_IP:30080/tasks)" = 200'
            }
        }

        stage('Approve promotion') {
            steps {
                input message: 'Promote this image to operational?'
            }
        }

        stage('Deploy operational') {
            steps {
                sshagent(['ec2-ssh-key']) {
                    sh "ansible-playbook -i ansible/inventory.ini ansible/deploy.yml --limit operational -e image=${IMAGE_REPO}:${IMAGE_TAG}"
                }
            }
        }

        stage('Smoke test operational') {
            steps {
                sh 'test "$(curl -s -o /dev/null -w "%{http_code}" http://$OPERATIONAL_IP:30080/tasks)" = 200'
            }
        }
    }
}