#!/system/bin/sh
MODDIR=${0%/*}
TARGET=/product/media/audio/ui/InCallNotification.ogg

if cmp -s "$MODDIR/InCallNotification.ogg" "$TARGET"; then
  STATE="Working: the stereo beep is in place."
else
  STATE="NOT working: the original beep is still in use."
fi
sed -i "s|^description=.*|description=$STATE|" "$MODDIR/module.prop"
