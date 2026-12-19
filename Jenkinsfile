
pipeline {
    agent any

    environment {
        AWS_REGION = 'ap-southeast-2'
        ECR_REPOSITORY = 'it-support-ticket-management'
        IMAGE_TAG = "${BUILD_NUMBER}"
        AWS_ACCOUNT_ID = '373760245544'
        ECR_URI = '373760245544.dkr.ecr.ap-southeast-2.amazonaws.com'
        TRIVY_VERSION = '0.77.0'
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build and Test') {
            steps {
                sh 'mvn -B clean verify'
            }
        }

        stage('Docker Build') {
            steps {
                sh 'docker build -t ${ECR_REPOSITORY}:${IMAGE_TAG} .'
            }
        }

        stage('Trivy Security Scan') {
            steps {
                sh '''
                    docker run --rm \
                      -v /var/run/docker.sock:/var/run/docker.sock \
                      -v "$HOME/.cache/trivy:/root/.cache/" \
                      -e DOCKER_HOST=unix:///var/run/docker.sock \
                      aquasec/trivy:${TRIVY_VERSION} \
                      image \
                      --scanners vuln \
                      --severity HIGH,CRITICAL \
                      --ignore-unfixed \
                      --exit-code 1 \
                      --timeout 10m \
                      ${ECR_REPOSITORY}:${IMAGE_TAG}
                '''
            }
        }

        stage('Push to ECR') {
            steps {
                sh '''
                    aws ecr get-login-password --region "$AWS_REGION" | \
                    docker login --username AWS --password-stdin "$ECR_URI"

                    docker tag "$ECR_REPOSITORY:$IMAGE_TAG" \
                    "$ECR_URI/$ECR_REPOSITORY:$IMAGE_TAG"

                    docker push "$ECR_URI/$ECR_REPOSITORY:$IMAGE_TAG"
                '''
            }
        }
    }

    post {
        always {
            sh 'docker image prune -f || true'
        }
    }
}
