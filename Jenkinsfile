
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

                Write-Host "Logging in to Docker Hub..."

                $env:DOCKER_PASSWORD |
                    docker login --username $env:DOCKER_USERNAME --password-stdin

                if ($LASTEXITCODE -ne 0) {
                    throw "Docker Hub login failed"
                }

                Write-Host "Login successful"

                docker push "$env:DOCKER_REPO`:$env:BUILD_NUMBER"

                if ($LASTEXITCODE -ne 0) {
                    throw "Build-number image push failed"
                }

                docker push "$env:DOCKER_REPO`:latest"

                if ($LASTEXITCODE -ne 0) {
                    throw "Latest image push failed"
                }

                docker logout
            '''
        }
    }
}
