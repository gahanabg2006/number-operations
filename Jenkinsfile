
pipeline {
    agent any

    // Jenkins configured tools
    tools {
        jdk 'JDK-21'
        maven 'Maven-3.10'
    }

    environment {
        DOCKER_REPO = 'gahanabg/number-operations'
    }

    stages {

        stage('SCM Synchronization') {
            steps {
                echo 'Pulling latest code from GitHub...'
                checkout scm
            }
        }

        stage('Maven Validation') {
            steps {
                echo 'Validating Maven project...'
                bat 'mvn validate'
            }
        }

        stage('Compilation and Automated Testing') {
            steps {
                echo 'Compiling Number Operations and running JUnit tests...'
                bat 'mvn clean verify'
            }

            post {
                always {
                    echo 'Publishing JUnit test results...'
                    junit '**/target/surefire-reports/*.xml'
                }
            }
        }

        stage('Docker Image Build') {
            steps {
                echo 'Building Number Operations Docker image...'

                bat 'docker build -t %DOCKER_REPO%:%BUILD_NUMBER% .'
            }
        }

        stage('Docker Image Tag') {
            steps {
                echo 'Tagging Docker image with latest...'

                bat 'docker tag %DOCKER_REPO%:%BUILD_NUMBER% %DOCKER_REPO%:latest'
            }
        }

        stage('Docker Hub Credential Verification') {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'dockerhub-token-v2',
                        usernameVariable: 'DOCKER_USERNAME',
                        passwordVariable: 'DOCKER_PASSWORD'
                    )
                ]) {

                    bat '''
                        @echo off

                        echo Checking Jenkins Docker Hub credentials...

                        echo Docker Username: %DOCKER_USERNAME%

                        echo Testing Docker Hub authentication...

                        powershell.exe -NoLogo -NoProfile -NonInteractive -ExecutionPolicy Bypass -Command "$env:DOCKER_PASSWORD | docker login --username $env:DOCKER_USERNAME --password-stdin; exit $LASTEXITCODE"

                        if errorlevel 1 (
                            echo Jenkins Docker authentication failed!
                            exit /b 1
                        )

                        echo.
                        echo Jenkins Docker authentication successful!

                        docker logout

                        exit /b 0
                    '''
                }
            }
        }

        stage('Push to Docker Hub') {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'dockerhub-token-v2',
                        usernameVariable: 'DOCKER_USERNAME',
                        passwordVariable: 'DOCKER_PASSWORD'
                    )
                ]) {

                    bat '''
                        @echo off

                        echo Logging in to Docker Hub...

                        powershell.exe -NoLogo -NoProfile -NonInteractive -ExecutionPolicy Bypass -Command "$env:DOCKER_PASSWORD | docker login --username $env:DOCKER_USERNAME --password-stdin; exit $LASTEXITCODE"

                        if errorlevel 1 (
                            echo Docker Hub login failed!
                            exit /b 1
                        )

                        echo.
                        echo Login successful!

                        echo.
                        echo Pushing build-number image...

                        docker push %DOCKER_REPO%:%BUILD_NUMBER%

                        if errorlevel 1 (
                            echo Build-number image push failed!
                            docker logout
                            exit /b 1
                        )

                        echo.
                        echo Pushing latest image...

                        docker push %DOCKER_REPO%:latest

                        if errorlevel 1 (
                            echo Latest image push failed!
                            docker logout
                            exit /b 1
                        )

                        echo.
                        echo Both Docker images pushed successfully!

                        docker logout

                        exit /b 0
                    '''
                }
            }
        }
    }

    post {
        success {
            echo 'SUCCESS: Number Operations pipeline completed!'
            echo 'Maven build, JUnit tests and Docker Hub publishing completed successfully!'
        }

        failure {
            echo 'PIPELINE FAILED: Please check the Jenkins Console Output.'
        }
    }
}
