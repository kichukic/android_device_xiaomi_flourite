# PenguinOS 17 for flourite: build files

- `manifest_commit.txt`: the PenguinOS manifest commit used for the last build
- `local_manifests`: copy to `.repo/local_manifests` before `repo sync`
- `patches`: changes to other repositories. `BASES.txt` lists each path and the
  commit its patch was made on; the file name is the path with `_` for `/`
- `scripts`: sync and build scripts, written for a checkout in `~/penguin-flourite`

Apply a patch from the source folder, for example:

```sh
git -C frameworks/av apply /path/to/patches/frameworks_av.patch
```

The proprietary files are not included; see the README on the `penguin` branch.
