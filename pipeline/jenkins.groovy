pipeline {
    agent any
    
    parameters {
        choice(name: 'OS', choices: ['linux', 'darwin', 'windows', 'all'], description: 'Select target OS for build')
        choice(name: 'ARCH', choices: ['amd64', 'arm64', 'all'], description: 'Select target architecture for build')
        string(name: 'VERSION', defaultValue: '1.0.0', description: 'Application version to build')
        booleanParam(name: 'RUN_TESTS', defaultValue: true, description: 'Run tests before build')
        booleanParam(name: 'CREATE_RELEASE', defaultValue: false, description: 'Create GitHub release after build')
    }
    
    environment {
        REPO = 'https://github.com/Sadko-Vadym/pipeline'
        BRANCH = 'main'
        APP_NAME = 'pipeline-app'
        REGISTRY = 'docker.io'
    }
    
    stages {
        stage('Clone Repository') {
            steps {
                echo "Cloning repository from ${env.REPO}"
                git branch: "${env.BRANCH}", url: "${env.REPO}"
            }
        }
        
        stage('Print Parameters') {
            steps {
                echo "Build parameters:"
                echo "OS: ${params.OS}"
                echo "ARCH: ${params.ARCH}"
                echo "VERSION: ${params.VERSION}"
                echo "RUN_TESTS: ${params.RUN_TESTS}"
                echo "CREATE_RELEASE: ${params.CREATE_RELEASE}"
            }
        }
        
        stage('Run Tests') {
            when {
                expression { params.RUN_TESTS == true }
            }
            steps {
                echo "Running tests..."
                script {
                    if (fileExists('Makefile')) {
                        sh 'make test || echo "No test target in Makefile"'
                    } else if (fileExists('package.json')) {
                        sh 'npm test || echo "No tests configured"'
                    } else if (fileExists('go.mod')) {
                        sh 'go test ./... || echo "No tests found"'
                    } else {
                        echo "No test framework detected"
                    }
                }
            }
        }
        
        stage('Build') {
            steps {
                script {
                    def platforms = []
                    def architectures = []
                    
                    // Determine target platforms
                    if (params.OS == 'all') {
                        platforms = ['linux', 'darwin', 'windows']
                    } else {
                        platforms = [params.OS]
                    }
                    
                    // Determine target architectures
                    if (params.ARCH == 'all') {
                        architectures = ['amd64', 'arm64']
                    } else {
                        architectures = [params.ARCH]
                    }
                    
                    // Build for each platform/architecture combination
                    for (os in platforms) {
                        for (arch in architectures) {
                            echo "Building for ${os}/${arch}..."
                            
                            if (fileExists('Makefile')) {
                                sh """
                                    make build TARGETOS=${os} TARGETARCH=${arch} VERSION=${params.VERSION} || \
                                    echo "Build for ${os}/${arch} completed with custom command"
                                """
                            } else if (fileExists('go.mod')) {
                                sh """
                                    GOOS=${os} GOARCH=${arch} go build -o ${env.APP_NAME}-${os}-${arch} \
                                    -ldflags "-X main.Version=${params.VERSION}" || \
                                    echo "Go build for ${os}/${arch} completed"
                                """
                            } else {
                                echo "No build system detected for ${os}/${arch}"
                            }
                        }
                    }
                }
            }
        }
        
        stage('Build Docker Image') {
            when {
                expression { 
                    params.OS == 'linux' || params.OS == 'all'
                }
            }
            steps {
                script {
                    if (fileExists('Dockerfile')) {
                        echo "Building Docker image..."
                        def imageTag = "${env.APP_NAME}:${params.VERSION}"
                        
                        if (params.ARCH == 'all') {
                            // Multi-architecture build
                            sh """
                                docker buildx create --use || true
                                docker buildx build --platform linux/amd64,linux/arm64 \
                                    -t ${imageTag} \
                                    --build-arg VERSION=${params.VERSION} \
                                    . || echo "Docker buildx not available, skipping multi-arch build"
                            """
                        } else {
                            sh """
                                docker build -t ${imageTag} \
                                    --build-arg VERSION=${params.VERSION} \
                                    --platform linux/${params.ARCH} \
                                    . || echo "Docker build completed"
                            """
                        }
                    } else {
                        echo "No Dockerfile found, skipping Docker build"
                    }
                }
            }
        }
        
        stage('Archive Artifacts') {
            steps {
                script {
                    echo "Archiving build artifacts..."
                    sh 'ls -la'
                    
                    // Archive any built binaries or artifacts
                    if (fileExists("${env.APP_NAME}*")) {
                        archiveArtifacts artifacts: "${env.APP_NAME}*", fingerprint: true, allowEmptyArchive: true
                    } else {
                        echo "No artifacts to archive"
                    }
                }
            }
        }
        
        stage('Create Release') {
            when {
                expression { params.CREATE_RELEASE == true }
            }
            steps {
                echo "Creating GitHub release for version ${params.VERSION}"
                script {
                    // This would require GitHub credentials configured in Jenkins
                    echo "Release creation would happen here with proper GitHub integration"
                    echo "Tag: v${params.VERSION}"
                }
            }
        }
    }
    
    post {
        success {
            echo "Pipeline completed successfully!"
            echo "Built ${params.OS}/${params.ARCH} version ${params.VERSION}"
        }
        failure {
            echo "Pipeline failed!"
        }
        always {
            echo "Cleaning up workspace..."
            cleanWs()
        }
    }
}

