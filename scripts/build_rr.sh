#!/usr/bin/env bash
# build_rr.sh gapps|vanilla [jobs]
set -uo pipefail
v=${1:?gapps or vanilla}; J=${2:-96}
case $v in gapps) export WITH_GMS=true;; vanilla) export WITH_GMS=false;; *) exit 2;; esac
fail(){ echo "FAILED_$v" > ~/RR_STATUS; echo "=== $v FAILED: $1 $(date)"; exit 1; }
trap '' INT
cd ~/rr-flourite || exit 1
[ -d vendor/xiaomi/flourite/proprietary ] || fail "phone files are not there"
echo "BUILDING_$v" > ~/RR_STATUS; echo "=== $v start $(date)"
unset USE_CCACHE CCACHE_EXEC
export GOMAXPROCS=16 SOONG_INCREMENTAL_ANALYSIS=false RR_MAINTAINER=hijack TARGET_RELEASE=cp2a
bash device/xiaomi/flourite/apply_source_patches.sh || fail "source patches"
set +u; source build/envsetup.sh; lunch rr_flourite-cp2a-user || fail lunch
O=out/target/product/flourite
[ "$(cat ~/.rr_last 2>/dev/null || echo $v)" = "$v" ] || m installclean || fail installclean
echo $v > ~/.rr_last
rm -f $O/ResurrectedRemix-*.zip
ok=
for i in 1 2 3 4 5 6; do
  echo "=== $v try $i $(date)"; s=$(mktemp)
  m bacon otatools-package -j$J 2>&1 | tee $s
  if [ ${PIPESTATUS[0]} = 0 ]; then ok=1; rm -f $s; break; fi
  tail -n 80 $s | grep -qE 'exit=137|exit=143|signal:killed|signal:terminated|signal: killed|Killed|Terminated' || { rm -f $s; break; }
  rm -f $s; J=$((J*3/4)); echo "=== out of memory, next try with $J jobs"; sleep 15
done
[ -n "$ok" ] || fail build
D=~/rr_builds/$v; rm -rf $D; mkdir -p $D
z=$(ls -t $O/ResurrectedRemix-*.zip | head -1); [ -f "$z" ] || fail "no zip"
T=$O/obj/PACKAGING/target_files_intermediates/rr_flourite-target_files
[ -s $T.zip.list ] || fail "no target files"
k=$(find out/soong/.intermediates/build/make/tools/otatools_package -name otatools.zip -printf "%T@ %p\n" | sort -rn | head -1 | cut -d" " -f2); [ -f "$k" ] || fail "no signing tools"
cp "$z" $D/ && out/host/linux-x86/bin/soong_zip -d -o $D/target_files.zip -C $T -r $T.zip.list && cp "$k" $D/otatools.zip || fail copy
for i in boot dtbo init_boot vendor_boot recovery; do cp $O/$i.img $D/ || fail "$i.img"; done
(cd $D && sha256sum * > SHA256SUMS); ls -la $D
echo "DONE_$v" > ~/RR_STATUS; echo "=== $v done $(date)"
