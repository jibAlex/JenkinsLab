pipeline {
    agent any

    options {
        skipDefaultCheckout()
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '5'))
        timestamps()
    }

    triggers {
        pollSCM('H/2 * * * *')
    }

    environment {
        IMAGE_NAME = 'alexzamora69/jenkins-ci-cd'
        MAVEN_OPTS = '-Xmx512m'
    }

    stages {

        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Compile') {
            steps {
                sh 'mvn -B clean compile'
            }
        }

        stage('Test') {
            steps {
                sh 'mvn -B test'
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('Package') {
            steps {
                sh 'mvn -B package -DskipTests'

                archiveArtifacts(
                    artifacts: 'target/lunar-lander.jar',
                    fingerprint: true
                )
            }
        }

        stage('Docker Build') {
            steps {
                sh '''
                    docker build \
                        -t "$IMAGE_NAME:$BUILD_NUMBER" \
                        -t "$IMAGE_NAME:latest" .
                '''
            }
        }

        stage('Docker Test') {
            steps {
                sh '''
                    printf '%s\\n' -1 | \
                    docker run --rm -i "$IMAGE_NAME:$BUILD_NUMBER"
                '''
            }
        }

        stage('Docker Push') {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'dockerhub-credentials',
                        usernameVariable: 'DOCKER_USERNAME',
                        passwordVariable: 'DOCKER_TOKEN'
                    )
                ]) {
                    sh '''
                        set +x

                        export DOCKER_CONFIG="$(mktemp -d)"
                        trap 'rm -rf "$DOCKER_CONFIG"' EXIT

                        printf '%s' "$DOCKER_TOKEN" | \
                        docker login \
                            -u "$DOCKER_USERNAME" \
                            --password-stdin

                        docker push "$IMAGE_NAME:$BUILD_NUMBER"
                        docker push "$IMAGE_NAME:latest"
                    '''
                }
            }
        }
    }


     post {
         success {
             echo 'CI/CD pipeline completed successfully!'

             emailext(
                 to: '$DEFAULT_RECIPIENTS',
                 subject: "SUCCESS: ${env.JOB_NAME} #${env.BUILD_NUMBER}",
                 body: """
                     <h2 style="color: green;">Build Successful</h2>

                     <p>The Lunar Lander CI/CD pipeline
                     completed successfully.</p>

                     <ul>
                         <li>Project: ${env.JOB_NAME}</li>
                         <li>Build: #${env.BUILD_NUMBER}</li>
                         <li>Status: SUCCESS</li>
                         <li>Branch: main</li>
                         <li>Docker Image:
                         alexzamora69/jenkins-ci-cd:${env.BUILD_NUMBER}</li>
                     </ul>

                     <p>All compilation, testing, packaging,
                     Docker build, and publication stages
                     completed successfully.</p>

                     <p>
                         <a href="${env.BUILD_URL}">
                             View Jenkins Build
                         </a>
                     </p>
                 """,
                 mimeType: 'text/html'
             )
         }

         failure {
             echo 'CI/CD pipeline failed.'

             emailext(
                 to: '$DEFAULT_RECIPIENTS',
                 subject: "FAILURE: ${env.JOB_NAME} #${env.BUILD_NUMBER}",
                 body: """
                     <h2 style="color: red;">Build Failed</h2>

                     <p>The Lunar Lander CI/CD pipeline
                     encountered an error.</p>

                     <ul>
                         <li>Project: ${env.JOB_NAME}</li>
                         <li>Build: #${env.BUILD_NUMBER}</li>
                         <li>Status: FAILURE</li>
                         <li>Branch: main</li>
                     </ul>

                     <p>Please review the Jenkins console
                     output to identify the failing stage.</p>

                     <p>
                         <a href="${env.BUILD_URL}console">
                             View Console Output
                         </a>
                     </p>
                 """,
                 mimeType: 'text/html'
             )
         }

         always {
             sh '''
                 docker image rm \
                     "$IMAGE_NAME:$BUILD_NUMBER" \
                     "$IMAGE_NAME:latest" || true
             '''
         }
     }

}
