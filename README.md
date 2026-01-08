# 🚀 Jenkins Pipeline для Мульти-платформенної Збірки

[![Jenkins](https://img.shields.io/badge/Jenkins-Pipeline-red?style=flat&logo=jenkins)](https://www.jenkins.io/)
[![Kubernetes](https://img.shields.io/badge/Kubernetes-Kind-blue?style=flat&logo=kubernetes)](https://kind.sigs.k8s.io/)
[![Go](https://img.shields.io/badge/Go-1.21-00ADD8?style=flat&logo=go)](https://golang.org/)
[![Docker](https://img.shields.io/badge/Docker-Multi--arch-2496ED?style=flat&logo=docker)](https://www.docker.com/)

Цей репозиторій містить Jenkins Pipeline для автоматизованої мульти-платформенної параметризованої збірки з підтримкою різних операційних систем та архітектур.

## ⚡ Швидкий Старт

**Для швидкого запуску дивіться [QUICK_START.md](QUICK_START.md)**

## 📋 Передумови

### Встановлення Kind та Kubernetes

1. Створіть кластер Kubernetes за допомогою Kind:
```bash
kind create cluster --name jenkins
```

2. Встановіть Jenkins на кластер Kubernetes за допомогою Helm:
```bash
helm repo add jenkinsci https://charts.jenkins.io/
helm repo update
helm install jenkins jenkinsci/jenkins
```

3. Отримайте доступ до Jenkins:
```bash
kubectl port-forward svc/jenkins 8080:8080
```

4. Відкрийте Jenkins у браузері:
```
http://localhost:8080
```

5. Отримайте початковий пароль адміністратора:
```bash
kubectl exec -it svc/jenkins -- cat /var/jenkins_home/secrets/initialAdminPassword
```

## Налаштування Pipeline в Jenkins

1. Створіть новий Pipeline Job:
   - Натисніть "New Item"
   - Введіть назву проекту
   - Виберіть "Pipeline"
   - Натисніть "OK"

2. Налаштуйте Pipeline:
   - У розділі "Pipeline" виберіть "Pipeline script from SCM"
   - SCM: Git
   - Repository URL: `https://github.com/Sadko-Vadym/pipeline.git`
   - Branch: `*/main`
   - Script Path: `pipeline/jenkins.groovy`

3. Збережіть конфігурацію

## Параметри Збірки

Pipeline підтримує наступні параметри:

- **OS** - Цільова операційна система:
  - `linux` (за замовчуванням)
  - `darwin` (macOS)
  - `windows`
  - `all` (збірка для всіх платформ)

- **ARCH** - Цільова архітектура:
  - `amd64` (за замовчуванням)
  - `arm64`
  - `all` (збірка для всіх архітектур)

- **VERSION** - Версія додатку (за замовчуванням: `1.0.0`)

- **RUN_TESTS** - Запустити тести перед збіркою (за замовчуванням: `true`)

- **CREATE_RELEASE** - Створити GitHub release після збірки (за замовчуванням: `false`)

## Stages Pipeline

1. **Clone Repository** - Клонування репозиторію з GitHub
2. **Print Parameters** - Виведення параметрів збірки
3. **Run Tests** - Запуск тестів (якщо RUN_TESTS = true)
4. **Build** - Збірка для обраних платформ і архітектур
5. **Build Docker Image** - Збірка Docker образу (для Linux)
6. **Archive Artifacts** - Архівація артефактів збірки
7. **Create Release** - Створення релізу (якщо CREATE_RELEASE = true)

## Підтримувані Системи Збірки

Pipeline автоматично визначає систему збірки:
- **Makefile** - використовує make команди
- **Go** (go.mod) - використовує Go toolchain
- **Node.js** (package.json) - використовує npm
- **Docker** (Dockerfile) - збирає Docker образи

## Приклад Використання

### Збірка для однієї платформи:
- OS: `linux`
- ARCH: `amd64`
- VERSION: `1.0.0`

### Мульти-платформенна збірка:
- OS: `all`
- ARCH: `all`
- VERSION: `1.0.0`

## 🎯 Відповідь на Завдання

**RAW файл Pipeline:**

```
https://raw.githubusercontent.com/Sadko-Vadym/pipeline/main/pipeline/jenkins.groovy
```

[Переглянути jenkins.groovy](pipeline/jenkins.groovy) | [RAW версія](https://raw.githubusercontent.com/Sadko-Vadym/pipeline/main/pipeline/jenkins.groovy)

## 📁 Структура Репозиторію

```
pipeline/
├── pipeline/
│   └── jenkins.groovy          # Jenkins Pipeline script (Declarative)
├── main.go                     # Sample Go application
├── main_test.go                # Unit tests
├── go.mod                      # Go module definition
├── Makefile                    # Build automation
├── Dockerfile                  # Multi-stage Docker build
├── .gitignore                  # Git ignore rules
├── README.md                   # Main documentation (цей файл)
├── QUICK_START.md              # Швидкий старт
├── JENKINS_SETUP.md            # Детальне налаштування Jenkins
├── EXAMPLES.md                 # Приклади використання
└── GIT_SETUP.md                # Git інструкції
```

## 🎯 Функціональність Pipeline

### Підтримувані платформи:
- ✅ Linux (amd64, arm64)
- ✅ macOS / Darwin (amd64, arm64)  
- ✅ Windows (amd64, arm64)

### Можливості:
- 🔧 Параметризована збірка
- 🌍 Мульти-платформенна компіляція
- 🏗️ Підтримка різних систем збірки (Go, Make, Docker)
- 🧪 Автоматичне тестування
- 🐳 Docker образи (в т.ч. multi-arch)
- 📦 Архівація артефактів
- 🏷️ Створення релізів (опціонально)

## 📖 Документація

- **[QUICK_START.md](QUICK_START.md)** - Швидкий старт за 5 хвилин
- **[JENKINS_SETUP.md](JENKINS_SETUP.md)** - Детальне налаштування Jenkins
- **[EXAMPLES.md](EXAMPLES.md)** - Приклади та сценарії використання
- **[GIT_SETUP.md](GIT_SETUP.md)** - Робота з Git та GitHub

## 🔗 Додаткова Інформація

- [Jenkins Pipeline Documentation](https://www.jenkins.io/doc/book/pipeline/)
- [Declarative Pipeline Syntax](https://www.jenkins.io/doc/book/pipeline/syntax/)
- [Jenkins on Kubernetes](https://www.jenkins.io/doc/book/installing/kubernetes/)
- [Приклад з завдання (kbot)](https://github.com/den-vasyliev/kbot)

