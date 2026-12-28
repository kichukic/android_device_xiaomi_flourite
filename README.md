# RR 17.0 for flourite: build files

`local_manifests/flourite.xml` makes an RR checkout use the flourite sources.
From the RR source folder:

```sh
mkdir -p .repo/local_manifests
cp /path/to/flourite.xml .repo/local_manifests/
repo sync
```

`frameworks/base`, `system/core` and `hardware/qcom-caf/common` come from forks,
so merge new RR changes into them before building. The proprietary files are not
included; see the README on the `flourite-rr-17.0` branch.

`call-beep-fix` is a root module for ROMs without the stereo in-call beep. ROMs
built from `flourite-rr-17.0` already have it.
