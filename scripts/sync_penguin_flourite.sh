#!/usr/bin/env bash
set -uo pipefail
cd ~/penguin-flourite
echo "SYNCING" > ~/PENGUIN_SYNC_STATUS
for try in 1 2 3; do
  if nice -n 10 repo sync -c -j8 --force-sync --no-clone-bundle --no-tags --retry-fetches=3 >> ~/penguin_sync.log 2>&1; then
    echo "SYNC_DONE" > ~/PENGUIN_SYNC_STATUS; exit 0
  fi
  echo "=== attempt $try failed $(date)" >> ~/penguin_sync.log; sleep 20
done
echo "SYNC_FAILED" > ~/PENGUIN_SYNC_STATUS; exit 1
