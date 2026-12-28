#!/usr/bin/env bash
# Builds PenguinOS for flourite: GApps first, then vanilla. Usage: [gapps|vanilla|all]
set -uo pipefail
want=${1:-all}
cd ~/penguin-flourite || exit 1
unset USE_CCACHE CCACHE_EXEC
export GOMAXPROCS=16 SOONG_INCREMENTAL_ANALYSIS=false
S=~/PENGUIN_BUILD_STATUS; O=out/target/product/flourite
fail() { echo "FAILED_$1" > "$S"; exit 1; }

# The shared server stops builds when free memory runs low, so start with room.
wait_mem() {
    local i
    for i in $(seq 40); do
        [ "$(awk '/MemAvailable/{print int($2/1048576)}' /proc/meminfo)" -ge 60 ] && return 0
        sleep 15
    done
}

retry_m() {
    local log=$1 try
    for try in $(seq 12); do
        wait_mem
        m otapackage -k -j96 >> "$log" 2>&1 && return 0
        # Only a build killed by the busy server is worth repeating.
        tail -n 80 "$log" | grep -qE 'exit=137|exit=143|signal:killed|signal:terminated|Killed|Terminated' || return 1
        echo "[build] killed by the system (attempt $try), retrying" >> "$log"; sleep 15
    done
    return 1
}

build() {
    local flavor=$1 log=~/penguin_build_$1.log dest=~/penguin_builds/$1 zip name img
    echo "BUILDING_${flavor^^}" > "$S"; : > "$log"
    [ "$flavor" = vanilla ] && export TARGET_DISABLES_GMS=true || export TARGET_DISABLES_GMS=false
    lunch aospa_flourite-cp2a-user >> "$log" 2>&1 || fail "$flavor"
    [ -d "$O/system" ] && { m installclean >> "$log" 2>&1 || fail "$flavor"; }
    retry_m "$log" || fail "$flavor"
    zip=$(ls -t "$O"/aospa_flourite-ota*.zip 2>/dev/null | head -1); [ -n "$zip" ] || fail "$flavor"
    mkdir -p "$dest"
    name=PenguinOS-17-$(date -u +%Y%m%d-%H%M)-$flavor-flourite.zip
    cp "$zip" "$dest/$name"
    for img in boot dtbo vendor_boot init_boot recovery; do [ -f "$O/$img.img" ] && cp "$O/$img.img" "$dest/"; done
    (cd "$dest" && sha256sum "$name" > "$name.sha256")
}

set +u; source build/envsetup.sh; 
[ "$want" = vanilla ] || build gapps
[ "$want" = gapps ] || build vanilla
echo ALL_DONE > "$S"
