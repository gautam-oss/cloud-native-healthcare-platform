pipeline {
    agent any

    parameters {
        booleanParam(name: 'PUBLISH_IMAGES', defaultValue: false, description: 'Push images to the configured registry')
        booleanParam(name: 'DEPLOY_KUBERNETES', defaultValue: false, description: 'Apply manifests to the configured Kubernetes cluster')
    }

    environment {
        MAVEN_OPTS = '-Xmx1024m'
        IMAGE_REPO = 'cloud-native-healthcare'
        IMAGE_TAG = "${env.BUILD_NUMBER ?: 'local'}"
        KUBE_NAMESPACE = 'healthcare'
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }
        stage('Build') {
            steps {
                sh 'mvn -B clean package'
            }
        }
        stage('Test') {
            steps {
                sh 'mvn -B test'
            }
        }
        stage('Build Docker Images') {
            steps {
                sh 'docker build -t ${IMAGE_REPO}/patient-service:${IMAGE_TAG} patient-service'
                sh 'docker build -t ${IMAGE_REPO}/appointment-service:${IMAGE_TAG} appointment-service'
                sh 'docker build -t ${IMAGE_REPO}/document-search-service:${IMAGE_TAG} document-search-service'
            }
        }
        stage('Publish Docker Images') {
            when {
                expression { params.PUBLISH_IMAGES }
            }
            steps {
                withCredentials([usernamePassword(credentialsId: 'container-registry', usernameVariable: 'REGISTRY_USER', passwordVariable: 'REGISTRY_PASSWORD')]) {
                    sh 'echo "$REGISTRY_PASSWORD" | docker login --username "$REGISTRY_USER" --password-stdin "$DOCKER_REGISTRY"'
                    sh 'docker push ${IMAGE_REPO}/patient-service:${IMAGE_TAG}'
                    sh 'docker push ${IMAGE_REPO}/appointment-service:${IMAGE_TAG}'
                    sh 'docker push ${IMAGE_REPO}/document-search-service:${IMAGE_TAG}'
                }
            }
        }
        stage('Deploy Kubernetes') {
            when {
                expression { params.DEPLOY_KUBERNETES }
            }
            steps {
                sh 'kubectl apply -f k8s/namespace.yaml -f k8s/data-services.yaml -f k8s/application-services.yaml -f k8s/monitoring.yaml'
                sh 'kubectl -n ${KUBE_NAMESPACE} set image deployment/patient-service patient-service=${IMAGE_REPO}/patient-service:${IMAGE_TAG}'
                sh 'kubectl -n ${KUBE_NAMESPACE} set image deployment/appointment-service appointment-service=${IMAGE_REPO}/appointment-service:${IMAGE_TAG}'
                sh 'kubectl -n ${KUBE_NAMESPACE} set image deployment/document-search-service document-search-service=${IMAGE_REPO}/document-search-service:${IMAGE_TAG}'
                sh 'kubectl -n ${KUBE_NAMESPACE} rollout status deployment/patient-service'
                sh 'kubectl -n ${KUBE_NAMESPACE} rollout status deployment/appointment-service'
                sh 'kubectl -n ${KUBE_NAMESPACE} rollout status deployment/document-search-service'
            }
        }
    }

    post {
        always {
            archiveArtifacts artifacts: '**/target/*.jar', allowEmptyArchive: true
        }
    }
}
