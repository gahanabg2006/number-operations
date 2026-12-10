
pipeline {
    agent any

    tools {
        jdk 'JDK-21'
        maven 'Maven-3.10'
    }

    environment {
        DOCKER_REPO = 'gahanabg/number-operations'
    }

    stages {

        stage('Checkout SCM') {
            steps {
                echo 'Checking out source code from GitHub'
                checkout scm
            }
        }

        stage('Maven Validation') {
            steps {
                echo 'Validating Maven project'
                bat 'mvn validate'
            }
        }

        stage('Build and Test') {
            steps {
                echo 'Building Java application and running JUnit tests'

                bat 'mvn clean verify'
            }

            post {
                always {
                    junit '**/target/surefire-reports/*.xml'
                }
            }
        }

        stage('Docker Image Build') {
            steps {
                echo 'Building Docker image'

                bat 'docker build -t %DOCKER_REPO%:%BUILD_NUMBER% .'
            }
        }

        stage('Docker Image Tag') {
            steps {
                echo 'Tagging Docker image as latest'

                bat 'docker tag %DOCKER_REPO%:%BUILD_NUMBER% %DOCKER_REPO%:latest'
            }
        }

        stage('Push to Docker Hub') {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'dockerhub-credentials',
                        usernameVariable: 'DOCKER_USERNAME',
                        passwordVariable: 'DOCKER_PASSWORD'
                    )
                ]) {
                    powershell '''
                        $ErrorActionPreference = "Stop"

                        if ([string]::IsNullOrWhiteSpace($env:DOCKER_USERNAME)) {
                            throw "Docker Hub username is missing"
                        }

                        if ([string]::IsNullOrWhiteSpace($env:DOCKER_PASSWORD)) {
                            throw "Docker Hub access token is missing"
                        }

                        Write-Host "Authenticating with Docker Hub..."

                        $processInfo = New-Object System.Diagnostics.ProcessStartInfo
                        $processInfo.FileName = "docker"
                        $processInfo.Arguments = "login --username `"$($env:DOCKER_USERNAME)`" --password-stdin"
                        $processInfo.UseShellExecute = $false
                        $processInfo.CreateNoWindow = $true
                        $processInfo.RedirectStandardInput = $true
                        $processInfo.RedirectStandardOutput = $true
                        $processInfo.RedirectStandardError = $true

                        $process = New-Object System.Diagnostics.Process
                        $process.StartInfo = $processInfo

                        [void]$process.Start()

                        $process.StandardInput.WriteLine($env:DOCKER_PASSWORD)
                        $process.StandardInput.Close()

                        $loginOutput = $process.StandardOutput.ReadToEnd()
                        $loginError = $process.StandardError.ReadToEnd()

                        $process.WaitForExit()

                        if ($loginOutput) {
                            Write-Host $loginOutput
                        }

                        if ($process.ExitCode -ne 0) {
                            Write-Host $loginError
                            throw "Docker Hub authentication failed. Check Jenkins credentials."
                        }

                        Write-Host "Docker Hub authentication successful!"

                        Write-Host "Pushing build-number image..."

                        docker push "$($env:DOCKER_REPO):$($env:BUILD_NUMBER)"

                        if ($LASTEXITCODE -ne 0) {
                            throw "Failed to push build-number image"
                        }

                        Write-Host "Pushing latest image..."

                        docker push "$($env:DOCKER_REPO):latest"

                        if ($LASTEXITCODE -ne 0) {
                            throw "Failed to push latest image"
                        }

                        Write-Host "Both Docker images pushed successfully!"

                        docker logout
                    '''
                }
            }
        }
    }

    post {
        success {
            echo 'SUCCESS: Number Operations pipeline completed!'
            echo 'Docker images pushed successfully to Docker Hub.'
        }

        failure {
            echo 'PIPELINE FAILED: Please check the Console Output.'
        }
    }
}
