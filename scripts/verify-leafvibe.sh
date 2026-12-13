#!/usr/bin/env bash
set -euo pipefail

apps=(LeafSoul LeafPulse LeafDream LeafExplore)
icon_hashes=()

for app in "${apps[@]}"; do
  main="$app/src/main/java/com/leafvibe/${app#Leaf}/MainActivity.java"
  case "$app" in
    LeafSoul) main="$app/src/main/java/com/leafvibe/soul/MainActivity.java" ;;
    LeafPulse) main="$app/src/main/java/com/leafvibe/pulse/MainActivity.java" ;;
    LeafDream) main="$app/src/main/java/com/leafvibe/dream/MainActivity.java" ;;
    LeafExplore) main="$app/src/main/java/com/leafvibe/explore/MainActivity.java" ;;
  esac
  test -f "$main"
  grep -Fq 'setImageResource(R.mipmap.ic_launcher)' "$main"
  grep -Fq 'LeafHandoff.receive(this, getIntent(), editor)' "$main"
  grep -Fq 'LeafHandoff.share(this' "$main"
  grep -Fq 'Partager vers un autre Leaf' "$main"
  grep -Fq 'Rechercher dans mon historique' "$main"
  grep -Fq 'LeafInsights.summary(this, data)' "$main"
  grep -Fq 'LeafStore.export(this)' "$main"
  grep -Fq 'LeafStore.merge(this, backup.optJSONObject("localData"))' "$main"
  test -f "$app/src/main/res/mipmap-anydpi/ic_launcher.xml"
  test -f "$app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml"
  icon_hashes+=("$(sha256sum "$app/src/main/res/mipmap-anydpi/ic_launcher.xml" | awk '{print $1}')")
  echo "Integration verified: $app"
done

unique_icons="$(printf '%s\n' "${icon_hashes[@]}" | sort -u | wc -l)"
test "$unique_icons" -eq 4

grep -Fq 'pulse_custom_tasks' LeafPulse/src/main/java/com/leafvibe/pulse/MainActivity.java
grep -Fq 'dream_category' LeafDream/src/main/java/com/leafvibe/dream/MainActivity.java
grep -Fq 'explore_quest_labels' LeafExplore/src/main/java/com/leafvibe/explore/MainActivity.java
grep -Fq 'Identifier mes besoins du moment' LeafSoul/src/main/java/com/leafvibe/soul/MainActivity.java
grep -Fq 'Parcours guidé • changer doucement d’état' LeafSoul/src/main/java/com/leafvibe/soul/MainActivity.java
grep -Fq 'Étape 1 sur 3' LeafSoul/src/main/java/com/leafvibe/soul/MainActivity.java
grep -Fq 'Choisir la durée de ma pause' LeafPulse/src/main/java/com/leafvibe/pulse/MainActivity.java
grep -Fq 'Mélanger deux idées inattendues' LeafDream/src/main/java/com/leafvibe/dream/MainActivity.java
grep -Fq 'Choisir le genre de ma prochaine mission' LeafExplore/src/main/java/com/leafvibe/explore/MainActivity.java

echo "All LeafVibe integration checks passed; four distinct launcher icons found."

# Unified LeafVibe launcher app: four internal pages and original visual identities.
test -f LeafVibeApp/build.gradle
test -f LeafVibeApp/src/main/AndroidManifest.xml
test -f LeafVibeApp/src/main/java/com/leafvibe/app/MainActivity.java
for icon in soul pulse dream explore; do
  test -s "LeafVibeApp/src/main/res/drawable/icon_${icon}.xml"
done
grep -Fq 'LeafSoul' LeafVibeApp/src/main/java/com/leafvibe/app/MainActivity.java
grep -Fq 'LeafPulse' LeafVibeApp/src/main/java/com/leafvibe/app/MainActivity.java
grep -Fq 'LeafDream' LeafVibeApp/src/main/java/com/leafvibe/app/MainActivity.java
grep -Fq 'LeafExplore' LeafVibeApp/src/main/java/com/leafvibe/app/MainActivity.java
grep -Fq 'v1/chat/completions' LeafVibeApp/src/main/java/com/leafvibe/app/MainActivity.java
grep -Fq 'Enregistrer dans le carnet de' LeafVibeApp/src/main/java/com/leafvibe/app/MainActivity.java
echo "Unified LeafVibe app and four internal icon resources verified."
