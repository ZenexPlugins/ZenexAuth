cat > /storage/emulated/0/plugins/ZenexAuth/README.md << 'EOF'
# 🔐 ZenexAuth

Система авторизации с сессиями для Paper 1.21.11

## 📦 Установка
1. Скачайте `ZenexAuth.jar`
2. Поместите в папку `plugins`
3. Перезапустите сервер

## 🎯 Команды
| Команда | Описание | Право |
|---------|----------|-------|
| `/register <пароль> <повтор>` | Регистрация | `zenexauth.use` |
| `/login <пароль>` | Вход | `zenexauth.use` |
| `/changepassword <старый> <новый>` | Смена пароля | `zenexauth.use` |
| `/za reload` | Перезагрузка | `zenexauth.admin` |
| `/za reset <игрок>` | Сброс аккаунта | `zenexauth.admin` |

## 🔐 Права
| Право | Описание |
|-------|----------|
| `zenexauth.use` | Использовать команды |
| `zenexauth.admin` | Административные права |
| `zenexauth.bypass` | Обход авторизации |

## ⚙️ Конфигурация
```yaml
sessions:
  enabled: true
  duration-hours: 6
  ip-based: true

protection:
  blindness: true
  invulnerability: true
  freeze: true

bossbar:
  enabled: true
  color: RED
  timeout: 60
