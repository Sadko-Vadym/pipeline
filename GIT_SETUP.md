# Інструкція по Публікації в GitHub

## Крок 1: Ініціалізація Git репозиторію

```bash
# Перейдіть до директорії проекту
cd C:\Users\sadko\Documents\pipeline

# Ініціалізуйте Git (якщо ще не ініціалізовано)
git init

# Перевірте статус файлів
git status
```

## Крок 2: Додавання файлів до Git

```bash
# Додайте всі файли
git add .

# Або додайте окремі файли:
git add pipeline/jenkins.groovy
git add README.md
git add Makefile
git add main.go
git add go.mod
git add Dockerfile
git add .gitignore
git add JENKINS_SETUP.md
git add EXAMPLES.md
git add main_test.go
git add GIT_SETUP.md

# Перевірте які файли додано
git status
```

## Крок 3: Створення коміту

```bash
# Створіть перший коміт
git commit -m "Initial commit: Add Jenkins Pipeline for multi-platform builds"

# Або з детальним описом:
git commit -m "Add Jenkins Pipeline configuration

- Declarative Jenkins Pipeline with parameterized builds
- Multi-platform build support (Linux, macOS, Windows)
- Multi-architecture support (amd64, arm64)
- Sample Go application with Makefile
- Docker multi-stage build
- Comprehensive documentation
- Setup and examples guides"
```

## Крок 4: Підключення до віддаленого репозиторію

```bash
# Встановіть гілку main як основну
git branch -M main

# Додайте віддалений репозиторій
git remote add origin https://github.com/Sadko-Vadym/pipeline.git

# Перевірте налаштування
git remote -v
```

## Крок 5: Push до GitHub

### Перший push:
```bash
# Завантажте код на GitHub
git push -u origin main
```

### Якщо потрібна авторизація:

**Опція 1: Personal Access Token (рекомендовано)**

1. Перейдіть на GitHub: Settings → Developer settings → Personal access tokens → Tokens (classic)
2. Generate new token (classic)
3. Виберіть scopes: `repo` (всі), `workflow`
4. Скопіюйте згенерований token

```bash
# Використовуйте token замість пароля при push
# Username: Sadko-Vadym
# Password: <ваш_personal_access_token>
git push -u origin main
```

**Опція 2: GitHub CLI**

```bash
# Встановіть GitHub CLI
# https://cli.github.com/

# Авторизуйтесь
gh auth login

# Push
git push -u origin main
```

**Опція 3: SSH ключ**

```bash
# Згенеруйте SSH ключ (якщо немає)
ssh-keygen -t ed25519 -C "your_email@example.com"

# Додайте ключ до ssh-agent
eval "$(ssh-agent -s)"
ssh-add ~/.ssh/id_ed25519

# Додайте публічний ключ на GitHub:
# Settings → SSH and GPG keys → New SSH key
# Вставте вміст файлу ~/.ssh/id_ed25519.pub

# Змініть remote URL на SSH
git remote set-url origin git@github.com:Sadko-Vadym/pipeline.git

# Push
git push -u origin main
```

## Крок 6: Перевірка на GitHub

1. Відкрийте: https://github.com/Sadko-Vadym/pipeline
2. Перевірте, що всі файли присутні
3. Перевірте README.md відображення

## Крок 7: Отримання RAW посилання на Jenkins Pipeline

Після успішного push, RAW посилання буде:

```
https://raw.githubusercontent.com/Sadko-Vadym/pipeline/main/pipeline/jenkins.groovy
```

Також можна отримати через GitHub UI:
1. Відкрийте файл `pipeline/jenkins.groovy` на GitHub
2. Натисніть кнопку "Raw"
3. Скопіюйте URL з адресного рядка

## Подальші Оновлення

### Додавання нових змін:

```bash
# Перевірте статус
git status

# Додайте змінені файли
git add .

# Створіть коміт
git commit -m "Опис змін"

# Завантажте на GitHub
git push
```

### Перегляд історії:

```bash
# Список комітів
git log --oneline

# Детальна історія
git log
```

### Створення нової гілки для розробки:

```bash
# Створіть нову гілку
git checkout -b development

# Внесіть зміни, зробіть коміт
git add .
git commit -m "Development changes"

# Push нової гілки
git push -u origin development
```

### Створення тегу для релізу:

```bash
# Створіть тег
git tag -a v1.0.0 -m "Release version 1.0.0"

# Завантажте тег на GitHub
git push origin v1.0.0

# Або всі теги:
git push --tags
```

## Структура Репозиторію

```
pipeline/
├── pipeline/
│   └── jenkins.groovy          # Jenkins Pipeline script (ОСНОВНИЙ ФАЙЛ)
├── main.go                     # Приклад Go додатку
├── main_test.go                # Тести
├── go.mod                      # Go модуль
├── Makefile                    # Система збірки
├── Dockerfile                  # Docker конфігурація
├── .gitignore                  # Ігноровані файли
├── README.md                   # Основна документація
├── JENKINS_SETUP.md            # Інструкція налаштування Jenkins
├── EXAMPLES.md                 # Приклади використання
└── GIT_SETUP.md                # Цей файл
```

## Важливі Посилання

### Ваш репозиторій:
- Repository: https://github.com/Sadko-Vadym/pipeline
- Clone URL: https://github.com/Sadko-Vadym/pipeline.git
- RAW Pipeline: https://raw.githubusercontent.com/Sadko-Vadym/pipeline/main/pipeline/jenkins.groovy

### GitHub Resources:
- [GitHub Docs](https://docs.github.com/)
- [Git Basics](https://git-scm.com/book/en/v2/Getting-Started-Git-Basics)
- [GitHub Personal Access Tokens](https://docs.github.com/en/authentication/keeping-your-account-and-data-secure/creating-a-personal-access-token)

## Troubleshooting

### Помилка: "remote: Repository not found"
```bash
# Перевірте назву репозиторію
git remote -v

# Виправте якщо потрібно
git remote set-url origin https://github.com/Sadko-Vadym/pipeline.git
```

### Помилка: "Updates were rejected"
```bash
# Pull перед push
git pull origin main --rebase
git push
```

### Помилка: "Authentication failed"
```bash
# Використовуйте Personal Access Token замість пароля
# Або налаштуйте SSH ключ
```

### Конфлікти при merge:
```bash
# Перегляньте конфлікти
git status

# Відредагуйте файли з конфліктами
# Додайте вирішені файли
git add .

# Завершіть merge
git commit
```

## Додаткові Команди

### Скасування змін:
```bash
# Відміна змін в файлі (до add)
git checkout -- filename

# Відміна git add
git reset HEAD filename

# Відміна останнього коміту (збереження змін)
git reset --soft HEAD~1

# Повна відміна останнього коміту
git reset --hard HEAD~1
```

### Перегляд змін:
```bash
# Різниця між робочою директорією та staging
git diff

# Різниця між staging та останнім комітом
git diff --staged

# Різниця між двома комітами
git diff commit1 commit2
```

### Клонування на іншій машині:
```bash
git clone https://github.com/Sadko-Vadym/pipeline.git
cd pipeline
```

