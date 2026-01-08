# Детальна Інструкція Налаштування Jenkins Pipeline

## Крок 1: Встановлення Kind і Kubernetes

### Windows (PowerShell):
```powershell
# Встановлення Kind через chocolatey
choco install kind

# Або завантажте вручну з:
# https://kind.sigs.k8s.io/docs/user/quick-start/#installing-from-release-binaries
```

### Створення кластера:
```bash
kind create cluster --name jenkins
```

## Крок 2: Встановлення Jenkins через Helm

```bash
# Додавання репозиторію Jenkins Helm
helm repo add jenkinsci https://charts.jenkins.io/
helm repo update

# Встановлення Jenkins
helm install jenkins jenkinsci/jenkins

# Очікування запуску Jenkins (може зайняти 2-3 хвилини)
kubectl wait --for=condition=Ready pod -l app.kubernetes.io/component=jenkins-controller --timeout=300s
```

## Крок 3: Доступ до Jenkins

### Запуск port-forward:
```bash
kubectl port-forward svc/jenkins 8080:8080
```

### Отримання початкового пароля:
```bash
# Windows PowerShell:
kubectl exec -it svc/jenkins -- cat /var/jenkins_home/secrets/initialAdminPassword

# Або через JSON:
kubectl get secret jenkins -o jsonpath="{.data.jenkins-admin-password}" | base64 -d
```

### Відкрийте Jenkins:
```
http://localhost:8080
```

## Крок 4: Початкове Налаштування Jenkins

1. Введіть початковий пароль адміністратора
2. Виберіть "Install suggested plugins"
3. Створіть першого користувача адміністратора
4. Підтвердіть URL Jenkins: `http://localhost:8080/`

## Крок 5: Встановлення Необхідних Плагінів

Перейдіть: **Manage Jenkins** → **Manage Plugins** → **Available**

Встановіть наступні плагіни (якщо не встановлені):
- Git Plugin
- Pipeline Plugin
- Docker Pipeline Plugin
- Kubernetes Plugin
- Parameterized Trigger Plugin

## Крок 6: Налаштування Credentials (Опціонально)

Якщо потрібен доступ до приватного репозиторію:

1. **Manage Jenkins** → **Manage Credentials**
2. **Domains** → **(global)** → **Add Credentials**
3. Kind: **Username with password** або **SSH Username with private key**
4. ID: `github-credentials`
5. Збережіть

## Крок 7: Створення Pipeline Job

### 7.1. Створення Нового Job:
1. На головній сторінці натисніть **"New Item"**
2. Введіть назву: `pipeline-build`
3. Виберіть тип: **Pipeline**
4. Натисніть **OK**

### 7.2. Налаштування Job:

#### General:
- ☑ Поставте галочку **"This project is parameterized"**
- Параметри додаються автоматично з Jenkinsfile

#### Pipeline:
1. **Definition:** `Pipeline script from SCM`
2. **SCM:** `Git`
3. **Repository URL:** `https://github.com/Sadko-Vadym/pipeline.git`
4. **Credentials:** якщо потрібно, виберіть credentials
5. **Branch Specifier:** `*/main`
6. **Script Path:** `pipeline/jenkins.groovy`

### 7.3. Збережіть конфігурацію:
Натисніть **Save**

## Крок 8: Запуск Pipeline

### Перший запуск:
1. Натисніть **"Build Now"**
2. Jenkins завантажить Jenkinsfile і виявить параметри

### Наступні запуски:
1. Натисніть **"Build with Parameters"**
2. Виберіть необхідні параметри:
   ```
   OS: linux / darwin / windows / all
   ARCH: amd64 / arm64 / all
   VERSION: 1.0.0
   RUN_TESTS: true / false
   CREATE_RELEASE: true / false
   ```
3. Натисніть **"Build"**

## Крок 9: Перегляд Результатів

### Console Output:
- Клікніть на номер збірки
- **Console Output** - повний лог виконання

### Artifacts:
- У деталях збірки
- Розділ **Build Artifacts**
- Завантажте зібрані файли

### Pipeline Visualization:
- Stage View показує прогрес кожного етапу
- Зелений - успішно
- Червоний - помилка
- Сірий - пропущено

## Додаткові Налаштування

### Конфігурація Docker в Jenkins Pod:

Якщо потрібна збірка Docker образів:

```bash
# Додайте Docker socket до Jenkins pod
kubectl edit deployment jenkins

# Додайте volume:
volumes:
  - name: docker-sock
    hostPath:
      path: /var/run/docker.sock

volumeMounts:
  - name: docker-sock
    mountPath: /var/run/docker.sock
```

### Налаштування Webhook для Автоматичних Збірок:

1. У GitHub репозиторії:
   - **Settings** → **Webhooks** → **Add webhook**
   - Payload URL: `http://your-jenkins-url:8080/github-webhook/`
   - Content type: `application/json`
   - Events: `Just the push event`

2. У Jenkins Job:
   - **Build Triggers**
   - ☑ **GitHub hook trigger for GITScm polling**

## Troubleshooting

### Jenkins pod не запускається:
```bash
kubectl describe pod -l app.kubernetes.io/component=jenkins-controller
kubectl logs -l app.kubernetes.io/component=jenkins-controller
```

### Port-forward втрачено з'єднання:
```bash
# Перезапустіть port-forward:
kubectl port-forward svc/jenkins 8080:8080
```

### Pipeline падає на етапі збірки:
- Перевірте, чи встановлені необхідні інструменти (Go, Docker)
- Перегляньте Console Output для деталей помилки

### Не вдається клонувати репозиторій:
- Перевірте доступність репозиторію
- Додайте credentials якщо репозиторій приватний

## Корисні Команди

```bash
# Статус кластера
kubectl get pods -A

# Логи Jenkins
kubectl logs -f svc/jenkins

# Перезапуск Jenkins
kubectl rollout restart deployment jenkins

# Видалення кластера
kind delete cluster --name jenkins

# Експорт Jenkins конфігурації
kubectl get configmap jenkins -o yaml > jenkins-config.yaml
```

## Посилання

- [Jenkins Documentation](https://www.jenkins.io/doc/)
- [Kind Documentation](https://kind.sigs.k8s.io/)
- [Kubernetes Documentation](https://kubernetes.io/docs/)
- [Jenkins Pipeline Syntax](https://www.jenkins.io/doc/book/pipeline/syntax/)
- [Приклад Pipeline](https://raw.githubusercontent.com/Sadko-Vadym/pipeline/main/pipeline/jenkins.groovy)

