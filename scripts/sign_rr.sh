#!/usr/bin/env bash
# signs both variants on the server; the keys live in memory only and go away on exit
set -Eeuo pipefail
K=/dev/shm/.rrk-$(id -u); R=~/rr_builds; T=~/rr_prep/otatools; W=~/rr_builds/tmp
end(){ rc=$?; find "$K" -type f -exec shred -u {} + 2>/dev/null || true; rm -rf "$K" "$W"; [ -e "$K" ] && echo "KEY STILL THERE" || echo "keys deleted"; [ $rc = 0 ] && echo SIGN_DONE > ~/RR_STATUS || echo SIGN_FAILED > ~/RR_STATUS; }
trap end EXIT; trap 'exit 1' TERM HUP; trap '' INT
umask 077
[ -s $K/releasekey.pk8 ] || { echo "no keys"; exit 1; }
echo SIGNING > ~/RR_STATUS
[ -x $T/bin/sign_target_files_apks ] || { mkdir -p $T; unzip -oq $R/gapps/otatools.zip -d $T; }
JDK=$(ls -d ~/rr-flourite/prebuilts/jdk/jdk21/linux-x86 ~/rr-flourite/prebuilts/jdk/jdk*/linux-x86 2>/dev/null | head -1)
export PATH=$T/bin:$JDK/bin:$PATH LD_LIBRARY_PATH=$T/lib64 TMPDIR=$W
java -version 2>&1 | head -1
D=build/make/target/product/security
for v in ${*:-gapps vanilla}; do
  case $v in gapps) N=GAPPS;; vanilla) N=VANILLA;; esac
  I=$R/$v; rm -rf $W $I/out; rm -f $I/signed.zip; mkdir -p $W $I/out; cd ~/rr-flourite # module test keys come from the source
  echo "=== $v signing $(date)"
  sign_target_files_apks -p $T -o -d $K -k $D/nfc=$K/nfc $I/target_files.zip $I/signed.zip > $I/sign.log 2>&1 || { tail -25 $I/sign.log; exit 1; }
  rm -rf $W/*; echo "=== $v update zip $(date)"
  ota_from_target_files --path $T --backup=false -k $K/releasekey $I/signed.zip $I/out/rom.zip > $I/ota.log 2>&1 || { tail -25 $I/ota.log; exit 1; }
  name=$(unzip -p $I/signed.zip PRODUCT/etc/build.prop | sed -n 's/^ro.lineage.version=//p' | head -1); [ -n "$name" ]
  mv $I/out/rom.zip $I/out/$name-$N.zip
  for i in boot init_boot vendor_boot dtbo recovery; do unzip -p $I/signed.zip IMAGES/$i.img > $I/out/$i.img; done
  (cd $I/out && sha256sum $name-$N.zip > $name-$N.zip.sha256); ls -la $I/out | cut -c24-
done
