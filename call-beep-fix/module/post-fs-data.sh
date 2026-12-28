#!/system/bin/sh
MODDIR=${0%/*}
TARGET=/product/media/audio/ui/InCallNotification.ogg

[ -f "$TARGET" ] || exit 0
chown 0:0 "$MODDIR/InCallNotification.ogg"
chmod 0644 "$MODDIR/InCallNotification.ogg"
chcon u:object_r:system_file:s0 "$MODDIR/InCallNotification.ogg"
mount -o bind "$MODDIR/InCallNotification.ogg" "$TARGET"
