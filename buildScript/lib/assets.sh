#!/bin/bash

set -euo pipefail

DIR=app/src/main/assets/sing-box
rm -rf "$DIR"
mkdir -p "$DIR"
cd "$DIR"

get_latest_release() {
  local repo="$1"
  local response
  response="$(curl --retry 3 --retry-all-errors --fail --silent --show-error \
    -H "Accept: application/vnd.github+json" \
    -H "X-GitHub-Api-Version: 2022-11-28" \
    -H "Authorization: Bearer ${GITHUB_TOKEN:?GITHUB_TOKEN is required}" \
    "https://api.github.com/repos/$repo/releases/latest")"
  printf '%s' "$response" | jq -er '.tag_name | select(type == "string" and length > 0)'
}

VERSION_GEOIP="$(get_latest_release "SagerNet/sing-geoip")"
echo "VERSION_GEOIP=$VERSION_GEOIP"
printf '%s' "$VERSION_GEOIP" > geoip.version.txt
curl --retry 3 --retry-all-errors --fail --location --silent --show-error \
  --output geoip.db "https://github.com/SagerNet/sing-geoip/releases/download/$VERSION_GEOIP/geoip.db"
xz -9 geoip.db

VERSION_GEOSITE="$(get_latest_release "SagerNet/sing-geosite")"
echo "VERSION_GEOSITE=$VERSION_GEOSITE"
printf '%s' "$VERSION_GEOSITE" > geosite.version.txt
curl --retry 3 --retry-all-errors --fail --location --silent --show-error \
  --output geosite.db "https://github.com/SagerNet/sing-geosite/releases/download/$VERSION_GEOSITE/geosite.db"
xz -9 geosite.db
