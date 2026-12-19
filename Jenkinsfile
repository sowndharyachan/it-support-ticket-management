pipeline {
  agent any
  environment {
    AWS_REGION = 'ap-southeast-2'
    ECR_REPOSITORY = 'it-support-ticket-management'
    IMAGE_TAG = "${BUILD_NUMBER}"
  }
  stages {
    stage('Checkout') { steps { checkout scm } }
    stage('Build and Test') { steps { sh 'mvn -B clean verify' } }
    stage('Docker Build') { steps { sh 'docker build -t ${ECR_REPOSITORY}:${IMAGE_TAG} .' } }
    stage('Push to ECR') {
      steps {
        // Configure AWS credentials on the Jenkins agent or use an EC2 instance role.
        sh '''
          ACCOUNT_ID=$(aws sts get-caller-identity --query Account --output text)
          aws ecr describe-repositories --repository-names "$ECR_REPOSITORY" --region "$AWS_REGION" >/dev/null 2>&1 || aws ecr create-repository --repository-name "$ECR_REPOSITORY" --region "$AWS_REGION"
          aws ecr get-login-password --region "$AWS_REGION" | docker login --username AWS --password-stdin "$ACCOUNT_ID.dkr.ecr.$AWS_REGION.amazonaws.com"
          docker tag "$ECR_REPOSITORY:$IMAGE_TAG" "$ACCOUNT_ID.dkr.ecr.$AWS_REGION.amazonaws.com/$ECR_REPOSITORY:$IMAGE_TAG"
          docker push "$ACCOUNT_ID.dkr.ecr.$AWS_REGION.amazonaws.com/$ECR_REPOSITORY:$IMAGE_TAG"
        '''
      }
    }
  }
  post { always { sh 'docker image prune -f || true' } }
}
