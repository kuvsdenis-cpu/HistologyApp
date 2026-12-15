import os
import shutil
import subprocess

ROOT = os.path.dirname(os.path.abspath(__file__))

GITIGNORE = """# ===== БИЛДЫ =====
*.iml
.gradle/
/local.properties
/.idea/
.DS_Store
/build/
/captures
.externalNativeBuild
.cxx
local.properties

# ===== APK / AAB =====
*.apk
*.aab
*.ap_
*.dex

# ===== OUTPUTS =====
app/build/
build/

# ===== КЛЮЧИ И СЕКРЕТЫ =====
*.jks
*.keystore
gradle.properties
histology-release.jks

# ===== ANDROID STUDIO =====
.idea/
*.iws
*.iml
*.ipr
.navigation/
captures/

# ===== LOGS =====
*.log

# ===== HEAP DUMPS =====
*.hprof

# ===== OS =====
Thumbs.db
.DS_Store

# ===== TEMP =====
*.tmp
*.bak
"""

gitignore_path = os.path.join(ROOT, ".gitignore")
with open(gitignore_path, "w", encoding="utf-8") as f:
    f.write(GITIGNORE)
print("✅ .gitignore создан")

git_dir = os.path.join(ROOT, ".git")
if os.path.exists(git_dir):
    print("🗑️ Удаляю старый .git...")
    shutil.rmtree(git_dir)
    print("✅ Старый .git удалён")

print("\n🔧 Инициализирую новый репозиторий...")
subprocess.run(["git", "init"], cwd=ROOT, check=True)
subprocess.run(["git", "config", "user.name", "Denis"], cwd=ROOT, check=True)
subprocess.run(["git", "config", "user.email", "denis@example.com"], cwd=ROOT, check=True)

print("\n📦 Добавляю файлы...")
subprocess.run(["git", "add", "."], cwd=ROOT, check=True)

print("\n💾 Создаю первый коммит...")
subprocess.run(["git", "commit", "-m", "Initial commit: HistologyApp"], cwd=ROOT, check=True)

print("\n✅ Готово!")
print("Теперь:")
print("1. Удали старый репозиторий на GitHub (или создай новый)")
print("2. Запусти: git remote add origin https://github.com/ТВОЙ_НИК/HistologyApp.git")
print("3. Запусти: git branch -M main")
print("4. Запусти: git push -u origin main")