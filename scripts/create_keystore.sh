#!/usr/bin/env bash
#
# Creates the upload keystore for TVFlix and prints the GitHub secrets command.
# Run it once, then keep the .jks file and its passwords somewhere safe.
#
#   ./scripts/create_keystore.sh
#
set -euo pipefail

OUT="${1:-release.keystore}"
ALIAS="${KEY_ALIAS:-tvflix}"

if [ -e "$OUT" ]; then
    echo "Refusing to overwrite $OUT. Move it away first." >&2
    exit 1
fi

read -r -p "Keystore password (min 6 characters): " -s STORE_PASS
echo
read -r -p "Key password (press Enter to reuse the keystore password): " -s KEY_PASS
echo
KEY_PASS="${KEY_PASS:-$STORE_PASS}"

read -r -p "Your name (CN): " CN
read -r -p "Organisation (O): " ORG
read -r -p "Country code, two letters (C): " COUNTRY

keytool -genkeypair \
    -v \
    -keystore "$OUT" \
    -alias "$ALIAS" \
    -keyalg RSA \
    -keysize 4096 \
    -validity 10000 \
    -storetype PKCS12 \
    -storepass "$STORE_PASS" \
    -keypass "$KEY_PASS" \
    -dname "CN=$CN, O=$ORG, C=$COUNTRY"

echo
echo "Keystore written to $OUT"
echo
echo "Add the GitHub secrets (requires the GitHub CLI, run in the repo):"
echo
echo "  base64 -w0 $OUT | gh secret set KEYSTORE_BASE64"
echo "  gh secret set KEYSTORE_PASSWORD"
echo "  gh secret set KEY_ALIAS --body '$ALIAS'"
echo "  gh secret set KEY_PASSWORD"
echo "  gh secret set TMDB_API_KEY"
echo
echo "Local signed build:"
echo
echo "  export KEYSTORE_FILE=\$PWD/$OUT KEYSTORE_PASSWORD=... KEY_ALIAS=$ALIAS KEY_PASSWORD=..."
echo "  ./gradlew assembleRelease"
echo
echo "Do not commit $OUT. It is already covered by .gitignore (*.jks, *.keystore)."
