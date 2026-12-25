import os
import glob

ROOT = os.path.dirname(os.path.abspath(__file__))
QUEST = os.path.join(ROOT, "app", "src", "main", "assets", "images", "quest")

# Картинки ОШИБОЧНЫХ Глав 2 и 3 (удаляем)
TO_DELETE = [
    "s10_map", "s11_stairs", "s12_prep_lab", "s13_zinaida", "s14_museum",
    "s15_anatoly", "s16_microscope", "s17_secret_slide", "s18_revelation",
    "s19_secret_map", "s20_dean_office", "s21_library", "s22_liza",
    "s23_night_museum", "s24_mikhalych", "s25_archive", "s26_secret_room",
    "s27_collection",
]

# НЕ ТРОГАТЬ (используются в прологе и Главе 1)
KEEP = [
    "p_stepanych", "p_zimina", "p_lena", "p_vlasov",
    "s01_letter", "s02_facade", "s03_yard", "s04_dean", "s05_door",
    "s06_window", "s07_study", "s08_safe_open", "s09_tile",
    "s10_library", "s11_night_window",
]

print("=" * 60)
print("Удаление неиспользуемых картинок ошибочных глав")
print("=" * 60)

deleted = 0
for name in TO_DELETE:
    for ext in [".webp", ".png", ".jpg", ".jpeg"]:
        path = os.path.join(QUEST, name + ext)
        if os.path.exists(path):
            os.remove(path)
            print(f"  🗑️ {name}{ext}")
            deleted += 1

print(f"\nУдалено файлов: {deleted}")
print("\nНЕ удалены (нужны для пролога и Главы 1):")
for name in KEEP:
    for ext in [".webp", ".png", ".jpg", ".jpeg"]:
        path = os.path.join(QUEST, name + ext)
        if os.path.exists(path):
            print(f"  ✅ {name}{ext}")

print("\nГотово. Пересобери: .\\gradlew assembleDebug")