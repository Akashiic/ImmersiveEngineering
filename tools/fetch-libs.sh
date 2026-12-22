#!/bin/sh
# Downloads the local jars dependencies.gradle expects in libs/ (which is git-ignored).
set -e
cd "$(dirname "$0")/.."
mkdir -p libs
NEI=NotEnoughItems-2.8.125-GTNH
[ -f "libs/$NEI.jar" ] || curl -fL -o "libs/$NEI.jar" \
  "https://nexus.gtnewhorizons.com/repository/public/com/github/GTNewHorizons/NotEnoughItems/2.8.125-GTNH/$NEI.jar"
ls -l libs
