# Приклади Використання Pipeline

## Локальне Тестування Збірки

### Збірка для Linux AMD64:
```bash
make build TARGETOS=linux TARGETARCH=amd64 VERSION=1.0.0
./pipeline-app-linux-amd64
```

### Збірка для macOS ARM64:
```bash
make build TARGETOS=darwin TARGETARCH=arm64 VERSION=1.0.0
```

### Збірка для Windows:
```bash
make build TARGETOS=windows TARGETARCH=amd64 VERSION=1.0.0
```

### Мульти-платформенна збірка:
```bash
# Linux
make build TARGETOS=linux TARGETARCH=amd64 VERSION=1.0.0
make build TARGETOS=linux TARGETARCH=arm64 VERSION=1.0.0

# macOS
make build TARGETOS=darwin TARGETARCH=amd64 VERSION=1.0.0
make build TARGETOS=darwin TARGETARCH=arm64 VERSION=1.0.0

# Windows
make build TARGETOS=windows TARGETARCH=amd64 VERSION=1.0.0
```

## Збірка Docker Образів

### Для поточної платформи:
```bash
docker build -t pipeline-app:1.0.0 .
docker run --rm pipeline-app:1.0.0
```

### Мульти-архітектурна збірка:
```bash
# Створення builder
docker buildx create --use --name multiarch-builder

# Збірка для multiple platforms
docker buildx build --platform linux/amd64,linux/arm64 \
  -t pipeline-app:1.0.0 \
  --build-arg VERSION=1.0.0 \
  --load .
```

### З використанням Makefile:
```bash
make image TARGETARCH=amd64 VERSION=1.0.0
make image TARGETARCH=arm64 VERSION=1.0.0
```

## Сценарії Jenkins Pipeline

### Сценарій 1: Швидка збірка для розробки
**Параметри:**
- OS: `linux`
- ARCH: `amd64`
- VERSION: `dev-${BUILD_NUMBER}`
- RUN_TESTS: `true`
- CREATE_RELEASE: `false`

**Використання:** Швидка перевірка коду під час розробки

### Сценарій 2: Повна мульти-платформенна збірка
**Параметри:**
- OS: `all`
- ARCH: `all`
- VERSION: `1.0.0`
- RUN_TESTS: `true`
- CREATE_RELEASE: `false`

**Використання:** Тестування сумісності зі всіма платформами

### Сценарій 3: Release збірка
**Параметри:**
- OS: `all`
- ARCH: `all`
- VERSION: `1.2.3`
- RUN_TESTS: `true`
- CREATE_RELEASE: `true`

**Використання:** Створення офіційного релізу

### Сценарій 4: Збірка тільки для ARM
**Параметри:**
- OS: `linux`
- ARCH: `arm64`
- VERSION: `1.0.0-arm64`
- RUN_TESTS: `true`
- CREATE_RELEASE: `false`

**Використання:** Збірка для ARM серверів або Raspberry Pi

### Сценарій 5: Windows збірка без тестів
**Параметри:**
- OS: `windows`
- ARCH: `amd64`
- VERSION: `1.0.0`
- RUN_TESTS: `false`
- CREATE_RELEASE: `false`

**Використання:** Швидка Windows збірка

## Тестування Pipeline Локально

### Використання Jenkins Job Builder (JJB):

1. Встановіть JJB:
```bash
pip install jenkins-job-builder
```

2. Створіть файл конфігурації `jenkins_jobs.ini`:
```ini
[jenkins]
user=admin
password=admin
url=http://localhost:8080
```

3. Перевірка синтаксису:
```bash
jenkins-jobs test pipeline/jenkins.groovy
```

### Використання Blue Ocean:

1. Встановіть Blue Ocean плагін у Jenkins
2. Відкрийте: `http://localhost:8080/blue`
3. Візуалізація pipeline виконання у реальному часі

## Інтеграція з Git Workflow

### Автоматична збірка при push:

**Webhook налаштування:**
1. GitHub → Settings → Webhooks
2. Payload URL: `http://jenkins-url:8080/github-webhook/`
3. Content type: `application/json`
4. Events: Push events

**Jenkins налаштування:**
1. Job → Configure
2. Build Triggers → GitHub hook trigger

### Branch-специфічні збірки:

Додайте до `Jenkinsfile`:
```groovy
when {
    branch 'main'
}
```

### Pull Request збірки:

1. Встановіть GitHub Pull Request Builder Plugin
2. Налаштуйте trigger для PR

## Моніторинг та Логи

### Перегляд build history:
```bash
# Через Jenkins CLI
java -jar jenkins-cli.jar -s http://localhost:8080/ list-builds pipeline-build
```

### Експорт артефактів:
```bash
# Завантаження артефактів останньої збірки
curl -O http://localhost:8080/job/pipeline-build/lastSuccessfulBuild/artifact/pipeline-app-linux-amd64
```

### Статистика збірок:

У Jenkins:
- Build History
- Build Trends
- Stage View

## Розширені Сценарії

### Паралельна збірка для різних платформ:

Модифікуйте `jenkins.groovy`:
```groovy
stage('Parallel Build') {
    parallel {
        stage('Linux') {
            steps {
                sh 'make build TARGETOS=linux'
            }
        }
        stage('macOS') {
            steps {
                sh 'make build TARGETOS=darwin'
            }
        }
        stage('Windows') {
            steps {
                sh 'make build TARGETOS=windows'
            }
        }
    }
}
```

### Умовна збірка Docker тільки для main гілки:

```groovy
stage('Docker Build') {
    when {
        branch 'main'
        expression { params.OS == 'linux' }
    }
    steps {
        sh 'docker build .'
    }
}
```

## Troubleshooting

### Помилка: "Go не знайдено":
```bash
# У Jenkins pod встановіть Go:
kubectl exec -it <jenkins-pod> -- apk add go
```

### Помилка Docker build:
```bash
# Перевірте Docker daemon:
docker ps

# Переконайтеся що Jenkins має доступ до Docker socket
```

### Тести падають:
```bash
# Запустіть локально:
go test -v ./...
```

## Корисні Команди Jenkins CLI

### Завантаження Jenkins CLI:
```bash
wget http://localhost:8080/jnlpJars/jenkins-cli.jar
```

### Запуск збірки:
```bash
java -jar jenkins-cli.jar -s http://localhost:8080/ build pipeline-build \
  -p OS=linux \
  -p ARCH=amd64 \
  -p VERSION=1.0.0
```

### Перегляд статусу:
```bash
java -jar jenkins-cli.jar -s http://localhost:8080/ get-job pipeline-build
```

### Перегляд console output:
```bash
java -jar jenkins-cli.jar -s http://localhost:8080/ console pipeline-build
```

