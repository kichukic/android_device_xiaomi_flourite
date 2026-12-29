# RR 17.0 (OS4) for flourite: build files

`local_manifests/flourite.xml` makes an RR checkout use the flourite sources.
From the RR source folder:

```sh
mkdir -p .repo/local_manifests
cp /path/to/flourite.xml .repo/local_manifests/
repo sync
```

`exact_versions/rr_20261230.xml` lists the exact commit of every project used for
the 20261230 build.

The proprietary files are not included. Extract them from the global and Chinese
OS4 firmware with `extract-files.py` from the device tree
(`flourite-rr-17.0-os4` branch).

The kernel is built from source. The compiler it needs is listed in the README of
`android_kernel_xiaomi_flourite-build`.

- `scripts/build_rr.sh gapps|vanilla` builds one variant from `~/rr-flourite`
  into `~/rr_builds`.
- `scripts/sign_rr.sh` signs both. Put a copy of your keys in
  `/dev/shm/.rrk-<your uid>`. The script wipes that folder when it ends, so never
  use the originals.
- `patches/vendor_rr_zip_date.patch` lets `RR_ZIP_DATE` set the date in the zip
  name.

`call-beep-fix` is a root module for ROMs without the stereo in-call beep. ROMs
built from these sources already have it.
