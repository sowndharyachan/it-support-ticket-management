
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
        
        stage('Deploy to ECS') {
            steps {
                sh '''
                    TASK_FAMILY="it-support-ticket-management"
                    ECS_CLUSTER="ticket-management-cluster"
                    ECS_SERVICE="ticket-management-service"

                    # Get existing task definition
                    aws ecs describe-task-definition \
                      --task-definition "$TASK_FAMILY" \
                      --region "$AWS_REGION" \
                      --query taskDefinition \
                      --output json > task-definition.json

                    # Update image and remove AWS read-only fields
                    python3 - <<'PY'
import json
import os
p = "task-definition.json"

with open(p) as f:
    task = json.load(f)

for key in [
    "taskDefinitionArn", "revision", "status",
    "requiresAttributes", "compatibilities",
    "registeredAt", "registeredBy", "deregisteredAt"
]:
    task.pop(key, None)

container = next(
    c for c in task["containerDefinitions"]
    if c["name"] == "ticket-management-app"
)

container["image"] = (
    "373760245544.dkr.ecr.ap-southeast-2.amazonaws.com/"
    "it-support-ticket-management:" + os.environ["BUILD_NUMBER"]
)

with open(p, "w") as f:
    json.dump(task, f)
PY

                    # Register new task definition revision
                    aws ecs register-task-definition \
                      --cli-input-json file://task-definition.json \
                      --region "$AWS_REGION" \
                      --query 'taskDefinition.taskDefinitionArn' \
                      --output text > new-task-arn.txt

                    NEW_TASK_ARN=$(cat new-task-arn.txt)

                    # Deploy new revision
                    aws ecs update-service \
                      --cluster "$ECS_CLUSTER" \
                      --service "$ECS_SERVICE" \
                      --task-definition "$NEW_TASK_ARN" \
                      --region "$AWS_REGION"

                    # Wait for deployment
                    aws ecs wait services-stable \
                      --cluster "$ECS_CLUSTER" \
                      --services "$ECS_SERVICE" \
                      --region "$AWS_REGION"

                    echo "ECS deployment completed successfully"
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
