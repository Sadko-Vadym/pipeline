# 🚀 Швидкий Старт - Jenkins Pipeline

## 📋 Зміст

1. [Публікація на GitHub](#крок-1-публікація-на-github)
2. [Запуск Jenkins](#крок-2-запуск-jenkins)
3. [Налаштування Pipeline](#крок-3-налаштування-pipeline)
4. [Перша збірка](#крок-4-перша-збірка)
5. [Відповідь на завдання](#відповідь-на-завдання)

---

## Крок 1: Публікація на GitHub

### Windows PowerShell:

```powershell
# Перейдіть до директорії проекту
cd C:\Users\sadko\Documents\pipeline

# Ініціалізуйте Git
git init

# Додайте всі файли
git add .

# Створіть коміт
git commit -m "Add Jenkins Pipeline for multi-platform builds"

# Встановіть головну гілку
git branch -M main

# Підключіть віддалений репозиторій
git remote add origin https://github.com/Sadko-Vadym/pipeline.git

# Завантажте на GitHub
git push -u origin main
```

**Примітка:** При запиті авторизації використовуйте GitHub Personal Access Token замість пароля.

---

## Крок 2: Запуск Jenkins

### Встановлення Kind і Jenkins:

```bash
# Створіть кластер Kubernetes
kind create cluster --name jenkins

# Додайте Helm репозиторій Jenkins
helm repo add jenkinsci https://charts.jenkins.io/
helm repo update

# Встановіть Jenkins
helm install jenkins jenkinsci/jenkins

# Дочекайтесь готовності (2-3 хвилини)
kubectl wait --for=condition=Ready pod -l app.kubernetes.io/component=jenkins-controller --timeout=300s

# Запустіть port-forwarding
kubectl port-forward svc/jenkins 8080:8080
```

### Отримайте пароль адміністратора:

```bash
kubectl exec -it svc/jenkins -- cat /var/jenkins_home/secrets/initialAdminPassword
```

### Відкрийте Jenkins:

```
http://localhost:8080
```

---

## Крок 3: Налаштування Pipeline

### У веб-інтерфейсі Jenkins:

1. **Початкове налаштування:**
   - Введіть пароль адміністратора
   - Натисніть "Install suggested plugins"
   - Створіть користувача або "Skip and continue as admin"

2. **Створіть новий Pipeline Job:**
   - Натисніть **"New Item"**
   - Назва: `pipeline-build`
   - Тип: **Pipeline**
   - Натисніть **OK**

3. **Налаштуйте Pipeline:**
   - Прокрутіть до секції **Pipeline**
   - **Definition:** `Pipeline script from SCM`
   - **SCM:** `Git`
   - **Repository URL:** `https://github.com/Sadko-Vadym/pipeline.git`
   - **Branch Specifier:** `*/main`
   - **Script Path:** `pipeline/jenkins.groovy`
   - Натисніть **Save**

---

## Крок 4: Перша Збірка

### Запустіть збірку:

1. У job натисніть **"Build Now"**
2. Після першої збірки з'явиться опція **"Build with Parameters"**
3. Натисніть **"Build with Parameters"**

### Виберіть параметри:

**Приклад 1: Проста збірка для Linux**
```
OS: linux
ARCH: amd64
VERSION: 1.0.0
RUN_TESTS: ✓
CREATE_RELEASE: ✗
```

**Приклад 2: Мульти-платформенна збірка**
```
OS: all
ARCH: all
VERSION: 1.0.0
RUN_TESTS: ✓
CREATE_RELEASE: ✗
```

4. Натисніть **"Build"**
5. Перегляньте прогрес у **Console Output**

---

## ✅ Відповідь на Завдання

### RAW посилання на Jenkins Pipeline:

```
https://raw.githubusercontent.com/Sadko-Vadym/pipeline/main/pipeline/jenkins.groovy
```

### Альтернативний спосіб отримання RAW посилання:

1. Відкрийте: https://github.com/Sadko-Vadym/pipeline
2. Перейдіть до: `pipeline/jenkins.groovy`
3. Натисніть кнопку **"Raw"**
4. Скопіюйте URL з адресного рядка

---

## 📸 Скріншоти (як у прикладі)

### 1. Налаштування Pipeline:
- Pipeline script from SCM
- Git repository URL
- Branch: main
- Script Path: pipeline/jenkins.groovy

### 2. Параметри збірки (Build with Parameters):
- OS: linux/darwin/windows/all
- ARCH: amd64/arm64/all
- VERSION: 1.0.0
- RUN_TESTS: true/false
- CREATE_RELEASE: true/false

### 3. Виконання Pipeline:
- Stage View з етапами:
  - Clone Repository ✓
  - Print Parameters ✓
  - Run Tests ✓
  - Build ✓
  - Build Docker Image ✓
  - Archive Artifacts ✓

---

## 🔧 Локальне Тестування

### Перевірка збірки без Jenkins:

```bash
# Тестування
go test -v ./...

# Збірка для Linux
make build TARGETOS=linux TARGETARCH=amd64 VERSION=1.0.0

# Запуск
./pipeline-app-linux-amd64

# Очікуваний вивід:
# Pipeline App
# Version: 1.0.0
# OS: linux
# Architecture: amd64
# Go Version: go1.21.x
# Application started successfully!
```

---

## 📚 Додаткова Документація

- **README.md** - Загальна інформація про проект
- **JENKINS_SETUP.md** - Детальна інструкція налаштування Jenkins
- **EXAMPLES.md** - Приклади використання та сценарії
- **GIT_SETUP.md** - Детальна інструкція роботи з Git
- **QUICK_START.md** - Цей файл (швидкий старт)

---

## ⚡ Команди одним блоком

### Повна послідовність команд:

```bash
# ============ GIT ============
cd C:\Users\sadko\Documents\pipeline
git init
git add .
git commit -m "Add Jenkins Pipeline for multi-platform builds"
git branch -M main
git remote add origin https://github.com/Sadko-Vadym/pipeline.git
git push -u origin main

# ============ KUBERNETES ============
kind create cluster --name jenkins
helm repo add jenkinsci https://charts.jenkins.io/
helm repo update
helm install jenkins jenkinsci/jenkins
kubectl wait --for=condition=Ready pod -l app.kubernetes.io/component=jenkins-controller --timeout=300s

# ============ JENKINS ACCESS ============
# У новому терміналі:
kubectl port-forward svc/jenkins 8080:8080

# У іншому терміналі отримайте пароль:
kubectl exec -it svc/jenkins -- cat /var/jenkins_home/secrets/initialAdminPassword
```

---

## 🎯 Checklist Виконання Завдання

- [ ] Git репозиторій ініціалізовано
- [ ] Файли завантажено на GitHub
- [ ] Kind кластер створено
- [ ] Jenkins встановлено на Kubernetes
- [ ] Jenkins доступний на http://localhost:8080
- [ ] Pipeline Job створено
- [ ] Pipeline налаштовано з SCM (Git)
- [ ] Виконано перший Build Now
- [ ] Виконано Build with Parameters з різними параметрами
- [ ] Отримано RAW посилання на jenkins.groovy
- [ ] Pipeline успішно виконується

---

## 🐛 Troubleshooting

### Jenkins pod не запускається:
```bash
kubectl get pods -A
kubectl describe pod -l app.kubernetes.io/component=jenkins-controller
kubectl logs -l app.kubernetes.io/component=jenkins-controller
```

### Port-forward не працює:
```bash
# Перевірте службу
kubectl get svc jenkins

# Перезапустіть port-forward
kubectl port-forward svc/jenkins 8080:8080
```

### Pipeline падає на етапі Build:
```bash
# Перевірте локально
cd C:\Users\sadko\Documents\pipeline
go test ./...
make build TARGETOS=linux TARGETARCH=amd64
```

### Git push не працює:
```bash
# Перевірте remote
git remote -v

# Використовуйте Personal Access Token:
# GitHub → Settings → Developer settings → Personal access tokens
# Згенеруйте token з правами 'repo'
# При push використовуйте token замість пароля
```

---

## 📞 Корисні Посилання

- **Ваш репозиторій:** https://github.com/Sadko-Vadym/pipeline
- **Clone URL:** https://github.com/Sadko-Vadym/pipeline.git
- **RAW Pipeline:** https://raw.githubusercontent.com/Sadko-Vadym/pipeline/main/pipeline/jenkins.groovy
- **Jenkins Docs:** https://www.jenkins.io/doc/book/pipeline/
- **Kind Docs:** https://kind.sigs.k8s.io/
- **Приклад з завдання:** https://github.com/den-vasyliev/kbot

---

## ✨ Що Створено

### Файли проекту:
```
pipeline/
├── pipeline/
│   └── jenkins.groovy          ← ОСНОВНИЙ ФАЙЛ (відповідь)
├── main.go                     ← Приклад Go додатку
├── main_test.go                ← Тести
├── go.mod                      ← Go модуль
├── Makefile                    ← Система збірки
├── Dockerfile                  ← Docker образ
├── .gitignore                  ← Git ignore
├── README.md                   ← Документація
├── JENKINS_SETUP.md            ← Налаштування Jenkins
├── EXAMPLES.md                 ← Приклади
├── GIT_SETUP.md                ← Git інструкції
└── QUICK_START.md              ← Цей файл
```

### Особливості Pipeline:
- ✅ Декларативний формат
- ✅ Параметризована збірка
- ✅ Мульти-платформенна (Linux, macOS, Windows)
- ✅ Мульти-архітектурна (amd64, arm64)
- ✅ Підтримка різних систем збірки (Go, Make, Docker)
- ✅ Умовне виконання stages
- ✅ Архівація артефактів
- ✅ Post-build дії

---

**🎉 Готово! Тепер у вас є повнофункціональний Jenkins Pipeline для мульти-платформенної збірки!**

